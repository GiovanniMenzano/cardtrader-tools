package com.giovannimenzano.cardtradertools.service;

import com.giovannimenzano.cardtradertools.model.response.WishlistResponse;
import com.giovannimenzano.cardtradertools.exception.CardTraderApiException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;

public interface IWishlistService {

	@Retryable(
			retryFor = CardTraderApiException.class,
			maxAttempts = 3,
			backoff = @Backoff(delay = 1000, multiplier = 2)
	)
	WishlistResponse importWishlist(String input, String name, String userToken, boolean isPublic);
}
