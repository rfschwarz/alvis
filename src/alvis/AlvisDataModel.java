/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import com.general.containerModel.impl.MapDefaultValueDecorator;
import com.general.containerModel.impl.MapListenerDecorator;
import com.general.gui.dialog.DialogFactory;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.GUIConstants;
import gui.sequencebundle.SequenceBundleColorModel;
import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.io.FileInputStream;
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
	public static String PROPERTY_COLOR_MODEL="groupColors";
    public static final char GAP_CHAR = '-';
	private transient Alignment bjAlignment;
    private MultipleAlignment bzAlignment;
    private transient PropertyChangeSupport pcs = new PropertyChangeSupport(this);
	private final Map<Sequence, Integer> sequenceGroups;
	private final static long serialVersionUID=1L;
	private SequenceBundleColorModel colorModel;
	
    public AlvisDataModel() {
		colorModel = new SequenceBundleColorModel();
		sequenceGroups = new MapDefaultValueDecorator<>(new HashMap<Sequence, Integer>(), 0);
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
		MapListenerDecorator.getInstance(sequenceGroups).clear();
        this.pcs.firePropertyChange(PROPERTY_ALIGNMENT, oldAlignment, newAlignment);
    }

	/**
	 * @return the sequenceGroupMap
	 */
	public Map<Sequence, Integer> getSequenceGroups() {
		return sequenceGroups;
	}

	private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
		pcs = new PropertyChangeSupport(this);
    }	

	/**
	 * @return the groupColors
	 */
	public SequenceBundleColorModel getColorModel() {
		return colorModel;
	}

	/**
	 * @param colorModel
	 */
	public void setColorModel(SequenceBundleColorModel colorModel) {
		SequenceBundleColorModel oldval = this.colorModel;
		if (!oldval.equals(colorModel)) {
			this.colorModel = colorModel;
			this.pcs.firePropertyChange(PROPERTY_COLOR_MODEL, oldval, this.colorModel);
		}
	}
	
	public static AlvisDataModel load(File file) throws IOException, ClassNotFoundException {
		FileInputStream fis = new FileInputStream(file);
		ObjectInputStream ois = new ObjectInputStream(fis);
		AlvisDataModel loadedModel = (AlvisDataModel)ois.readObject();
		ois.close();
		fis.close();
		return loadedModel;
	}
}
