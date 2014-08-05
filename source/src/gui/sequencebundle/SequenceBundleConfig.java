/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle;

import com.general.containerModel.impl.MapDefaultValueDecorator;
import de.biozentrum.bioinformatik.alignment.visibility.SequenceVisibilityModel;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class SequenceBundleConfig {
	public static final String PROP_GAPCHAR = "PROP_GAPCHAR";
	public static final String PROP_BUNDLEINDENT = "PROP_BUNDLEINDENT";
	public static final String PROP_CELLWIDTH = "PROP_CELLWIDTH";
	public static final String PROP_CELLHEIGHT = "PROP_CELLHEIGHT";
	public static final String PROP_MAXBUNDLEWIDTH = "PROP_MAXBUNDLEWIDTH";
	public static final String PROP_TANGL = "PROP_TANGL"; // bundle curvature left and right
	public static final String PROP_TANGR = "PROP_TANGR";
	public static final String PROP_HORIZONTALEXTENT = "PROP_HORIZONTALEXTENT"; // amount of horizontal "straightness" in the curve in pixel
	public static final String PROP_SELECTIONENABLED="PROP_SELECTIONENABLED";	
	public static final String PROP_AUTOMATICREDRAW="PROP_AUTOMATICREDRAW";
	public static final String PROP_SHOWCONSENSUS="PROP_SHOWCONSENSUS";
	public static final String PROP_SHOWSELECTION="PROP_SHOWSELECTION";
	public static final String PROP_COLORMODEL = "PROP_COLORMODEL";
	public static final String PROP_SEQUENCEVISIBILITYMODEL = "PROP_SEQUENCEVISIBILITYMODEL";
	public static final String PROP_GROUPVISIBILITY = "PROP_GROUPVISIBILITY";
	
	char gapChar = '-';
	int bundleIndent = 150;
	int cellWidth = 15;
	int maxBundleWidth = 15;	
	int cellHeight = maxBundleWidth + 4;
	

	int tangL = 20;
	int tangR = 20;
	int horizontalExtent = 0;
	boolean selectionEnabled = true;
	boolean automaticRedraw = true;
	boolean showConsensus = false;
	boolean showSelection = true;
	SequenceBundleColorModel colorModel = new SequenceBundleColorModel();
	SequenceVisibilityModel sequenceVisibilityModel = new SequenceVisibilityModel();
	Map<Integer, Boolean> groupVisibility = new MapDefaultValueDecorator<>(new HashMap<Integer, Boolean>(), true);
	
	private final transient PropertyChangeSupport propertyChangeSupport = new java.beans.PropertyChangeSupport(this);

	public char getGapChar() {
		return gapChar;
	}

	public void setGapChar(char gapChar) {
		char oldGapChar = this.gapChar;
		this.gapChar = gapChar;
		propertyChangeSupport.firePropertyChange(PROP_GAPCHAR, oldGapChar, gapChar);
	}

	public int getBundleIndent() {
		return bundleIndent;
	}

	public void setBundleIndent(int bundleIndent) {
		int oldBundleIndent = this.bundleIndent;
//		this.bundleIndent = bundleIndent + cellWidth/2;
		this.bundleIndent = bundleIndent;
		propertyChangeSupport.firePropertyChange(PROP_BUNDLEINDENT, oldBundleIndent, bundleIndent);
	}

	public int getCellWidth() {
		return cellWidth;
	}

	public void setCellWidth(int cellWidth) {
		int oldCellWidth = this.cellWidth;
		this.cellWidth = cellWidth;
		propertyChangeSupport.firePropertyChange(PROP_CELLWIDTH, oldCellWidth, cellWidth);
	}

	public int getCellHeight() {
		return cellHeight;
	}

	public void setCellHeight(int cellHeight) {
		int oldCellHeight = this.cellHeight;
		this.cellHeight = cellHeight;
		propertyChangeSupport.firePropertyChange(PROP_CELLHEIGHT, oldCellHeight, cellHeight);
	}

	public int getMaxBundleWidth() {
		return maxBundleWidth;
	}

	public void setMaxBundleWidth(int maxBundleWidth) {
		int oldMaxBundleWidth = this.maxBundleWidth;
		this.maxBundleWidth = maxBundleWidth;
		propertyChangeSupport.firePropertyChange(PROP_MAXBUNDLEWIDTH, oldMaxBundleWidth, maxBundleWidth);
	}

	public int getTangL() {
		return tangL;
	}

	public void setTangL(int tangL) {
		int oldTangL = this.tangL;
		this.tangL = tangL;
		propertyChangeSupport.firePropertyChange(PROP_TANGL, oldTangL, tangL);
	}

	public int getTangR() {
		return tangR;
	}

	public void setTangR(int tangR) {
		int oldTangR = this.tangR;
		this.tangR = tangR;
		propertyChangeSupport.firePropertyChange(PROP_TANGR, oldTangR, tangR);
	}

	public int getHorizontalExtent() {
		return horizontalExtent;
	}

	public void setHorizontalExtent(int horizontalExtent) {
		int oldHorizontalExtent = this.horizontalExtent;
		this.horizontalExtent = horizontalExtent;
		propertyChangeSupport.firePropertyChange(PROP_HORIZONTALEXTENT, oldHorizontalExtent, horizontalExtent);
	}

	public boolean isSelectionEnabled() {
		return selectionEnabled;
	}

	public void setSelectionEnabled(boolean selectionEnabled) {
		boolean oldSelectionEnabled = this.selectionEnabled;
		this.selectionEnabled = selectionEnabled;
		propertyChangeSupport.firePropertyChange(PROP_SELECTIONENABLED, oldSelectionEnabled, selectionEnabled);
	}

	public boolean isAutomaticRedraw() {
		return automaticRedraw;
	}

	public void setAutomaticRedraw(boolean automaticRedraw) {
		boolean oldAutomaticRedraw = this.automaticRedraw;
		this.automaticRedraw = automaticRedraw;
		propertyChangeSupport.firePropertyChange(PROP_AUTOMATICREDRAW, oldAutomaticRedraw, automaticRedraw);
	}

	public boolean isShowConsensus() {
		return showConsensus;
	}

	public void setShowConsensus(boolean showConsensus) {
		boolean oldShowConsensus = this.showConsensus;
		this.showConsensus = showConsensus;
		propertyChangeSupport.firePropertyChange(PROP_SHOWCONSENSUS, oldShowConsensus, showConsensus);
	}

	public boolean isShowSelection() {
		return showSelection;
	}

	public void setShowSelection(boolean showSelection) {
		boolean oldShowSelection = this.showSelection;
		this.showSelection = showSelection;
		propertyChangeSupport.firePropertyChange(PROP_SHOWSELECTION, oldShowSelection, showSelection);
	}

	public SequenceBundleColorModel getColorModel() {
		return colorModel;
	}

	public void setColorModel(SequenceBundleColorModel colorModel) {
		gui.sequencebundle.SequenceBundleColorModel oldColorModel = this.colorModel;
		this.colorModel = colorModel;
		propertyChangeSupport.firePropertyChange(PROP_COLORMODEL, oldColorModel, colorModel);
	}

	public SequenceVisibilityModel getSequenceVisibilityModel() {
		return sequenceVisibilityModel;
	}

	public void setSequenceVisibilityModel(SequenceVisibilityModel sequenceVisibilityModel) {
		de.biozentrum.bioinformatik.alignment.visibility.SequenceVisibilityModel oldSequenceVisibilityModel = this.sequenceVisibilityModel;
		this.sequenceVisibilityModel = sequenceVisibilityModel;
		propertyChangeSupport.firePropertyChange(PROP_SEQUENCEVISIBILITYMODEL, oldSequenceVisibilityModel, sequenceVisibilityModel);
	}

	public Map<Integer, Boolean> getGroupVisibility() {
		return groupVisibility;
	}

	public boolean isShowingGroup(int group){
		return groupVisibility.get(group);
	}
	
	public void setShowingGroup(int group, boolean value){
		Boolean oldval = groupVisibility.get(group);
		groupVisibility.put(group, value);
		propertyChangeSupport.firePropertyChange(PROP_GROUPVISIBILITY, oldval, (Boolean)value);
	}
	

	public void addPropertyChangeListener(PropertyChangeListener listener) {
		propertyChangeSupport.addPropertyChangeListener(listener);
	}

	public void removePropertyChangeListener(PropertyChangeListener listener) {
		propertyChangeSupport.removePropertyChangeListener(listener);
	}

	public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
		propertyChangeSupport.addPropertyChangeListener(propertyName, listener);
	}

	public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
		propertyChangeSupport.removePropertyChangeListener(propertyName, listener);
	}
	
	
}
