package dev.loanflow.product;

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
class ProductService {
    private final ProductRepository products;
    ProductService(ProductRepository products) { this.products = products; }

    List<ProductView> list(String q,String category,boolean all,int page,int size) {
        if(page<0 || size<1 || size>100) throw new ResponseStatusException(BAD_REQUEST,"Invalid page or size");
        return products.search(q,category,all,org.springframework.data.domain.PageRequest.of(page,size)).stream().map(ProductView::from).toList();
    }
    private ResponseStatusException missing() { return new ResponseStatusException(NOT_FOUND,"Product unavailable"); }
    ProductView get(long id) { return products.findById(id).filter(x -> x.active).map(ProductView::from).orElseThrow(this::missing); }
    @Transactional ProductView save(Long id, ProductInput input) {
        if (input.minAmount().compareTo(input.maxAmount())>0 || input.minTenureMonths()>input.maxTenureMonths())
            throw new ResponseStatusException(BAD_REQUEST,"Minimum exceeds maximum");
        var x = id==null ? new Product() : products.locked(id).orElseThrow(this::missing);
        x.productCode = input.productCode();
        x.productName = input.productName();
        x.description = input.description();
        x.category = input.category();
        x.annualInterestRate = input.annualInterestRate();
        x.minAmount = input.minAmount();
        x.maxAmount = input.maxAmount();
        x.minTenureMonths = input.minTenureMonths();
        x.maxTenureMonths = input.maxTenureMonths();
        x.active = input.active();
        x.updatedAt = LocalDateTime.now(ZoneOffset.UTC);
        if(x.createdAt==null) x.createdAt=x.updatedAt;
        return ProductView.from(products.save(x));
    }
    @Transactional ProductView reserve(long id, BigDecimal amount, int tenure) {
        var x = products.locked(id).filter(p -> p.active).orElseThrow(this::missing);
        if(amount.compareTo(x.minAmount)<0 || amount.compareTo(x.maxAmount)>0 || tenure<x.minTenureMonths || tenure>x.maxTenureMonths)
            throw new ResponseStatusException(UNPROCESSABLE_ENTITY,"Request outside product limits");
        x.reserved = true;
        return ProductView.from(x);
    }
    @Transactional void delete(long id) {
        var x=products.locked(id).orElseThrow(this::missing);
        if(x.reserved) throw new ResponseStatusException(CONFLICT,"Reserved product can only be deactivated");
        products.delete(x);
    }
}
