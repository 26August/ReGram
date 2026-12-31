package org.telegram.messenger;

import com.huawei.hms.push.HmsMessaging;

import org.telegram.messenger.huawei.BuildConfig;

public class HuaweiApplicationLoader extends ApplicationLoader {
    @Override
    protected boolean isHuaweiBuild() {
        return true;
    }

    @Override
    protected PushListenerController.IPushListenerServiceProvider onCreatePushProvider() {
        HmsMessaging.getInstance(this).setAutoInitEnabled(true);
        return HuaweiPushListenerProvider.INSTANCE;
    }

    @Override
    protected String onGetApplicationId() {
        return BuildConfig.APPLICATION_ID;
    }
}