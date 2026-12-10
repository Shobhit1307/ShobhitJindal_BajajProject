package dev.loanflow.customer;

import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Service
class ProfileService {
  private final ProfileRepository profiles;

  ProfileService(ProfileRepository profiles) {
    this.profiles = profiles;
  }

  ProfileView get(long user) {
    return profiles
        .findByUserId(user)
        .map(ProfileView::from)
        .orElseThrow(
            () -> new ResponseStatusException(NOT_FOUND, "Complete your customer profile first"));
  }

  record Summary(long id, String name, String city, String employmentType) {}

  List<Summary> summaries() {
    return profiles.findAll().stream()
        .map(x -> new Summary(x.id, x.firstName + " " + x.lastName, x.city, x.employmentType))
        .toList();
  }

  @Transactional
  ProfileView save(long user, ProfileInput input) {
    var x = profiles.findByUserId(user).orElseGet(Profile::new);
    x.userId = user;
    x.firstName = input.firstName();
    x.lastName = input.lastName();
    x.dateOfBirth = input.dateOfBirth();
    x.phone = input.phone();
    x.addressLine = input.addressLine();
    x.city = input.city();
    x.state = input.state();
    x.postalCode = input.postalCode();
    x.employmentType = input.employmentType();
    x.monthlyIncome = input.monthlyIncome();
    x.updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    if (x.createdAt == null) x.createdAt = x.updatedAt;
    return ProfileView.from(profiles.save(x));
  }
}
