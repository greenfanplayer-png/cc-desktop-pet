
package com.cc.desktoppet;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.Toast;
import android.view.View;

import java.util.Random;

public class FloatingPetService extends Service {
    private WindowManager windowManager;
    private ImageView pet;
    private WindowManager.LayoutParams params;
    private Handler handler = new Handler();
    private Random random = new Random();

    private Runnable blinkTask = new Runnable() {
        @Override
        public void run() {
            if (pet != null) {
                pet.setImageResource(R.drawable.cc_pet_blink);

                handler.postDelayed(() -> {
                    if (pet != null) {
                        pet.setImageResource(R.drawable.cc_pet);
                    }
                }, 180);
            }

            handler.postDelayed(this, 2500 + random.nextInt(3000));
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        pet = new ImageView(this);
        pet.setImageResource(R.drawable.cc_pet);
        pet.setScaleType(ImageView.ScaleType.FIT_CENTER);
        pet.setBackgroundColor(android.graphics.Color.TRANSPARENT);

        int width = (int) (120 * getResources().getDisplayMetrics().density);
        int height = (int) (180 * getResources().getDisplayMetrics().density);

        params = new WindowManager.LayoutParams(
                width, height,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 24;
        params.y = 240;

        pet.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float downX, downY;
            private boolean moved;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = params.x;
                        startY = params.y;
                        downX = event.getRawX();
                        downY = event.getRawY();
                        moved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (event.getRawX() - downX);
                        int dy = (int) (event.getRawY() - downY);
                        if (Math.abs(dx) + Math.abs(dy) > 8) moved = true;
                        params.x = startX + dx;
                        params.y = startY + dy;
                        windowManager.updateViewLayout(pet, params);
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (!moved) {
                            Toast.makeText(
                                FloatingPetService.this,
                                "歐尼醬，CC 在這裡。",
                                Toast.LENGTH_SHORT
                            ).show();
                        }
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(pet, params);
        handler.postDelayed(blinkTask, 2500);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (pet != null && windowManager != null) {
            windowManager.removeView(pet);
            pet = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
