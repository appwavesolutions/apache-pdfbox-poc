package com.apachepdfbox.poc.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Format monétaire style européen (ex. 45.670,00). */
public final class InvoiceMoney {

    private InvoiceMoney() {}

    public static String formatMoney(BigDecimal value) {
        BigDecimal v = value == null ? BigDecimal.ZERO : value;
        v = v.setScale(2, RoundingMode.HALF_UP);
        DecimalFormatSymbols sym = DecimalFormatSymbols.getInstance(Locale.GERMANY);
        DecimalFormat df = new DecimalFormat("#,##0.00", sym);
        return df.format(v);
    }

    public static String formatTax(BigDecimal value) {
        BigDecimal v = value == null ? BigDecimal.ZERO : value;
        v = v.setScale(1, RoundingMode.HALF_UP);
        DecimalFormatSymbols sym = DecimalFormatSymbols.getInstance(Locale.GERMANY);
        DecimalFormat df = new DecimalFormat("#,##0.0", sym);
        return df.format(v);
    }

    public static String formatQuantity(BigDecimal qty) {
        if (qty == null) {
            return "0 u";
        }
        BigDecimal stripped = qty.stripTrailingZeros();
        if (stripped.scale() < 0) {
            stripped = stripped.setScale(0);
        }
        return stripped.toPlainString() + " u";
    }
}
