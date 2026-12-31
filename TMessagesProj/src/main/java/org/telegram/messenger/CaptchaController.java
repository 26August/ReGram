package org.telegram.messenger;

import android.app.Activity;

import org.telegram.tgnet.ConnectionsManager;

public class CaptchaController {

    private static class Request {
        private final int currentAccount;
        private final int requestToken;
        private final int generation;
        private boolean completed;

        private Request(int currentAccount, int requestToken, int generation) {
            this.currentAccount = currentAccount;
            this.requestToken = requestToken;
            this.generation = generation;
        }

        private void done(String token) {
            if (completed) {
                return;
            }
            completed = true;
            ConnectionsManager.native_receivedCaptchaResult(currentAccount, requestToken, generation, token);
        }
    }

    // ponytail: recaptcha removed for FLOSS; captcha-gated logins fall back to server response.
    public static void request(int currentAccount, int requestToken, int generation, String action, String key_id) {
        final Request finalRequest = new Request(currentAccount, requestToken, generation);
        final Activity activity = AndroidUtilities.getActivity();
        if (activity == null) {
            FileLog.e("CaptchaController: no activity found");
            finalRequest.done("RECAPTCHA_FAILED_NO_ACTIVITY");
            return;
        }
        FileLog.e("CaptchaController: recaptcha removed; request=" + requestToken + " action=" + action);
        finalRequest.done("RECAPTCHA_FAILED_NOT_SUPPORTED");
    }
}