/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package res;

import java.net.URL;
import javax.swing.ImageIcon;

/**
 *
 * @author rfs
 */
public class ResourceManager {
    public static ImageIcon SANDCLOCK_BLACK_SMALL;
    public static ImageIcon SANDCLOCK_BLACK_LARGE;
    public static ImageIcon SANDCLOCK_PURPLE_SMALL;
    public static ImageIcon SANDCLOCK_PURPLE_LARGE;
    public static ImageIcon BACKGROUND_TILE;
    
    // load the resources, if that gets too time consuming remove and put explicitely on a worker thread
    static {
        loadResources();
    }
    
    private ResourceManager() {} // static only
    
    private static void loadResources() {
        SANDCLOCK_BLACK_SMALL = createImageIcon("images/sandclock_black_64x64.gif");
        SANDCLOCK_BLACK_LARGE = createImageIcon("images/sandclock_black_128x128.gif");
        SANDCLOCK_PURPLE_SMALL = createImageIcon("images/sandclock_purple_64x64.gif");
        SANDCLOCK_PURPLE_LARGE = createImageIcon("images/sandclock_purple_128x128.gif");
        BACKGROUND_TILE = createImageIcon("images/background_tile.png");
    }
    
    private static ImageIcon createImageIcon(String resource) {
        ImageIcon icon = null;
        URL imageURL = ResourceManager.class.getResource(resource);
        if (imageURL != null) {
            icon = new ImageIcon(imageURL);
        }        
        return icon;
    }
}
