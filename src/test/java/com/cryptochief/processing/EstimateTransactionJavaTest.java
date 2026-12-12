// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package com.cryptochief.processing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.cryptochief.processing.models.EstimateTransactionRequest;
import com.cryptochief.processing.models.EstimateTransactionResponse;
import com.cryptochief.processing.models.TxType;
import java.lang.reflect.Constructor;
import kotlin.jvm.internal.DefaultConstructorMarker;
import org.junit.jupiter.api.Test;

/**
 * 0.16.1 JVM constructors of {@link EstimateTransactionRequest} (6 parameters) and
 * {@link EstimateTransactionResponse} (15 parameters). {@link Chain} is a {@code @JvmInline} value
 * class over {@link String}, so Kotlin emits them as {@code public} constructors taking a trailing
 * {@link DefaultConstructorMarker}.
 */
class EstimateTransactionJavaTest {

    @Test
    void requestSixArgConstructorLeavesFullNull() throws Exception {
        Constructor<EstimateTransactionRequest> ctor = EstimateTransactionRequest.class.getConstructor(
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                DefaultConstructorMarker.class);

        EstimateTransactionRequest req = ctor.newInstance(
                "BTC_MAINNET",
                "bc1qfrom",
                TxType.NATIVE,
                "bc1qto",
                "100000",
                null,
                null);

        assertEquals("bc1qfrom", req.getFromAddress());
        assertEquals(TxType.NATIVE, req.getType());
        assertEquals("bc1qto", req.getToAddress());
        assertEquals("100000", req.getValue());
        assertNull(req.getContract());
        assertNull(req.getFull());

        Constructor<EstimateTransactionRequest> defaultsCtor = EstimateTransactionRequest.class.getConstructor(
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                int.class,
                DefaultConstructorMarker.class);

        EstimateTransactionRequest defaulted = defaultsCtor.newInstance(
                "BTC_MAINNET",
                "bc1qfrom",
                null,
                null,
                null,
                null,
                0b111100,
                null);

        assertEquals("bc1qfrom", defaulted.getFromAddress());
        assertEquals(TxType.NATIVE, defaulted.getType());
        assertNull(defaulted.getToAddress());
        assertNull(defaulted.getValue());
        assertNull(defaulted.getContract());
        assertNull(defaulted.getFull());
    }

    @Test
    void responseFifteenArgConstructorLeavesValueAndSendableNull() throws Exception {
        Constructor<EstimateTransactionResponse> ctor = EstimateTransactionResponse.class.getConstructor(
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                Long.class,
                String.class,
                String.class,
                String.class,
                DefaultConstructorMarker.class);

        EstimateTransactionResponse res = ctor.newInstance(
                "TRON_MAINNET",
                "TRON",
                TxType.TOKEN,
                "TFrom",
                "TTo",
                "13.8",
                "3.93",
                "13.8",
                "3.93",
                "0.0",
                "13.8",
                Long.valueOf(131000L),
                "13.1",
                "0.7",
                "0.0",
                null);

        assertEquals("TRON", res.getChainFamily());
        assertEquals(TxType.TOKEN, res.getType());
        assertEquals("TFrom", res.getFromAddress());
        assertEquals("TTo", res.getToAddress());
        assertEquals("13.8", res.getEstimatedFee());
        assertEquals("3.93", res.getEstimatedFeeFiat());
        assertEquals("13.8", res.getRequired());
        assertEquals("3.93", res.getRequiredFiat());
        assertEquals("0.0", res.getFeeExpected());
        assertEquals("13.8", res.getFeeLimit());
        assertEquals(Long.valueOf(131000L), res.getEnergy());
        assertEquals("13.1", res.getEnergyFee());
        assertEquals("0.7", res.getBandwidthFee());
        assertEquals("0.0", res.getActivationFee());
        assertNull(res.getValue());
        assertNull(res.getSendable());

        Constructor<EstimateTransactionResponse> defaultsCtor = EstimateTransactionResponse.class.getConstructor(
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                Long.class,
                String.class,
                String.class,
                String.class,
                int.class,
                DefaultConstructorMarker.class);

        EstimateTransactionResponse defaulted = defaultsCtor.newInstance(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                0x7fff,
                null);

        assertEquals("", defaulted.getChainFamily());
        assertNull(defaulted.getValue());
        assertNull(defaulted.getSendable());
    }
}
