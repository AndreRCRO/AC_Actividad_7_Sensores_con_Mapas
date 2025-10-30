package com.example.sensoresconmapas;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class AccelerometerFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private TextView tvX, tvY, tvZ;

    private OnShakeListener shakeListener;

    private static final float LimiteMovimiento = 1f;
    private static final long Intervalo = 500;
    private long CheckLT = 0;
    private float UltimaMagnitud = 0f;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnShakeListener) {
            shakeListener = (OnShakeListener) context;
        } else {
            throw new RuntimeException(context.toString() + " debe implementar OnShakeListener");
        }

        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_accelerometer, container, false);
        tvX = view.findViewById(R.id.tv_x);
        tvY = view.findViewById(R.id.tv_y);
        tvZ = view.findViewById(R.id.tv_z);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER && isAdded()) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            tvX.setText(String.format("X: %.2f", x));
            tvY.setText(String.format("Y: %.2f", y));
            tvZ.setText(String.format("Z: %.2f", z));

            long currentTime = System.currentTimeMillis();

            if (currentTime - CheckLT > Intervalo) {
                CheckLT = currentTime;

                float magnitude = (float) Math.sqrt(x * x + y * y + z * z);
                float diff = Math.abs(magnitude - UltimaMagnitud);

                if (diff > LimiteMovimiento && shakeListener != null) {
                    shakeListener.onShakeDetected();
                }

                UltimaMagnitud = magnitude;
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}

