package com.giovannimenzano.cardtradertools.model;

public record CardEntry(int quantity, String name, String setCode) {

	public CardEntry(int quantity, String name) {
		this(quantity, name, null);
	}

	/**
	 * Converts this entry to MTGA deck format, e.g. "4 Lightning Bolt" or "4 Lightning Bolt (M11)".
	 */
	public String toMtgaFormat() {
		if (setCode != null && !setCode.isBlank()) {
			return quantity + " " + name + " (" + setCode + ")";
		}
		return quantity + " " + name;
	}

	@Override
	public String toString() {
		return toMtgaFormat();
	}
}
