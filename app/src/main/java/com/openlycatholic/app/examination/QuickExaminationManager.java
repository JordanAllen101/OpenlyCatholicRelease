package com.openlycatholic.app.examination;


import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;


import androidx.fragment.app.Fragment;


import com.openlycatholic.app.R;


import java.util.ArrayList;



public class QuickExaminationManager {



    private final Fragment fragment;

    private final View rootView;


    private LinearLayout sinsContainer;

    private Button finishButton;

    private Button addCustomSinButton;
    private TextView selectionCountView;

    private ArrayList<String> selectedSins =
            new ArrayList<>();





    public QuickExaminationManager(

            Fragment fragment,

            View view

    ) {


        this.fragment = fragment;

        this.rootView = view;


    }







    public void initialize() {



        sinsContainer =
                rootView.findViewById(

                        R.id.sinsContainer

                );



        finishButton =
                rootView.findViewById(

                        R.id.quickFinishButton

                );



        addCustomSinButton =
                rootView.findViewById(
                        R.id.addQuickCustomSinButton
                );

        selectionCountView = rootView.findViewById(R.id.quickSelectionCount);

        loadSins();
        updateSelectionCount();





        finishButton.setOnClickListener(v -> {



            openConfessionGuide();



        });



        addCustomSinButton.setOnClickListener(v -> {
            showCustomSinDialog();
        });



    }







    private void loadSins() {
        for (String sin : QuickExaminationData.sins) {
            addSinRow(sin, false);
        }
    }

    private int dp(int value) {
        return Math.round(value * rootView.getResources().getDisplayMetrics().density);
    }

    private void addSinRow(String sin, boolean selected) {
        LinearLayout rowLayout = new LinearLayout(rootView.getContext());
        rowLayout.setOrientation(LinearLayout.VERTICAL);
        rowLayout.setBackgroundColor(Color.TRANSPARENT);
        rowLayout.setPadding(dp(2), 0, dp(2), 0);

        LinearLayout itemRow = new LinearLayout(rootView.getContext());
        itemRow.setOrientation(LinearLayout.HORIZONTAL);
        itemRow.setGravity(Gravity.CENTER_VERTICAL);
        rowLayout.addView(itemRow);

        CheckBox box = new CheckBox(rootView.getContext());
        box.setText(sin);
        box.setTextColor(rootView.getContext().getColor(R.color.text_primary));
        box.setTextSize(14);
        box.setPadding(dp(4), dp(3), dp(4), dp(4));
        box.setMinHeight(dp(48));
        box.setChecked(selected);
        itemRow.addView(box, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        EditText countInput = new EditText(rootView.getContext());
        countInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        countInput.setSingleLine(true);
        countInput.setHint("Count");
        countInput.setTextSize(14);
        countInput.setGravity(Gravity.CENTER);
        countInput.setMinHeight(dp(48));
        countInput.setPadding(dp(4), 0, dp(4), 0);
        countInput.setBackgroundResource(R.drawable.count_input);
        countInput.setContentDescription("Number of times for " + sin);
        countInput.setVisibility(selected ? View.VISIBLE : View.GONE);
        itemRow.addView(countInput, new LinearLayout.LayoutParams(
                dp(64),
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        addRowDivider(rowLayout);
        box.setOnCheckedChangeListener((buttonView, isChecked) -> {
            countInput.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            if (!isChecked) {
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
        sinsContainer.addView(rowLayout);
    }








    private void refreshSelectedSins() {
        selectedSins.clear();
        sinsContainer = rootView.findViewById(R.id.sinsContainer);
        for(int i = 0; i < sinsContainer.getChildCount(); i++) {
            View child = sinsContainer.getChildAt(i);
            if (child instanceof LinearLayout) {
                LinearLayout row = (LinearLayout) child;
                CheckBox box = null;
                EditText countInput = null;
                for(int j = 0; j < row.getChildCount(); j++) {
                    View rowChild = row.getChildAt(j);
                    if(rowChild instanceof CheckBox) {
                        box = (CheckBox) rowChild;
                    }
                    if (rowChild instanceof LinearLayout) {
                        LinearLayout itemRow = (LinearLayout) rowChild;
                        for (int k = 0; k < itemRow.getChildCount(); k++) {
                            View item = itemRow.getChildAt(k);
                            if (item instanceof CheckBox) {
                                box = (CheckBox) item;
                            } else if (item instanceof EditText) {
                                countInput = (EditText) item;
                            }
                        }
                    }
                }
                if(box != null && box.isChecked()) {
                    String sin = box.getText().toString();
                    String count = countInput == null
                            ? ""
                            : countInput.getText().toString().trim();
                    String selectedSin = count.isEmpty() ? sin : sin + " x" + count;
                    if (!selectedSins.contains(selectedSin)) {
                        selectedSins.add(selectedSin);
                    }
                }
            }
        }
    }

    private void openConfessionGuide() {
        refreshSelectedSins();

        ConfessionGuideFragment guide =
                ConfessionGuideFragment.newInstance(

                        selectedSins

                );



        fragment.requireActivity()

                .getSupportFragmentManager()

                .beginTransaction()

                .replace(

                        R.id.mainContainer,

                        guide

                )

                .addToBackStack(null)

                .commit();



    }



    private void showCustomSinDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(fragment.requireActivity());
        builder.setTitle("Add Custom Sin");

        final EditText input = new EditText(fragment.requireActivity());
        input.setHint("Enter your custom sin here...");
        input.setTextColor(rootView.getContext().getColor(R.color.text_primary));
        input.setHintTextColor(rootView.getContext().getColor(R.color.text_secondary));
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String customSin = input.getText().toString().trim();
            if (!customSin.isEmpty()) {
                addCustomSin(customSin);
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.cancel();
        });

        builder.show();
    }



    private void addCustomSin(String customSin) {
        if (!selectedSins.contains(customSin)) {
            selectedSins.add(customSin);
        }

        addSinRow(customSin, true);
        updateSelectionCount();
    }

    private void updateSelectionCount() {
        int selectedCount = 0;
        for (int index = 0; index < sinsContainer.getChildCount(); index++) {
            View child = sinsContainer.getChildAt(index);
            if (child instanceof LinearLayout) {
                LinearLayout row = (LinearLayout) child;
                for (int childIndex = 0; childIndex < row.getChildCount(); childIndex++) {
                    View rowChild = row.getChildAt(childIndex);
                    if (rowChild instanceof LinearLayout) {
                        LinearLayout itemRow = (LinearLayout) rowChild;
                        for (int itemIndex = 0; itemIndex < itemRow.getChildCount(); itemIndex++) {
                            View item = itemRow.getChildAt(itemIndex);
                            if (item instanceof CheckBox && ((CheckBox) item).isChecked()) {
                                selectedCount++;
                            }
                        }
                    }
                }
            }
        }
        selectionCountView.setText(selectedCount + (selectedCount == 1
                ? " item selected"
                : " items selected"));
    }

    private void addRowDivider(LinearLayout rowLayout) {
        View divider = new View(rootView.getContext());
        divider.setBackgroundColor(rootView.getContext().getColor(R.color.divider));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
        );
        dividerParams.topMargin = dp(1);
        rowLayout.addView(divider, dividerParams);
    }

}
