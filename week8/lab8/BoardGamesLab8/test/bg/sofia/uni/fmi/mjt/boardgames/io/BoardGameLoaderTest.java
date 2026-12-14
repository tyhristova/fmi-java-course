package bg.sofia.uni.fmi.mjt.boardgames.io;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardGameLoaderTest {

    private static final String HEADER =
        "ID;Name;Year Published;Min Players;Max Players;"
            + "Play Time;Min Age;Users Rated;Rating Average;"
            + "BGG Rank;Complexity Average;Owned Users;Mechanics;Domains";

    private static final String CATAN =
        "1;Catan;1995;3;4;120;10;5000;7,8;100;2,3;3000;"
            + "Trading, Dice Rolling;Strategy Games";

    private static final String AZUL =
        "2;Azul;2017;2;4;45;8;2000;8,1;50;1,8;1500;"
            + "Tile Placement;Abstract Games";

    @Test
    void testLoadSkipsInvalidRowsAndPreservesOrder() throws IOException {
        String csv = String.join("\n",
            HEADER,
            CATAN,
            "invalid;line",
            "",
            AZUL
        );

        StringReader reader = new StringReader(csv);

        List<BoardGame> games = BoardGameLoader.load(reader);

        assertEquals(2, games.size());
        assertEquals("Catan", games.get(0).name());
        assertEquals("Azul", games.get(1).name());
    }

    @Test
    void testLoadReturnsEmptyListWhenNoValidGames() throws IOException {
        StringReader reader =
            new StringReader(HEADER + "\ninvalid;line");

        List<BoardGame> games = BoardGameLoader.load(reader);

        assertTrue(games.isEmpty());
    }

    @Test
    void testLoadThrowsExceptionForNullReader() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGameLoader.load(null));
    }

    @Test
    void testLoadDoesNotCloseReader() throws IOException {
        StringReader reader =
            new StringReader(HEADER + "\n" + CATAN);

        BoardGameLoader.load(reader);

        assertDoesNotThrow(() -> reader.read());
    }
}
