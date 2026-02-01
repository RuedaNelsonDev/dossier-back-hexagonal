package com.dunewave.dossier.infrastructure.adapter.in.rest;

import com.dunewave.dossier.application.dto.command.CreateCustomerCommand;
import com.dunewave.dossier.application.dto.command.UpdateCustomerCommand;
import com.dunewave.dossier.application.dto.result.CustomerResult;
import com.dunewave.dossier.application.port.in.customer.ManageCustomersUseCase;
import com.dunewave.dossier.infrastructure.adapter.in.dto.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final ManageCustomersUseCase manageCustomersUseCase;

    public CustomerController(ManageCustomersUseCase manageCustomersUseCase) {
        this.manageCustomersUseCase = manageCustomersUseCase;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResult>> create(
            @Valid @RequestBody CreateCustomerRequest request) {
        log.debug("POST /customers - Creating customer [name={}, identification={}]",
                request.name(), request.identification());

        CreateCustomerCommand command = new CreateCustomerCommand(
                request.name(),
                request.identification(),
                "system"
        );

        CustomerResult result = manageCustomersUseCase.create(command);
        log.info("POST /customers - Customer created [id={}]", result.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResult>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCustomerRequest request) {
        log.debug("PUT /customers/{} - Updating customer [name={}, identification={}]",
                id, request.name(), request.identification());

        UpdateCustomerCommand command = new UpdateCustomerCommand(
                request.name(),
                request.identification(),
                "system"
        );

        CustomerResult result = manageCustomersUseCase.update(id, command);
        log.info("PUT /customers/{} - Customer updated", id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        log.debug("DELETE /customers/{} - Deleting customer", id);
        manageCustomersUseCase.delete(id);
        log.info("DELETE /customers/{} - Customer deleted", id);
        return ResponseEntity.ok(ApiResponse.success(null, "Customer deleted successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResult>> findById(@PathVariable Long id) {
        log.debug("GET /customers/{} - Finding customer", id);
        CustomerResult result = manageCustomersUseCase.findById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomerResult>>> findAll() {
        log.debug("GET /customers - Finding all customers");
        List<CustomerResult> results = manageCustomersUseCase.findAll();
        log.debug("GET /customers - Found {} customers", results.size());
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    public record CreateCustomerRequest(
            @NotBlank(message = "Name is required")
            String name,

            String identification
    ) {}

    public record UpdateCustomerRequest(
            @NotBlank(message = "Name is required")
            String name,

            String identification
    ) {}
}
