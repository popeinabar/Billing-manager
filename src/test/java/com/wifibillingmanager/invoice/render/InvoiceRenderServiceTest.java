package com.wifibillingmanager.invoice.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.wifibillingmanager.company.CompanySnapshot;
import com.wifibillingmanager.invoice.CustomerSnapshot;
import com.wifibillingmanager.invoice.Invoice;
import com.wifibillingmanager.invoice.InvoiceRepository;

import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

class InvoiceRenderServiceTest {

    @Test
    void renderInvoiceHtmlUsesSnapshotsAndInvoiceAmounts() {
        InvoiceRenderService renderService = new InvoiceRenderService(
                invoiceRepository((proxy, method, args) -> {
                    if (method.getName().equals("findByInvoiceNumber")) {
                        return Optional.of(invoice());
                    }
                    return defaultValue(method.getReturnType());
                }),
                templateEngine()
        );

        String html = renderService.renderInvoiceHtml("NSPL-INV000001");

        assertThat(html).contains("Net Speed Pvt Ltd");
        assertThat(html).contains("Test Customer");
        assertThat(html).contains("NSPL-INV000001");
        assertThat(html).contains("2026-07-01 to 2026-07-31");
        assertThat(html).contains("2026-07-02");
        assertThat(html).contains("2026-08-10");
        assertThat(html).contains("1000.00");
        assertThat(html).contains("180.00");
        assertThat(html).contains("1180");
    }

    private SpringTemplateEngine templateEngine() {
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("templates/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode(TemplateMode.HTML);
        templateResolver.setCharacterEncoding("UTF-8");

        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);
        return templateEngine;
    }

    private Invoice invoice() {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("NSPL-INV000001");
        invoice.setInvoiceDate(LocalDate.of(2026, 7, 2));
        invoice.setCustomerSnapshot(customerSnapshot());
        invoice.setCompanySnapshot(companySnapshot());
        invoice.setBillingStartDate(LocalDate.of(2026, 7, 1));
        invoice.setBillingEndDate(LocalDate.of(2026, 7, 31));
        invoice.setDueDate(LocalDate.of(2026, 8, 10));
        invoice.setBaseAmount(new BigDecimal("1000.00"));
        invoice.setCgstAmount(new BigDecimal("90.00"));
        invoice.setSgstAmount(new BigDecimal("90.00"));
        invoice.setFinalAmount(new BigDecimal("1180"));
        return invoice;
    }

    private CustomerSnapshot customerSnapshot() {
        CustomerSnapshot snapshot = new CustomerSnapshot();
        snapshot.setName("Test Customer");
        return snapshot;
    }

    private CompanySnapshot companySnapshot() {
        CompanySnapshot snapshot = new CompanySnapshot();
        snapshot.setCompanyName("Net Speed Pvt Ltd");
        return snapshot;
    }

    private InvoiceRepository invoiceRepository(InvocationHandler invocationHandler) {
        return InvoiceRepository.class.cast(Proxy.newProxyInstance(
                InvoiceRepository.class.getClassLoader(),
                new Class<?>[]{InvoiceRepository.class},
                invocationHandler
        ));
    }

    private Object defaultValue(Class<?> returnType) {
        if (returnType.equals(boolean.class)) {
            return false;
        }
        if (returnType.equals(long.class)) {
            return 0L;
        }
        if (returnType.equals(Optional.class)) {
            return Optional.empty();
        }
        if (returnType.equals(List.class)) {
            return List.of();
        }
        return null;
    }
}
