package com.openlycatholic.app.missal;


import android.text.NoCopySpan;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;


import com.openlycatholic.app.R;


import org.json.JSONObject;

import java.io.IOException;



public class MissalManager {

    private static final String TAG = "MissalManager";

    private final View rootView;
    private volatile boolean active = true;
    private WebView readingsWebView;
    private int httpErrorCode;


    private TextView dailyReadingsTitle;


    private TextView firstReadingTitle;
    private TextView firstReadingContent;


    private TextView psalmTitle;
    private TextView psalmContent;


    private TextView secondReadingTitle;
    private TextView secondReadingContent;


    private TextView alleluiaTitle;
    private TextView alleluiaContent;


    private TextView gospelTitle;
    private TextView gospelContent;





    public MissalManager(View rootView){

        this.rootView = rootView;

    }







    public void initialize(){


        dailyReadingsTitle =
                rootView.findViewById(
                        R.id.dailyReadingsTitle
                );


        firstReadingTitle =
                rootView.findViewById(
                        R.id.firstReadingTitle
                );


        firstReadingContent =
                rootView.findViewById(
                        R.id.firstReadingContent
                );


        psalmTitle =
                rootView.findViewById(
                        R.id.psalmTitle
                );


        psalmContent =
                rootView.findViewById(
                        R.id.psalmContent
                );


        secondReadingTitle =
                rootView.findViewById(
                        R.id.secondReadingTitle
                );


        secondReadingContent =
                rootView.findViewById(
                        R.id.secondReadingContent
                );


        alleluiaTitle =
                rootView.findViewById(
                        R.id.alleluiaTitle
                );


        alleluiaContent =
                rootView.findViewById(
                        R.id.alleluiaContent
                );


        gospelTitle =
                rootView.findViewById(
                        R.id.gospelTitle
                );


        gospelContent =
                rootView.findViewById(
                        R.id.gospelContent
                );



        hideReadingSections();
        dailyReadingsTitle.setText("Loading today's readings from USCCB...");
        loadLiveReadings();

    }

    private void hideReadingSections() {
        firstReadingTitle.setVisibility(View.GONE);
        firstReadingContent.setVisibility(View.GONE);
        psalmTitle.setVisibility(View.GONE);
        psalmContent.setVisibility(View.GONE);
        secondReadingTitle.setVisibility(View.GONE);
        secondReadingContent.setVisibility(View.GONE);
        alleluiaTitle.setVisibility(View.GONE);
        alleluiaContent.setVisibility(View.GONE);
        gospelTitle.setVisibility(View.GONE);
        gospelContent.setVisibility(View.GONE);
    }

    private void displayReadings(
            JSONObject mass
    )
    throws Exception {


        displayReading(
                mass,
                "first_reading",
                firstReadingTitle,
                firstReadingContent,
                "First Reading"
        );


        displayReading(
                mass,
                "psalm",
                psalmTitle,
                psalmContent,
                "Responsorial Psalm",
                true
        );


        displayReading(
                mass,
                "second_reading",
                secondReadingTitle,
                secondReadingContent,
                "Second Reading"
        );


        displayReading(
                mass,
                "alleluia",
                alleluiaTitle,
                alleluiaContent,
                "Alleluia",
                true
        );


        displayReading(
                mass,
                "gospel",
                gospelTitle,
                gospelContent,
                "Gospel"
        );


    }

    private void loadLiveReadings() {
        readingsWebView = rootView.findViewById(R.id.usccbReadingsWebView);
        WebSettings settings = readingsWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        readingsWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedHttpError(
                    WebView view,
                    WebResourceRequest request,
                    WebResourceResponse errorResponse
            ) {
                if (request.isForMainFrame()) {
                    httpErrorCode = errorResponse.getStatusCode();
                }
            }

            @Override
            public void onReceivedError(
                    WebView view,
                    WebResourceRequest request,
                    WebResourceError error
            ) {
                if (request.isForMainFrame()) {
                    showReadingsError("Network error");
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (!active) {
                    return;
                }
                if (httpErrorCode >= 400) {
                    showReadingsError("USCCB returned HTTP " + httpErrorCode);
                    return;
                }
                view.evaluateJavascript(
                        "(function(){"
                                + "var sections=Array.from(document.querySelectorAll("
                                + "'main .content-header')).map(function(header){"
                                + "var heading=header.querySelector('h2,h3,h4');"
                                + "var address=header.querySelector('.address');"
                                + "var content=header.nextElementSibling;"
                                + "var text=content?content.innerText.trim():'';"
                                + "return {heading:heading?heading.innerText.trim():'',"
                                + "reference:address?address.innerText.trim():'',"
                                + "text:text};});"
                                + "var title=document.querySelector('main h2');"
                                + "return JSON.stringify({title:title?title.innerText.trim():'Daily Readings',"
                                + "sections:sections});"
                                + "})()",
                        value -> showLiveReadings(value)
                );
            }

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    WebResourceRequest request
            ) {
                String host = request.getUrl().getHost();
                return host == null
                        || !(host.equals("bible.usccb.org") || host.endsWith(".usccb.org"));
            }
        });
        readingsWebView.loadUrl("https://bible.usccb.org/daily-bible-reading");
    }

    private void showLiveReadings(String response) {
        if (!active) {
            return;
        }
        try {
            UsccbReadingsLoader.Readings readings =
                    UsccbReadingsLoader.parse(response);
            dailyReadingsTitle.setText(readings.title);
            displayReadings(readings.mass);
        } catch (IOException | org.json.JSONException | IllegalArgumentException exception) {
            Log.w(TAG, "Unable to parse readings from USCCB.", exception);
            showReadingsError("Could not read USCCB data: " + getErrorMessage(exception));
        } catch (Exception exception) {
            Log.e(TAG, "Unable to display the USCCB readings.", exception);
            showReadingsError("Could not display the readings");
        }
    }

    private String getErrorMessage(Exception exception) {
        String message = exception.getMessage();
        if (message == null || message.trim().isEmpty()) {
            return exception.getClass().getSimpleName();
        }
        return message.replace('\n', ' ').trim();
    }

    private void showReadingsError(String reason) {
        if (active) {
            dailyReadingsTitle.setText("Unable to load readings from USCCB: " + reason);
        }
    }

    public void destroy() {
        active = false;
        if (readingsWebView != null) {
            readingsWebView.stopLoading();
            readingsWebView.setWebViewClient(new WebViewClient());
            readingsWebView.destroy();
            readingsWebView = null;
        }
    }








    private void displayReading(
            JSONObject mass,
            String key,
            TextView title,
            TextView content,
            String label
    )
    throws Exception {


        displayReading(
                mass,
                key,
                title,
                content,
                label,
                false
        );


    }






    private void displayReading(
            JSONObject mass,
            String key,
            TextView title,
            TextView content,
            String label,
            boolean isPsalm
    )
    throws Exception {


        if(mass.has(key)){


            JSONObject reading =
                    mass.getJSONObject(
                            key
                    );


            title.setVisibility(
                    View.VISIBLE
            );


            content.setVisibility(
                    View.VISIBLE
            );


            title.setText(
                    label
            );



            String reference =
                    reading.optString(
                            "reference",
                            ""
                    );


            String text =
                    reading.optString(
                            "text",
                            ""
                    );



            SpannableString formattedText;



            if(isPsalm){


                formattedText =
                        formatPsalmText(
                                reference,
                                text
                        );


            }
            else{


                formattedText =
                        formatReadingText(
                                reference,
                                text
                        );


            }



            content.setText(
                    formattedText
            );


        }
        else{


            title.setVisibility(
                    View.GONE
            );


            content.setVisibility(
                    View.GONE
            );


        }


    }








    private SpannableString formatPsalmText(
            String reference,
            String text
    ){


        String formattedBody =
                formatPsalmBody(
                        text
                );



        String fullText =
                reference
                + "\n\n"
                + formattedBody;



        SpannableString spannable =
                new SpannableString(
                        fullText
                );



        if(!reference.isEmpty()){


            spannable.setSpan(
                    new StyleSpan(
                            android.graphics.Typeface.ITALIC
                    ),
                    0,
                    reference.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );


            spannable.setSpan(
                    new ForegroundColorSpan(
                            rootView.getContext()
                                    .getResources()
                                    .getColor(
                                            R.color.primary
                                    )
                    ),
                    0,
                    reference.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );


        }



        highlightPsalmResponses(
                spannable,
                formattedBody,
                reference.length() + 2
        );



        return spannable;


    }








    private SpannableString formatReadingText(
            String reference,
            String text
    ){


        String formattedBody =
                formatBodyText(
                        text
                );



        String fullText =
                reference
                + "\n\n"
                + formattedBody;



        SpannableString spannable =
                new SpannableString(
                        fullText
                );



        if(!reference.isEmpty()){


            spannable.setSpan(
                    new StyleSpan(
                            android.graphics.Typeface.ITALIC
                    ),
                    0,
                    reference.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );


            spannable.setSpan(
                    new ForegroundColorSpan(
                            rootView.getContext()
                                    .getResources()
                                    .getColor(
                                            R.color.primary
                                    )
                    ),
                    0,
                    reference.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );


        }



        return spannable;


    }
    private String formatPsalmBody(
            String text
    ){


        String formatted =
                text.trim();



        formatted =
                formatted.replace(
                        "R.(",
                        "R. ("
                );



        StringBuilder result =
                new StringBuilder();



        java.util.regex.Pattern pattern =
                java.util.regex.Pattern.compile(
                        "(R\\.\\s*(?:\\([^)]*\\)\\s*)?[^.]+\\.)"
                );



        java.util.regex.Matcher matcher =
                pattern.matcher(
                        formatted
                );



        int lastEnd = 0;

        boolean firstResponse = true;



        while(matcher.find()){


            /*
             * Add the psalm verses before this response.
             * This is what keeps the actual psalm text.
             */
            if(matcher.start() > lastEnd){


                String verse =
                        formatted.substring(
                                lastEnd,
                                matcher.start()
                        )
                        .trim();



                if(!verse.isEmpty()){


                    verse =
                            formatPsalmVerseLines(
                                    verse
                            );


                    result.append(
                            verse
                    );


                    result.append(
                            "\n\n"
                    );


                }


            }



            if(!firstResponse){

                result.append(
                        "\n\n"
                );

            }



            result.append(
                    matcher.group()
                            .trim()
            );



            result.append(
                    "\n\n"
            );



            lastEnd =
                    matcher.end();



            firstResponse = false;


        }





        /*
         * Add anything after the final response.
         */
        if(lastEnd < formatted.length()){


            String verse =
                    formatted.substring(
                            lastEnd
                    )
                    .trim();



            if(!verse.isEmpty()){


                verse =
                        formatPsalmVerseLines(
                                verse
                        );


                result.append(
                        verse
                );


            }


        }



        return result.toString()
                .trim();


    }









    private String formatPsalmVerseLines(
            String verse
    ){


        String formatted =
                verse;



        formatted =
                formatted.replace(
                        ". ",
                        ".\n"
                );



        return formatted;


    }








    private String formatBodyText(
            String text
    ){


        String formatted =
                text;



        formatted =
                formatted.replace(
                        ". ",
                        ".\n\n"
                );


        formatted =
                formatted.replace(
                        "? ",
                        "?\n\n"
                );


        formatted =
                formatted.replace(
                        "! ",
                        "!\n\n"
                );



        return formatted;


    }
    private void highlightPsalmResponses(
            SpannableString spannable,
            String text,
            int offset
    ){


        String[] lines =
                text.split(
                        "\n"
                );



        int currentPos =
                offset;



        for(String line : lines){


            if(line.trim().startsWith("R.")){


                int start =
                        currentPos;



                int end =
                        currentPos
                        + line.length();



                spannable.setSpan(
                        new ForegroundColorSpan(
                                rootView.getContext()
                                        .getResources()
                                        .getColor(
                                                R.color.primary
                                        )
                        ),
                        start,
                        end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );



                spannable.setSpan(
                        new StyleSpan(
                                android.graphics.Typeface.BOLD
                        ),
                        start,
                        end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );


            }



            currentPos +=
                    line.length()
                    + 1;


        }


    }








    private static class NoBreakSpan implements NoCopySpan {


        @Override
        public String toString() {


            return "NoBreakSpan";


        }


    }


}
