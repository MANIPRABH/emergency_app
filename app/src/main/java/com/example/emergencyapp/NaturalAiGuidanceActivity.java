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

public class NaturalAiGuidanceActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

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
        setContentView(R.layout.activity_natural_ai_guidance);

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
            intent.setData(Uri.parse("tel:108"));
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
        steps.add(new Step("Initial Psychological Stability and Calmness", "The most critical factor in surviving a natural disaster is your ability to maintain composure and think clearly under extreme pressure. Take several slow, deep breaths to manage your adrenaline levels and prevent panic from clouding your judgment. Panicking often leads to impulsive and dangerous decisions; by staying calm, you can better assess your immediate environment for hazards and choose the safest course of action for yourself and others around you."));
        steps.add(new Step("Immediate Protective Sheltering and Positioning", "Depending on the specific type of disaster, you must quickly find the most protective area available. If you are indoors during an earthquake, perform the 'Drop, Cover, and Hold On' technique by getting under a sturdy piece of furniture. If you are outdoors, move away from high-rise buildings, glass windows, large trees, and overhead power lines to avoid falling debris. In flood situations, immediately seek the highest ground possible and avoid any moving water, which can be much more powerful than it looks."));
        steps.add(new Step("Continuous Information Monitoring and Alerts", "Stay actively informed by tuning into local news broadcasts, emergency radio frequencies, or reliable weather apps on your smartphone. Local authorities will provide time-sensitive updates regarding the disaster's progress, evacuation routes, and the locations of emergency shelters. Pay close attention to any sirens or public announcement systems in your area, and do not ignore official warnings or evacuation orders, as they are based on professional assessments of life-threatening risks."));
        steps.add(new Step("Critical Emergency Supply Management", "If you have an emergency go-bag or survival kit, ensure it is within reach and ready for immediate use. Your kit should ideally contain enough clean water and non-perishable food for at least three days, a high-powered flashlight with extra batteries, a portable power bank for your mobile devices, and a comprehensive first aid kit. Having these supplies readily available can make a significant difference in your safety and comfort if you are isolated or forced to evacuate your home suddenly."));
        steps.add(new Step("Strict Adherence to Evacuation Protocols", "If local officials issue an evacuation order, you must comply immediately without hesitation. Use only the officially recommended evacuation routes, as other roads may be blocked, flooded, or structurally compromised. Do not attempt to take shortcuts through unfamiliar areas. Before leaving, if time permits, turn off your home's main water, gas, and electricity supplies to prevent secondary disasters like fires or explosions, and ensure your home is locked and secure."));
        steps.add(new Step("Post-Disaster Injury Check and Security", "Once the immediate threat of the disaster has passed and the environment has stabilized, carefully check yourself and those with you for any injuries that may have occurred during the event. Provide basic first aid for minor cuts or bruises if you are trained to do so, but seek professional medical help for anything serious. Be extremely cautious when moving through damaged areas, as there may be hidden dangers like leaking gas, downed power lines, or weakened structures that could collapse at any time."));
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
