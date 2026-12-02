package com.openlycatholic.app.examination;

import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.openlycatholic.app.R;

import java.util.ArrayList;

public class ExaminationManager {

    private final View rootView;
    private final Fragment fragment;
    private final ArrayList<ArrayList<ExaminationEntry>> entriesByCategory = new ArrayList<>();
    private final ArrayList<String> selectedSins = new ArrayList<>();

    private TextView progressLabel;
    private TextView progressCount;
    private ProgressBar progressBar;
    private TextView categoryTitle;
    private LinearLayout questionsContainer;
    private Button previousButton;
    private Button nextButton;
    private Button addCustomSinButton;
    private int currentCategory;

    public ExaminationManager(Fragment fragment, View view) {
        this.fragment = fragment;
        this.rootView = view;
    }

    public void initialize() {
        progressLabel = rootView.findViewById(R.id.examinationProgressLabel);
        progressCount = rootView.findViewById(R.id.examinationProgressCount);
        progressBar = rootView.findViewById(R.id.examinationProgressBar);
        categoryTitle = rootView.findViewById(R.id.commandmentTitle);
        questionsContainer = rootView.findViewById(R.id.questionsContainer);
        previousButton = rootView.findViewById(R.id.previousCommandmentButton);
        nextButton = rootView.findViewById(R.id.nextCommandmentButton);
        addCustomSinButton = rootView.findViewById(R.id.addCustomSinButton);

        progressBar.setMax(ExaminationData.categories.length);
        initializeEntries();

        previousButton.setOnClickListener(v -> {
            if (currentCategory > 0) {
                currentCategory--;
                loadCategory();
            }
        });
        nextButton.setOnClickListener(v -> {
            if (currentCategory < ExaminationData.categories.length - 1) {
                currentCategory++;
                loadCategory();
            } else {
                openConfessionGuide();
            }
        });
        addCustomSinButton.setOnClickListener(v -> showCustomSinDialog());

        loadCategory();
    }

    private void initializeEntries() {
        for (String[] categoryQuestions : ExaminationData.questions) {
            ArrayList<ExaminationEntry> categoryEntries = new ArrayList<>();
            for (String sin : categoryQuestions) {
                categoryEntries.add(new ExaminationEntry(sin));
            }
            entriesByCategory.add(categoryEntries);
        }
    }

    private void loadCategory() {
        questionsContainer.removeAllViews();
        categoryTitle.setText(ExaminationData.categories[currentCategory]);
        progressLabel.setText("Section " + (currentCategory + 1));
        progressBar.setProgress(currentCategory + 1);
        previousButton.setEnabled(currentCategory > 0);
        nextButton.setText(currentCategory == ExaminationData.categories.length - 1
                ? "Review Confession Guide"
                : "Next");

        for (ExaminationEntry entry : entriesByCategory.get(currentCategory)) {
            addSinRow(entry);
        }
        updateSelectionCount();
    }

    private void addSinRow(ExaminationEntry entry) {
        LinearLayout row = new LinearLayout(rootView.getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), 0, dp(2), 0);

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rowParams.bottomMargin = dp(2);
        row.setLayoutParams(rowParams);

        CheckBox checkBox = new CheckBox(rootView.getContext());
        checkBox.setText(entry.sin);
        checkBox.setTextColor(rootView.getContext().getColor(R.color.text_primary));
        checkBox.setTextSize(14);
        checkBox.setPadding(dp(4), dp(3), dp(4), dp(3));
        checkBox.setMinHeight(dp(48));
        checkBox.setChecked(entry.selected);

        LinearLayout.LayoutParams checkParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        );
        row.addView(checkBox, checkParams);

        EditText countInput = new EditText(rootView.getContext());
        countInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        countInput.setSingleLine(true);
        countInput.setHint("Count");
        countInput.setTextSize(14);
        countInput.setGravity(Gravity.CENTER);
        countInput.setMinHeight(dp(48));
        countInput.setPadding(dp(4), 0, dp(4), 0);
        countInput.setBackgroundResource(R.drawable.count_input);
        countInput.setContentDescription("Number of times for " + entry.sin);
        countInput.setText(entry.count == null ? "" : entry.count);
        countInput.setVisibility(entry.selected ? View.VISIBLE : View.GONE);
        row.addView(countInput, new LinearLayout.LayoutParams(
                dp(64),
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        View divider = new View(rootView.getContext());
        divider.setBackgroundColor(rootView.getContext().getColor(R.color.divider));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
        );

        LinearLayout wrapper = new LinearLayout(rootView.getContext());
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(row);
        wrapper.addView(divider, dividerParams);
        questionsContainer.addView(wrapper);

        checkBox.setOnCheckedChangeListener((button, checked) -> {
            entry.selected = checked;
            countInput.setVisibility(checked ? View.VISIBLE : View.GONE);
            if (!checked) {
                countInput.clearFocus();
                InputMethodManager inputMethodManager =
                        (InputMethodManager) rootView.getContext()
                                .getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                if (inputMethodManager != null) {
                    inputMethodManager.hideSoftInputFromWindow(countInput.getWindowToken(), 0);
                }
            }
            updateSelectionCount();
        });
        countInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                String value = text.toString().trim();
                entry.count = value.isEmpty() ? null : value;
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        });
    }

    private void updateSelectionCount() {
        int selectedCount = 0;
        for (ArrayList<ExaminationEntry> categoryEntries : entriesByCategory) {
            for (ExaminationEntry entry : categoryEntries) {
                if (entry.selected) {
                    selectedCount++;
                }
            }
        }
        progressCount.setText(selectedCount + " selected");
    }

    private int dp(int value) {
        return Math.round(value * rootView.getResources().getDisplayMetrics().density);
    }

    private void refreshSelectedSins() {
        selectedSins.clear();
        for (ArrayList<ExaminationEntry> categoryEntries : entriesByCategory) {
            for (ExaminationEntry entry : categoryEntries) {
                if (entry.selected) {
                    selectedSins.add(entry.count == null
                            ? entry.sin
                            : entry.sin + " x" + entry.count);
                }
            }
        }
    }

    private void openConfessionGuide() {
        refreshSelectedSins();
        ConfessionGuideFragment guide =
                ConfessionGuideFragment.newInstance(selectedSins);

        fragment.requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.mainContainer, guide)
                .addToBackStack(null)
                .commit();
    }

    private void showCustomSinDialog() {
        EditText input = new EditText(fragment.requireActivity());
        input.setHint("Enter your custom sin here...");
        input.setTextColor(rootView.getContext().getColor(R.color.text_primary));
        input.setHintTextColor(rootView.getContext().getColor(R.color.text_secondary));

        new AlertDialog.Builder(fragment.requireActivity())
                .setTitle("Add Custom Sin")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (dialog, which) -> {
                    String sin = input.getText().toString().trim();
                    if (!sin.isEmpty()) {
                        entriesByCategory.get(currentCategory).add(
                                new ExaminationEntry(sin, true)
                        );
                        loadCategory();
                    }
                })
                .show();
    }

    private static class ExaminationEntry {
        private final String sin;
        private boolean selected;
        private String count;

        private ExaminationEntry(String sin) {
            this(sin, false);
        }

        private ExaminationEntry(String sin, boolean selected) {
            this.sin = sin;
            this.selected = selected;
        }
    }
}
