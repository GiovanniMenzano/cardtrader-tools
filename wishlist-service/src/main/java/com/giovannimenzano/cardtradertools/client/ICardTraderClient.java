package com.giovannimenzano.cardtradertools.client;

import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.response.WishlistResponse;
import java.util.List;

public interface ICardTraderClient {

	WishlistResponse createWishlist(String name, List<CardEntry> cards, String userToken, boolean isPublic);

}
