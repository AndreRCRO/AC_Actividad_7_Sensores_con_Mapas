package com.example.sensoresconmapas;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.Random;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback, OnShakeListener {

    private GoogleMap myMap;
    private Marker myMarker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;

        LatLng santaCruz = new LatLng(-17.7833, -63.1821);
        myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(santaCruz, 12f));

        MarkerOptions options = new MarkerOptions()
                .position(santaCruz)
                .title("Santa Cruz de la Sierra")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));

        myMarker = myMap.addMarker(options);
    }

    @Override
    public void onShakeDetected() {
        if (myMarker != null && myMap != null) {
            float randomHue = new Random().nextFloat() * 360;
            myMarker.setIcon(BitmapDescriptorFactory.defaultMarker(randomHue));
            myMarker.setTitle("Movimiento detectado");
            myMarker.showInfoWindow();

            new android.os.Handler().postDelayed(() -> {
                myMarker.setTitle("Santa Cruz de la Sierra");
                myMarker.hideInfoWindow();
            }, 2000);

        }
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }
}