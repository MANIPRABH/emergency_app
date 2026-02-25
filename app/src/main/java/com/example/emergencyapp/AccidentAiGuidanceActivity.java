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

public class AccidentAiGuidanceActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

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
        setContentView(R.layout.activity_accident_ai_guidance);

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
        steps.add(new Step("Comprehensive Scene Safety and Vehicle Security", "The moment an accident occurs, your primary objective is to prevent further collisions or injuries. If possible, park your vehicle in a safe location away from the flow of traffic, ideally on a shoulder or side road. Immediately turn on your hazard lights to alert other drivers. Before exiting your vehicle, check all mirrors and blind spots for oncoming traffic to ensure it is safe to step onto the roadway."));
        steps.add(new Step("Official Emergency Notification (Dial 108)", "Do not delay in contacting emergency services by dialing 108. When the dispatcher answers, remain calm and provide a detailed account of the situation. Specify your exact GPS location or nearby landmarks, the total number of vehicles involved, and an initial estimate of the number of people injured. Stay on the line to answer all questions and follow any life-saving instructions provided by the emergency operator."));
        steps.add(new Step("Systematic Victim Injury Assessment", "Once the scene is relatively stable, carefully check yourself and all other passengers or involved parties for injuries. Look for signs of severe bleeding, fractures, or loss of consciousness. It is crucial that you do not attempt to move any seriously injured person unless there is an immediate and life-threatening danger, such as a vehicle fire or an unstable structure, as moving them could worsen spinal or internal injuries."));
        steps.add(new Step("Proactive Traffic Warning and Hazard Signaling", "To protect the accident scene and the people involved, you should warn approaching traffic as soon as possible. If you have emergency reflective triangles, flares, or a high-visibility vest in your vehicle, use them according to safety guidelines. Place warning signals at a significant distance behind the accident to give other drivers ample time to slow down or change lanes, but always stay well clear of active traffic lanes."));
        steps.add(new Step("Detailed Scene Documentation and Information Exchange", "While waiting for the authorities, and only if it is completely safe to do so, begin documenting the scene of the accident. Take multiple high-quality photographs of the vehicle positions, the specific damage to all cars involved, any skid marks on the road, and relevant traffic signs. Exchange essential information with other drivers, including full names, contact numbers, insurance policy details, and vehicle registration numbers."));
        steps.add(new Step("On-Site Cooperation with First Responders", "Remain at the scene of the accident until the police and medical teams arrive and give you permission to leave. When the officers arrive, provide them with a clear, honest, and factual account of what happened without speculating on fault. Follow all directions from emergency personnel and medical staff, and ensure you receive a copy of the preliminary police report or the officers' contact information for future reference."));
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
