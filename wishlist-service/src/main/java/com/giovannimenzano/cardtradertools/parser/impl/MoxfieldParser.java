package com.giovannimenzano.cardtradertools.parser.impl;

import com.giovannimenzano.cardtradertools.parser.ICardListParser;
import com.giovannimenzano.cardtradertools.exception.MoxfieldException;
import com.giovannimenzano.cardtradertools.model.CardEntry;

import com.giovannimenzano.cardtradertools.model.ParseResult;

public class MoxfieldParser implements ICardListParser {

	@Override
	public ParseResult parse(String input) {
		throw new MoxfieldException(
				"Moxfield non consente l'accesso programmatico alla sua API (HTTP 403).\n\n" +
				"Per importare un deck da Moxfield, segui questi passaggi:\n" +
				"  1. Apri il deck su Moxfield nel browser\n" +
				"  2. Clicca sul pulsante 'Download' (icona freccia giu)\n" +
				"  3. Copia il testo dalla finestra di esportazione\n" +
				"  4. Salvalo in un file .txt (es. deck.txt)\n" +
				"  5. Usa il file con: --card-list deck.txt\n");
	}
}
