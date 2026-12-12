package koda.helpdesk.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import koda.helpdesk.category.dto.SaveCategoryRequest;
import koda.helpdesk.category.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@Profile("dev")
@RequiredArgsConstructor
public class DevelopmentDataSeeder {

  @Bean
  public ApplicationRunner seedInitialData(CategoryService categoryService) {
    return args -> {
      if (categoryService.getAll().isEmpty()) {
        categoryService.create(
            new SaveCategoryRequest("IT & Network", "Hardware, software, VPN, and network connectivity issues"));
        categoryService
            .create(new SaveCategoryRequest("Account & Access", "Login, password reset, and role permission requests"));
        categoryService
            .create(new SaveCategoryRequest("Billing & Finance", "Invoice, reimbursement, and payment inquiries"));
        categoryService.create(new SaveCategoryRequest("General Inquiry", "Other operational support requests"));
        log.info("Seeded {} default helpdesk categories for dev profile", categoryService.getAll().size());
      }
    };
  }
}
