package dev.loanflow.application;

import java.time.*;
import java.math.*;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import static org.springframework.http.HttpStatus.*;

@Service
class ApplicationWorkflow {
    private final ProfileClient profiles;
    private final TermsClient terms;
    private final ServicingClient servicing;
    private final ApplicationLedger ledger;
    ApplicationWorkflow(ProfileClient profiles, TermsClient terms, ServicingClient servicing, ApplicationLedger ledger) { this.profiles = profiles; this.terms = terms; this.servicing = servicing; this.ledger = ledger; }

    static void eligible(ProfileClient.Snapshot p,LocalDate today) {
        if(p.dateOfBirth().plusYears(18).isAfter(today)) throw new ResponseStatusException(UNPROCESSABLE_ENTITY,"Applicant must be at least 18");
    }
    ApplicationView submit(long user,ApplicationInput input) {
        try {
            var p=profiles.find(user);
            if(p.userId()!=user) throw new ResponseStatusException(BAD_GATEWAY,"Profile mismatch");
            eligible(p,LocalDate.now(ZoneId.of("Asia/Kolkata")));
            var t=terms.reserve(input.productId(),input.amount(),input.tenure());
            if(Finance.emi(input.amount(),t.annualInterestRate(),input.tenure()).compareTo(p.monthlyIncome().multiply(new BigDecimal("0.40")))>0)
                throw new ResponseStatusException(UNPROCESSABLE_ENTITY,"Illustrative EMI exceeds 40% of monthly income");
            return ledger.submit(user,input,p,t);
        } catch(feign.FeignException ex) {
            if(ex.status()==404) throw new ResponseStatusException(UNPROCESSABLE_ENTITY,"Complete your profile and select an active product");
            if(ex.status()==422) throw new ResponseStatusException(UNPROCESSABLE_ENTITY,"Requested terms outside product limits");
            throw new ResponseStatusException(SERVICE_UNAVAILABLE,"Could not verify application details. Try again later.");
        }
    }
    ApplicationView approve(long id,long actor,String remarks) {
        var pending=ledger.change(id,actor,"UNDER_REVIEW","APPROVED_PENDING_ACTIVATION",remarks);
        return activate(pending,actor);
    }
    ApplicationView retry(long id,long actor) {
        var pending=ledger.get(id,null);
        if(!pending.status().equals("APPROVED_PENDING_ACTIVATION")) throw new ResponseStatusException(CONFLICT,"No pending activation");
        return activate(pending,actor);
    }
    private ApplicationView activate(ApplicationView x,long actor) {
        try {
            var account=servicing.activate(x.id(),new ServicingClient.Activation(x.userId(),x.customerId(),x.productId(),x.productName(),x.amount(),x.annualInterestRate(),x.tenure()));
            if(account==null || account.id()<1 || account.applicationId()!=x.id()) return x;
            return ledger.confirm(x.id(),account.id(),actor);
        } catch(feign.FeignException unavailable) {
            // The remote transaction may have committed. Replay only with the same application ID.
            return x;
        }
    }
}
