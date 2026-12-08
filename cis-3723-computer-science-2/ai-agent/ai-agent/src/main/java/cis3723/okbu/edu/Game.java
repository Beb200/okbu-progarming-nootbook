package cis3723.okbu.edu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import java.util.Random;
import java.time.Instant;
import com.opencsv.CSVWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.function.Function;

public class Game{
    int move_num;
    static Scanner scanner = new Scanner(System.in);
    ArrayList<Integer> move_history = new ArrayList<>();
    private static final int MINIMAX_DEPTH = 4;
    // PRD: finished games must outscore every heuristic.
    private static final int TERMINAL_SCORE = 1_000_000;
    private long minimaxNodes; 

    /* 
    public void human_turn(GameState state, Move move1, Game game){
        
        
        
        //System.out.println("hi test");
        if (move1.player == 1){
        
        boolean reset = false;
        //while (reset == false) {
            //System.out.println("hi test2");
            //System.out.println(move1.player);
            if (move1.player == 1){
                System.out.print("Player 1 what is your move:");
            }
            else if (move1.player == 2){
                System.out.print("Player 2 what is your move:");
            }
            //System.out.println("test 2");
            int the_move = 0;
            
           try{
                the_move = get_int_from_user(scanner);//scanner.nextInt();
                System.out.println(the_move);
                //scanner.close();
            } catch(Exception e){
                System.out.println("not a int try agin");
                //reset = false;
            }
            //System.out.println("test 3");
            move1.colomn = the_move-1;
            
            if (the_move < 1 && the_move > 7 ){
                System.out.print("not the right move(1,2,3,4,5,6,7) try agin");
                reset = false;
            }
            else{
                reset = true;
            }
            System.out.print(reset);
            
        //}
        state = state.move(state, move1);
        move_history.add(move1.colomn);
        move_num += 1;
        move1.player = 2;
        
        state.display(state);
        /* to switch if two player
        if (move1.player == 1){
            move1.player = 2;

        }
        else if (move1.player == 2){
            move1.player = 1;
        }
        *
        System.out.println(move1.player);
        }
    
    
    }
    */
   private GameState human_turn(
        GameState state,
        Interface<GameState, Move> rules) {

    while (true) {
        int player = rules.get_current_player(state);
        System.out.printf("Player %d, choose a column (1-7): ", player);

            int column = get_int_from_user(scanner) - 1;

            for (Move legalMove : rules.get_legal_moves(state)) {
                if (legalMove.colomn == column) {
                    GameState nextState = rules.move(state, legalMove);
                    move_history.add(column);
                    move_num++;
                    rules.display(nextState);
                    return nextState;
                }
            }

            System.out.println("That column is out of range or full. Try again.");
        }
    }

    public void ai_turn(GameState state,Move move,Game game){
        if (move.player == 2){
        long start = timer_start("ai_turn");
        Random random = new Random();
        ArrayList<Move> moves = state.get_legal_moves(state);
        int random_index = random.nextInt(moves.size());
        int random_move = moves.get(random_index).colomn;
        //random_move = rankmove(random_move);
        move.colomn = random_move;
        state = state.move(state, move);
        move_history.add(move.colomn);
        move_num += 1;
        move.player = 1;

        
        state.display(state);
        //System.out.println(move.player);
        
        double duration = timer_end(start, "ai_turn");
        String duration_string = String.valueOf(duration);
        String move_num_s = String.valueOf(move_num);
        String ai_move_s = String.valueOf(random_move);
        //write_to_csv(move_num_s, duration_string, ai_move_s);
        }
    }
    /*  not what I want
    public int rankmove(int move){
        Random random = new Random();
        int new_move =1 ;
        int the_random = random.nextInt(0,2);
        System.out.println("the move:" + move);
        System.out.println("the random: " + the_random);
        if (the_random == 1){
            if (move==0){
                new_move = 1;
            }
            else if (move==1){
                new_move = 2;
            }
            else if (move==2){
                new_move = 3;
            }
            else if (move==3){
                new_move = 3;
            }
            else if (move==4){
                new_move = 3;
            }
            else if (move==5){
                new_move = 4;
            }
            else if (move==6){
                new_move = 5;
            }
        }
        else if(the_random == 0){
            new_move = move;
        }
        System.out.println("the new move: " + new_move);
        return new_move;
    }
    */

    public long timer_start(String function){
        long start_time = System.nanoTime();
        Instant ex_start_time = Instant.now();

        System.out.println(function + " started at: " + ex_start_time);
        return start_time;
    }

    public double timer_end(long start_time,String function){
        long end_time = System.nanoTime();
        long duration_ns = end_time - start_time;
        double duration_ms = duration_ns / 1000000.0;
        System.out.println(function + " took " + duration_ms + "ms to complete");
        return duration_ms;
    }

    public int get_int_from_user(Scanner scanner){
        while (!scanner.hasNextInt()) {
            System.out.println("not a vaid number try again");
            scanner.next();
        }
        int the_int = scanner.nextInt();
        return the_int;
    }

    public String get_String_from_user(Scanner scanner){
        return scanner.next();
    }
    /* 
    public void write_to_csv(String move_num, String duration, String move){
        String file = "performance_log.csv";
        try(CSVWriter writer = new CSVWriter(new FileWriter(file, true))){
            String[] logRecord = {move_num, duration, move};
            writer.writeNext(logRecord);
        } catch (IOException e){
            e.printStackTrace();
        } 
    }
    */
   public void write_to_csv(
        String moveNum,
        String duration,
        String move,
        String nodes) {

    String file = "performance_log.csv";
    try (CSVWriter writer = new CSVWriter(new FileWriter(file, true))) {
        writer.writeNext(new String[] {moveNum, duration, move, nodes});
    } catch (IOException e) {
        e.printStackTrace();
    }
}

    public String serialize_state(GameState state){
        //String ser_game = state.display(state);
        int[][] board = state.board;
        StringBuilder sb = new StringBuilder("");
        sb.append(state.curent_player);
        sb.append(",");
        for (int i =board.length -1 ; i >= 0; i--){
            for (int j= 0; j< board[i].length; j++){
                //System.out.print(board[i][j]);
                //System.out.print(" ");
                sb.append(board[i][j]);
            }
            //System.out.println("");
            
        }
        //System.out.println("");
        return sb.toString();
    }

    public GameState deserialize_state(String string){
        String[] parts = string.split(",", 2);
        if (parts.length != 2){
            throw new IllegalArgumentException("Invalid game state");
        }

        GameState state = new GameState();
        state.curent_player = Integer.parseInt(parts[0]);

        String boardString = parts[1];
        if (boardString.length() != 42){
            throw new IllegalArgumentException("Invalid board data");
        }

        for (int row = 0; row < state.board.length; row++){
            for (int col = 0; col < state.board[row].length; col++){
                int index = row * state.board[row].length + col;
                int value = Character.digit(boardString.charAt(index), 10);
                if (value < 0 || value > 2){
                    throw new IllegalArgumentException("Invalid board value");
                }
                state.board[state.board.length - 1 - row][col] = value;
            }
        }

        return state;
    }
    public void game_create(){
        
    }
    /* 
    public void game_play(GameState state, Game game, Move move1){
            move1.player = 1;
            state.display(state);
            while (state.is_terminal(state) == false){
                //game.ai_turn(state, move1, game);
                game.human_turn(state,move1,game);
                System.out.println("Do you want to save this state? (y/n)");
                String y_n_save = get_String_from_user(scanner);
                if (y_n_save.equalsIgnoreCase("y")){
                    save_game(state);
                }
            }
    }
    */
   public GameState game_play(GameState state) {
    Interface<GameState, Move> rules = state;

    rules.display(state);

    while (!rules.is_terminal(state)) {
        if (rules.get_current_player(state) == 1) {
            state = human_turn(state, rules);
        } else {
            long startTime = System.nanoTime();
            minimaxNodes = 1;

            // Choose the heuristic once before starting the search.
            Function<GameState, Integer> evaluation =
                    s -> heuristic_positional(s);
            // Function<GameState, Integer> evaluation = s -> heuristic_threat(s);

            Move aiMove = choose_minimax_move(
                    state,
                    MINIMAX_DEPTH,
                    rules,
                    s -> rank_moves(s),
                    evaluation);

            double elapsedMs =
                    (System.nanoTime() - startTime) / 1_000_000.0;

            state = rules.move(state, aiMove);
            move_history.add(aiMove.colomn);
            move_num++;

            rules.display(state);

            write_to_csv(
                    String.valueOf(move_num),
                    String.valueOf(elapsedMs),
                    String.valueOf(aiMove.colomn),
                    String.valueOf(minimaxNodes));
        }
    }

    int result = rules.get_result(state);
    if (result == 1) {
        System.out.println("Player 1 wins!");
    } else if (result == -1) {
        System.out.println("Player 2 wins!");
    } else {
        System.out.println("Draw!");
    }

    return state;
}

    public void save_game(GameState state){
        String saved_game = serialize_state(state);
        Path filePath = Paths.get("saved_games.txt");
        try {
            Files.writeString(filePath, saved_game, StandardOpenOption.APPEND);
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public GameState load_game(){
        System.out.println("Input load game: ");
        String game = get_String_from_user(scanner);
        GameState new_game = deserialize_state(game);
        return new_game;
    }

    public ArrayList<Move> rank_moves(GameState state) {
    if (state == null) {
        throw new IllegalArgumentException("State must not be null");
    }

    PriorityQueue<Move> movesByPriority = new PriorityQueue<>(
        Comparator.comparingInt((Move move) -> Math.abs(move.colomn - 3))
                  .thenComparingInt(move -> move.colomn)
    );

    movesByPriority.addAll(state.get_legal_moves(state));

    ArrayList<Move> rankedMoves = new ArrayList<>(movesByPriority.size());
    while (!movesByPriority.isEmpty()) {
        rankedMoves.add(movesByPriority.poll());
    }

    return rankedMoves;
}
public <S, M> int minimax(S state, int depth, boolean maximizing_player, Interface<S, M> game) {

    if (state == null || game == null) {
        throw new IllegalArgumentException("State and game must not be null");
    }
    if (depth < 0) {
        throw new IllegalArgumentException("Depth must not be negative");
    }
    minimaxNodes++;
    if (game.is_terminal(state)) {
        return game.get_result(state);
    }
    if (depth == 0) {
        return 0;
    }

    TreeNode<S, M> node =
            new TreeNode<>(new ArrayList<>(), state, game, null);
    ArrayList<TreeNode<S, M>> children = node.generate_children(state);

    if (children.isEmpty()) {
        throw new IllegalStateException(
                "A non-terminal state must have at least one legal move");
    }

    int bestScore = maximizing_player
            ? Integer.MIN_VALUE
            : Integer.MAX_VALUE;

    for (TreeNode<S, M> child : children) {
        int score = minimax(
                child.state,
                depth - 1,
                !maximizing_player,
                game);

        bestScore = maximizing_player
                ? Math.max(bestScore, score)
                : Math.min(bestScore, score);
    }
    return bestScore;
}

public <S, M> M choose_minimax_move(
        S state,
        int depth,
        Interface<S, M> game) {

    return choose_minimax_move(
            state, depth, game, game::get_legal_moves, s -> 0);
}

private <S, M> M choose_minimax_move(
        S state,
        int depth,
        Interface<S, M> game,
        Function<S, ArrayList<M>> moveOrder,
        Function<S, Integer> evaluate) {

    // Validate all required inputs.
    if (state == null || game == null ||
            moveOrder == null) {
        throw new IllegalArgumentException(
                "Move-selection inputs must not be null");
    }

    // A move is impossible in an already-finished state.
    if (game.is_terminal(state)) {
        throw new IllegalStateException(
                "Cannot choose a move in a terminal state");
    }

    ArrayList<M> moves = moveOrder.apply(state);

    if (moves.isEmpty()) {
        throw new IllegalStateException(
                "A non-terminal state must have at least one legal move");
    }

    int player = game.get_current_player(state);
    boolean maximizingPlayer = player == 1;
    M bestMove = null;
    int bestScore = maximizingPlayer
            ? Integer.MIN_VALUE
            : Integer.MAX_VALUE;
    int alpha = Integer.MIN_VALUE;
    int beta = Integer.MAX_VALUE;

    for (M move : moves) {
        S child = game.move(state, move);

        int score = minimax_ab(
                child,
                depth - 1,
                alpha,
                beta,
                !maximizingPlayer,
                game,
                moveOrder,
                evaluate);

        if (bestMove == null ||
                (maximizingPlayer && score > bestScore) ||
                (!maximizingPlayer && score < bestScore)) {
            bestMove = move;
            bestScore = score;
        }

        if (maximizingPlayer) {
            alpha = Math.max(alpha, bestScore);
        } else {
            beta = Math.min(beta, bestScore);
        }
    }

    // The loop starts with legal moves, so bestMove must be available.
    return bestMove;
}

public <S, M> int minimax_ab(
        S state,
        int depth,
        int alpha,
        int beta,
        boolean maximizingPlayer,
        Interface<S, M> game) {

    // Preserve the old 0-at-depth-zero behavior for compatibility.
    return minimax_ab(
            state,
            depth,
            alpha,
            beta,
            maximizingPlayer,
            game,
            game::get_legal_moves,
            s -> 0);
}

private <S, M> int minimax_ab(
        S state,
        int depth,
        int alpha,
        int beta,
        boolean maximizing_player,
        Interface<S, M> game,
        Function<S, ArrayList<M>> moveOrder,
        Function<S, Integer> evaluate) {

    // Search inputs must be valid.
    if (state == null || game == null ||
            moveOrder == null || evaluate == null) {
        throw new IllegalArgumentException(
                "Move-selection inputs must not be null");
    }

    // Invalid negative depth should never be silently accepted.
    if (depth < 0) {
        throw new IllegalArgumentException("Depth must not be negative");
    }

    // Count this state before either of the base cases.
    minimaxNodes++;

    // Terminal states are checked before the depth limit.
    if (game.is_terminal(state)) {
        return game.get_result(state) * TERMINAL_SCORE;
    }

    // An unfinished state at depth zero uses the supplied heuristic.
    if (depth == 0) {
        return evaluate.apply(state);
    }

    ArrayList<M> moves = moveOrder.apply(state);

    // Every non-terminal state is required to provide at least one move or pass move.
    if (moves.isEmpty()) {
        throw new IllegalStateException(
                "A non-terminal state must have at least one legal move");
    }

    int bestScore = maximizing_player
            ? Integer.MIN_VALUE
            : Integer.MAX_VALUE;

    for (M move : moves) {
        // Apply the move to make the child state.
        S child = game.move(state, move);

        int score = minimax_ab(
                child,
                depth - 1,
                alpha,
                beta,
                !maximizing_player,
                game,
                moveOrder,
                evaluate);

        if (maximizing_player) {
            bestScore = Math.max(bestScore, score);
            alpha = Math.max(alpha, bestScore);
        } else {
            bestScore = Math.min(bestScore, score);
            beta = Math.min(beta, bestScore);
        }

        // Stop searching this node once the cut-off condition is reached.
        if (alpha >= beta) {
            break;
        }
    }

    return bestScore;
}

    public int heuristic_threat(GameState state) {
        // Reject null states because heuristic code must not crash search.
        if (state == null) {
            throw new IllegalArgumentException("State must not be null");
        }

        int score = 0;
        int[][] board = state.board;

        // Add a score for every possible horizontal group of four.
        for (int row = 0; row < 6; row++) {
            for (int column = 0; column <= 3; column++) {
                score += score_four_window(
                        board[row][column],
                        board[row][column + 1],
                        board[row][column + 2],
                        board[row][column + 3]);
            }
        }

        // Add a score for every possible vertical group of four.
        for (int row = 0; row <= 2; row++) {
            for (int column = 0; column < 7; column++) {
                score += score_four_window(
                        board[row][column],
                        board[row + 1][column],
                        board[row + 2][column],
                        board[row + 3][column]);
            }
        }

        // Scan both diagonal directions for groups of four.
        for (int row = 0; row <= 2; row++) {
            for (int column = 0; column <= 3; column++) {
                score += score_four_window(
                        board[row][column],
                        board[row + 1][column + 1],
                        board[row + 2][column + 2],
                        board[row + 3][column + 3]);
            }
        }

        for (int row = 3; row < 6; row++) {
            for (int column = 0; column <= 3; column++) {
                score += score_four_window(
                        board[row][column],
                        board[row - 1][column + 1],
                        board[row - 2][column + 2],
                        board[row - 3][column + 3]);
            }
        }

        // Positive favors Player 1; negative favors Player 2.
        return score;
    }

    private int score_four_window(int a, int b, int c, int d) {
        // Count pieces belonging to each player.
        int playerOne = 0;
        int playerTwo = 0;

        // Local array makes the four windows easy to inspect repeatedly.
        int[] cells = {a, b, c, d};

        for (int cell : cells) {
            if (cell == 1) {
                playerOne++;
            } else if (cell == 2) {
                playerTwo++;
            }
        }

        // Ignore windows containing pieces from both players.
        if (playerOne > 0 && playerTwo > 0) {
            return 0;
        }

        // Reward Player 1 threats positively.
        if (playerTwo == 0) {
            if (playerOne == 3) {
                return 100;
            }
            if (playerOne == 2) {
                return 20;
            }
            if (playerOne == 1) {
                return 3;
            }
        }

        // Penalize Player 2 threats negatively.
        if (playerOne == 0) {
            if (playerTwo == 3) {
                return -100;
            }
            if (playerTwo == 2) {
                return -20;
            }
            if (playerTwo == 1) {
                return -3;
            }
        }

        // Empty windows and completed mixed windows have no threat score.
        return 0;
    }

    public int heuristic_positional(GameState state) {
        // Reject null states before using the board.
        if (state == null) {
            throw new IllegalArgumentException("State must not be null");
        }

        // Center and middle positions are strategically more important.
        int[][] weights = {
            {1, 2, 3, 4, 3, 2, 1},
            {1, 2, 3, 4, 3, 2, 1},
            {2, 3, 4, 5, 4, 3, 2},
            {2, 3, 4, 5, 4, 3, 2},
            {1, 2, 3, 4, 3, 2, 1},
            {1, 2, 3, 4, 3, 2, 1}
        };

        int positionalScore = 0;

        for (int row = 0; row < 6; row++) {
            for (int column = 0; column < 7; column++) {
                if (state.board[row][column] == 1) {
                    positionalScore += weights[row][column];
                } else if (state.board[row][column] == 2) {
                    positionalScore -= weights[row][column];
                }
            }
        }

        // Positional and threat scores are combined in one Player-1-perspective score.
        return positionalScore + heuristic_threat(state);
    }
    public static void main(String[] args){
        boolean game_next = true;
        while(game_next == true){
            Game game = new Game();
            Move move1 = new  Move();
            GameState state = new GameState();
            System.out.println("Do you want to load a game? (y/n)");
            if (game.get_String_from_user(scanner).equalsIgnoreCase("y")){
                GameState state_loaded = game.load_game();
                //game.game_play(state_loaded, game, move1);
                state_loaded = game.game_play(state_loaded);
                String winner = state_loaded.check_winner(state_loaded);
                System.out.println(winner);
                System.out.println(game.move_history);
            } else{
                //game.game_play(state,game,move1);
                state = game.game_play(state);
                String winner = state.check_winner(state);
                System.out.println(winner);
                System.out.println(game.move_history);
            }
            
            
            
            //Scanner scanner = new Scanner(System.in);
            System.out.print("Do you want to play another game? (y/n)");
            //String player_next = scanner.next();
            //scanner.close();
            String player_next = game.get_String_from_user(scanner);
            System.out.println(player_next);
            if (player_next.equalsIgnoreCase("y")){
                game_next = true;
                System.out.println("i work");
            }
            else{
                game_next = false;
            }
            
        }
    }
    
    public void tournament(
        Function<GameState, Integer> heuristicA,
        Function<GameState, Integer> heuristicB,
        int numGames,
        int seed) {

    // A zero or negative game count is meaningless.
    if (numGames < 1) {
        throw new IllegalArgumentException(
                "numGames must be at least 1");
    }

    // Seeded randomization makes repeated tournament runs reproducible.
    Random random = new Random(seed);

    // Keep tournament data in memory until it is written to the CSV.
    ArrayList<String[]> tournamentRows = new ArrayList<>();

    for (int gameNumber = 1;
         gameNumber <= numGames;
         gameNumber++) {

        GameState state = new GameState();
        int moveCount = 0;

        // Odd games give Player 1 to Heuristic A.
        boolean heuristicAStarts = gameNumber % 2 == 1;
        String firstPlayerHeuristic =
                heuristicAStarts ? "threat" : "positional";

        // Make the first move with the random number generator.
        ArrayList<Move> firstMoves =
                state.get_legal_moves(state);
        Move firstMove =
                firstMoves.get(random.nextInt(firstMoves.size()));
        state = state.move(state, firstMove);
        moveCount++;

        // Make the second move using the opposite player.
        if (!state.is_terminal(state)) {
            ArrayList<Move> secondMoves =
                    state.get_legal_moves(state);
            Move secondMove =
                    secondMoves.get(random.nextInt(secondMoves.size()));
            state = state.move(state, secondMove);
            moveCount++;
        }

        // Continue with deterministic alpha-beta searches.
        while (!state.is_terminal(state)) {
            int player = state.curent_player;
            Function<GameState, Integer> currentHeuristic;

            if ((player == 1 && heuristicAStarts) ||
                (player == 2 && !heuristicAStarts)) {
                currentHeuristic = heuristicA;
            } else {
                currentHeuristic = heuristicB;
            }

            Move aiMove = choose_minimax_move(
                    state,
                    MINIMAX_DEPTH,
                    state,
                    s -> rank_moves(s),
                    currentHeuristic);

            state = state.move(state, aiMove);
            moveCount++;
        }

        int result = state.get_result(state);
        String winner;

        if (result == 1) {
            winner = heuristicAStarts ? "threat" : "positional";
        } else if (result == -1) {
            winner = heuristicAStarts ? "positional" : "threat";
        } else {
            winner = "draw";
        }

        tournamentRows.add(new String[] {
                String.valueOf(gameNumber),
                firstPlayerHeuristic,
                winner,
                String.valueOf(moveCount)
        });
    }

    // Reuse OpenCSV already declared in pom.xml.
    try (com.opencsv.CSVWriter writer =
                 new com.opencsv.CSVWriter(
                         new java.io.FileWriter(
                                 "tournament_results.csv",
                                 false))) {

        writer.writeNext(new String[] {
                "game_number",
                "first_player_heuristic",
                "winner_heuristic",
                "num_moves"
        });

        for (String[] row : tournamentRows) {
            writer.writeNext(row);
        }
    } catch (IOException exception) {
        exception.printStackTrace();
    }

    // Print the required deterministic seed and depth summary.
    System.out.println("Tournament seed: " + seed);
    System.out.println("Tournament depth: " + MINIMAX_DEPTH);

    int threatWins = 0;
    int positionalWins = 0;
    int draws = 0;

    for (String[] row : tournamentRows) {
        if (row[2].equals("threat")) {
            threatWins++;
        } else if (row[2].equals("positional")) {
            positionalWins++;
        } else {
            draws++;
        }
    }

    System.out.println("Threat wins: " + threatWins);
    System.out.println("Positional wins: " + positionalWins);
    System.out.println("Draws: " + draws);
}
}

    
    
    
    
    //<S, M> implements Interface<S, M> {
    /* 
    public int turn;
    //GameState gameState = new state();

    @Override
    public S get_legal_moves(S state){
        return state;
    }

    @Override
    public S apply_move(S state, M move){
        return state;
    }

    @Override
    public boolean is_terminal(S state){
        return false;
    }

    @Override
    public int get_result(S state){
        return 0;
    }

    @Override
    public String get_current_player(int turn){
    //    return get_current_player();
        if (turn == 1) {
            return "player1";
        }
        if (turn == 2){
            return "player2";
        }
        return "unknown";

    }

    @Override
    public void display(S[][] state){
        for (i= 0; i < state.length; i++){
            for (j = 0; j < state[i].length; j++){
                System.out.print(state[i][j]+ " ");
            }

        }
       //System.out.print(Arrays.deepToString(state));
        }
       */

