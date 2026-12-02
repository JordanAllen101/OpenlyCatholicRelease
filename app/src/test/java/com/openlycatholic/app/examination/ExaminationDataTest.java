package com.openlycatholic.app.examination;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ExaminationDataTest {

    @Test
    public void promptsAreFirstPersonConfessionStatements() {
        assertEquals(
                "I have deliberately viewed or sought out pornography.",
                ExaminationData.questions[4][4]
        );
        assertEquals("I have masturbated.", ExaminationData.questions[4][5]);
    }

    @Test
    public void fullExaminationCategoriesMatchTheirQuestions() {
        assertEquals(ExaminationData.categories.length, ExaminationData.questions.length);
        for (String[] categoryQuestions : ExaminationData.questions) {
            assertTrue(categoryQuestions.length > 0);
            assertTrue(categoryQuestions.length <= 8);
            assertPromptsAreStatements(categoryQuestions);
        }
        assertPromptsAreStatements(QuickExaminationData.sins);
    }

    @Test
    public void pornographyAndMasturbationRemainSeparatePrompts() {
        assertSeparatePrompts(ExaminationData.questions);
        assertSeparatePrompts(new String[][]{QuickExaminationData.sins});
    }

    @Test
    public void shortExaminationIsConciseEnoughForOneScreen() {
        assertEquals(10, QuickExaminationData.sins.length);
        for (String prompt : QuickExaminationData.sins) {
            assertTrue(prompt.length() <= 70);
        }
    }

    private void assertSeparatePrompts(String[][] categories) {
        int pornographyPrompts = 0;
        int masturbationPrompts = 0;
        for (String[] categoryQuestions : categories) {
            for (String prompt : categoryQuestions) {
                if (prompt.toLowerCase().contains("pornography")) {
                    pornographyPrompts++;
                }
                if (prompt.toLowerCase().contains("masturbat")) {
                    masturbationPrompts++;
                }
            }
        }

        assertEquals(1, pornographyPrompts);
        assertEquals(1, masturbationPrompts);
    }

    private void assertPromptsAreStatements(String[] prompts) {
        for (String prompt : prompts) {
            assertTrue(
                    prompt.startsWith("I have ")
                            || prompt.startsWith("If I am a parent or guardian, I have ")
            );
            assertTrue(prompt.endsWith("."));
            assertTrue(!prompt.endsWith("?"));
        }
    }
}
