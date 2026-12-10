package com.carcassonne.engine;

import com.carcassonne.bot.Bot;
import com.carcassonne.bot.GreedyBot;
import com.carcassonne.model.Player;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Tournament {
    public static void run(int games) {
        System.out.println("Запуск турнира на " + games + " партий (в параллельных потоках)...");
        long start = System.currentTimeMillis();

        // ТУТ ИСПОЛЬЗУЕТСЯ ПАРАЛЛЕЛЬНОСТЬ (parallel) И STREAM API
        long botWins = IntStream.range(0, games)
                .parallel()
                .mapToObj(Tournament::playSingleGame)
                .filter(score -> score[0] > score[1])
                .count();

        long time = System.currentTimeMillis() - start;

        System.out.println("=== РЕЗУЛЬТАТЫ ТУРНИРА ===");
        System.out.println("Побед Жадного бота (Player 0): " + botWins);
        System.out.println("Побед Случайного бота (Player 1): " + (games - botWins));
        System.out.println("Время выполнения: " + time + " мс.");
    }

    private static int[] playSingleGame(long seed) {
        GameEngine engine = new GameEngine(List.of(new Player("Bot"), new Player("Random")), seed);
        Bot bot = new GreedyBot();

        while (!engine.isOver()) {
            if (engine.validPlacements().isEmpty()) {
                engine.discardCurrentTile();
                continue;
            }
            if (engine.state().currentPlayer() == 0) {
                Move m = bot.chooseMove(engine);
                if (m != null) engine.playMove(m); else engine.discardCurrentTile();
            } else {
                // "Случайный" бот просто ставит в первую попавшуюся валидную позицию
                Move m = Move.simple(engine.validPlacements().iterator().next(), 0);
                engine.playMove(m);
            }
        }
        return new int[]{engine.state().players().get(0).score(), engine.state().players().get(1).score()};
    }
}