/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import de.biozentrum.bioinformatik.sequence.Sequence;
import java.awt.Color;
import java.awt.datatransfer.DataFlavor;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author rfs
 */
public class GUIConstants {
	// COLORS
	public static final Color BACKGROUND_COLOR = new Color(194, 224, 255, 200); //Color(44,127,184,100);
	public static final Color BORDER_COLOR = new Color(100, 110, 182, 255);
	public static final Color BUNDLE_COLOR = new Color(0,0,80,255);
	public static final Color[] DEFAULT_GROUP_COLORS = new Color[] {
		new Color(0,0,80),
		new Color(228,26,28),
		new Color(55,126,184),
		new Color(77,175,74),
		new Color(152,78,163),
		new Color(255,127,0),
		//new Color(255,255,51)
		new Color(247,129,191)
		};
	
	// DND support
	public static final DataFlavor SEQUENCE_FLAVOR = new DataFlavor(Sequence.class, "Sequence");
	
	public static final FileNameExtensionFilter ALVIS_FILE_FILTER = new FileNameExtensionFilter("ALVIS files", "alvis", "alv");
	public static final FileNameExtensionFilter PNG_FILE_FILTER = new FileNameExtensionFilter("PNG image", "png");
}
