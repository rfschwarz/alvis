package org.phylowidget.alvis;

import java.awt.Dimension;
import org.phylowidget.PWContext;
import org.phylowidget.PWPlatform;

/**
 * Author: Asif Tamuri (tamuri@ebi.ac.uk)
 * Date: 14/02/2014 18:29
 */
public class PhyloWidgetManager {

    private PhyloWidgetManager(){}

    public static PhyloWidgetWrapper createPhyloWidgetWrapper() {
		PhyloWidgetExtension papplet = new PhyloWidgetExtension();
		PhyloWidgetWrapper wrapper = new PhyloWidgetWrapper(papplet);
		wrapper.setSize(new Dimension(1000,1000));
        papplet.init();
        PWContext pwc = (PWContext) PWPlatform.getInstance().registerApp(papplet);
        // context-subtree.xml
        pwc.config().setMenus("context-alvis.xml;dock.xml;toolbar-alvis.xml");
		return wrapper;
    }
}
