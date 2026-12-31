/*
 * This source code is part of ReGram.
 * It is licensed under GNU GPL v. 2 or later.
 */

package org.telegram.messenger;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * GMS SMS Retriever was removed for the FLOSS build: codes are entered manually.
 * The class stays as a holder for the fields read by the SIM binding diagnostics.
 */
public class SmsReceiver extends BroadcastReceiver {

    /** Subscription that received the last retrieved SMS, -1 when the system didn't tell. */
    public static volatile int lastSubscriptionId = -1;

    /** SMS Retriever outcome for the SIM binding diagnostics: received, timeout, error; null while waiting. */
    public static volatile String retrieverResult;
    /** Platform status name of a Retriever failure (TIMEOUT, DEVELOPER_ERROR, ...), never an exception message. */
    public static volatile String retrieverError;
    public static volatile boolean retrieverStarted;
    /** Last code read by the Retriever: tells an auto-filled code from a typed one, kept in memory only. */
    public static volatile String lastRetrievedCode;

    static void onRetrieverStart() {
        retrieverStarted = true;
        retrieverResult = null;
        retrieverError = null;
        lastRetrievedCode = null;
    }

    static void onRetrieverError(Throwable e) {
        retrieverStarted = true;
        retrieverResult = "error";
        retrieverError = e instanceof SecurityException ? "SECURITY_ERROR" : "OTHER";
    }

    @Override
    public void onReceive(Context context, Intent intent) {
    }
}
