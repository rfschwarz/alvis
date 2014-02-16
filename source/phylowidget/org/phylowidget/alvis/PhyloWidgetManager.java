package org.phylowidget.alvis;

/**
 * Author: Asif Tamuri (tamuri@ebi.ac.uk)
 * Date: 14/02/2014 18:29
 */
public class PhyloWidgetManager {

    private PhyloWidgetManager(){}

    private static PhyloWidgetWrapper PHYLOWIDGET_WRAPPER;

    public synchronized static PhyloWidgetWrapper getInstance() {
        if (PHYLOWIDGET_WRAPPER == null) {
            PHYLOWIDGET_WRAPPER = new PhyloWidgetWrapper();
        }
        return PHYLOWIDGET_WRAPPER;
    }
}
