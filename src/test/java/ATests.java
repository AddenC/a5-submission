import static org.mockito.Mockito.*;
import nl.tudelft.jpacman.level.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import nl.tudelft.jpacman.npc.Ghost;
import java.util.Optional;
import nl.tudelft.jpacman.board.BoardFactory;
import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.npc.ghost.GhostFactory;
import nl.tudelft.jpacman.points.DefaultPointCalculator;
import nl.tudelft.jpacman.sprite.PacManSprites;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;
import nl.tudelft.jpacman.npc.ghost.Clyde;

class LevelObserverTest {
      private final PacManSprites sprites = new PacManSprites();
      private Level level; // a field, so that stopLevel() sees it
     
      private Level makeLevel(String... rows) { // e.g. makeLevel("#P..#")
        LevelFactory levels = new LevelFactory(sprites,
        new GhostFactory(sprites), new DefaultPointCalculator());
        MapParser parser = new MapParser(levels, new BoardFactory(sprites));
        return parser.parseMap(Arrays.asList(rows));
      }
    
      @AfterEach
      void stopLevel() { // tear down, after every test
        if (level != null) { level.stop(); }
       }

      @Test
      void winTheGame() { 
         level = makeLevel("#P.#"); // pre-state: 1 pellets
         Player player = new PlayerFactory(sprites).createPacMan();
         Level.LevelObserver observer = mock(Level.LevelObserver.class);
         level.registerPlayer(player);
         level.addObserver(observer);
         level.start();
         level.move(player, Direction.EAST); // input: eats one pellet
         assertEquals(0, level.remainingPellets());
         verify(observer, times(1)).levelWon(); // called exactly once
         verify(observer, never()).levelLost();
      }

      @Test
      void loseTheGame() { 
         level = makeLevel("#PG.............#"); // pre-state: many pellets
         Player player = new PlayerFactory(sprites).createPacMan();
         Level.LevelObserver observer = mock(Level.LevelObserver.class);
         level.registerPlayer(player);
         level.addObserver(observer);
         level.start();
         level.move(player,Direction.EAST); //moves into square containing ghost
         assertEquals(false, player.isAlive());
         verify(observer, never()).levelWon(); 
         verify(observer, times(1)).levelLost();   // called exactly once
      }
  
       @Test
       void eatingOneOfTwoPelletsNotifiesNobody() { // off-point
         level = makeLevel("#P..#"); // pre-state: 2 pellets
         Player player = new PlayerFactory(sprites).createPacMan();
         Level.LevelObserver observer = mock(Level.LevelObserver.class);
         level.registerPlayer(player);
         level.addObserver(observer);
         level.start();
         level.move(player, Direction.EAST); // input: eats one pellet
         assertEquals(1, level.remainingPellets()); // one exact value
         verifyZeroInteractions(observer); // and the mock
       }

      //A2 START:
      @Test
      void clydeRunsAwayAtDistanceEight(){
        Level level = makeLevel("#P     ..   #");
        Player player = new PlayerFactory(sprites).createPacMan();
        level.registerPlayer(player);
        player.occupy(level.getBoard().squareAt(2, 0));
        Ghost clyde = new GhostFactory(sprites).createClyde();
        clyde.occupy(level.getBoard().squareAt(10,0));
        assertEquals(Optional.of(Direction.EAST),clyde.nextAiMove());
      }

      @Test
      void clydeRunsAwayAtDistanceOne(){
        Level level = makeLevel("#P    ..    #");
        Player player = new PlayerFactory(sprites).createPacMan();
        level.registerPlayer(player);
        player.occupy(level.getBoard().squareAt(2, 0));
        Ghost clyde = new GhostFactory(sprites).createClyde();
        clyde.occupy(level.getBoard().squareAt(3,0));
        assertEquals(Optional.of(Direction.EAST),clyde.nextAiMove());
        
      }

      @Test
      void clydeRunsAwayAtDistanceNine(){
        Level level = makeLevel("#P    ..    #");
        Player player = new PlayerFactory(sprites).createPacMan();
        level.registerPlayer(player);
        player.occupy(level.getBoard().squareAt(2, 0));
        Ghost clyde = new GhostFactory(sprites).createClyde();
        clyde.occupy(level.getBoard().squareAt(11,0));
        assertEquals(Optional.of(Direction.EAST),clyde.nextAiMove());
      }

     @Test
     void clydeWithNoMoveWithoutPlayer(){
        Level level = makeLevel("#    ..     #");
        Ghost clyde = new GhostFactory(sprites).createClyde();
        clyde.occupy(level.getBoard().squareAt(3,0));
        assertEquals(Optional.empty(),clyde.nextAiMove());
     }

     @Test
     void clydeWithNoPath(){
        Level level = makeLevel("#..P");
        Player player = new PlayerFactory(sprites).createPacMan();
        level.registerPlayer(player);
        player.occupy(level.getBoard().squareAt(2, 0));
        Ghost clyde = new GhostFactory(sprites).createClyde();
        clyde.occupy(level.getBoard().squareAt(2,0));
        assertEquals(player.getSquare(), clyde.getSquare());
        assertEquals(Optional.empty(),clyde.nextAiMove());
     }
    
    @Test
    void clydeWithUnreachablePlayer() {
        Level level = makeLevel("#P#.#");
        Player player = new PlayerFactory(sprites).createPacMan();
        level.registerPlayer(player);
        Ghost clyde = new GhostFactory(sprites).createClyde();
        clyde.occupy(level.getBoard().squareAt(3, 0));
        assertEquals(Optional.empty(), clyde.nextAiMove());
    }
    

     @Test
     void moveBeforeStart(){
        Level level = makeLevel("#  P");
        Player player = new PlayerFactory(sprites).createPacMan();
        level.registerPlayer(player);
        player.occupy(level.getBoard().squareAt(3, 0));
        level.move(player,Direction.WEST);
        assertEquals(player.getSquare(),level.getBoard().squareAt(3,0));
     }

    @Test
    void startWhileRunning() {
        level = makeLevel("#P....#");
        Level.LevelObserver observer = mock(Level.LevelObserver.class);
        level.addObserver(observer);
        level.start();
        assertEquals(true, level.isInProgress());
        level.start();
        assertEquals(true, level.isInProgress());
        verify(observer, times(1)).levelLost();
        verify(observer, never()).levelWon();
    }

    @Test
    void removeObserverIsNotNotified() {
        level = makeLevel("#P.#");
        Player player = new PlayerFactory(sprites).createPacMan();
        Level.LevelObserver observer = mock(Level.LevelObserver.class);
        level.registerPlayer(player);
        level.addObserver(observer);
        level.removeObserver(observer);
        level.start();
        level.move(player, Direction.EAST);
        verifyZeroInteractions(observer);
      }

    @Test
    void clydeIntervalVariationIsFifty() throws Exception {
    Field field = Clyde.class.getDeclaredField("INTERVAL_VARIATION");
    field.setAccessible(true);
    assertEquals(50, field.getInt(null));
    }

}
