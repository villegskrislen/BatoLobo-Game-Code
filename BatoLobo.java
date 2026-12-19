import java.util.*;

public class BatoLobo {
    static final Random R = new Random();
    static final Scanner in = new Scanner(System.in);
    static final String[] NAME = {"Water", "Oil", "Cornstarch", "Slime", "Muddy Water", "Glue"};
    static final int[] PRICE = {10, 30, 15, 40, 20, 50};
    static final String[] INFO = {"damage only", "slippery floor", "blocks vision", "sticky floor", "mud + slippery floor", "cannot move"};
    static final String[] PART = {"HEAD", "SHOULDER", "LEG"}, LANE = {"LEFT", "CENTER", "RIGHT"};
    static final int[] DMG = {20, 15, 10}, GOLD = {20, 10, 5};
    static final int MAX_BALLOONS = 5, MAX_LEVEL = 5;

    static class Player {
        String name; boolean human;
        int hp = 100, gold = 10, lane = 1;
        int[] bag = {3, 0, 0, 0, 0, 0};
        int oil, mud, slime, glue, blind;
        Player(String name, boolean human) { this.name = name; this.human = human; }
        int total() { int t = 0; for (int b : bag) t += b; return t; }
    }

    // ---------- helpers ----------
    static void line(String s) { System.out.println(s); }
    static String ask(String q) {
        System.out.print(q);
        if (!in.hasNextLine()) System.exit(0);
        return in.nextLine().trim();
    }
    static int num(String q, int lo, int hi) {
        while (true) {
            try { int v = Integer.parseInt(ask(q)); if (v >= lo && v <= hi) return v; } catch (NumberFormatException e) { }
            line("  Please type a number from " + lo + " to " + hi + ".");
        }
    }
    static void clear() {
        if (System.getProperty("os.name").startsWith("Windows") && System.console() != null) {
            try { new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor(); return; } catch (Exception e) { }
        }
        line("\n".repeat(40));
    }
    static void title(String t) {
        String edge = "+" + "-".repeat(46) + "+";
        int left = (46 - t.length()) / 2;
        line(edge + "\n|" + " ".repeat(left) + t + " ".repeat(46 - left - t.length()) + "|\n" + edge);
    }
    static String bar(int hp) { int n = (hp + 9) / 10; return "[" + "#".repeat(n) + ".".repeat(10 - n) + "] " + hp + "/100"; }
    static String status(Player p) {
        return (p.glue > 0 ? "[GLUED] " : "") + (p.slime > 0 ? "[SLIME] " : "") + (p.oil > 0 ? "[OIL] " : "")
             + (p.mud > 0 ? "[MUD] " : "") + (p.blind > 0 ? "[CORNSTARCH] " : "");
    }

    // ---------- menu ----------
    public static void main(String[] args) {
        while (true) {
            clear(); title("B A T O L O B O");
            line("\n  [1] Player vs Player\n  [2] Player vs CPU\n  [3] How to play\n  [0] Quit");
            int mode = num("\n  Choose > ", 0, 3);
            if (mode == 0) return;
            if (mode == 3) { howTo(); continue; }
            String n1 = ask("  Player 1 name: "), n2 = mode == 1 ? ask("  Player 2 name: ") : "CPU";
            if (n1.isEmpty()) n1 = "Player 1";
            if (n2.isEmpty()) n2 = "Player 2";
            if (n1.equalsIgnoreCase(n2)) n2 = n2 + " (2)";
            int unlocked = 1;
            while (true) {
                clear(); title("LEVELS");
                for (int i = 1; i <= MAX_LEVEL; i++) line("  [" + i + "] Level " + i + " - " + i * 5 + " m" + (i > unlocked ? "  (locked)" : ""));
                int lvl = num("\n  Pick a level (0 = back) > ", 0, unlocked);
                if (lvl == 0) break;
                boolean won = play(new Player(n1, true), new Player(n2, mode == 1), lvl);
                if (won && lvl == unlocked && unlocked < MAX_LEVEL) unlocked++;
                ask("  (press ENTER to continue) ");
            }
        }
    }
    static void howTo() {
        clear(); title("HOW TO PLAY");
        line("  - Answer a math problem. Fastest correct answer throws first.");
        line("  - Start: 100 HP, 3 water balloons (max 5), 10 gold.");
        line("  - You get 10 gold at the start of every turn.");
        line("  - HEAD 20 damage (+20 gold), SHOULDER 15 (+10), LEG 10 (+5).");
        line("  - Dodge by changing lane. Catch a balloon to earn 20 gold.");
        line("  - Farther levels make it easier to miss.");
        ask("\n  (press ENTER to go back) ");
    }

    // ---------- one level; true if a human won ----------
    static boolean play(Player a, Player b, int lvl) {
        Player atk = mathDuel(a, b);
        while (true) {
            Player def = atk == a ? b : a;
            turn(atk, def, lvl);
            if (def.hp == 0) break;
            atk = def;
        }
        line("\n  *** " + atk.name + " WINS! ***");
        if (!atk.human) { line("  ROUND LOST. Repeat the level to move on."); return false; }
        line("  LEVEL " + lvl + " COMPLETE!  " + "*".repeat(atk.hp >= 60 ? 3 : atk.hp >= 30 ? 2 : 1));
        return true;
    }

    static Player mathDuel(Player a, Player b) {
        Player[] p = {a, b};
        while (true) {
            double[] time = new double[2]; boolean[] ok = new boolean[2];
            for (int i = 0; i < 2; i++) {
                if (p[i].human) {
                    clear(); title("MATH FACE-OFF");
                    int x = 10 + R.nextInt(20), y = 1 + R.nextInt(9);
                    boolean plus = R.nextBoolean();
                    ask("  " + p[i].name + ", press ENTER to see your problem: ");
                    long t0 = System.nanoTime();
                    String r = ask("\n  " + x + (plus ? " + " : " - ") + y + " = ");
                    time[i] = (System.nanoTime() - t0) / 1e9;
                    ok[i] = r.equals("" + (plus ? x + y : x - y));
                } else { time[i] = 2 + R.nextDouble() * 3; ok[i] = R.nextInt(100) < 80; }
            }
            clear(); title("RESULT");
            for (int i = 0; i < 2; i++) line("  " + p[i].name + ": " + (ok[i] ? "correct" : "wrong") + String.format(" (%.1f s)", time[i]));
            if (!ok[0] && !ok[1]) { ask("\n  No correct answer. Press ENTER for a new problem. "); continue; }
            Player w = ok[0] && (!ok[1] || time[0] <= time[1]) ? a : b;
            ask("\n  " + w.name + " throws first! (press ENTER) ");
            return w;
        }
    }

    static void panel(Player p, boolean hidden) {
        line("\n  " + p.name);
        if (hidden) { line("    ??? (you cannot see through the cornstarch)"); return; }
        line("    HP    " + bar(p.hp));
        line("    Gold  " + p.gold + "    Balloons " + p.total() + "/" + MAX_BALLOONS);
        line("    Lane  " + LANE[p.lane] + "  " + status(p));
    }

    // ---------- one turn ----------
    static void turn(Player me, Player foe, int lvl) {
        if (me.human && foe.human) { clear(); ask("  Pass the computer to " + me.name + ", then press ENTER. "); }
        me.gold += 10;
        clear(); title("Level " + lvl + "  -  Distance " + lvl * 5 + " m");
        panel(me, false); panel(foe, me.human && me.blind > 0);
        line("");
        int type, part, lane;
        if (me.human) {
            while (true) {
                if (me.total() == 0) { line("  Out of balloons! You must buy one."); shop(me); }
                else if (num("  [1] THROW   [2] SHOP > ", 1, 2) == 1) break;
                else shop(me);
            }
            for (int i = 0; i < NAME.length; i++) if (me.bag[i] > 0) line("  [" + (i + 1) + "] " + NAME[i] + " x" + me.bag[i] + " (" + INFO[i] + ")");
            do type = num("  Balloon > ", 1, 6) - 1; while (me.bag[type] == 0);
            line("\n  Aim:  [1] HEAD (hard)  [2] SHOULDER  [3] LEG (easy)");
            part = num("  > ", 1, 3) - 1;
            line("  Lane: [1] LEFT  [2] CENTER  [3] RIGHT");
            lane = num("  > ", 1, 3) - 1;
        } else {
            botShop(me);
            do type = R.nextInt(6); while (me.bag[type] == 0);
            part = R.nextInt(3);
            lane = me.blind == 0 && (foe.glue > 0 || foe.slime > 0) ? foe.lane : R.nextInt(3);
        }
        me.bag[type]--;

        int move = -1; boolean tryCatch = false;
        if (foe.human) {
            clear();
            if (me.human) { ask("  Pass the computer to " + foe.name + ", then press ENTER. "); clear(); }
            title("INCOMING BALLOON!");
            line("  You stand " + LANE[foe.lane] + ". " + status(foe));
            line("\n  Move to [1] LEFT  [2] CENTER  [3] RIGHT  (ENTER = stay)");
            line("  Add C to try a catch, e.g. 2C (if it fails, you get hit)");
            String r = ask("  > ").toUpperCase();
            while (!r.matches("[123]?\\s*C?")) r = ask("  Type 1, 2 or 3, with or without C > ").toUpperCase();
            tryCatch = r.endsWith("C");
            if (!r.isEmpty() && Character.isDigit(r.charAt(0))) move = r.charAt(0) - '1';
        } else { move = R.nextInt(3); tryCatch = R.nextInt(100) < 20; }

        clear(); title("RESULT");
        line("  " + me.name + " throws a " + NAME[type] + " balloon at the " + PART[part] + "!\n");
        if (move >= 0 && move != foe.lane) {
            if (foe.glue > 0) line("  " + foe.name + " is GLUED and cannot move!");
            else if (foe.slime > 0 && R.nextBoolean()) line("  " + foe.name + " is stuck in slime!");
            else if ((foe.oil > 0 || foe.mud > 0) && R.nextBoolean()) {
                int old = foe.lane;
                do foe.lane = R.nextInt(3); while (foe.lane == old);
                line("  " + foe.name + " slipped and slid to " + LANE[foe.lane] + "!");
            } else foe.lane = move;
        }
        if (foe.glue > 0) foe.glue--; if (foe.slime > 0) foe.slime--; if (foe.oil > 0) foe.oil--; if (foe.mud > 0) foe.mud--;

        int chance = 100 - 8 * lvl + (part == 0 ? -15 : part == 2 ? 8 : 0) - (me.mud > 0 ? 10 : 0) - (me.blind > 0 ? 20 : 0);
        if (me.blind > 0) me.blind--;
        if (R.nextInt(100) >= chance) line("  MISS! The balloon fell short.");
        else if (foe.lane != lane) line("  DODGED! The balloon went " + LANE[lane] + ", " + foe.name + " was " + LANE[foe.lane] + ".");
        else if (tryCatch && R.nextBoolean()) { foe.gold += 20; line("  CAUGHT! " + foe.name + " gets 20 gold."); }
        else {
            foe.hp = Math.max(0, foe.hp - DMG[part]); me.gold += GOLD[part];
            line("  SPLAT! Hit on the " + PART[part] + ": -" + DMG[part] + " HP, +" + GOLD[part] + " gold for " + me.name);
            if (type == 1) foe.oil = 2;
            if (type == 2) foe.blind = 2;
            if (type == 3) foe.slime = 2;
            if (type == 4) foe.mud = 2;
            if (type == 5) foe.glue = 1;
            if (type > 0) line("  " + NAME[type] + " effect: " + INFO[type] + "!");
        }
        line("\n  " + me.name + " " + bar(me.hp) + "\n  " + foe.name + " " + bar(foe.hp));
        ask("\n  (press ENTER to continue) ");
    }

    // ---------- shop ----------
    static void shop(Player p) {
        while (true) {
            line("\n  == SHOP ==  gold: " + p.gold + "  balloons: " + p.total() + "/" + MAX_BALLOONS);
            for (int i = 0; i < NAME.length; i++) line("  [" + (i + 1) + "] " + NAME[i] + " - " + PRICE[i] + " gold (" + INFO[i] + ")");
            int c = num("  Buy which? (0 = back) > ", 0, 6) - 1;
            if (c < 0) return;
            if (p.total() >= MAX_BALLOONS) line("  Your bag is full!");
            else if (p.gold < PRICE[c]) line("  Not enough gold!");
            else { p.gold -= PRICE[c]; p.bag[c]++; line("  Bought 1 " + NAME[c] + "!"); }
        }
    }
    static void botShop(Player p) {
        if (p.total() < 2 && p.gold >= PRICE[0]) { p.gold -= PRICE[0]; p.bag[0]++; }
        int c = 1 + R.nextInt(5);
        if (R.nextBoolean() && p.total() < MAX_BALLOONS && p.gold >= PRICE[c]) { p.gold -= PRICE[c]; p.bag[c]++; }
    }
}
