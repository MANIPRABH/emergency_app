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

public class AiGuidanceActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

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
        setContentView(R.layout.activity_medicalai_guidance);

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
        steps.add(new Step("Initial Scene Assessment and Safety", "Before you take any action, carefully evaluate the entire surroundings for potential hazards. Look for ongoing traffic, fire, exposed electrical wires, or unstable structures. Your safety is the highest priority; if the scene is unsafe, do not approach and wait for professional emergency responders to arrive and secure the area."));
        steps.add(new Step("Comprehensive Responsiveness Check", "Quickly determine if the person is conscious by tapping their shoulders firmly and speaking loudly into both ears. Shout phrases like \"Are you okay?\" or \"Can you hear me?\" If the person does not move, groan, or open their eyes, they are considered unresponsive and require immediate life-saving intervention."));
        steps.add(new Step("Emergency Services Activation (Dial 108)", "Immediately call 108 or direct a specific bystander to do so. Clearly state your exact location, the nature of the medical emergency, the number of victims involved, and whether they are breathing. Stay on the line until the dispatcher tells you it is okay to hang up, and follow any additional instructions they provide over the phone."));
        steps.add(new Step("Airway Management and Breathing Check", "Position the person on their back on a firm, flat surface. Perform a head-tilt/chin-lift maneuver to open the airway by gently pushing the forehead down while lifting the chin up. Place your ear near their mouth to listen for breath sounds and watch their chest for any rise and fall. Spend no more than ten seconds on this check."));
        steps.add(new Step("High-Quality Chest Compressions (CPR)", "Place the heel of one hand in the center of the chest and the other hand on top, interlocking your fingers. Pushing with the weight of your body, perform rapid compressions at a depth of at least 2 inches. Maintain a steady rhythm of 100 to 120 compressions per minute, allowing the chest to fully recoil between each push to ensure maximum blood flow to the brain."));
        steps.add(new Step("Rescue Breathing and Cycle Maintenance", "If you are trained and comfortable, provide 2 rescue breaths after every 30 compressions. Pinch the victim's nose shut, create a complete seal over their mouth with yours, and blow steadily for about one second while watching for the chest to rise. Continue these cycles of 30 compressions and 2 breaths without interruption until professional medical help takes over."));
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
