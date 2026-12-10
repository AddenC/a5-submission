import static org.mockito.Mockito.*;

Level.LevelObserver observer = mock(Level.LevelObserver.class);
level.addObserver(observer);
// ... the input (start the level, move the player) ...
private final PacManSprites sprites = new PacManSprites();
private Level makeLevel(String... rows) { // e.g. makeLevel("#P..#")
  LevelFactory levels = new LevelFactory(sprites,
  new GhostFactory(sprites), new DefaultPointCalculator());
  MapParser parser = new MapParser(levels, new BoardFactory(sprites));
  return parser.parseMap(Arrays.asList(rows));
}

// in a test:




// Case 1: a move that should WIN the level
@Test
public void winTest(){
    Level level = makeLevel("#P.#"); // 1 pellets, no ghosts
    Player player = new PlayerFactory(sprites).createPacMan();
    level.registerPlayer(player); // put the player on P
    level.addObserver(observer); // the mock
    level.start();
    level.move(player, Direction.EAST); // eats one pellet
    verify(observer, times(1)).levelWon(); // called exactly once
    verify(observer, never()).levelLost(); // not called
  }

// Test 3: an ordinary move, play continues (a separate test)
@Test 
public void moveTest(){
  Level level = makeLevel("#P...........#"); // many pellets, no ghosts
  Player player = new PlayerFactory(sprites).createPacMan();
  level.registerPlayer(player); // put the player on P
  level.addObserver(observer); // the mock
  level.start();
  level.move(player, Direction.EAST); // move into square
  verifyZeroInteractions(observer); // nothing called at all
}



