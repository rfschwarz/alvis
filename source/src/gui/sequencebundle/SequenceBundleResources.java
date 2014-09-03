/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class SequenceBundleResources {
	public static Font SB_FONT_REGULAR;
	public static Font SB_FONT_ITALIC;
	public static Font SB_FONT_BOLD;
	public static Font SB_FONT_BOLDITALIC;
	
    // load the resources, if that gets too time consuming remove and put explicitely on a worker thread
    static {
        loadResources();
    }
    
	public static void init(){} // to force loading if desired

	private static void loadResources() {
		SB_FONT_REGULAR = createFont("/res/fonts/notosans/NotoSans-Regular.ttf");
		SB_FONT_BOLD = createFont("/res/fonts/notosans/NotoSans-Bold.ttf");
		SB_FONT_ITALIC = createFont("/res/fonts/notosans/NotoSans-Italic.ttf");
		SB_FONT_BOLDITALIC = createFont("/res/fonts/notosans/NotoSans-BoldItalic.ttf");
	}

	private static Font createFont(String path) {
		Font font;
		try {
		  InputStream is = SequenceBundleResources.class.getResourceAsStream(path);
		  font = Font.createFont(Font.TRUETYPE_FONT, is);
		  font = font.deriveFont(12.0f);
		  GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
		} catch (FontFormatException | IOException ex) {
		  font = new Font("serif", Font.PLAIN, 24);
		}
		return font;
	}
	
}
