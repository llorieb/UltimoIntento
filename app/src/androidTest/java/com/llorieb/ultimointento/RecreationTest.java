package com.llorieb.ultimointento;

import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class RecreationTest {
    private static String text(MainActivity a, int id) {
        return ((TextView) a.findViewById(id)).getText().toString();
    }

    @Test public void runningRoundAndPausedDraftSurviveRepeatedRecreation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            String[] paused = new String[1];
            scenario.onActivity(a -> {
                a.findViewById(R.id.startButton).performClick();
                ViewGroup keys = a.findViewById(R.id.keyboardGrid);
                keys.getChildAt(0).performClick();
            });
            scenario.recreate();
            scenario.onActivity(a -> {
                assertTrue(a.findViewById(R.id.stopButton).isEnabled());
                ViewGroup keys = a.findViewById(R.id.keyboardGrid);
                assertFalse(keys.getChildAt(0).isEnabled());
                assertTrue(keys.getChildAt(1).isEnabled());
                a.findViewById(R.id.guessButton).performClick();
                EditText input = a.findViewById(R.id.guessOverlayInput);
                input.setText("ZZZZZZZZZZ");
                input.setSelection(3);
                paused[0] = text(a, R.id.timeValue);
            });
            scenario.recreate();
            scenario.recreate();
            String[] result = new String[2];
            scenario.onActivity(a -> {
                assertTrue(a.findViewById(R.id.guessOverlay).isShown());
                assertEquals(paused[0], text(a, R.id.timeValue));
                assertEquals("ZZZZZZZZZZ", text(a, R.id.guessOverlayInput));
                assertEquals(3, ((EditText) a.findViewById(R.id.guessOverlayInput)).getSelectionStart());
                a.findViewById(R.id.guessConfirmButton).performClick();
                result[0] = text(a, R.id.resultWord);
                result[1] = text(a, R.id.resultTitle);
                assertFalse(result[0].isEmpty());
            });
            scenario.recreate();
            scenario.onActivity(a -> {
                assertTrue(a.findViewById(R.id.resultOverlay).isShown());
                assertEquals(result[0], text(a, R.id.resultWord));
                assertEquals(result[1], text(a, R.id.resultTitle));
                a.findViewById(R.id.resultCloseButton).performClick();
            });
            scenario.recreate();
            scenario.onActivity(a -> {
                assertFalse(a.findViewById(R.id.resultOverlay).isShown());
                assertTrue(a.findViewById(R.id.startButton).isEnabled());
            });
        }
    }

    @Test public void pendingPreferencesAreNotDiscarded() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(a -> {
                a.findViewById(R.id.preferencesButton).performClick();
                a.findViewById(R.id.categoryCities).performClick();
                a.findViewById(R.id.time45).performClick();
            });
            scenario.recreate();
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a -> {
                RadioGroup category = a.findViewById(R.id.categoryGroup);
                RadioGroup time = a.findViewById(R.id.timeGroup);
                assertEquals(R.id.categoryCities, category.getCheckedRadioButtonId());
                assertEquals(R.id.time45, time.getCheckedRadioButtonId());
            });
        }
    }
}
