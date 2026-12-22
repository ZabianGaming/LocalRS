// This program is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program.  If not, see <http://www.gnu.org/licenses/>.
//
//  Copyright (C) 2021 Trenton Kress
//  This file is part of project: Darkan
//
package com.rs.utils;

import com.rs.cache.loaders.ItemDefinitions;
import com.rs.cache.loaders.EnumDefinitions;
import com.rs.game.content.ItemConstants;
import com.rs.game.ge.GEDeliveryPricing;
import com.rs.lib.game.Item;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class EconomyPrices {
	private static final String PRICE_RESOURCE = "/economy/ge-prices.tsv";
	private static final Map<Integer, Integer> HISTORICAL_PRICES = loadHistoricalPrices();

	public static int getPrice(int itemId) {
		ItemDefinitions defs = ItemDefinitions.getDefs(itemId);
		if (defs.isNoted())
			itemId = defs.getCertId();
		else if (defs.isLended())
			itemId = defs.getLendId();
		defs = ItemDefinitions.getDefs(itemId);
		Integer historicalPrice = HISTORICAL_PRICES.get(itemId);
		if (!ItemConstants.isTradeable(new Item(itemId, 1)) && (!defs.canExchange() || historicalPrice == null))
			return 0;
		if (itemId == 12183)
			return 25;
		if (itemId == 995)
			return 1;
		if (historicalPrice != null)
			return historicalPrice;
		return Math.max(defs.canExchange() ? 1 : 0, defs.getHighAlchPrice());
	}

	public static int getCoinShopSellPrice(int itemId) {
		ItemDefinitions defs = ItemDefinitions.getDefs(itemId);
		if (defs.isNoted())
			itemId = defs.getCertId();
		int override = EnumDefinitions.getEnum(1441).getIntValue(itemId);
		return override != -1 ? override : Math.max(1, ItemDefinitions.getDefs(itemId).getSellPrice());
	}

	public static int getGeneralStoreMarketPrice(int itemId) {
		ItemDefinitions defs = ItemDefinitions.getDefs(itemId);
		if (defs.isNoted()) {
			itemId = defs.getCertId();
			defs = ItemDefinitions.getDefs(itemId);
		}
		if (!defs.canExchange() || !ItemConstants.isTradeable(new Item(itemId)))
			return 0;
		int guide = getPrice(itemId);
		if (guide <= defs.getHighAlchPrice() || guide <= 1)
			return 0;
		return GEDeliveryPricing.generalStorePrice(guide, defs.getHighAlchPrice(), getCoinShopSellPrice(itemId));
	}

	public static int getGeneralStorePrice(int itemId) {
		int marketPrice = getGeneralStoreMarketPrice(itemId);
		return marketPrice > 0 ? marketPrice : getCoinShopSellPrice(itemId);
	}

	static Map<Integer, Integer> loadHistoricalPrices() {
		InputStream input = EconomyPrices.class.getResourceAsStream(PRICE_RESOURCE);
		if (input == null)
			throw new IllegalStateException("Missing historical Grand Exchange prices: " + PRICE_RESOURCE);
		Map<Integer, Integer> prices = new HashMap<>();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.isBlank() || line.startsWith("#"))
					continue;
				String[] fields = line.split("\t", 5);
				if (fields.length != 5)
					throw new IllegalStateException("Malformed Grand Exchange price: " + line);
				int itemId = Integer.parseInt(fields[0]);
				int price = Integer.parseInt(fields[1]);
				if (itemId < 0 || price <= 0 || prices.putIfAbsent(itemId, price) != null)
					throw new IllegalStateException("Invalid or duplicate Grand Exchange price: " + line);
			}
		} catch (IOException e) {
			throw new IllegalStateException("Could not load historical Grand Exchange prices", e);
		}
		return Map.copyOf(prices);
	}

	private EconomyPrices() {

	}
}
