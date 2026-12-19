package com.rs.game.ge;

import java.time.Duration;

/** Fixed historical guide prices with a continuously decreasing delivery time. */
public final class GEDeliveryPricing {
    private static final long BASE_WAIT_MS = Duration.ofHours(4).toMillis();

    private GEDeliveryPricing() {
    }

    public static int instantPrice(int guidePrice) {
        if (guidePrice <= 0)
            return 0;
        int premiumBasisPoints = guidePrice < 1_000 ? 500
                : guidePrice < 500_000 ? 750
                : guidePrice < 5_000_000 ? 1_000 : 2_000;
        long price = ((long) guidePrice * (10_000 + premiumBasisPoints) + 9_999) / 10_000;
        return (int) Math.min(Integer.MAX_VALUE, price);
    }

    public static Quote quote(int guidePrice, int amount, int bid) {
        if (guidePrice <= 0 || amount <= 0 || bid < guidePrice)
            return null;
        int instantPrice = instantPrice(guidePrice);
        if (bid >= instantPrice)
            return new Quote(instantPrice, 0);

        double remainingPremium = (double) (instantPrice - bid) / (instantPrice - guidePrice);
        long orderValue = (long) guidePrice * amount;
        double sizeFactor = 1 + 0.25 * Math.log10(Math.max(1.0, orderValue / 1_000.0));
        long delay = (long) Math.ceil(BASE_WAIT_MS * sizeFactor * remainingPremium * remainingPremium);
        return new Quote(bid, delay);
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
