package com.giovannimenzano.cardtradertools.controller.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.giovannimenzano.cardtradertools.exception.ArchidektException;
import com.giovannimenzano.cardtradertools.exception.BusinessException;
import com.giovannimenzano.cardtradertools.exception.CardTraderApiException;
import com.giovannimenzano.cardtradertools.exception.GlobalExceptionHandler;
import com.giovannimenzano.cardtradertools.model.request.WishlistImportRequest;
import com.giovannimenzano.cardtradertools.model.response.WishlistResponse;
import com.giovannimenzano.cardtradertools.service.IWishlistService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WishlistController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class WishlistControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private IWishlistService wishlistService;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	@DisplayName("POST /api/v1/wishlists/import - Ritorna 200 OK con risposta valida")
	void shouldReturn200OkOnSuccess() throws Exception {
		WishlistImportRequest request = new WishlistImportRequest("4 Lightning Bolt", "My Deck", "my-token");
		WishlistResponse response = new WishlistResponse(true, "Created", "123");

		when(wishlistService.importWishlist(anyString(), any(), any(), anyBoolean())).thenReturn(response);

		mockMvc.perform(post("/api/v1/wishlists/import")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true))
				.andExpect(jsonPath("$.wishlistId").value("123"))
				.andExpect(jsonPath("$.message").value("Created"));
	}

	@Test
	@DisplayName("POST /api/v1/wishlists/import - Ritorna 422 UNPROCESSABLE_ENTITY su ParserException")
	void shouldReturn422OnParserException() throws Exception {
		WishlistImportRequest request = new WishlistImportRequest("invalid-url", "My Deck", null);

		when(wishlistService.importWishlist(anyString(), any(), any(), anyBoolean()))
				.thenThrow(new ArchidektException("URL non valido"));

		mockMvc.perform(post("/api/v1/wishlists/import")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isUnprocessableEntity())
				.andExpect(jsonPath("$.type").value("/errors/parser"))
				.andExpect(jsonPath("$.title").value("Errore di parsing"))
				.andExpect(jsonPath("$.detail").value("URL non valido"));
	}

	@Test
	@DisplayName("POST /api/v1/wishlists/import - Ritorna 400 BAD_REQUEST per constraint @Valid violati")
	void shouldReturn400OnValidationFailure() throws Exception {
		// List name and card list are blank/empty which violates @NotBlank
		WishlistImportRequest request = new WishlistImportRequest("", "", null);

		mockMvc.perform(post("/api/v1/wishlists/import")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.type").value("/errors/validation"))
				.andExpect(jsonPath("$.title").value("Richiesta non valida"));
	}

	@Test
	@DisplayName("POST /api/v1/wishlists/import - Ritorna 502 BAD_GATEWAY su CardTraderApiException")
	void shouldReturn502OnExternalException() throws Exception {
		WishlistImportRequest request = new WishlistImportRequest("4 Lightning Bolt", "Deck", null);

		when(wishlistService.importWishlist(anyString(), any(), any(), anyBoolean()))
				.thenThrow(new CardTraderApiException("Errore sconosciuto", 500));

		mockMvc.perform(post("/api/v1/wishlists/import")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadGateway())
				.andExpect(jsonPath("$.type").value("/errors/external-service"))
				.andExpect(jsonPath("$.title").value("Errore servizio esterno"))
				.andExpect(jsonPath("$.detail").value("Errore sconosciuto"));
	}
}
