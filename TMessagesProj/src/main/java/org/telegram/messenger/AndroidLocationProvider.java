package org.telegram.messenger;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.core.util.Consumer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Framework LocationManager based replacement for the GMS fused location provider.
 */
@SuppressLint("MissingPermission")
public class AndroidLocationProvider implements ILocationServiceProvider {
    private Context context;
    private LocationManager locationManager;
    private Handler mainHandler;
    private final HashMap<ILocationListener, Registration> registrations = new HashMap<>();

    private static final class Registration {
        final LocationListener listener;
        final List<String> providers = new ArrayList<>();

        Registration(LocationListener listener) {
            this.listener = listener;
        }
    }

    @Override
    public void init(Context context) {
        this.context = context;
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        mainHandler = new Handler(Looper.getMainLooper());
    }

    @Override
    public ILocationRequest onCreateLocationRequest() {
        return new AndroidLocationRequest();
    }

    private Location bestLastLocation() {
        if (locationManager == null) {
            return null;
        }
        Location best = null;
        for (String provider : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER}) {
            try {
                Location location = locationManager.getLastKnownLocation(provider);
                if (location != null && (best == null || location.getTime() > best.getTime())) {
                    best = location;
                }
            } catch (Throwable ignore) {
            }
        }
        return best;
    }

    @Override
    public void getLastLocation(Consumer<Location> callback) {
        final Location location = bestLastLocation();
        if (mainHandler != null) {
            mainHandler.post(() -> callback.accept(location));
        } else {
            callback.accept(location);
        }
    }

    @Override
    public synchronized void requestLocationUpdates(ILocationRequest request, ILocationListener locationListener) {
        removeLocationUpdates(locationListener);
        if (locationManager == null) {
            return;
        }
        final long interval = Math.max(0, request instanceof AndroidLocationRequest ? ((AndroidLocationRequest) request).interval : 1000);
        final Registration registration = new Registration((location, provider) -> {
            if (location != null) {
                locationListener.onLocationChanged(location);
            }
        });
        boolean gpsEnabled = false;
        boolean networkEnabled = false;
        try {
            gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (Throwable ignore) {
        }
        if (gpsEnabled) {
            registration.providers.add(LocationManager.GPS_PROVIDER);
        }
        if (networkEnabled) {
            registration.providers.add(LocationManager.NETWORK_PROVIDER);
        }
        if (registration.providers.isEmpty()) {
            registration.providers.add(LocationManager.PASSIVE_PROVIDER);
        }
        for (String provider : registration.providers) {
            try {
                locationManager.requestLocationUpdates(provider, interval, 0, registration.listener, Looper.getMainLooper());
            } catch (Throwable e) {
                FileLog.e(e);
            }
        }
        registrations.put(locationListener, registration);
    }

    @Override
    public synchronized void removeLocationUpdates(ILocationListener locationListener) {
        final Registration registration = registrations.remove(locationListener);
        if (registration == null || locationManager == null) {
            return;
        }
        try {
            locationManager.removeUpdates(registration.listener);
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    @Override
    public void checkLocationSettings(ILocationRequest request, Consumer<Integer> callback) {
        boolean enabled = false;
        try {
            enabled = locationManager != null && (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                    || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
        } catch (Throwable ignore) {
        }
        final int status = enabled ? STATUS_SUCCESS : STATUS_SETTINGS_CHANGE_UNAVAILABLE;
        if (mainHandler != null) {
            mainHandler.post(() -> callback.accept(status));
        } else {
            callback.accept(status);
        }
    }

    @Override
    public IMapApiClient onCreateLocationServicesAPI(Context context, IAPIConnectionCallbacks connectionCallbacks, IAPIOnConnectionFailedListener failedListener) {
        return new IMapApiClient() {
            private boolean connected;

            @Override
            public void connect() {
                if (connected) {
                    return;
                }
                connected = true;
                Runnable notify = () -> connectionCallbacks.onConnected(null);
                if (mainHandler != null) {
                    mainHandler.post(notify);
                } else {
                    notify.run();
                }
            }

            @Override
            public void disconnect() {
                connected = false;
            }
        };
    }

    @Override
    public boolean checkServices() {
        return context != null && locationManager != null;
    }

    public final static class AndroidLocationRequest implements ILocationRequest {
        private int priority = PRIORITY_HIGH_ACCURACY;
        private long interval = 1000;
        private long fastestInterval = 1000;

        @Override
        public void setPriority(int priority) {
            this.priority = priority;
        }

        @Override
        public void setInterval(long interval) {
            this.interval = interval;
        }

        @Override
        public void setFastestInterval(long interval) {
            this.fastestInterval = interval;
        }
    }
}
