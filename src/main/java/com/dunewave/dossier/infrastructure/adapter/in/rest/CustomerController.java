package com.dunewave.dossier.infrastructure.adapter.in.rest;

import com.dunewave.dossier.application.dto.command.CreateCustomerCommand;
import com.dunewave.dossier.application.dto.command.UpdateCustomerCommand;
import com.dunewave.dossier.application.dto.result.CustomerResult;
import com.dunewave.dossier.application.port.in.customer.ManageCustomersUseCase;
import com.dunewave.dossier.infrastructure.adapter.in.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/customers")
@Tag(name = "Customers", description = "Gestión de clientes")
public class CustomerController {

    private final ManageCustomersUseCase manageCustomersUseCase;

    public CustomerController(ManageCustomersUseCase manageCustomersUseCase) {
        this.manageCustomersUseCase = manageCustomersUseCase;
    }

    @Operation(
            summary = "Crear cliente",
            description = "Crea un nuevo cliente en el sistema"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Cliente creado exitosamente"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Ya existe un cliente con esa identificación"
            )
    })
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

    @Operation(
            summary = "Actualizar cliente",
            description = "Actualiza los datos de un cliente existente"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Cliente actualizado exitosamente"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Cliente no encontrado"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Ya existe otro cliente con esa identificación"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResult>> update(
            @Parameter(description = "ID del cliente", example = "1")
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

    @Operation(
            summary = "Eliminar cliente",
            description = "Elimina un cliente del sistema (soft delete)"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Cliente eliminado exitosamente"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Cliente no encontrado"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @Parameter(description = "ID del cliente", example = "1")
            @PathVariable Long id) {
        log.debug("DELETE /customers/{} - Deleting customer", id);
        manageCustomersUseCase.delete(id);
        log.info("DELETE /customers/{} - Customer deleted", id);
        return ResponseEntity.ok(ApiResponse.success(null, "Customer deleted successfully"));
    }

    @Operation(
            summary = "Obtener cliente por ID",
            description = "Obtiene los datos de un cliente específico"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Cliente encontrado"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Cliente no encontrado"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResult>> findById(
            @Parameter(description = "ID del cliente", example = "1")
            @PathVariable Long id) {
        log.debug("GET /customers/{} - Finding customer", id);
        CustomerResult result = manageCustomersUseCase.findById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(
            summary = "Listar todos los clientes",
            description = "Obtiene la lista de todos los clientes activos"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Lista de clientes"
            )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomerResult>>> findAll() {
        log.debug("GET /customers - Finding all customers");
        List<CustomerResult> results = manageCustomersUseCase.findAll();
        log.debug("GET /customers - Found {} customers", results.size());
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @Schema(description = "Datos para crear un cliente")
    public record CreateCustomerRequest(
            @Schema(description = "Nombre del cliente", example = "Empresa Demo S.A.")
            @NotBlank(message = "Name is required")
            String name,

            @Schema(description = "Identificación del cliente (RUT, NIT, etc.)", example = "12345678-9")
            String identification
    ) {}

    @Schema(description = "Datos para actualizar un cliente")
    public record UpdateCustomerRequest(
            @Schema(description = "Nombre del cliente", example = "Empresa Demo S.A.")
            @NotBlank(message = "Name is required")
            String name,

            @Schema(description = "Identificación del cliente (RUT, NIT, etc.)", example = "12345678-9")
            String identification
    ) {}
}
