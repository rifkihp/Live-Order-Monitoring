package com.example.orderlivemonitor;

import android.content.DialogInterface;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView totalPesananShopee;
    TextView totalPesananTiktok;
    TextView totalUnpaidShopee;
    TextView totalUnpaidTiktok;
    Button button_start;
    CountDownTimer waitToStartCheckPoint;
    String jam_mulai_live;
    boolean isRunning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        totalPesananShopee = findViewById(R.id.totalPesananShopee);
        totalPesananTiktok = findViewById(R.id.totalPesananTiktok);
        totalUnpaidShopee  = findViewById(R.id.totalUnpaidShopee);
        totalUnpaidTiktok  = findViewById(R.id.totalUnpaidTiktok);
        button_start       = findViewById(R.id.button_start);

        isRunning = false;
        button_start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isRunning) {
                    isRunning = false;
                    button_start.setText(R.string.start);
                } else {
                    showInputDialog();
                }

            }
        });

        waitToStartCheckPoint = new CountDownTimer(60000, 60000) { // 30 seconds, 1-second intervals
            public void onTick(long millisUntilFinished) {
            }

            public void onFinish() {
                Log.e("CIMO", "TES....");
                waitToStartCheckPoint.start();
            }
        };

        waitToStartCheckPoint.start();

    }


    private void showInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Input Dialog");

        // Inflate the custom layout
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_input_layout, null);
        builder.setView(dialogView);

        final EditText userInputEditText = dialogView.findViewById(R.id.editTextUserInput);

        // Set up the buttons
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String userInput = userInputEditText.getText().toString();
                jam_mulai_live = userInput;

                isRunning = true;
                button_start.setText(R.string.stop);


                startLive();

                //Toast.makeText(MainActivity.this, "User Input: " + userInput, Toast.LENGTH_SHORT).show();
                // Process the user input here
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


    }
}