import java.util.*;

public class Main {

	// Demo: 0202x...b...p or 0202x..wb...p
	// First 2 chars are (width - 1)
	// Next 2 chars are (height - 1)
	// The rest is the board
	// P = Player, X = Goal, B = Boxes, W = wall, else empty
	public static void main(String[] args) {
		var scanner = new Scanner(System.in);
		Sokoban engine;

		// Get board from user & attempt to parse it.
		do {
			System.out.print("Please supply a valid sokoban board: ");
			var input = scanner.nextLine();
			engine = Sokoban.fromString(input);
		} while (engine == null);

		// Print the initial board for confirmation
		var init = engine.restart();
		System.out.println("\nThe board provided by the string: ");
		System.out.println(engine.toString(init));
		System.out.println("\n");

		// Calculate a solution using the shortest amount of moves.
		var solver = new SokobanSolver(engine);
		Sokoban.Direction[] solution = null;
		do {
			solution = solver.iterate();
		} while(solution == null);

		// Detect if the board is unsolvable or already solved.
		if (solution.length == 0 && !engine.isSolved(init)) {
			System.out.println("The board you provided is unsolvable!");
			return;
		}

		System.out.println("A solution was found!");
		if (solution.length == 0) return;

		// Print the solutions (Only if the board isn't already solved)
		System.out.println("The following moves lead to victory!");
		System.out.println(Arrays.toString(solution));

		System.out.println("\nPress the enter key to see the board after each move.");
		System.out.println("Press 'q' to quit at anytime.");
		String in = scanner.nextLine();

		// Iterate over all moves and print them to the console.
		Sokoban.LevelData state = init;
		for (Sokoban.Direction dir : solution) {
		    // Quit
			if (in.equals( "q") || in.equals("quit")) return;
			
			// Enable Interactive Mode!
			if (in.equals("i")) { interactiveDebugger(engine); return;}
			
			// Move in the solution direction & print board
			state = engine.move(state, dir);
			System.out.println("Move: " + dir);
			System.out.println(engine.toString(state));
			in = scanner.nextLine();
		}

		// Have fun
// 		interactiveDebugger(engine);
	}

// This was for testing. It isn't relevent.
	public static void test (String[] args) {
		Sokoban s = Sokoban.fromString("0404xxxx.p.b....bbbbb");
		// s = new Sokoban("0404xxxxp..b....bbbbb");
		System.out.println("Hello World");
		System.out.println(s.toString(s.restart()));
		var d = s.move(s.restart(), Sokoban.Direction.DOWN);
		System.out.println(s.toString(d));
		d = s.move(d, Sokoban.Direction.DOWN);
		System.out.println(s.toString(d));
		// d = s.move(d, Sokoban.Direction.DOWN);
		System.out.println(s.isSolved(d));



		// var sok = new Sokoban("0303xxxx.....bbbp");
		var sok = Sokoban.fromString("0303p....bbb..w.xxxx");
		var def = sok.restart();
		System.out.println(sok.toString(def));
		var solver = new SokobanSolver(sok);
		System.out.println(solver);

		Sokoban.Direction[] out = null;
		while (out == null) {
			out = solver.iterate();
		}
		System.out.println(Arrays.toString(out));

		var state = def;
		interactiveDebugger(sok);
	}

// This wasn't really used for testing. I kinda got carried away. :P
	private static void interactiveDebugger(Sokoban engine) {
		System.out.println("Interactive Mode: ");

		Sokoban.LevelData state = engine.restart();
		var in = new Scanner(System.in);
		while (true) {
			System.out.println("\n" + engine.toString(state));
			String cmds = in.nextLine();

			for (int i = 0; i < cmds.length(); i++) {
				char c = cmds.charAt(i);
				var tmp = state;

				// Movement with w, a, s & d + printing info.
				switch (c) {
				case 'a':
					state = engine.move(state, Sokoban.Direction.LEFT);
					break;
				case 'd':
					state = engine.move(state, Sokoban.Direction.RIGHT);
					break;
				case 'w':
					state = engine.move(state, Sokoban.Direction.UP);
					break;
				case 's':
					state = engine.move(state, Sokoban.Direction.DOWN);
					break;
				case 'p':
					System.out.println(engine.toString(state));
					break;
				case 'i':
					System.out.println(engine.toString(engine.restart()));
					break;
				case '?':
					System.out.println(engine.isSolved(state));
					break;
				case 'q': return;
				}

                // Soft fail when input is invalid and break the loop
				if (state == null) {
					System.out.println("Failed to follow sequence. Character: " + (i + 1));
					state = tmp;
					break;
				}
			}
		}
	}
}