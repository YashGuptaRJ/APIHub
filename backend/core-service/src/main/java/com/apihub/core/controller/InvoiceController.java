
package com.apihub.core.controller;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.apihub.core.dto.InvoiceResponse;
import com.apihub.core.entity.Invoice;
import com.apihub.core.service.InvoiceService;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }




    @PostMapping("/generate/{subscriptionId}")
    @PreAuthorize("hasRole('USER')")
  public ResponseEntity<InvoiceResponse>generateInvoice(@PathVariable Long subscriptionId,Authentication authentication){

        String userEmail = authentication.getName();

        Invoice invoice = invoiceService.generateInvoice(
                subscriptionId, userEmail);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new InvoiceResponse(invoice));
    }



    @GetMapping("/my/{subscriptionId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<InvoiceResponse>> getMyInvoices( @PathVariable Long subscriptionId,Authentication authentication) {

        String userEmail = authentication.getName();

        List<Invoice> invoices = invoiceService.getMyInvoices(subscriptionId, userEmail);

        List<InvoiceResponse> response = invoices.stream() .map(InvoiceResponse::new) .toList();

        return ResponseEntity.ok(response);
    }
}
