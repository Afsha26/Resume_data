package com.example.resume_data;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import android.widget.SeekBar;
import android.widget.TextView;
import yuku.ambilwarna.AmbilWarnaDialog;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.button.MaterialButton;


import android.location.Location;
public class MainActivity extends AppCompatActivity {
    private static final String BASE_URL = "https://expressjs-api-resume-random.onrender.com/";

    AppCompatButton colorPickerButton,bgcolorpicker;
    int defaultColor;
    TextView txtResume;
    SeekBar seekBarFontSize ;
    TextView textFontSize ;
    private void fetchResume() {

        txtResume=findViewById(R.id.tbox);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ResumeAPI api = retrofit.create(ResumeAPI.class);

        Call<Resume> call = api.getResume("afsha"); // Replace with your name

        call.enqueue(new Callback<Resume>() {
            @Override
            public void onResponse(Call<Resume> call, Response<Resume> response) {

                if (response.isSuccessful() && response.body() != null) {

                    Resume resume = response.body();

                    StringBuilder builder = new StringBuilder();

                    builder.append("NAME:\n")
                            .append(resume.getName())
                            .append("\n\n");

                    builder.append("SKILLS:\n");
                    for (String skill : resume.getSkills()) {
                        builder.append("- ").append(skill).append("\n");
                    }

                    builder.append("\nPROJECTS:\n");
                    for (Project project : resume.getProjects()) {
                        builder.append("- ").append(project.getTitle())
                                .append(": ").append(project.getDescription())
                                .append("\n");
                    }

                    txtResume.setText(builder.toString());
                }
            }
            @Override
            public void onFailure(Call<Resume> call, Throwable t) {
                txtResume.setText("Failed to load resume: " + t.getMessage());
                t.printStackTrace();
            }
        });
    }

    private static final int LOCATION_PERMISSION_REQUEST = 100;
    private TextView tvLocation;
    private FusedLocationProviderClient fusedLocationClient;
    private void requestLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        } else {
            getLocation();
        }
    }
    private void getLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {
                if (location != null) {
                    tvLocation.setText("Lat: " + location.getLatitude() +
                            ", Lon: " + location.getLongitude());
                } else {
                    tvLocation.setText("Location unavailable");
                }
            }
        });
    }
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLocation();
            } else {
                tvLocation.setText("Permission denied");
            }
        }
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tvLocation = findViewById(R.id.txtLocation);
        colorPickerButton = findViewById(R.id.fontcolor);
        bgcolorpicker=findViewById(R.id.BgColor);
        seekBarFontSize = findViewById(R.id.seekBarFontSize);
        textFontSize = findViewById(R.id.textFontSize);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        requestLocation();
        fetchResume();
        colorPickerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openColorPicker("font");
            }
        });
        bgcolorpicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openColorPicker("bg");
            }
        });
        seekBarFontSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Update TextView as user moves the slider
                textFontSize.setText("Font Size: " + progress);
                txtResume.setTextSize(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

    }
    private void openColorPicker(String colordata) {
        AmbilWarnaDialog colorPicker = new AmbilWarnaDialog(this, defaultColor, new AmbilWarnaDialog.OnAmbilWarnaListener() {
            @Override
            public void onOk(AmbilWarnaDialog dialog, int color) {
                defaultColor = Color.BLACK;
                if(colordata.equals("font"))
                    txtResume.setTextColor(color); // Apply chosen color
                else if (colordata.equals("bg"))
                    txtResume.setBackgroundColor(color);
            }

            @Override
            public void onCancel(AmbilWarnaDialog dialog) {
                // Do nothing
            }
        });
        colorPicker.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        getLocation();
    }

}