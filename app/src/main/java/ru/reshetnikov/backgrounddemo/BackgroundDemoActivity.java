package ru.reshetnikov.backgrounddemo;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class BackgroundDemoActivity extends AppCompatActivity {

    private Button mCancelLoadingButton;
    private TextView mTimerText;
    private Button mStartTimerButton;
    private Button mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;

    // Фоновая загрузка
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private Button mStartLoadingButton;
    private LoadingTask mLoadingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);
        initTimerUI();
        initLoadingUI();
    }

    private void initTimerUI() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);

        mStartTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
            }
        });

        mStopTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTimer();
            }
        });
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        runTimer();
    }

    private void runTimer() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                if (mTimerRunning) {
                    mSeconds++;
                    mTimerText.setText(mSeconds + " секунд");
                    mHandler.postDelayed(this, 1000);
                }
            }
        });
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
    }

    private void cancelLoading() {
        if (mLoadingTask != null && mLoadingTask.getStatus() == AsyncTask.Status.RUNNING) {
            mLoadingTask.cancel(true);
            mResultText.setText("Загрузка отменена");
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            mProgressBar.setProgress(0);
        }
    }

    private void initLoadingUI() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);
        mCancelLoadingButton = findViewById(R.id.cancel_loading_button);

        mStartLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startLoading();
            }
        });

        mCancelLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelLoading();
            }
        });
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mCancelLoadingButton.setEnabled(true);
        mResultText.setText("");
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");

        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100);
    }

    // AsyncTask: <Params, Progress, Result>
    private class LoadingTask extends AsyncTask<Integer, Integer, String> {
        private Random random = new Random();  // ДОБАВЛЕНО

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setText("Начинаем загрузку...");
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];
            try {
                for (int i = 1; i <= max; i++) {
                    if (isCancelled()) {
                        return "Загрузка отменена";
                    }

                    Thread.sleep(100);

                    // Эмуляция ошибки сети (10% вероятности)
                    if (random.nextInt(100) < 10 && i > 10) {
                        return "Ошибка сети: потеря соединения при загрузке элемента " + i;
                    }

                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Загрузка прервана";
            }
            return "Загрузка завершена! Загружено " + max + " элементов";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            mResultText.setText(result);
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);

            // Сброс прогресса при ошибке
            if (result.startsWith("Ошибка сети")) {
                mProgressBar.setProgress(0);
                mProgressText.setText("Прогресс: 0%");
            }
        }

        @Override
        protected void onCancelled(String result) {
            mResultText.setText(result != null ? result : "Загрузка отменена");
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mTimerRunning = false;
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
    }
}