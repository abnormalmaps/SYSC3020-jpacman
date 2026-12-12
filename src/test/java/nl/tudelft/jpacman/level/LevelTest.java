package nl.tudelft.jpacman.level;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.google.common.collect.Lists;
import nl.tudelft.jpacman.board.BoardFactory;
import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.npc.ghost.GhostFactory;
import nl.tudelft.jpacman.points.PointCalculator;
import nl.tudelft.jpacman.sprite.PacManSprites;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests observer notifications emitted by a parsed level.
 */
class LevelTest {

    private MapParser parser;

    @BeforeEach
    void setUp() {
        PacManSprites sprites = new PacManSprites();
        LevelFactory levelFactory = new LevelFactory(sprites,
            new GhostFactory(sprites), mock(PointCalculator.class));
        parser = new MapParser(levelFactory, new BoardFactory(sprites));
    }

    @Test
    void notifiesLevelWonOnceWhenStartedWithNoPellets() {
        Level level = parser.parseMap(Lists.newArrayList("P"));
        Player player = new PlayerFactory(new PacManSprites()).createPacMan();
        Level.LevelObserver observer = mock(Level.LevelObserver.class);
        level.registerPlayer(player);
        level.addObserver(observer);
        doAnswer(invocation -> {
            level.stop();
            return null;
        }).when(observer).levelWon();

        level.start();
        level.move(player, Direction.EAST);

        verify(observer, times(1)).levelWon();
    }

    @Test
    void doesNotNotifyWhenPelletIsCollectedAndPelletsRemain() {
        Level level = parser.parseMap(Lists.newArrayList("P.."));
        Player player = new PlayerFactory(new PacManSprites()).createPacMan();
        Level.LevelObserver observer = mock(Level.LevelObserver.class);
        level.registerPlayer(player);
        level.addObserver(observer);

        level.start();
        level.move(player, Direction.EAST);

        assertThat(level.remainingPellets()).isEqualTo(1);
        verifyZeroInteractions(observer);
    }

    @Test
    void notifiesLevelWonOnceWhenLastPelletIsCollected() {
        Level level = parser.parseMap(Lists.newArrayList("P.."));
        Player player = new PlayerFactory(new PacManSprites()).createPacMan();
        Level.LevelObserver observer = mock(Level.LevelObserver.class);
        level.registerPlayer(player);
        level.addObserver(observer);
        doAnswer(invocation -> {
            level.stop();
            return null;
        }).when(observer).levelWon();

        level.start();
        level.move(player, Direction.EAST);
        verifyZeroInteractions(observer);

        level.move(player, Direction.EAST);
        level.move(player, Direction.WEST);

        verify(observer, times(1)).levelWon();
    }

    @Test
    void notifiesLevelLostOnceWhenNoPlayersRemainAlive() {
        Level level = parser.parseMap(Lists.newArrayList("P.."));
        Player player = new PlayerFactory(new PacManSprites()).createPacMan();
        Level.LevelObserver observer = mock(Level.LevelObserver.class);
        level.registerPlayer(player);
        level.addObserver(observer);
        doAnswer(invocation -> {
            level.stop();
            return null;
        }).when(observer).levelLost();

        level.start();
        verifyZeroInteractions(observer);
        player.setAlive(false);

        level.move(player, Direction.EAST);
        level.move(player, Direction.WEST);
        level.move(player, Direction.NORTH);

        verify(observer, times(1)).levelLost();
    }

    @Test
    void doesNotNotifyWhenMoveIsCalledWhileLevelIsStopped() {
        Level level = parser.parseMap(Lists.newArrayList("P"));
        Player player = new PlayerFactory(new PacManSprites()).createPacMan();
        Level.LevelObserver observer = mock(Level.LevelObserver.class);
        level.registerPlayer(player);
        level.addObserver(observer);

        level.move(player, Direction.EAST);

        verifyZeroInteractions(observer);
    }
}
