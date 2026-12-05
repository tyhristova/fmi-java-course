package bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlainCellRendererTest {
    @Test
    void appendCellAppendsSymbolToExistingOutput() {
        CellRenderer renderer = new PlainCellRenderer();
        StringBuilder output = new StringBuilder("ABC");

        renderer.appendCell(output, '@', 0);

        assertEquals("ABC@", output.toString(), "Renderer should append the symbol to the existing output");
    }
}
