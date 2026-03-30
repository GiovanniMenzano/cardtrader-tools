package com.giovannimenzano.cardtradertools.model.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record WishlistResponse(
		@Schema(description = "Indicates whether the import was successful") boolean success,
		@Schema(description = "A human-readable message about the result") String message,
		@Schema(description = "The ID of the newly created wishlist on CardTrader") String wishlistId
) {}
