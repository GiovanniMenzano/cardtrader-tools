package com.giovannimenzano.cardtradertools.controller;

import com.giovannimenzano.cardtradertools.model.response.WishlistResponse;
import com.giovannimenzano.cardtradertools.model.request.WishlistImportRequest;
import com.giovannimenzano.cardtradertools.model.response.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Wishlists", description = "Operations for importing card lists and creating wishlists on CardTrader")
@RequestMapping("/api/v1/wishlists")
public interface IWishlistController {

	@Operation(
			summary = "Import a card list",
			description = "Accepts a URL (Archidekt) or plain text card list and creates a wishlist on CardTrader."
	)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Wishlist created successfully",
					content = @Content(schema = @Schema(implementation = WishlistResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid input or business rule violated",
					content = @Content(schema = @Schema(implementation = BaseResponse.class))),
			@ApiResponse(responseCode = "502", description = "CardTrader API error",
					content = @Content(schema = @Schema(implementation = BaseResponse.class)))
	})
	@PostMapping("/import")
	ResponseEntity<WishlistResponse> importWishlist(@Valid @RequestBody WishlistImportRequest request);
}
