package com.example.orderlivemonitor;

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
    boolean isRunning;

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
        timer.setText("00:00:00");


        isRunning = false;
        button_start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isRunning) {
                    timer.stop();
                    isRunning = false;
                    button_start.setText(R.string.start);
                } else {
                    showInputNamaHostDialog();
                }

            }
        });

        waitToStartCheckPoint = new CountDownTimer(60000, 60000) { // 30 seconds, 1-second intervals
            public void onTick(long millisUntilFinished) {


                RestApi api = RetroFit.getInstanceRetrofit();
                Call<ResponseGetLiveOrder> splashCall = api.getLiveOrder();
                splashCall.enqueue(new Callback<ResponseDetailOrder>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseDetailOrder> call, @NonNull Response<ResponseDetailOrder> response) {

                        int code = Objects.requireNonNull(response.body()).getCode();
                        String message = Objects.requireNonNull(response.body()).getMessage();
                        String requestId = Objects.requireNonNull(response.body()).getRequest_id();
                        data datas = Objects.requireNonNull(response.body()).getData();
                        Log.e("ENTARO", code + " | " + message+ " | " + requestId);


                        ArrayList<orders> listorders = datas.getOrders();
                        listItem = new ArrayList<>();

                        item_list = "";
                        for (orders order: listorders) {
                            ArrayList<itemListOrder> itemList = order.getItemList();
                            for(itemListOrder item: itemList) {
                                listItem.add(item);
                                item_list += (item_list.length() > 0 ? ";" : "") + item.getProduct_id() + "," + item.getSku_id();
                            }
                        }

                        listItemAdapter = new ItemListAdapter(QrReadActivity.this, listItem);
                        lvItemList.setAdapter(listItemAdapter);

                        dismissLoadingDialog();
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseDetailOrder> call, @NonNull Throwable t) {
                        showErrorDialogDataNotFound("Error", "Data Tidak ditemukan.");
                    }
                });
            }

            public void onFinish() {
                Log.e("CIMO", "TES....");
                waitToStartCheckPoint.start();
            }
        };

        waitToStartCheckPoint.start();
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
                jam_mulai_live  = timePicker.getCurrentHour();
                menit_mulai_live = timePicker.getCurrentMinute();
            }
        });

        // Set up the buttons
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                isRunning = true;
                button_start.setText(R.string.stop);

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


    private void startLive() {
        Calendar desiredStartTime = Calendar.getInstance();
        int yyyy  = desiredStartTime.get(Calendar.YEAR);
        int MM = desiredStartTime.get(Calendar.MONTH) + 1;
        int dd = desiredStartTime.get(Calendar.DAY_OF_MONTH);

        String dateTimeString = String.format("%02d-%02d-%02d %02d:%02d:%02d", yyyy, MM, dd, jam_mulai_live, menit_mulai_live, 0);
        Log.e("CIMO", dateTimeString);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Date startDate = null;
        try {
            startDate = sdf.parse(dateTimeString);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        if (startDate != null) {
            // Calculate the difference in milliseconds
            long timeDifference = System.currentTimeMillis() - startDate.getTime();

            // Set the Chronometer's base
            timer.setBase(SystemClock.elapsedRealtime() - timeDifference);
            timer.start();
        }




    }
}