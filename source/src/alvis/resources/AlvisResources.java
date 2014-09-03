package alvis.resources;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */



import com.general.utils.GUIutils;
import gui.GUIConstants;
import gui.sequencebundle.SequenceBundleResources;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.swing.ImageIcon;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class AlvisResources {
    public static ImageIcon SANDCLOCK_BLACK_64x64;
    public static ImageIcon SANDCLOCK_BLACK_128x128;
    public static ImageIcon SANDCLOCK_PURPLE_64x64;
    public static ImageIcon SANDCLOCK_PURPLE_128x128;
    public static ImageIcon BACKGROUND_TILE;
	public static ImageIcon DNA_128x128;
	public static ImageIcon DNA_64x64;
	public static ImageIcon DNA_48x48;	
	public static ImageIcon DNA_32x32;
	public static ImageIcon ALVIS_LOGO_32x32;
	public static ImageIcon ALVIS_LOGO_48x48;
	public static ImageIcon ALVIS_SPLASH;
	public static Font DEFAULT_FONT = SequenceBundleResources.SB_FONT_REGULAR.deriveFont(12.0f);
	
    
    // load the resources, if that gets too time consuming remove and put explicitely on a worker thread
    static {
        loadResources();
    }
    
	public static void init(){} // to force loading if desired
	
	public static Image createDnDIcon() {
		return createDnDIcon(0);
	}
	public static Image createDnDIcon(int n){
		int imageWidth = 48;
		int imageHeight = 48;
		BufferedImage img = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);
		g.drawImage(DNA_48x48.getImage(), 0,0, (int)(imageWidth*0.9), (int)(imageHeight*0.9), null);
		if (n>0){
			Font font = DEFAULT_FONT.deriveFont(9.0f);
			g.setFont(font);
			g.setColor(GUIConstants.TEXT_COLOR);
			FontMetrics fm = g.getFontMetrics();
			String text = Integer.toString(n);
			text += " seq";
			g.drawString(text, imageWidth - fm.stringWidth(text), imageHeight-2);
		}
		g.dispose();
		return img;
	}
	
	private AlvisResources() {} // static only
    
    private static void loadResources() {
        SANDCLOCK_BLACK_64x64 = createImageIcon("/res/images/sandclock_black_64x64.gif");
        SANDCLOCK_BLACK_128x128 = createImageIcon("/res/images/sandclock_black_128x128.gif");
        SANDCLOCK_PURPLE_64x64 = createImageIcon("/res/images/sandclock_purple_64x64.gif");
        SANDCLOCK_PURPLE_128x128 = createImageIcon("/res/images/sandclock_purple_128x128.gif");
        BACKGROUND_TILE = createImageIcon("/res/images/background_tile.png");
		DNA_128x128 = createImageIcon("/res/images/dna-icon_128x128.png");
		DNA_64x64=createImageIcon("/res/images/dna-icon_64x64.png");
		DNA_48x48=createImageIcon("/res/images/dna-icon_48x48.png");
		DNA_32x32=createImageIcon("/res/images/dna-icon_32x32.png");
		ALVIS_LOGO_32x32=createImageIcon("/res/images/alvis_icon_32x32.png");
		ALVIS_LOGO_48x48=createImageIcon("/res/images/alvis_icon_48x48.png");
		ALVIS_SPLASH=createImageIcon("/res/images/alvis_splash.png");
	}
    
    private static ImageIcon createImageIcon(String resource) {
        ImageIcon icon = null;
        URL imageURL = AlvisResources.class.getResource(resource);
        if (imageURL != null) {
            icon = new ImageIcon(imageURL);
        }        
        return icon;
    }

}
