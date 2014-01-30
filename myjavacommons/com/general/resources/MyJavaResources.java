package com.general.resources;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */



import java.net.URL;
import javax.swing.ImageIcon;

/**
 *
 * @author rfs
 */
public class MyJavaResources {
    public static ImageIcon OK_32x32;
	public static ImageIcon NOTOK_32x32;
	
    
    // load the resources, if that gets too time consuming remove and put explicitely on a worker thread
    static {
        loadResources();
    }
    
	private MyJavaResources() {} // static only
    
    private static void loadResources() {
		OK_32x32=createImageIcon("images/ok_32x32.png");
		NOTOK_32x32=createImageIcon("images/cancel_32x32.png");
	}
    
    private static ImageIcon createImageIcon(String resource) {
        ImageIcon icon = null;
        URL imageURL = MyJavaResources.class.getResource(resource);
        if (imageURL != null) {
            icon = new ImageIcon(imageURL);
        }        
        return icon;
    }
}
