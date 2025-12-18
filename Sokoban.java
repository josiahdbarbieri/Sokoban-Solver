import java.util.Arrays;

// All things related to validating the board and movements
public class Sokoban {
	private byte width;
	private byte height;
	
	// Sure, I could use a 2d array here and in LevelData. However, in system programming, 2d arrays are slow and memory inefficient.
	// I wanted to seperate the moving Object from the nonmoving objects for memory usage reasons. If I could, I'd undo this change
	// because I didn't implement this as I though I would.
	private StaticEntity[] staticEntities;
	private LevelData initualLevel;

    // I originally used a constructor to create the Sokoban object but I needed to be able to return null.
    // I made this private so no other class could call it.
	private Sokoban() {}

	// Parse string to create level, Returns null on failure
	// First 2 chars are (width - 1)
	// Next 2 chars are (height - 1)
	// The rest is the board
	// P = Player, X = Goal, B = Boxes, W = wall, else empty
	public static Sokoban fromString(String level) {
	    // This will be the output
		Sokoban out = new Sokoban();

		// Get the board width (0 by 0 not possible so I add one to the width and height)
		try {
			out.width = Byte.parseByte(level.substring(0, 2)) ;
			out.height = Byte.parseByte(level.substring(2, 4));
		} catch (Exception e) {
			return null;
		}
		
		// Adding 1 to width & height to prevent 0x0 boards
		out.width += 1;
		out.height +=1;
		
		// Account for the width & height substring. Using strPos like this allows
		// me to increase the board header if needed.
		int strPos = 4;

		// Create Arrays
		int cellCount = out.width * out.height;
		var initualEntities = new Entity[cellCount];
		out.staticEntities = new StaticEntity[cellCount];

        // Filling the arrays allows the user to skip the ending.
		Arrays.fill(initualEntities, Entity.NIL);
		Arrays.fill(out.staticEntities, StaticEntity.EMPTY);

		// Grid Layout (Transforms the string to an actual board)
		int playersExisting = 0;
		for (int cell = 0; cell < cellCount; cell++) {
			if (strPos >= level.length()) break;
			char c = level.charAt(strPos++);
			switch (c) {
			case 'x':
			case 'X':
				out.staticEntities[cell] = StaticEntity.GOAL;
				break;
			case '|':
			case '-':
			case 'w':
			case 'W':
				out.staticEntities[cell] = StaticEntity.WALL;
				break;
			case 'p':
			case 'P':
				initualEntities[cell] = Entity.PLAYER;
				playersExisting++;
				break;
			case 'b':
			case 'B':
				initualEntities[cell] = Entity.BOX;
				break;
			default:
				continue;
			}
		}

        // A player MUST exist but only one.
		if (playersExisting != 1) return null;

        // Creating and storing the initual possition of movable elements.
		out.initualLevel = new Sokoban.LevelData(initualEntities);
		return out;
	}

    // This returns a copy of the initual state of the board.
    // Only the LevelData data changes so it is the only part that needs to be copied.
	public LevelData restart() {
		var entities = initualLevel.getLevelEntities();
		return new LevelData(entities.clone());
	}

    // Move the player and push the box in front of them.
    // Returns null if the move would be illegal.
	public LevelData move(LevelData ld, Direction dir) {
		Entity[] entities = ld.getLevelEntities();
		int playerCell = -1;

        // Locate the player so we can move them.
		for (int cell = 0; cell < entities.length; cell++) {
			if (entities[cell] == Entity.PLAYER) {
				playerCell = cell;
				break;
			}
		}
		
		// Player was not found.
		if (playerCell == -1) return null;

        // This is a way to get the normal of the movement direction.
		int offset = (dir == Direction.UP ? -1 : (dir == Direction.DOWN ? 1 : 0)) * width;
		offset += dir == Direction.LEFT ? -1 : (dir == Direction.RIGHT ? 1 : 0);

        // Add the offset to the player's location to get their destination
		int offsetCell = playerCell + offset;
		
		// Prevent moving the player off the board.
		if (offsetCell < 0 || offsetCell >= width * height) return null;
		
		// Prevent the player wrapping around (because 1D)
		if (offsetCell % width == 0 && offset % width > 0) return null; // Prevent Wrap Right
		if (offsetCell % width == width - 1 && offset % width < 0) return null; // Prevent Wrap Left

        // Player can't run into a wall
		if (staticEntities[offsetCell] == StaticEntity.WALL) return null;
		
		// Move the player if there isn't a box to push
		if (entities[offsetCell] == Entity.NIL) {
			var newEntities = entities.clone();
			newEntities[playerCell] = Entity.NIL;
			newEntities[offsetCell] = Entity.PLAYER;
			return new LevelData(newEntities);
		}

		// Get the location the box would be if pushed
		int doubleOffsetCell = offsetCell + offset;
		
		// Can't push boxes off the cliff
		if (doubleOffsetCell < 0 || doubleOffsetCell >= width* height) return null; 
		
		// Prevent the box from wrapping
		if (doubleOffsetCell % width == 0 && offset % width > 0) return null; // Prevent Wrap Right
		if (doubleOffsetCell % width == width - 1 && offset % width < 0) return null; // Prevent Wrap Left

        // Can't push box into a wall
		if (staticEntities[doubleOffsetCell] == StaticEntity.WALL) return null;
		
		// The original sokoban disallowed pushing multiple boxes so I am too.
		// Conveniently this saves me from making a loop.
		if (entities[doubleOffsetCell] != Entity.NIL) return null; // Original Sokoban disallowed multiple pushing

        // We have determined this is a valid move.
        // Just need to move the box and the player.
		var newEntities = entities.clone();
		newEntities[doubleOffsetCell] = entities[offsetCell]; // Doing it this way allows me to make different types of movables.
		newEntities[offsetCell] = Entity.PLAYER;
		
        // Don't forget to remove the old player.
		newEntities[playerCell] = Entity.NIL;

		return new LevelData(newEntities);
	}

    // returns true if the board is solved in the provided state.
	public boolean isSolved(LevelData ld) {
		Entity[] entities = ld.getLevelEntities();
		if (entities.length != staticEntities.length) return false;

		int emptyGoals = 0;
		int goallessBoxes = 0;

        // Loop over the board.
		for (int i = 0; i < entities.length; i++) {
			var e = entities[i];
			var se = staticEntities[i];

			// Check if any entities are in walls (sanity check)
			if (e != Entity.NIL && se == StaticEntity.WALL) return false;

            // Count the amount of boxes not on goals and goals without boxes
			if (e == Entity.BOX && se != StaticEntity.GOAL) goallessBoxes++;
			else if (e != Entity.BOX && se == StaticEntity.GOAL) emptyGoals++;
		}

        // I check victory this way because it doesn't require an equal amount of boxes and goals
		return emptyGoals == 0 || goallessBoxes == 0;
	}

    // Returns a string of the board in a nice format
	public String toString(LevelData data) {
		StringBuilder sb = new StringBuilder();
		var ld = data.getLevelEntities();
		if (ld.length != staticEntities.length) return null;
		
		// Loop over every element
		// We need the row to print new lines.
		for (int row = 0; row < height; row++) {
			for (int col = 0; col < width; col++) {
				var cell = row * width + col;
				sb.append(entityToChar(staticEntities[cell], ld[cell]));
			}
			
			// Make each row on a different line.
			sb.append('\n');
		}

		return sb.toString();
	}

	// Level Data
	public static class LevelData {
		private Entity[] gridEntities;

		public LevelData(Entity[] gridEntities) {
			this.gridEntities = gridEntities;
		}

		public Entity[] getLevelEntities() {
			return gridEntities;
		}

		// A very quick & simple hash function
		// I had other ideas in mind but they limited the board size.
		public String hash() {
			StringBuilder hash = new StringBuilder();

            // Loop over each element & add its character to the hash.
			for (int cell = 0; cell < gridEntities.length; cell++ ) {
				var e = gridEntities[cell];
				if (e == Entity.NIL) hash.append('.');
				else if (e == Entity.PLAYER) hash.append('P');
				else if (e == Entity.BOX) hash.append('B');
				else hash.append('?');
			}

			return hash.toString();
		}

		// Comparing Level Data (quite simple)
		public boolean isEqual(LevelData other) {
			if (this.gridEntities.length != other.gridEntities.length)
				return false;
			for (int cell = 0; cell < gridEntities.length; cell++) {
				if (this.gridEntities[cell] != other.gridEntities[cell])
					return false;
			}
			return true;
		}
	}

	// Entities (Movable Elements)
	public enum Entity {
		NIL, PLAYER, BOX;
	}

    // Nonmovable entities
	public enum StaticEntity {
		EMPTY, WALL, GOAL;
	}

    // Cardinal movement directions
	public enum Direction {
		UP, DOWN, LEFT, RIGHT;
	}

    // Quick function to convert entities to characters
	private char entityToChar(StaticEntity se, Entity e) {
	    // Moving entities display instead static entities when the overlap
		if (e != Entity.NIL) {
			switch (e) {
			case Entity.PLAYER:
				return 'P';
			case Entity.BOX:
				return 'B';
			default:
				return '?';
			}
		}

		switch (se) {
		case StaticEntity.WALL:
			return 'W';
		case StaticEntity.GOAL:
			return 'X';
		default:
			return '.';
		}
	}
}
