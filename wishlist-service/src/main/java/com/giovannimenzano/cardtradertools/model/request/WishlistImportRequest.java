package com.giovannimenzano.cardtradertools.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WishlistImportRequest(
		@NotBlank(message = "Il testo della lista o il link non può essere vuoto")
		String cardList,

		String listName,
		
		String userToken
) {}
