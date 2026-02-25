package com.example.emergencyapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FireAiGuidanceActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private TextView tvStepTitle, tvStepDescription, tvStepCount, tvStepNumberCircle;
    private View[] indicators;
    private ImageView ivPlayPause;
    private View aiCircle, ringInner, ringOuter;
    private int currentStep = 0;
    private boolean isPlaying = true;

    private List<Step> steps;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fire_ai_guidance);

        // Initialize TTS
        tts = new TextToSpeech(this, this);

        // Initialize Views
        tvStepTitle = findViewById(R.id.tvStepTitle);
        tvStepDescription = findViewById(R.id.tvStepDescription);
        tvStepCount = findViewById(R.id.tvStepCount);
        tvStepNumberCircle = findViewById(R.id.tvStepNumberCircle);
        ivPlayPause = findViewById(R.id.ivPlayPause);
        aiCircle = findViewById(R.id.aiCircle);
        ringInner = findViewById(R.id.ringInner);
        ringOuter = findViewById(R.id.ringOuter);

        indicators = new View[]{
                findViewById(R.id.ind1), findViewById(R.id.ind2), findViewById(R.id.ind3),
                findViewById(R.id.ind4), findViewById(R.id.ind5), findViewById(R.id.ind6)
        };

        setupSteps();
        updateUI();
        startPulseAnimation();

        findViewById(R.id.btnClose).setOnClickListener(v -> finish());

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            goToNextStep();
        });

        findViewById(R.id.btnPrev).setOnClickListener(v -> {
            if (currentStep > 0) {
                currentStep--;
                animateContentChange(false);
            }
        });

        findViewById(R.id.btnPlayPause).setOnClickListener(v -> {
            isPlaying = !isPlaying;
            ivPlayPause.setImageResource(isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
            if (isPlaying) {
                startPulseAnimation();
                speakCurrentStep();
            } else {
                stopSpeech();
                aiCircle.clearAnimation();
                ringInner.clearAnimation();
                ringOuter.clearAnimation();
            }
        });

        findViewById(R.id.btnCallEmergency).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:101"));
            startActivity(intent);
        });
    }

    private void goToNextStep() {
        if (currentStep < steps.size() - 1) {
            currentStep++;
            runOnUiThread(() -> animateContentChange(true));
        } else {
            isPlaying = false;
            runOnUiThread(() -> {
                ivPlayPause.setImageResource(android.R.drawable.ic_media_play);
                aiCircle.clearAnimation();
                ringInner.clearAnimation();
                ringOuter.clearAnimation();
            });
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(Locale.US);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override
                public void onStart(String utteranceId) {}

                @Override
                public void onDone(String utteranceId) {
                    if (isPlaying) {
                        goToNextStep();
                    }
                }

                @Override
                public void onError(String utteranceId) {}
            });
            if (isPlaying) {
                speakCurrentStep();
            }
        }
    }

    private void speakCurrentStep() {
        if (tts != null && isPlaying) {
            Step step = steps.get(currentStep);
            String text = step.title + ". " + step.description;
            Bundle params = new Bundle();
            params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "Step" + currentStep);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "Step" + currentStep);
        }
    }

    private void stopSpeech() {
        if (tts != null) {
            tts.stop();
        }
    }

    private void startPulseAnimation() {
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
        aiCircle.startAnimation(pulse);
        
        Animation pulseSlow = AnimationUtils.loadAnimation(this, R.anim.pulse);
        pulseSlow.setDuration(1500);
        ringInner.startAnimation(pulseSlow);

        Animation pulseSlower = AnimationUtils.loadAnimation(this, R.anim.pulse);
        pulseSlower.setDuration(2000);
        ringOuter.startAnimation(pulseSlower);
    }

    private void animateContentChange(boolean next) {
        View cardContent = findViewById(R.id.cardContent);
        cardContent.animate()
                .alpha(0f)
                .translationX(next ? -100f : 100f)
                .setDuration(200)
                .withEndAction(() -> {
                    updateUI();
                    cardContent.setTranslationX(next ? 100f : -100f);
                    cardContent.animate()
                            .alpha(1f)
                            .translationX(0f)
                            .setDuration(200)
                            .start();
                    speakCurrentStep();
                }).start();
    }

    private void setupSteps() {
        steps = new ArrayList<>();
        steps.add(new Step("Immediate Alert and Warning", "The very first priority during a fire is to ensure everyone in the building or immediate area is aware of the danger. Shout 'Fire!' as loudly as possible and repeat it multiple times. If there is a fire alarm system manually accessible, pull it immediately. Never assume that others have seen the smoke or noticed the heat; proactive communication saves lives."));
        steps.add(new Step("Safe Movement and Smoke Avoidance", "Smoke inhalation is the leading cause of death in fires, as it contains toxic gases and deprives the body of oxygen. If you encounter smoke, stay as low to the ground as possible by crawling on your hands and knees. The air near the floor is the cleanest and coolest because smoke and heat naturally rise. Move quickly but carefully toward your designated exit."));
        steps.add(new Step("Critical Door Safety Check", "Before passing through any closed door, you must check it for heat to avoid walking into a flashover or backdraft situation. Use the back of your hand to touch the door, the handle, and the gap between the door and the frame. If any part feels hot, or if you see smoke seeping through the edges, do not open it. Find an alternative escape route immediately."));
        steps.add(new Step("Rapid Evacuation Protocol", "Proceed immediately to the nearest safe exit using the most direct route possible. Never use elevators during a fire, as they can become trapped or move directly to the fire floor due to electrical failure. If your primary exit is blocked, use your secondary escape plan. Once you have successfully exited the building, move to a safe assembly point and stay there; never go back inside for any reason."));
        steps.add(new Step("Official Emergency Reporting (Call 101)", "As soon as you reach a safe location outside, call the fire department by dialing 101. Provide the dispatcher with the exact street address, the type of building, the location of the fire if known, and whether anyone is still trapped inside. Stay on the line to answer follow-up questions and help guide emergency vehicles when they arrive on the scene."));
        steps.add(new Step("Personal Clothing Safety: Stop, Drop, and Roll", "In the unfortunate event that your clothing catches fire, do not panic or start running, as this will only fan the flames and make the fire grow faster. Immediately stop what you are doing, drop to the ground, cover your face with your hands to protect your eyes and airway, and roll back and forth repeatedly. Continue rolling until the flames are completely extinguished and the fabric is cool."));
    }

    private void updateUI() {
        Step step = steps.get(currentStep);
        tvStepTitle.setText(step.title);
        tvStepDescription.setText(step.description);
        tvStepNumberCircle.setText(String.valueOf(currentStep + 1));
        tvStepCount.setText("Step " + (currentStep + 1) + " of " + steps.size());

        for (int i = 0; i < indicators.length; i++) {
            if (i <= currentStep) {
                indicators[i].setBackgroundColor(getResources().getColor(android.R.color.holo_orange_dark));
            } else {
                indicators[i].setBackgroundColor(0x33FFFFFF);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopSpeech();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    private static class Step {
        String title;
        String description;

        Step(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }
}
