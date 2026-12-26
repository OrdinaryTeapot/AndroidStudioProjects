package com.example.android.unscramble.ui.test

import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.getUnscrambledWord
import com.example.unscramble.ui.GameViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Assert.assertNotEquals
import org.junit.Test

class GameViewModelTest {
    private val viewModel = GameViewModel()
    // Тест из практики
    @Test
    fun gameViewModel_CorrectWordGuessed_ScoreUpdatedAndErrorFlagUnset()  {
        var currentGameUiState = viewModel.uiState.value
        val correctPlayerWord = getUnscrambledWord(currentGameUiState.currentScrambledWord)

        viewModel.updateUserGuess(correctPlayerWord)
        viewModel.checkUserGuess()

        currentGameUiState = viewModel.uiState.value
        // Утверждаем, что обновленное разгаданное слово является правильным.
        assertFalse(currentGameUiState.isGuessedWordWrong)
        // Утверждаем, что очки обновились правильно.
        assertEquals(20, currentGameUiState.score)
    }
    // Тесты из контрольного задания
    @Test
    fun gameViewModel_IncorrectGuess_ErrorFlagSet() {
        // Передаём заведомо неверное слово, которого нет в списке
        val incorrectPlayerWord = "and"

        viewModel.updateUserGuess(incorrectPlayerWord)
        viewModel.checkUserGuess()

        val currentGameUiState = viewModel.uiState.value
        // Очки не должны начислиться
        assertEquals(0, currentGameUiState.score)
        // Флаг ошибки должен стать true
        assertTrue(currentGameUiState.isGuessedWordWrong)
    }

    @Test
    fun gameViewModel_Initialization_FirstWordLoaded() {
        val gameUiState = viewModel.uiState.value
        val unScrambledWord = getUnscrambledWord(gameUiState.currentScrambledWord)

        // Слово на экране должно быть перемешано (не равно оригиналу)
        assertNotEquals(unScrambledWord, gameUiState.currentScrambledWord)
        // Номер первого слова равен 1
        assertTrue(gameUiState.currentWordCount == 1)
        // Начальный счёт равен 0
        assertTrue(gameUiState.score == 0)
        // Ошибки при старте нет
        assertFalse(gameUiState.isGuessedWordWrong)
        // Игра ещё не окончена
        assertFalse(gameUiState.isGameOver)
    }

    @Test
    fun gameViewModel_AllWordsGuessed_UiStateUpdatedCorrectly() {
        var expectedScore = 0
        var currentGameUiState = viewModel.uiState.value
        var correctPlayerWord = getUnscrambledWord(currentGameUiState.currentScrambledWord)

        repeat(MAX_NO_OF_WORDS) {
            expectedScore += SCORE_INCREASE
            viewModel.updateUserGuess(correctPlayerWord)
            viewModel.checkUserGuess()

            currentGameUiState = viewModel.uiState.value
            correctPlayerWord = getUnscrambledWord(currentGameUiState.currentScrambledWord)
            // После каждого правильного ответа очки совпадают с ожидаемыми
            assertEquals(expectedScore, currentGameUiState.score)
        }

        // После всех 10 слов счётчик равен максимуму (10)
        assertEquals(MAX_NO_OF_WORDS, currentGameUiState.currentWordCount)
        // Игра должна завершиться (isGameOver == true)
        assertTrue(currentGameUiState.isGameOver)
    }

    @Test
    fun gameViewModel_WordSkipped_ScoreUnchangedAndWordCountIncreased() {
        var currentGameUiState = viewModel.uiState.value
        val correctPlayerWord = getUnscrambledWord(currentGameUiState.currentScrambledWord)

        viewModel.updateUserGuess(correctPlayerWord)
        viewModel.checkUserGuess()
        currentGameUiState = viewModel.uiState.value
        val lastWordCount = currentGameUiState.currentWordCount

        viewModel.skipWord()
        currentGameUiState = viewModel.uiState.value
        // Очки не должны измениться после пропуска
        assertEquals(SCORE_AFTER_FIRST_CORRECT_ANSWER, currentGameUiState.score)
        // Счётчик слов должен увеличиться на 1
        assertEquals(lastWordCount + 1, currentGameUiState.currentWordCount)
    }
    companion object {
        private const val SCORE_AFTER_FIRST_CORRECT_ANSWER = SCORE_INCREASE
    }
}