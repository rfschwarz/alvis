package gui;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */



import com.general.utils.GUIutils;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.swing.Icon;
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
	
    
    // load the resources, if that gets too time consuming remove and put explicitely on a worker thread
    static {
        loadResources();
    }
    
	public static void init(){} // to force loading if desires
	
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
			Font font = new Font("sans serif", Font.PLAIN, 9);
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
	
	public static Icon createColoredSquare(int size, Color color){
		return new ColoredSquareIcon(size, color);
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

	private static class ColoredSquareIcon implements Icon {
		private int size;
		private Color color;
		public ColoredSquareIcon(int size, Color color) {
			this.size=size;
			this.color=color;
		}
		
		@Override
		public void paintIcon(Component c, Graphics g, int x, int y) {
			Graphics2D gc = (Graphics2D)g;
			gc.setColor(color);
			gc.fillRect(2, y, getIconWidth(), getIconHeight());
		}

		@Override
		public int getIconWidth() {
			return size;
		}

		@Override
		public int getIconHeight() {
			return size;
		}
		
	}	
}
