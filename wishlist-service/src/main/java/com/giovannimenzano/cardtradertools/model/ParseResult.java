package com.giovannimenzano.cardtradertools.model;

import java.util.List;

public record ParseResult(
		String listName,
		List<CardEntry> cards
) {}
