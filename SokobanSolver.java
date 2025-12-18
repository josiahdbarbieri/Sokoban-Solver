import java.util.ArrayList;
import java.util.HashSet;
import java.util.Arrays;

// The actual solver
public class SokobanSolver {
	private Sokoban engine;
	private ArrayList<Node> states;
	private HashSet<String> duplicateList;

	public SokobanSolver(Sokoban engine) {
		this.engine = engine;
		this.states = new ArrayList<Node>();
		this.duplicateList = new HashSet<String>();

		var initualState = engine.restart();

		// If this line doesn't exist, It will move on a solved board.
		// I want it to return 0 moves
		if (engine.isSolved(initualState)) return;

		// Adding the initual board state to the states to be solved.
		// Also add it to the list of seen board states.
		states.add(new Node(initualState));
		duplicateList.add(initualState.hash());
	}

	public Sokoban.Direction[] iterate() {
		// Return zero if there are no remaining board states (or it started solved)
		if (states.size() == 0) return new Sokoban.Direction[0];
		var newStates = new ArrayList<Node>();

		// Iterate over all states
		for (Node node : states) {
			// Iterate over all possible movements in the current board state
			for (var dir : new Sokoban.Direction[] {Sokoban.Direction.UP, Sokoban.Direction.DOWN, Sokoban.Direction.LEFT, Sokoban.Direction.RIGHT}) {
				var newNode = node.move(engine, dir);

				// Discard moves that are illegal
				if (newNode == null) continue;

				// Discard moves that lead to a state we have been before
				String hash = newNode.hash();
				if (!duplicateList.add(hash)) continue;

				// Add it to the array for next iteration
				newStates.add(newNode);

				// Return solution if it exists
				if (newNode.isSolution(engine)) return newNode.moves();
			}
		}

		// Prepare for next iteration
		states = newStates;
		return null;
	}

	// This class is used internally to keep moves and board states together
	private class Node {
		private Sokoban.LevelData state;
		private Sokoban.Direction[] movesMade;

		public Node(Sokoban.LevelData state) {
			this.state = state;
			movesMade = new Sokoban.Direction[0];
		}

		// Used only by Node.move
		private Node(Sokoban.LevelData state, Sokoban.Direction[] moves) {
			this.state = state;
			this.movesMade = moves;
		}

		// Short cut for moving
		public Node move(Sokoban s, Sokoban.Direction dir) {
			Sokoban.LevelData newPos = s.move(state, dir);
			if (newPos == null) return null;

			// Copy the moves array to the new node.
			var newMoves = Arrays.copyOf(movesMade, movesMade.length + 1);
			newMoves[movesMade.length] = dir;

			return new Node(newPos, newMoves);
		}

		public Sokoban.LevelData getState() {
			return state;
		}

		public String hash() {
			return state.hash();
		}

		public boolean isSolution(Sokoban s) {
			return s.isSolved(state);
		}

		public Sokoban.Direction[] moves() {
			return movesMade;
		}
	}
}