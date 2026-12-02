package com.openlycatholic.app.rosary;


import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.HorizontalScrollView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;


import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.documentfile.provider.DocumentFile;
import androidx.core.content.ContextCompat;

import com.openlycatholic.app.R;


import java.util.Calendar;
import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.media.MediaPlayer;
import android.net.Uri;



public class RosaryManager {



    private final View rootView;

    private Fragment fragment;

    private int currentStep = 0;

    private int selectedDayIndex = 0;



    private LinearLayout dayFilterContainer;

    private HorizontalScrollView dayFilterScrollView;

    private final List<TextView> dayFilterButtons = new ArrayList<>();

    private final String[] rosaryDays = {
            "Sunday",
            "Monday",
            "Tuesday",
            "Wednesday",
            "Thursday",
            "Friday",
            "Saturday"
    };

    private final String[] rosaryDayLabels = {
            "Sun",
            "Mon",
            "Tue",
            "Wed",
            "Thu",
            "Fri",
            "Sat"
    };


    private ImageView mysteryImage;



    private TextView mysteryTitle;

    private TextView mysteryDescription;


    private TextView stepTitle;

    private TextView prayerText;

    private TextView prayerContent;

    private TextView decadeIntention;

    private LinearLayout audioControlsLayout;

    private Button playPauseButton;

    private MediaPlayer mediaPlayer;

    private boolean isPlaying = false;

    private static final String PREFS_NAME = "AudioRosaryPrefs";
    private static final String KEY_AUDIO_ENABLED = "audio_enabled";
    private static final String KEY_FOLDER_URI = "folder_uri";
    private static final String INTENTIONS_PREFS_NAME = "RosaryIntentions";
    private static final String KEY_SINGLE_INTENTION_MODE = "single_intention_mode";
    private static final String KEY_SINGLE_INTENTION = "single_intention";
    private static final String[] DECADE_NAMES = {
            "First", "Second", "Third", "Fourth", "Fifth"
    };
    private final String[] decadeIntentions = new String[DECADE_NAMES.length];
    private boolean singleIntentionMode;
    private String singleIntention = "";






    public RosaryManager(View rootView, Fragment fragment){

        this.rootView = rootView;
        this.fragment = fragment;

    }







    public void initialize(){



        dayFilterContainer =
                rootView.findViewById(
                        R.id.rosaryDayFilterContainer
                );

        dayFilterScrollView =
                rootView.findViewById(
                        R.id.rosaryDayFilterScrollView
                );


        mysteryImage =
                rootView.findViewById(
                        R.id.mysteryImage
                );


        mysteryTitle =
                rootView.findViewById(
                        R.id.mysteryTitle
                );


        mysteryDescription =
                rootView.findViewById(
                        R.id.mysteryDescription
                );


        stepTitle =
                rootView.findViewById(
                        R.id.stepTitle
                );


        prayerText =
                rootView.findViewById(
                        R.id.prayerText
                );


        prayerContent =
                rootView.findViewById(
                        R.id.prayerContent
                );

        decadeIntention = rootView.findViewById(R.id.decadeIntention);
        loadDecadeIntentions();


        audioControlsLayout =
                rootView.findViewById(
                        R.id.audioControlsLayout
                );

        playPauseButton =
                rootView.findViewById(
                        R.id.playPauseButton
                );



        setupDaySelector();

        setupButtons();
        setupIntentionsButton();

        setupAudioControls();



        updateDayMystery();

        updateStep();


    }

    private void loadDecadeIntentions() {
        SharedPreferences preferences = rootView.getContext().getSharedPreferences(
                INTENTIONS_PREFS_NAME,
                Context.MODE_PRIVATE
        );
        singleIntentionMode = preferences.getBoolean(KEY_SINGLE_INTENTION_MODE, false);
        singleIntention = preferences.getString(KEY_SINGLE_INTENTION, "");
        for (int index = 0; index < decadeIntentions.length; index++) {
            decadeIntentions[index] = preferences.getString(
                    "decade_" + index,
                    ""
            );
        }
    }

    private void setupIntentionsButton() {
        Button intentionsButton = rootView.findViewById(R.id.rosaryIntentionsButton);
        intentionsButton.setContentDescription("Set Rosary prayer intentions");
        intentionsButton.setOnClickListener(view -> showIntentionsDialog());
    }

    private void showIntentionsDialog() {
        ScrollView scrollView = new ScrollView(rootView.getContext());
        LinearLayout contentContainer = new LinearLayout(rootView.getContext());
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setPadding(dp(20), dp(8), dp(20), dp(8));
        scrollView.addView(contentContainer);

        RadioGroup modeSelector = new RadioGroup(rootView.getContext());
        modeSelector.setOrientation(LinearLayout.VERTICAL);
        RadioButton singleModeButton = new RadioButton(rootView.getContext());
        singleModeButton.setId(View.generateViewId());
        singleModeButton.setText("One intention for the whole Rosary");
        styleIntentionModeButton(singleModeButton);
        RadioButton decadeModeButton = new RadioButton(rootView.getContext());
        decadeModeButton.setId(View.generateViewId());
        decadeModeButton.setText("A separate intention for each decade");
        styleIntentionModeButton(decadeModeButton);
        modeSelector.addView(singleModeButton);
        modeSelector.addView(decadeModeButton);
        contentContainer.addView(modeSelector);

        LinearLayout singleIntentionContainer = new LinearLayout(rootView.getContext());
        singleIntentionContainer.setOrientation(LinearLayout.VERTICAL);
        EditText singleIntentionInput = new EditText(rootView.getContext());
        singleIntentionInput.setHint("Rosary intention");
        styleIntentionInput(singleIntentionInput);
        singleIntentionInput.setSingleLine(false);
        singleIntentionInput.setMinLines(1);
        singleIntentionInput.setMaxLines(3);
        singleIntentionInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        singleIntentionInput.setText(singleIntention);
        singleIntentionContainer.addView(singleIntentionInput);
        contentContainer.addView(singleIntentionContainer);

        LinearLayout decadeIntentionsContainer = new LinearLayout(rootView.getContext());
        decadeIntentionsContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(decadeIntentionsContainer);

        EditText[] intentionInputs = new EditText[DECADE_NAMES.length];
        for (int index = 0; index < DECADE_NAMES.length; index++) {
            EditText input = new EditText(rootView.getContext());
            input.setHint(DECADE_NAMES[index] + " decade intention");
            styleIntentionInput(input);
            input.setSingleLine(false);
            input.setMinLines(1);
            input.setMaxLines(3);
            input.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                    | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            input.setText(decadeIntentions[index]);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = dp(8);
            decadeIntentionsContainer.addView(input, params);
            intentionInputs[index] = input;
        }

        int singleModeId = singleModeButton.getId();
        modeSelector.setOnCheckedChangeListener((group, checkedId) -> {
            boolean showSingleIntention = checkedId == singleModeId;
            singleIntentionContainer.setVisibility(
                    showSingleIntention ? View.VISIBLE : View.GONE
            );
            decadeIntentionsContainer.setVisibility(
                    showSingleIntention ? View.GONE : View.VISIBLE
            );
        });
        modeSelector.check(singleIntentionMode
                ? singleModeButton.getId()
                : decadeModeButton.getId());

        AlertDialog intentionDialog = new AlertDialog.Builder(fragment.requireActivity())
                .setTitle("Rosary Intentions")
                .setMessage("Choose how you would like to offer your intentions.")
                .setView(scrollView)
                .setNeutralButton("Clear all", (dialog, which) -> {
                    singleIntention = "";
                    for (int index = 0; index < decadeIntentions.length; index++) {
                        decadeIntentions[index] = "";
                    }
                    saveIntentions();
                    updateStep();
                })
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    singleIntentionMode = modeSelector.getCheckedRadioButtonId()
                            == singleModeButton.getId();
                    singleIntention = singleIntentionInput.getText().toString().trim();
                    for (int index = 0; index < intentionInputs.length; index++) {
                        decadeIntentions[index] =
                                intentionInputs[index].getText().toString().trim();
                    }
                    saveIntentions();
                    updateStep();
                })
                .create();
        intentionDialog.show();
        if (intentionDialog.getWindow() != null) {
            intentionDialog.getWindow().setBackgroundDrawableResource(
                    R.drawable.intention_dialog_background
            );
        }
        TextView title = intentionDialog.findViewById(androidx.appcompat.R.id.alertTitle);
        if (title != null) {
            title.setTextColor(ContextCompat.getColor(rootView.getContext(), R.color.primary));
        }
        TextView message = intentionDialog.findViewById(android.R.id.message);
        if (message != null) {
            message.setTextColor(ContextCompat.getColor(rootView.getContext(), R.color.text_secondary));
        }
        int gold = ContextCompat.getColor(rootView.getContext(), R.color.primary_light);
        intentionDialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(gold);
        intentionDialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(gold);
        intentionDialog.getButton(AlertDialog.BUTTON_NEUTRAL).setTextColor(
                ContextCompat.getColor(rootView.getContext(), R.color.text_secondary)
        );
    }

    private void styleIntentionModeButton(RadioButton button) {
        button.setTextColor(ContextCompat.getColor(rootView.getContext(), R.color.text_primary));
        button.setButtonTintList(ColorStateList.valueOf(
                ContextCompat.getColor(rootView.getContext(), R.color.primary)
        ));
        button.setPadding(dp(4), dp(8), dp(4), dp(8));
    }

    private void styleIntentionInput(EditText input) {
        input.setTextColor(ContextCompat.getColor(rootView.getContext(), R.color.text_primary));
        input.setHintTextColor(ContextCompat.getColor(rootView.getContext(), R.color.text_secondary));
        input.setBackgroundResource(R.drawable.count_input);
        input.setPadding(dp(14), dp(10), dp(14), dp(10));
    }

    private void saveIntentions() {
        SharedPreferences.Editor editor = rootView.getContext()
                .getSharedPreferences(INTENTIONS_PREFS_NAME, Context.MODE_PRIVATE)
                .edit();
        editor.putBoolean(KEY_SINGLE_INTENTION_MODE, singleIntentionMode);
        editor.putString(KEY_SINGLE_INTENTION, singleIntention);
        for (int index = 0; index < decadeIntentions.length; index++) {
            editor.putString("decade_" + index, decadeIntentions[index]);
        }
        editor.apply();
    }








    private void setupDaySelector(){
        Calendar calendar =
                Calendar.getInstance();



        selectedDayIndex =
                calendar.get(Calendar.DAY_OF_WEEK) - 1;



        dayFilterContainer.removeAllViews();
        dayFilterButtons.clear();
        for (int index = 0; index < rosaryDays.length; index++) {
            final int dayIndex = index;
            TextView dayButton = new TextView(rootView.getContext());
            dayButton.setGravity(android.view.Gravity.CENTER);
            dayButton.setMinWidth(dp(48));
            dayButton.setMinHeight(dp(48));
            dayButton.setPadding(dp(10), 0, dp(10), 0);
            dayButton.setBackgroundResource(R.drawable.day_filter_chip);
            dayButton.setText(rosaryDayLabels[index]);
            dayButton.setTextSize(14);
            dayButton.setTypeface(dayButton.getTypeface(), android.graphics.Typeface.BOLD);
            dayButton.setOnClickListener(view -> {
                if (selectedDayIndex != dayIndex) {
                    selectedDayIndex = dayIndex;
                    currentStep = 0;
                    updateDayFilterButtons();
                    updateDayMystery();
                    updateStep();
                }
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    dp(48)
            );
            if (index > 0) {
                params.leftMargin = dp(6);
            }
            dayFilterContainer.addView(dayButton, params);
            dayFilterButtons.add(dayButton);
        }
        updateDayFilterButtons();
        dayFilterScrollView.post(() -> dayFilterScrollView.smoothScrollTo(
                dayFilterButtons.get(selectedDayIndex).getLeft(),
                0
        ));
    }

    private void updateDayFilterButtons() {
        for (int index = 0; index < dayFilterButtons.size(); index++) {
            TextView button = dayFilterButtons.get(index);
            boolean selected = index == selectedDayIndex;
            button.setSelected(selected);
            button.setTextColor(ContextCompat.getColor(
                    rootView.getContext(),
                    selected ? R.color.primary_light : R.color.text_secondary
            ));
            button.setContentDescription(
                    rosaryDays[index] + (selected ? ", selected" : "")
            );
        }
    }

    private int dp(int value) {
        return Math.round(value * rootView.getResources().getDisplayMetrics().density);
    }








    private void setupButtons(){



        Button prevButton =
                rootView.findViewById(
                        R.id.prevButton
                );



        Button nextButton =
                rootView.findViewById(
                        R.id.nextButton
                );



        Button resetButton =
                rootView.findViewById(
                        R.id.resetButton
                );

        prevButton.setContentDescription("Go to the previous Rosary step");
        nextButton.setContentDescription("Go to the next Rosary step");
        resetButton.setContentDescription("Return to the first Rosary step");


        Button audioSettingsButton =
                rootView.findViewById(
                        R.id.audioSettingsButton
                );





        prevButton.setOnClickListener(v -> {


            if(currentStep > 0){


                currentStep--;


                updateStep();


            }


        });





        nextButton.setOnClickListener(v -> {


            if(currentStep < RosaryData.STEPS.length - 1){


                currentStep++;


                updateStep();


            }


        });






        resetButton.setOnClickListener(v -> {


            currentStep = 0;


            updateStep();


        });
        audioSettingsButton.setOnClickListener(v -> {
            fragment.getParentFragmentManager()
                    .beginTransaction()
                    .replace(
                            R.id.mainContainer,
                            new AudioSettingsFragment()
                    )
                    .addToBackStack(null)
                    .commit();
        });



    }
    private void setupAudioControls(){
        SharedPreferences prefs = rootView.getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean audioEnabled = prefs.getBoolean(KEY_AUDIO_ENABLED, false);
        
        if(audioEnabled){
            audioControlsLayout.setVisibility(View.VISIBLE);
        } else {
            audioControlsLayout.setVisibility(View.GONE);
        }
        
        playPauseButton.setOnClickListener(v -> {
            if(isPlaying){
                pauseAudio();
            } else {
                playAudio();
            }
        });
    }
    
    private void playAudio(){
        SharedPreferences prefs = rootView.getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String folderUriString = prefs.getString(KEY_FOLDER_URI, null);
        
        if(folderUriString == null){
            return;
        }
        
        try{
            Uri folderUri = Uri.parse(folderUriString);
            String audioFileName = getAudioFileNameForStep(currentStep);
            
            if(audioFileName != null){
                DocumentFile pickedDir = DocumentFile.fromTreeUri(rootView.getContext(), folderUri);
                
                if(pickedDir != null && pickedDir.isDirectory()) {
                    DocumentFile audioFile = pickedDir.findFile(audioFileName);
                    
                    if(audioFile != null && audioFile.exists()) {
                        Uri audioUri = audioFile.getUri();
                        
                        if(mediaPlayer == null){
                            mediaPlayer = new MediaPlayer();
                        }
                        
                        mediaPlayer.reset();
                        mediaPlayer.setDataSource(rootView.getContext(), audioUri);
                        mediaPlayer.prepare();
                        mediaPlayer.start();
                        
                        isPlaying = true;
                        playPauseButton.setText("Pause");
                        
                        mediaPlayer.setOnCompletionListener(mp -> {
                            isPlaying = false;
                            playPauseButton.setText("Play");
                        });
                    }
                }
            }
        } catch(Exception e){
            e.printStackTrace();
        }
    }
    
    private void pauseAudio(){
        if(mediaPlayer != null && mediaPlayer.isPlaying()){
            mediaPlayer.pause();
        }
        isPlaying = false;
        playPauseButton.setText("Play");
    }
    
    private String getAudioFileNameForStep(int step){
        String[] audioFileNames = {
            "sign_of_cross.mp3",
            "apostles_creed.mp3",
            "our_father.mp3",
            "hail_mary.mp3",
            "glory_be.mp3",
            "mystery_1.mp3",
            "our_father.mp3",
            "hail_mary.mp3",
            "glory_be.mp3",
            "fatima.mp3",
            "mystery_2.mp3",
            "our_father.mp3",
            "hail_mary.mp3",
            "glory_be.mp3",
            "fatima.mp3",
            "mystery_3.mp3",
            "our_father.mp3",
            "hail_mary.mp3",
            "glory_be.mp3",
            "fatima.mp3",
            "mystery_4.mp3",
            "our_father.mp3",
            "hail_mary.mp3",
            "glory_be.mp3",
            "fatima.mp3",
            "mystery_5.mp3",
            "our_father.mp3",
            "hail_mary.mp3",
            "glory_be.mp3",
            "fatima.mp3",
            "hail_holy_queen.mp3"
        };
        
        if(step >= 0 && step < audioFileNames.length){
            return audioFileNames[step];
        }
        return null;
    }








    private void updateDayMystery(){



        mysteryTitle.setText(
                RosaryData.MYSTERY_DAYS[selectedDayIndex][0]
        );



        mysteryDescription.setText(
                RosaryData.MYSTERY_DAYS[selectedDayIndex][1]
        );



    }








    private void updateStep(){



        if(currentStep < 0 ||
                currentStep >= RosaryData.STEPS.length){

            currentStep = 0;

        }




        stepTitle.setText(
                "STEP " + (currentStep + 1) + " OF " + RosaryData.STEPS.length
        );
        rootView.findViewById(R.id.prevButton)
                .setEnabled(currentStep > 0);
        rootView.findViewById(R.id.nextButton)
                .setEnabled(currentStep < RosaryData.STEPS.length - 1);



        prayerText.setText(
                RosaryData.STEPS[currentStep]
        );



        String content =
                RosaryData.PRAYER_CONTENTS[currentStep];



        mysteryImage.setVisibility(
                View.GONE
        );
        decadeIntention.setVisibility(View.GONE);

        int decadeIndex = getDecadeIndexForStep(currentStep);
        if (decadeIndex >= 0) {
            String intention = singleIntentionMode
                    ? singleIntention
                    : decadeIntentions[decadeIndex];
            if (!intention.isEmpty()) {
                String label = "PRAYING FOR\n";
                SpannableString displayText = new SpannableString(label + intention);
                displayText.setSpan(
                        new StyleSpan(android.graphics.Typeface.BOLD),
                        0,
                        label.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );
                displayText.setSpan(
                        new RelativeSizeSpan(0.78f),
                        0,
                        label.length() - 1,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );
                displayText.setSpan(
                        new ForegroundColorSpan(ContextCompat.getColor(
                                rootView.getContext(),
                                R.color.primary
                        )),
                        0,
                        label.length() - 1,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );
                decadeIntention.setText(displayText);
                decadeIntention.setVisibility(View.VISIBLE);
            }
        }



        if(content.isEmpty()){


            int mysteryIndex =
                    getMysteryIndexForStep(
                            currentStep
                    );



            String[][] mysteries =
                    getCurrentMysterySet();



            if(mysteryIndex >= 0 &&
                    mysteryIndex < mysteries.length){



                prayerText.setText(
                        mysteries[mysteryIndex][0]
                );



                prayerContent.setText(
                        mysteries[mysteryIndex][1]
                );

                setImageResource(
                        mysteries[mysteryIndex][2]
                );


            }



        }
        else {



            prayerContent.setText(
                    content
            );


        }



    }

    private int getDecadeIndexForStep(int step) {
        if (step < 5 || step > 29) {
            return -1;
        }
        return (step - 5) / 5;
    }









    private int getMysteryIndexForStep(
            int step
    ){


        switch(step){


            case 5:
                return 0;


            case 10:
                return 1;


            case 15:
                return 2;


            case 20:
                return 3;


            case 25:
                return 4;



            default:

                return -1;


        }


    }









    private String[][] getCurrentMysterySet(){



        String type =
                RosaryData.MYSTERY_DAYS[selectedDayIndex][0];



        switch(type){



            case "Joyful Mysteries":

                return RosaryData.JOYFUL_MYSTERIES;




            case "Sorrowful Mysteries":

                return RosaryData.SORROWFUL_MYSTERIES;




            case "Glorious Mysteries":

                return RosaryData.GLORIOUS_MYSTERIES;




            case "Luminous Mysteries":

                return RosaryData.LUMINOUS_MYSTERIES;




            default:

                return RosaryData.JOYFUL_MYSTERIES;


        }


    }









    private void setImageResource(
            String imageName
    ){



        mysteryImage.setVisibility(
                View.VISIBLE
        );
        mysteryImage.setContentDescription(
                mysteryTitle.getText().toString() + " artwork"
        );



        int resourceId =
                rootView.getResources()
                        .getIdentifier(
                                imageName,
                                "drawable",
                                rootView.getContext()
                                        .getPackageName()
                        );




        if(resourceId != 0){


            mysteryImage.setImageResource(
                    resourceId
            );


        }
        else{


            mysteryImage.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );


        }



    }



}
