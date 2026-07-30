package com.wifibillingmanager.invoice.render;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.wifibillingmanager.common.ResourceNotFoundException;
import com.wifibillingmanager.company.CompanySnapshot;
import com.wifibillingmanager.invoice.CustomerSnapshot;
import com.wifibillingmanager.invoice.Invoice;
import com.wifibillingmanager.invoice.InvoiceRepository;

import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class InvoiceRenderService {

    private static final String TEMPLATE_NAME = "invoice/invoice";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private final InvoiceRepository invoiceRepository;
    private final SpringTemplateEngine templateEngine;

    public InvoiceRenderService(
            InvoiceRepository invoiceRepository,
            SpringTemplateEngine templateEngine
    ) {
        this.invoiceRepository = invoiceRepository;
        this.templateEngine = templateEngine;
    }

    public String renderInvoiceHtml(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceNumber));

        Context context = new Context();
        context.setVariable("invoice", toViewModel(invoice));
        return templateEngine.process(TEMPLATE_NAME, context);
    }

    private InvoiceViewModel toViewModel(Invoice invoice) {
        CustomerSnapshot customerSnapshot = invoice.getCustomerSnapshot();
        CompanySnapshot companySnapshot = invoice.getCompanySnapshot();

        return new InvoiceViewModel(
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getCompanyName()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getAddress()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getPhoneNumber()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getEmail()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getWebsite()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getGstNumber()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getPanNumber()),
                valueOrBlank(invoice.getInvoiceNumber()),
                date(invoice.getInvoiceDate()),
                date(invoice.getDueDate()),
                date(invoice.getBillingStartDate()),
                date(invoice.getBillingEndDate()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getName()),
                valueOrBlank(invoice.getCustomerId()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getExistingCustomerId()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getConnectionId()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getInternetSpeed()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getPhoneNumber()),
                valueOrBlank(customerSnapshot == null ? null : customerSnapshot.getAddress()),
                "Internet service charges",
                billingPeriod(invoice.getBillingStartDate(), invoice.getBillingEndDate()),
                money(invoice.getBaseAmount()),
                money(invoice.getCgstAmount()),
                money(invoice.getSgstAmount()),
                money(invoice.getRoundOff()),
                money(invoice.getFinalAmount()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getBankName()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getAccountHolderName()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getAccountNumber()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getIfscCode()),
                valueOrBlank(companySnapshot == null ? null : companySnapshot.getUpiId()),
                "Payment is due on or before the due date. Please include the invoice number with your payment.",
                "Thank you for your business."
        );
    }

    private String billingPeriod(LocalDate startDate, LocalDate endDate) {
        return date(startDate) + " to " + date(endDate);
    }

    private String date(LocalDate value) {
        if (value == null) {
            return "";
        }

        return DATE_FORMATTER.format(value);
    }

    private String money(BigDecimal value) {
        if (value == null) {
            return "";
        }

        return value.toPlainString();
    }

    private String valueOrBlank(String value) {
        return value == null ? "" : value;
    }
}
