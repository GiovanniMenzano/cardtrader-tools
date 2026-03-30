package com.giovannimenzano.cardtradertools.controller.impl;

import com.giovannimenzano.cardtradertools.controller.IWishlistController;

import com.giovannimenzano.cardtradertools.model.request.WishlistImportRequest;
import com.giovannimenzano.cardtradertools.model.response.WishlistResponse;
import com.giovannimenzano.cardtradertools.service.IWishlistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class WishlistController implements IWishlistController {

	private final IWishlistService wishlistService;

	@Override
	public ResponseEntity<WishlistResponse> importWishlist(WishlistImportRequest request) {
		log.info("Import request received for list: '{}'", request.listName());

		WishlistResponse response = wishlistService.importWishlist(
				request.cardList(),
				request.listName(),
				request.userToken(),
				false
		);

		return ResponseEntity.ok(response);
	}
}
