package org.phylowidget.alvis;

/**
 * Author: Asif Tamuri (tamuri@ebi.ac.uk)
 * Date: 14/02/2014 18:29
 */
public class PhyloWidgetManager {

    private PhyloWidgetManager(){}

    private static class Holder {
        public static PhyloWidgetWrapper phyloWidgetWrapper = new PhyloWidgetWrapper();
    }

    public static PhyloWidgetWrapper getPhyloWidgetWrapper() {
        return Holder.phyloWidgetWrapper;
    }
}
