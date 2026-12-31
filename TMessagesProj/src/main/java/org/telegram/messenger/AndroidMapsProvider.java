package org.telegram.messenger;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.location.Location;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.util.Consumer;

import java.util.ArrayList;
import java.util.List;

/**
 * Static no-op maps backend: shows an empty canvas while preserving camera/marker state so
 * location screens keep working without Google Maps.
 */
public class AndroidMapsProvider implements IMapsProvider {

    @Override
    public void initializeMaps(Context context) {
    }

    @Override
    public IMapView onCreateMapView(Context context) {
        return new StubMapView(context);
    }

    @Override
    public IMarkerOptions onCreateMarkerOptions() {
        return new StubMarkerOptions();
    }

    @Override
    public ICircleOptions onCreateCircleOptions() {
        return new StubCircleOptions();
    }

    @Override
    public ILatLngBoundsBuilder onCreateLatLngBoundsBuilder() {
        return new StubLatLngBoundsBuilder();
    }

    @Override
    public ICameraUpdate newCameraUpdateLatLng(LatLng latLng) {
        return new StubCameraUpdate(StubCameraUpdate.KIND_LATLNG, latLng, 0, null, 0);
    }

    @Override
    public ICameraUpdate newCameraUpdateLatLngZoom(LatLng latLng, float zoom) {
        return new StubCameraUpdate(StubCameraUpdate.KIND_LATLNG_ZOOM, latLng, zoom, null, 0);
    }

    @Override
    public ICameraUpdate newCameraUpdateLatLngBounds(ILatLngBounds bounds, int padding) {
        return new StubCameraUpdate(StubCameraUpdate.KIND_BOUNDS, bounds != null ? bounds.getCenter() : new LatLng(0, 0), 0, bounds, padding);
    }

    @Override
    public IMapStyleOptions loadRawResourceStyle(Context context, int resId) {
        return new IMapStyleOptions() {};
    }

    @Override
    public String getMapsAppPackageName() {
        return "";
    }

    @Override
    public int getInstallMapsString() {
        return R.string.OK;
    }

    private static final class StubMapView implements IMapView {
        private final View view;
        private final StubMap map = new StubMap();
        private Runnable layoutListener;

        StubMapView(Context context) {
            view = new View(context);
            view.setBackgroundColor(0x00000000);
            view.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                if (layoutListener != null) {
                    Runnable listener = layoutListener;
                    layoutListener = null;
                    listener.run();
                }
            });
        }

        @Override
        public View getView() {
            return view;
        }

        @Override
        public void getMapAsync(Consumer<IMap> callback) {
            view.post(() -> callback.accept(map));
        }

        @Override
        public void onResume() {
        }

        @Override
        public void onPause() {
        }

        @Override
        public void onCreate(Bundle savedInstance) {
        }

        @Override
        public void onDestroy() {
        }

        @Override
        public void onLowMemory() {
        }

        @Override
        public void setOnDispatchTouchEventInterceptor(ITouchInterceptor touchInterceptor) {
        }

        @Override
        public void setOnInterceptTouchEventInterceptor(ITouchInterceptor touchInterceptor) {
        }

        @Override
        public void setOnLayoutListener(Runnable callback) {
            if (view.getWidth() > 0 && view.getHeight() > 0) {
                view.post(callback);
            } else {
                layoutListener = callback;
            }
        }
    }

    private static final class StubMap implements IMap {
        private LatLng target = new LatLng(0, 0);
        private float zoom = 10f;
        private final float minZoom = 2f;
        private final float maxZoom = 20f;
        private boolean myLocationEnabled;
        private Runnable onCameraIdle;
        private Runnable onCameraMove;
        private Runnable onMapLoaded;
        private OnCameraMoveStartedListener onCameraMoveStarted;
        private Consumer<Location> onMyLocationChange;
        private OnMarkerClickListener onMarkerClick;
        private final IUISettings uiSettings = new StubUISettings();

        private void applyCamera(ICameraUpdate update, ICancelableCallback callback) {
            if (update instanceof StubCameraUpdate) {
                StubCameraUpdate u = (StubCameraUpdate) update;
                if (u.latLng != null) {
                    target = u.latLng;
                }
                if (u.kind == StubCameraUpdate.KIND_LATLNG_ZOOM) {
                    zoom = Math.max(minZoom, Math.min(maxZoom, u.zoom));
                } else if (u.kind == StubCameraUpdate.KIND_BOUNDS && u.bounds instanceof StubLatLngBounds) {
                    StubLatLngBounds b = (StubLatLngBounds) u.bounds;
                    double latSpan = Math.max(0.0001, b.maxLat - b.minLat);
                    double lonSpan = Math.max(0.0001, b.maxLon - b.minLon);
                    double span = Math.max(latSpan, lonSpan);
                    zoom = Math.max(minZoom, Math.min(maxZoom, (float) (Math.log(360.0 / span) / Math.log(2))));
                }
            }
            postListeners(callback);
        }

        private void postListeners(ICancelableCallback callback) {
            Runnable r = () -> {
                if (callback != null) {
                    callback.onFinish();
                }
                if (onCameraMove != null) {
                    onCameraMove.run();
                }
                if (onCameraIdle != null) {
                    onCameraIdle.run();
                }
            };
            if (ApplicationLoader.applicationHandler != null) {
                AndroidUtilities.runOnUIThread(r);
            } else {
                r.run();
            }
        }

        @Override
        public void setMapType(int mapType) {
        }

        @Override
        public void animateCamera(ICameraUpdate update) {
            applyCamera(update, null);
        }

        @Override
        public void animateCamera(ICameraUpdate update, ICancelableCallback callback) {
            applyCamera(update, callback);
        }

        @Override
        public void animateCamera(ICameraUpdate update, int duration, ICancelableCallback callback) {
            applyCamera(update, callback);
        }

        @Override
        public void moveCamera(ICameraUpdate update) {
            applyCamera(update, null);
        }

        @Override
        public float getMaxZoomLevel() {
            return maxZoom;
        }

        @Override
        public float getMinZoomLevel() {
            return minZoom;
        }

        @Override
        public void setMyLocationEnabled(boolean enabled) {
            myLocationEnabled = enabled;
        }

        @Override
        public IUISettings getUiSettings() {
            return uiSettings;
        }

        @Override
        public void setOnCameraIdleListener(Runnable callback) {
            onCameraIdle = callback;
            if (callback != null) {
                postListeners(null);
            }
        }

        @Override
        public void setOnCameraMoveStartedListener(OnCameraMoveStartedListener listener) {
            onCameraMoveStarted = listener;
        }

        @Override
        public CameraPosition getCameraPosition() {
            return new CameraPosition(target, zoom);
        }

        @Override
        public void setOnMapLoadedCallback(Runnable callback) {
            onMapLoaded = callback;
            if (callback != null) {
                if (ApplicationLoader.applicationHandler != null) {
                    AndroidUtilities.runOnUIThread(callback);
                } else {
                    callback.run();
                }
            }
        }

        @Override
        public IProjection getProjection() {
            return latLng -> new Point();
        }

        @Override
        public void setPadding(int left, int top, int right, int bottom) {
        }

        @Override
        public void setMapStyle(IMapStyleOptions style) {
        }

        @Override
        public IMarker addMarker(IMarkerOptions markerOptions) {
            LatLng position = markerOptions instanceof StubMarkerOptions && ((StubMarkerOptions) markerOptions).position != null
                    ? ((StubMarkerOptions) markerOptions).position : new LatLng(0, 0);
            return new StubMarker(position);
        }

        @Override
        public void setOnMyLocationChangeListener(Consumer<Location> callback) {
            onMyLocationChange = callback;
        }

        @Override
        public void setOnMarkerClickListener(OnMarkerClickListener markerClickListener) {
            onMarkerClick = markerClickListener;
        }

        @Override
        public void setOnCameraMoveListener(Runnable callback) {
            onCameraMove = callback;
        }

        @Override
        public ICircle addCircle(ICircleOptions circleOptions) {
            return new StubCircle(circleOptions);
        }
    }

    private static final class StubUISettings implements IUISettings {
        @Override
        public void setZoomControlsEnabled(boolean enabled) {
        }

        @Override
        public void setMyLocationButtonEnabled(boolean enabled) {
        }

        @Override
        public void setCompassEnabled(boolean enabled) {
        }
    }

    private static final class StubMarker implements IMarker {
        private Object tag;
        private LatLng position;

        StubMarker(LatLng position) {
            this.position = position;
        }

        @Override
        public Object getTag() {
            return tag;
        }

        @Override
        public void setTag(Object tag) {
            this.tag = tag;
        }

        @Override
        public LatLng getPosition() {
            return position;
        }

        @Override
        public void setPosition(LatLng latLng) {
            if (latLng != null) {
                position = latLng;
            }
        }

        @Override
        public void setRotation(float rotation) {
        }

        @Override
        public void setIcon(Bitmap bitmap) {
        }

        @Override
        public void setIcon(int resId) {
        }

        @Override
        public void remove() {
        }
    }

    private static final class StubMarkerOptions implements IMarkerOptions {
        LatLng position;

        @Override
        public IMarkerOptions position(LatLng latLng) {
            position = latLng;
            return this;
        }

        @Override
        public IMarkerOptions icon(Bitmap bitmap) {
            return this;
        }

        @Override
        public IMarkerOptions icon(int resId) {
            return this;
        }

        @Override
        public IMarkerOptions anchor(float lat, float lng) {
            return this;
        }

        @Override
        public IMarkerOptions title(String title) {
            return this;
        }

        @Override
        public IMarkerOptions snippet(String snippet) {
            return this;
        }

        @Override
        public IMarkerOptions flat(boolean flat) {
            return this;
        }
    }

    private static final class StubCircle implements ICircle {
        private double radius;
        private LatLng center;

        StubCircle(ICircleOptions options) {
            if (options instanceof StubCircleOptions) {
                radius = ((StubCircleOptions) options).radius;
                center = ((StubCircleOptions) options).center;
            }
        }

        @Override
        public void setStrokeColor(int color) {
        }

        @Override
        public void setFillColor(int color) {
        }

        @Override
        public void setRadius(double radius) {
            this.radius = radius;
        }

        @Override
        public double getRadius() {
            return radius;
        }

        @Override
        public void setCenter(LatLng latLng) {
            center = latLng;
        }

        @Override
        public void remove() {
        }
    }

    private static final class StubCircleOptions implements ICircleOptions {
        LatLng center;
        double radius;

        @Override
        public ICircleOptions center(LatLng latLng) {
            center = latLng;
            return this;
        }

        @Override
        public ICircleOptions radius(double radius) {
            this.radius = radius;
            return this;
        }

        @Override
        public ICircleOptions strokeColor(int color) {
            return this;
        }

        @Override
        public ICircleOptions fillColor(int color) {
            return this;
        }

        @Override
        public ICircleOptions strokePattern(List<PatternItem> patternItems) {
            return this;
        }

        @Override
        public ICircleOptions strokeWidth(int width) {
            return this;
        }
    }

    private static final class StubCameraUpdate implements ICameraUpdate {
        static final int KIND_LATLNG = 0, KIND_LATLNG_ZOOM = 1, KIND_BOUNDS = 2;
        final int kind;
        final LatLng latLng;
        final float zoom;
        final ILatLngBounds bounds;
        final int padding;

        StubCameraUpdate(int kind, LatLng latLng, float zoom, ILatLngBounds bounds, int padding) {
            this.kind = kind;
            this.latLng = latLng;
            this.zoom = zoom;
            this.bounds = bounds;
            this.padding = padding;
        }
    }

    private static final class StubLatLngBoundsBuilder implements ILatLngBoundsBuilder {
        double minLat = Double.MAX_VALUE, maxLat = -Double.MAX_VALUE;
        double minLon = Double.MAX_VALUE, maxLon = -Double.MAX_VALUE;
        boolean empty = true;

        @Override
        public ILatLngBoundsBuilder include(LatLng latLng) {
            if (latLng != null) {
                empty = false;
                minLat = Math.min(minLat, latLng.latitude);
                maxLat = Math.max(maxLat, latLng.latitude);
                minLon = Math.min(minLon, latLng.longitude);
                maxLon = Math.max(maxLon, latLng.longitude);
            }
            return this;
        }

        @Override
        public ILatLngBounds build() {
            return new StubLatLngBounds(empty ? 0 : minLat, empty ? 0 : maxLat, empty ? 0 : minLon, empty ? 0 : maxLon);
        }
    }

    private static final class StubLatLngBounds implements ILatLngBounds {
        final double minLat, maxLat, minLon, maxLon;

        StubLatLngBounds(double minLat, double maxLat, double minLon, double maxLon) {
            this.minLat = minLat;
            this.maxLat = maxLat;
            this.minLon = minLon;
            this.maxLon = maxLon;
        }

        @Override
        public LatLng getCenter() {
            return new LatLng((minLat + maxLat) / 2, (minLon + maxLon) / 2);
        }
    }
}
