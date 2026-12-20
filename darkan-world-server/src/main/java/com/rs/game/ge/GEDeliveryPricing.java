package com.rs.game.ge;

import java.time.Duration;

/** Fixed historical guide prices with a continuously decreasing delivery time. */
public final class GEDeliveryPricing {
    private static final long BASE_WAIT_MS = Duration.ofHours(4).toMillis();
    private static final long BASE_SALE_WAIT_MS = Duration.ofHours(1).toMillis();

    private GEDeliveryPricing() {
    }

    private static int tierBasisPoints(int guidePrice) {
        return guidePrice < 1_000 ? 500
                : guidePrice < 500_000 ? 750
                : guidePrice < 5_000_000 ? 1_000 : 2_000;
    }

    public static int instantPrice(int guidePrice) {
        if (guidePrice <= 0)
            return 0;
        long price = ((long) guidePrice * (10_000 + tierBasisPoints(guidePrice)) + 9_999) / 10_000;
        return (int) Math.min(Integer.MAX_VALUE, price);
    }

    public static int instantSellPrice(int guidePrice) {
        if (guidePrice <= 0)
            return 0;
        return (int) Math.max(1L, (long) guidePrice * (10_000 - tierBasisPoints(guidePrice)) / 10_000);
    }

    public static Quote quote(int guidePrice, int amount, int bid) {
        if (guidePrice <= 0 || amount <= 0 || bid < guidePrice)
            return null;
        int instantPrice = instantPrice(guidePrice);
        if (bid >= instantPrice)
            return new Quote(instantPrice, 0);

        double remainingPremium = (double) (instantPrice - bid) / (instantPrice - guidePrice);
        long delay = scaledWait(BASE_WAIT_MS, guidePrice, amount, remainingPremium);
        return new Quote(bid, delay);
    }

    public static Quote quoteSale(int guidePrice, int amount, int askingPrice) {
        if (guidePrice <= 0 || amount <= 0 || askingPrice <= 0 || askingPrice > instantPrice(guidePrice))
            return null;
        int instantPrice = instantSellPrice(guidePrice);
        if (askingPrice <= instantPrice)
            return new Quote(instantPrice, 0);

        double remaining = (double) (askingPrice - instantPrice) / Math.max(1, guidePrice - instantPrice);
        return new Quote(askingPrice, scaledWait(BASE_SALE_WAIT_MS, guidePrice, amount, remaining));
    }

    public static int generalStorePrice(int guidePrice, int highAlchPrice, int ordinaryPrice) {
        if (guidePrice <= highAlchPrice || guidePrice <= 1)
            return ordinaryPrice;
        // Reward the trip to the store while leaving a reason to wait for a GE sale.
        int lower = Math.max(highAlchPrice, instantSellPrice(guidePrice));
        int midpoint = lower + (guidePrice - lower + 1) / 2;
        return Math.min(guidePrice, Math.max(ordinaryPrice, midpoint));
    }

    private static long scaledWait(long baseWait, int guidePrice, int amount, double remaining) {
        long orderValue = (long) guidePrice * amount;
        double sizeFactor = 1 + 0.25 * Math.log10(Math.max(1.0, orderValue / 1_000.0));
        return (long) Math.ceil(baseWait * sizeFactor * remaining * remaining);
    }

    public static String formatWait(long milliseconds) {
        if (milliseconds <= 0)
            return "Instant";
        long minutes = (milliseconds + 59_999) / 60_000;
        long hours = minutes / 60;
        return hours > 0 ? hours + "h " + (minutes % 60) + "m" : minutes + "m";
    }

    public record Quote(int price, long delayMillis) {
    }
}
