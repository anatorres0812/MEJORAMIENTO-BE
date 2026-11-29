package pe.edu.vallegrande.vgmsgestionacademica.util;

import java.awt.Color;

/**
 * Named colour constants for the system's PDF export style.
 *
 * Both student and enrollment PDF generators use an identical blue-on-white
 * theme. Keeping the RGB values here prevents the three colours from being
 * repeated in every generator class and makes a future theme change a
 * single-file edit.
 */
public final class PdfStyle {

    /** Dark navy blue used for the document title banner background. */
    public static final Color TITLE_BG    = new Color(13,  71,  161);

    /** Medium blue used for the data-table header row background. */
    public static final Color HEADER_BG   = new Color(21,  101, 192);

    /** Light blue used for even data rows (zebra striping). */
    public static final Color EVEN_ROW_BG = new Color(227, 242, 253);

    // ── Layout constants shared by student and enrollment PDF generators ──

    /** Font size for the report title in the banner. */
    public static final int   TITLE_FONT_SIZE   = 16;
    /** Font size for data-table header cells. */
    public static final int   HEADER_FONT_SIZE  = 8;
    /** Font size for data-table body cells. */
    public static final int   DATA_FONT_SIZE    = 7;
    /** Font size for the footer line. */
    public static final int   FOOTER_FONT_SIZE  = 8;

    /** Padding applied to the title banner cell. */
    public static final float TITLE_PADDING     = 12f;
    /** Spacing below the title paragraph so the banner separates from the table. */
    public static final float TITLE_SPACING_AFTER = 15f;
    /** Spacing above the data table. */
    public static final float TABLE_SPACING_BEFORE = 8f;
    /** Padding applied to data-table header cells. */
    public static final float HEADER_CELL_PADDING = 6f;
    /** Padding applied to data-table body cells. */
    public static final float DATA_CELL_PADDING   = 5f;
    /** Spacing above the footer paragraph. */
    public static final float FOOTER_SPACING_BEFORE = 10f;

    private PdfStyle() {}
}
