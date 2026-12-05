package bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnsiColorCellRendererTest {

    @Test
    void appendCellAppendsAnsiColorCodeAndSymbol() {
        CellRenderer renderer = new AnsiColorCellRenderer();
        StringBuilder output = new StringBuilder("ABC");
        int rgb = Color.RED.getRGB();

        renderer.appendCell(output, '@', rgb);

        assertEquals("ABC\u001B[38;2;255;0;0m@", output.toString(),
            "Renderer should append the correct ANSI RGB code and symbol"
        );
    }

    @Test
    void appendCellAppendsMultipleColoredSymbols() {
        CellRenderer renderer = new AnsiColorCellRenderer();
        StringBuilder output = new StringBuilder();

        renderer.appendCell(output, '@', Color.RED.getRGB());
        renderer.appendCell(output, '#', Color.BLUE.getRGB());

        assertEquals(
            "\u001B[38;2;255;0;0m@\u001B[38;2;0;0;255m#", output.toString(),
            "Each symbol should have its own ANSI RGB color code"
        );
    }

    @Test
    void appendCellThrowsWhenOutputIsNull() {
        CellRenderer renderer = new AnsiColorCellRenderer();

        assertThrows(IllegalArgumentException.class,
            () -> renderer.appendCell(null, '@', Color.RED.getRGB()),
            "Null output should be rejected"
        );
    }

    @Test
    void endRowAppendsResetCodeWithoutNewline() {
        CellRenderer renderer = new AnsiColorCellRenderer();
        StringBuilder output = new StringBuilder("ABC");

        renderer.endRow(output);

        assertEquals("ABC\u001B[0m", output.toString(),
            "End of row should append only the ANSI reset code");
    }

    @Test
    void endRowThrowsWhenOutputIsNull() {
        CellRenderer renderer = new AnsiColorCellRenderer();

        assertThrows(IllegalArgumentException.class,
            () -> renderer.endRow(null),
            "Null output should be rejected when ending a row"
        );
    }

    @Test
    void appendCellIgnoresAlphaChannel() {
        CellRenderer renderer = new AnsiColorCellRenderer();

        StringBuilder transparentOutput = new StringBuilder();
        StringBuilder opaqueOutput = new StringBuilder();

        int transparentRgb = new Color(100, 150, 200, 0).getRGB();
        int opaqueRgb = new Color(100, 150, 200, 255).getRGB();

        renderer.appendCell(transparentOutput, '@', transparentRgb);
        renderer.appendCell(opaqueOutput, '@', opaqueRgb);

        assertEquals("\u001B[38;2;100;150;200m@",
            transparentOutput.toString(),
            "Renderer should use only RGB components"
        );

        assertEquals(opaqueOutput.toString(), transparentOutput.toString(),
            "Alpha channel should not affect the rendered color"
        );
    }
}