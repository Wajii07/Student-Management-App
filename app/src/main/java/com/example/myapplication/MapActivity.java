package com.example.myapplication;
import android.os.Bundle;
import android.content.Context;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.api.IMapController;
public class MapActivity extends AppCompatActivity {
    private MapView campusMap;
    private GeoPoint campusLocation;
    private IMapController mapController;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize OpenStreetMap configuration
        Configuration.getInstance().load(
                getApplicationContext(),
                getSharedPreferences(
                        "MapPreferences",
                        Context.MODE_PRIVATE
                )
        );
        Configuration.getInstance().setUserAgentValue(
                getPackageName()
        );
        setContentView(R.layout.activity_map);
        // Connect XML views with Java
        campusMap = findViewById(R.id.campusMap);
        Button campusLocationButton =
                findViewById(R.id.campusLocationButton);

        // Configure map
        campusMap.setTileSource(TileSourceFactory.MAPNIK);
        campusMap.setMultiTouchControls(true);

        // Example location in Islamabad
        campusLocation = new GeoPoint(
                33.6844,
                73.0479
        );

        // Initialize map controller
        mapController = campusMap.getController();

        mapController.setZoom(16.0);
        mapController.setCenter(campusLocation);

        // Create location marker
        Marker campusMarker = new Marker(campusMap);

        campusMarker.setPosition(campusLocation);

        campusMarker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
        );

        campusMarker.setTitle("Campus Location");

        campusMarker.setSnippet(
                "Student Hub - Example University Location"
        );

        // Add marker to map
        campusMap.getOverlays().add(campusMarker);

        campusMap.invalidate();

        // Return to campus location
        campusLocationButton.setOnClickListener(v -> {

            mapController.setZoom(16.0);
            mapController.animateTo(campusLocation);

            campusMarker.showInfoWindow();
        });
    }

    // Resume map when Activity becomes active
    @Override
    protected void onResume() {
        super.onResume();

        if (campusMap != null) {
            campusMap.onResume();
        }
    }

    // Pause map when Activity goes into background
    @Override
    protected void onPause() {

        if (campusMap != null) {
            campusMap.onPause();
        }

        super.onPause();
    }

    // Release map resources
    @Override
    protected void onDestroy() {

        if (campusMap != null) {
            campusMap.onDetach();
        }

        super.onDestroy();
    }
}
