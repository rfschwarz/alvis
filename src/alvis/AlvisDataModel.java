/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import org.biojava.bio.symbol.Alignment;

/**
 *
 * @author rfs
 */
public class AlvisDataModel {
    private Alignment bjAlignment;
    private MultipleAlignment bzAlignment;
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    public static String ALIGNMENT="alignment";
    public static final char GAP_CHAR = '-';
    
    public AlvisDataModel() {
        
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
    }
    public void addPropertyChangeListener(String property, PropertyChangeListener listener) {
         this.pcs.addPropertyChangeListener(property, listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
         this.pcs.removePropertyChangeListener(listener);
    }    

    /**
     * @return the bjAlignment
     */
    public Alignment getBjAlignment() {
        return bjAlignment;
    }

    /**
     * @param bjAlignment the bjAlignment to set
     */
    public void setBjAlignment(Alignment bjAlignment) {
        this.bjAlignment = bjAlignment;
    }

    /**
     * @return the bzAlignment
     */
    public MultipleAlignment getBzAlignment() {
        return bzAlignment;
    }

    /**
     * @param bzAlignment the bzAlignment to set
     */
    public void setBzAlignment(MultipleAlignment bzAlignment) {
        this.pcs.firePropertyChange(ALIGNMENT, this.bzAlignment, this.bzAlignment=bzAlignment);
    }

}
