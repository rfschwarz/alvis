/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import com.general.containerModel.impl.MapDefaultValueDecorator;
import com.general.containerModel.impl.MapListenerDecorator;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.GUIConstants;
import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import org.biojava.bio.alignment.Alignment;

/**
 *
 * @author rfs
 */
public final class AlvisDataModel implements Serializable {
    public static String PROPERTY_ALIGNMENT="alignment";
	public static String PROPERTY_SEQUENCE_GROUPS="sequenceGroups";
	public static String PROPERTY_GROUP_COLORS="groupColors";
    public static final char GAP_CHAR = '-';
	private transient Alignment bjAlignment;
    private MultipleAlignment bzAlignment;
    private transient PropertyChangeSupport pcs = new PropertyChangeSupport(this);
	private Map<Sequence, Integer> sequenceGroups;
	private final static long serialVersionUID=1L;
	private Map<Integer, Color> groupColors;
	
    public AlvisDataModel() {
		groupColors = new HashMap<>();
		setDefaultGroupColors();
    }

	public void setDefaultGroupColors() {
		MapListenerDecorator<Integer, Color> map = MapListenerDecorator.getInstance(groupColors);
		for (int i=0;i<GUIConstants.DEFAULT_GROUP_COLORS.length;i++) {
			map.put(i, GUIConstants.DEFAULT_GROUP_COLORS[i]);
		}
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
     * @param newAlignment the alignment to set
     */
    public void setAlignment(MultipleAlignment newAlignment) {
		MultipleAlignment oldAlignment = this.bzAlignment;
		this.bzAlignment=newAlignment;
		initSequenceGroups();
        this.pcs.firePropertyChange(PROPERTY_ALIGNMENT, oldAlignment, newAlignment);
    }

	/**
	 * @return the sequenceGroupMap
	 */
	public Map<Sequence, Integer> getSequenceGroups() {
		return sequenceGroups;
	}

	/**
	 * Called after the alignment is set to put all sequences in the default group
	 */
	private void initSequenceGroups() {
		Map<Sequence,Integer> oldGroups = this.sequenceGroups;
		this.sequenceGroups = new MapDefaultValueDecorator<>(new HashMap<Sequence,Integer>(), 0);
		MapListenerDecorator<Sequence, Integer> map = MapListenerDecorator.getInstance(sequenceGroups);
		map.setValueIsAdjusting(true);
		map.clear();
		for (Sequence s:bzAlignment.getSequences()) {
			map.put(s, 0);
		}
		map.setValueIsAdjusting(false);
//		this.pcs.firePropertyChange(PROPERTY_SEQUENCE_GROUPS, oldGroups, this.sequenceGroups);
	}

	private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
		pcs = new PropertyChangeSupport(this);
    }	

	/**
	 * @return the groupColors
	 */
	public Map<Integer, Color> getGroupColors() {
		return groupColors;
	}

	/**
	 * @param groupColors the groupColors to set
	 */
	public void setGroupColors(Map<Integer, Color> groupColors) {
		Map<Integer, Color> oldval = this.groupColors;
		this.groupColors = groupColors;
		this.pcs.firePropertyChange(PROPERTY_GROUP_COLORS, oldval, this.groupColors);
	}
}
