package com.llorieb.ultimointento;

import com.llorieb.ultimointento.core.GameEngine;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class RoundRestoreTest {
    private GameEngine roundTrip(GameEngine old, boolean reveal) {
        GameEngine next = new GameEngine(6);
        next.restore(old.getSecretWord(), Collections.singletonList("alternate"),
                old.guessedLetters(), old.getMistakes(), old.isRunning(), reveal);
        assertEquals(old.getMistakes(), next.getMistakes());
        assertEquals(old.isRunning(), next.isRunning());
        assertArrayEquals(old.getVisibleCharacters(), next.getVisibleCharacters());
        return next;
    }

    @Test public void repeatedRestoresKeepKeysAndAliases() {
        GameEngine g = new GameEngine(6);
        g.start("CAÑÓN", Collections.singletonList("alternate"));
        g.guessLetter('O');
        g.guessLetter('N');
        g.guessLetter('X');
        for (int i = 0; i < 10; i++) g = roundTrip(g, false);
        assertTrue(g.containsLetter('O'));
        assertFalse(g.containsLetter('X'));
        assertFalse(g.hasGuessed('Ñ'));
        assertEquals(GameEngine.GuessResult.ALREADY_GUESSED, g.guessLetter('X'));
        assertEquals(GameEngine.GuessResult.WON, g.guessWord("alternate"));
        roundTrip(g, true);
    }

    @Test public void stoppedAndTimedOutBoardsDiffer() {
        GameEngine g = new GameEngine(6);
        g.start("PERÚ", null);
        g.guessLetter('P');
        g.stop();
        g = roundTrip(g, false);
        assertFalse(g.isSolved());
        g.revealAll();
        assertTrue(roundTrip(g, true).isSolved());
    }

    @Test public void fullGuessLossKeepsAllMistakes() {
        GameEngine g = new GameEngine(6);
        g.start("OPORTO", null);
        g.guessWord("LIMA");
        g.revealAll();
        assertEquals(6, roundTrip(g, true).getMistakes());
    }
}
