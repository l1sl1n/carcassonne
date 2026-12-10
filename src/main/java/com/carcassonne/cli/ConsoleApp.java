// Команда сохранения игры
package com.carcassonne.cli;

import com.carcassonne.bot.GreedyBot;
import com.carcassonne.engine.*;
import com.carcassonne.io.GameSerializer;
import com.carcassonne.model.*;

import java.io.File;
import java.util.*;

public class ConsoleApp {
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("tournament")) {
            com.carcassonne.engine.Tournament.run(1000);
            return;
        }
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 42L;
        boolean bot = args.length > 1 && args[1].equals("bot");

        List<Player> players = List.of(new Player("Alice"), new Player("Bob"));
        GameEngine engine = new GameEngine(players, seed);
        GreedyBot greedy = new GreedyBot();
        Scanner sc = new Scanner(System.in);
        new File("saves").mkdirs();

        while (!engine.isOver()) {
            Tile cur = engine.currentTile();
            System.out.println("\n=== Turn " + engine.state().turn() + " ===");
            System.out.println("Tile id=" + cur.id() +
                    " N=" + cur.side(Direction.NORTH) +
                    " E=" + cur.side(Direction.EAST) +
                    " S=" + cur.side(Direction.SOUTH) +
                    " W=" + cur.side(Direction.WEST) +
                    (cur.hasMonastery() ? " [MONASTERY]" : ""));
            Set<Position> vp = engine.validPlacements();
            System.out.println("Valid placements: " + vp);
            System.out.println("Scores: " + scoreLine(engine));

            if (vp.isEmpty()) {
                System.out.println("No valid placements — discarding tile.");
                engine.discardCurrentTile();
                engine.drainEvents().forEach(e -> System.out.println("  * " + e.message()));
                continue;
            }

            Move move;
            if (bot) {
                move = greedy.chooseMove(engine);
                System.out.println("Bot plays: " + move);
            } else {
                System.out.print("Enter: x y rot [Type Direction] or 'save': ");
                String line = sc.nextLine().trim();
                if (line.equals("save")) {
                    GameSerializer.save(engine, new File("saves/game.json"));
                    System.out.println("Saved to saves/game.json");
                    continue;
                }
                move = parseMove(line);
            }
            if (move == null) continue;

            try {
                engine.playMove(move);
                engine.drainEvents().forEach(e -> System.out.println("  * " + e.message()));
            } catch (IllegalArgumentException ex) {
                System.out.println("Invalid move: " + ex.getMessage());
            }
        }
        System.out.println("\n=== GAME OVER ===");
        System.out.println(scoreLine(engine));
        GameSerializer.save(engine, new File("saves/final.json"));
    }

    private static Move parseMove(String line) {
        String[] p = line.split("\\s+");
        try {
            Position pos = new Position(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
            int rot = Integer.parseInt(p[2]);
            if (p.length == 3) return Move.simple(pos, rot);
            FeatureType ft = FeatureType.valueOf(p[3].toUpperCase());
            Direction dir = p.length > 4 ? Direction.valueOf(p[4].toUpperCase()) : null;
            return new Move(pos, rot, ft, dir);
        } catch (Exception e) {
            System.out.println("Cannot parse: " + line);
            return null;
        }
    }

    private static String scoreLine(GameEngine e) {
        StringBuilder sb = new StringBuilder();
        for (Player p : e.state().players()) sb.append(p.name()).append("=").append(p.score()).append("  ");
        return sb.toString();
    }
}