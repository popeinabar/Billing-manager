package com.wifibillingmanager.invoice;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import com.wifibillingmanager.invoice.render.InvoiceRenderService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceRenderService invoiceRenderService;

    public InvoiceController(
            InvoiceService invoiceService,
            InvoiceRenderService invoiceRenderService
    ) {
        this.invoiceService = invoiceService;
        this.invoiceRenderService = invoiceRenderService;
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> createInvoice(@Valid @RequestBody InvoiceRequest request) {
        InvoiceResponse response = invoiceService.createInvoice(request);
        return ResponseEntity
                .created(URI.create("/api/invoices/" + response.invoiceNumber()))
                .body(response);
    }

    @GetMapping("/{invoiceNumber}")
    public ResponseEntity<InvoiceResponse> getInvoiceByInvoiceNumber(
            @PathVariable String invoiceNumber
    ) {
        return ResponseEntity.ok(invoiceService.getInvoiceByInvoiceNumber(invoiceNumber));
    }

    @GetMapping(value = "/{invoiceNumber}/preview", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> previewInvoice(
            @PathVariable String invoiceNumber
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(invoiceRenderService.renderInvoiceHtml(invoiceNumber));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByCustomerId(
            @PathVariable String customerId
    ) {
        return ResponseEntity.ok(invoiceService.getInvoicesByCustomerId(customerId));
    }
}
