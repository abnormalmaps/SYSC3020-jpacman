package nl.tudelft.jpacman.npc.ghost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.util.Arrays;
import java.util.Optional;

import com.google.common.collect.Lists;
import nl.tudelft.jpacman.board.BoardFactory;
import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.level.Level;
import nl.tudelft.jpacman.level.LevelFactory;
import nl.tudelft.jpacman.level.Player;
import nl.tudelft.jpacman.level.PlayerFactory;
import nl.tudelft.jpacman.points.PointCalculator;
import nl.tudelft.jpacman.sprite.PacManSprites;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests Clyde's movement strategy using levels parsed from maps.
 */
@SuppressWarnings({"magicnumber", "PMD.AvoidDuplicateLiterals"})
class ClydeTest {

    private static final int MAP_SIZE = 20;

    private PacManSprites sprites;
    private GhostMapParser parser;
    private PlayerFactory playerFactory;

    @BeforeEach
    void setUp() {
        sprites = new PacManSprites();
        GhostFactory ghostFactory = new GhostFactory(sprites);
        LevelFactory levelFactory = new LevelFactory(sprites, ghostFactory,
            mock(PointCalculator.class));
        parser = new GhostMapParser(levelFactory, new BoardFactory(sprites),
            ghostFactory);
        playerFactory = new PlayerFactory(sprites);
    }

    /**
     * Checks Clyde's direction using Manhattan distance, then the shortest
     * path direction to or away from the player.
     *
     * @param clydeX Clyde's x coordinate.
     * @param clydeY Clyde's y coordinate.
     * @param playerX The player's x coordinate.
     * @param playerY The player's y coordinate.
     * @param expected The expected direction.
     */
    @ParameterizedTest
    @CsvSource({
        "1, 1, 10, 1, EAST",
        "1, 1, 7, 6, NORTH",
        "19, 1, 1, 1, WEST",
        "2, 2, 6, 2, WEST",
        "10, 10, 2, 10, EAST"
    })
    void choosesDirectionByEuclideanDistance(int clydeX, int clydeY,
                                             int playerX, int playerY,
                                             Direction expected) {
        char[][] map = emptyMap();
        map[clydeX][clydeY] = 'C';
        map[playerX][playerY] = 'P';
        Level level = parser.parseMap(map);
        Player player = playerFactory.createPacMan();
        level.registerPlayer(player);
        Clyde clyde = Navigation.findUnitInBoard(Clyde.class, level.getBoard());

        assertThat(clyde.nextAiMove()).isEqualTo(Optional.of(expected));
    }

    @Test
    void hasNoAiMoveWhenThereIsNoPlayer() {
        char[][] map = emptyMap();
        map[10][10] = 'C';
        Level level = parser.parseMap(map);
        Clyde clyde = Navigation.findUnitInBoard(Clyde.class, level.getBoard());

        assertThat(clyde.nextAiMove()).isEmpty();
    }

    @Test
    void hasNoAiMoveWhenPlayerIsUnreachable() {
        Level level = parser.parseMap(Lists.newArrayList(
            "#####", "#C#P#", "#####", "#####", "#####"));
        Player player = playerFactory.createPacMan();
        level.registerPlayer(player);
        Clyde clyde = Navigation.findUnitInBoard(Clyde.class, level.getBoard());

        assertThat(clyde.nextAiMove()).isEmpty();
    }

    private char[][] emptyMap() {
        char[][] map = new char[MAP_SIZE][MAP_SIZE];
        for (char[] column : map) {
            Arrays.fill(column, ' ');
        }
        return map;
    }
}
