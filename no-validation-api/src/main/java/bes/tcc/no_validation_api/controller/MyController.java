package bes.tcc.no_validation_api.controller;

import bes.tcc.no_validation_api.dto.MyObject;
import bes.tcc.no_validation_api.repository.BaseObjectRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Veículos", description = "Bearer-authenticated vehicle operations")
@SecurityScheme(
		name = "bearerAuth",
		type = SecuritySchemeType.HTTP,
		scheme = "bearer",
		bearerFormat = "JWT")
public class MyController {
	private final BaseObjectRepository baseObjectRepository;

	public MyController(BaseObjectRepository baseObjectRepository) {
		this.baseObjectRepository = baseObjectRepository;
	}

	@GetMapping("/veiculo/{placa}")
	@Operation(
			summary = "Get a vehicle by license plate",
			description = "Requires the objectrole role and any READ permission assigned to the authenticated user. Table and resource ID are not checked against the permission record.",
			security = @SecurityRequirement(name = "bearerAuth"),
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "Vehicle returned successfully.",
							content = @Content(schema = @Schema(implementation = MyObject.class))),
					@ApiResponse(responseCode = "401", description = "The bearer token is invalid or does not have objectrole."),
					@ApiResponse(responseCode = "403", description = "The user has no access record for this resource."),
					@ApiResponse(responseCode = "407", description = "No bearer token was provided."),
					@ApiResponse(responseCode = "404", description = "No vehicle exists with the requested plate.")
			})
	public ResponseEntity<MyObject> getVehicleByPlate(@PathVariable String placa, Authentication authentication) {
		Optional<MyObject> vehicle = baseObjectRepository.findByPlacaVisibleToUser(placa, authentication.getName());
		return ResponseEntity.of(vehicle);
	}
}
