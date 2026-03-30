package com.giovannimenzano.cardtradertools.parser;

import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.ParseResult;
import java.util.List;

public interface ICardListParser {

	ParseResult parse(String input);
}
