package com.example.orderlivemonitor;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.orderlivemonitor.data.RestApi;
import com.example.orderlivemonitor.data.RetroFit;
import com.example.orderlivemonitor.model.ResponseGetLiveOrder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    TextView totalPesananShopee;
    TextView totalPesananTiktok;
    TextView totalUnpaidShopee;
    TextView totalUnpaidTiktok;
    Chronometer timer;
    Button button_start;
    CountDownTimer waitToStartCheckPoint;
    int jam_mulai_live;
    int menit_mulai_live;
    String nama_host_live;
    String tanggal_jam_mulai;
    boolean isRunning;

    @SuppressLint("DefaultLocale")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        totalPesananShopee = findViewById(R.id.totalPesananShopee);
        totalPesananTiktok = findViewById(R.id.totalPesananTiktok);
        totalUnpaidShopee  = findViewById(R.id.totalUnpaidShopee);
        totalUnpaidTiktok  = findViewById(R.id.totalUnpaidTiktok);
        timer              = findViewById(R.id.simpleChronometer);
        button_start       = findViewById(R.id.button_start);

        timer.setOnChronometerTickListener(new Chronometer.OnChronometerTickListener() {
            @Override
            public void onChronometerTick(Chronometer chronometer) {
                long elapsedMillis = SystemClock.elapsedRealtime() - chronometer.getBase();
                int seconds = (int) (elapsedMillis / 1000);
                int minutes = seconds / 60;
                int hours = minutes / 60;
                seconds = seconds % 60;
                minutes = minutes % 60;

                String formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds);
                chronometer.setText(formattedTime);
            }
        });

        resetView();
        isRunning = false;
        button_start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isRunning) {
                    showConfirmationDialog();
                } else {
                    showInputNamaHostDialog();
                }

            }
        });

        waitToStartCheckPoint = new CountDownTimer(3000, 3000) { // 30 seconds, 1-second intervals
            public void onTick(long millisUntilFinished) {
                Log.e("CIMO", "CHECKPOINT: " + timer.getText().toString());

                RestApi api = RetroFit.getInstanceRetrofit();
                Call<ResponseGetLiveOrder> splashCall = api.getLiveOrder(tanggal_jam_mulai, nama_host_live);
                splashCall.enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseGetLiveOrder> call, @NonNull Response<ResponseGetLiveOrder> response) {
                        int totalShopee = Objects.requireNonNull(response.body()).getTotalShopee();
                        int totalTiktok = Objects.requireNonNull(response.body()).getTotalTiktok();
                        int totalShopeeUnpaid = Objects.requireNonNull(response.body()).getTotalShopeeUnpaid();
                        int totalTiktokUnpaid = Objects.requireNonNull(response.body()).getTotalTiktokUnpaid();

                        totalPesananShopee.setText(String.valueOf(totalShopee));
                        totalPesananTiktok.setText(String.valueOf(totalTiktok));
                        totalUnpaidShopee.setText(String.valueOf(totalShopeeUnpaid));
                        totalUnpaidTiktok.setText(String.valueOf(totalTiktokUnpaid));
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseGetLiveOrder> call, @NonNull Throwable t) {
                    }
                });
            }

            public void onFinish() {
                if(isRunning) {
                    waitToStartCheckPoint.start();
                }
            }
        };
    }

    private void showInputNamaHostDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nama Host");

        // Inflate the custom layout
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_input_hostname_layout, null);
        builder.setView(dialogView);

        final EditText userInputEditText = dialogView.findViewById(R.id.editTextUserInput);

        // Set up the buttons
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                nama_host_live = userInputEditText.getText().toString();

                showInputTimeStartDialog();
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }

    private void showInputTimeStartDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Jam Mulai Live");

        // Inflate the custom layout
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_input_timestart_layout, null);
        builder.setView(dialogView);

        TimePicker tpTime = dialogView.findViewById(R.id.tpTime);

        // set the time picker mode to 24 hour view
        tpTime.setIs24HourView(true);

        // set a time changed listener to time picker
        tpTime.setOnTimeChangedListener(new TimePicker.OnTimeChangedListener() {
            @Override
            public void onTimeChanged(TimePicker timePicker, int i, int i1) {

            }
        });

        // Set up the buttons
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                jam_mulai_live   = tpTime.getCurrentHour();
                menit_mulai_live = tpTime.getCurrentMinute();

                isRunning = true;
                button_start.setText(R.string.stop);
                resetView();
                startLive();
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }

    private void showConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Stop Live");
        builder.setMessage("Yakin untuk Stop Live?");

        builder.setPositiveButton("Ya", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                timer.stop();
                isRunning = false;
                button_start.setText(R.string.start);
            }
        });

        builder.setNegativeButton("Tidak", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // User cancelled exit
                dialog.dismiss(); // Dismiss the dialog
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @SuppressLint("DefaultLocale")
    private void resetView() {
        String formattedTime = String.format("%02d:%02d:%02d", 0, 0, 0);
        timer.setText(formattedTime);
        totalPesananShopee.setText("0");
        totalPesananTiktok.setText("0");
        totalUnpaidShopee.setText("0");
        totalUnpaidTiktok.setText("0");
    }

    @SuppressLint("DefaultLocale")
    private void startLive() {
        Calendar desiredStartTime = Calendar.getInstance();
        int yyyy  = desiredStartTime.get(Calendar.YEAR);
        int MM = desiredStartTime.get(Calendar.MONTH) + 1;
        int dd = desiredStartTime.get(Calendar.DAY_OF_MONTH);

        tanggal_jam_mulai = String.format("%02d-%02d-%02d %02d:%02d:%02d", yyyy, MM, dd, jam_mulai_live, menit_mulai_live, 0);
        Log.e("CIMO", tanggal_jam_mulai);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Date startDate = null;
        try {
            startDate = sdf.parse(tanggal_jam_mulai);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }

        if (startDate != null) {
            // Calculate the difference in milliseconds
            long timeDifference = System.currentTimeMillis() - startDate.getTime();

            // Set the Chronometer's base
            timer.setBase(SystemClock.elapsedRealtime() - timeDifference);
            timer.start();
        }
        waitToStartCheckPoint.start();
    }
}