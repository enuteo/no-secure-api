package bes.tcc.nosecureapi.controller;

import bes.tcc.nosecureapi.dto.MyObject;
import bes.tcc.nosecureapi.repository.BaseObjectRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Veículos", description = "Public vehicle operations")
public class MyController {
	private final BaseObjectRepository baseObjectRepository;

	public MyController(BaseObjectRepository baseObjectRepository) {
		this.baseObjectRepository = baseObjectRepository;
	}

	@GetMapping("/veiculo/{placa}")
	@Operation(
			summary = "Get a vehicle by license plate",
			description = "Retrieves a vehicle by its license plate.",
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "Vehicle returned successfully.",
							content = @Content(schema = @Schema(implementation = MyObject.class))),
					@ApiResponse(responseCode = "404", description = "No vehicle exists with the requested plate.")
			})
	public ResponseEntity<MyObject> getVehicleByPlate(@PathVariable String placa) {
		Optional<MyObject> vehicle = baseObjectRepository.findByPlaca(placa);
		return ResponseEntity.of(vehicle);
	}
}
