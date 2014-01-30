/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.Map;
import org.biojava.bio.alignment.Alignment;

/**
 *
 * @author rfs
 */
public class AlvisDataModel {
    public static String PROPERTY_ALIGNMENT="alignment";
    public static final char GAP_CHAR = '-';
	private Alignment bjAlignment;
    private MultipleAlignment bzAlignment;
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
	private final Map<Sequence, Integer> sequenceGroupMap = new HashMap<>();
	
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
    public MultipleAlignment getAlignment() {
        return bzAlignment;
    }

    /**
     * @param bzAlignment the bzAlignment to set
     */
    public void setAlignment(MultipleAlignment bzAlignment) {
		sequenceGroupMap.clear();
        this.pcs.firePropertyChange(PROPERTY_ALIGNMENT, this.bzAlignment, this.bzAlignment=bzAlignment);
    }

	/**
	 * @return the sequenceGroupMap
	 */
	public Map<Sequence, Integer> getSequenceGroupMap() {
		return sequenceGroupMap;
	}

}
