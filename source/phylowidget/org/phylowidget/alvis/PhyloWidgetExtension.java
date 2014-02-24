/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package org.phylowidget.alvis;

import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.sequencebundle.SequenceBundleColorModel;
import java.awt.Color;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.phylowidget.PWContext;
import org.phylowidget.PhyloTree;
import org.phylowidget.PhyloWidget;
import org.phylowidget.UsefulConstants;
import org.phylowidget.tree.PhyloNode;
import org.phylowidget.ui.PhyloUI;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class PhyloWidgetExtension extends PhyloWidget implements AlvisPhyloWidgetAPI{
    private Iterable<Sequence> sequences;
    private Map<Sequence, Integer> sequenceGroups;
    private SequenceBundleColorModel colorModel;
    private final Set<Integer> selectedNodes = new HashSet<>();
    private final List<PropertyChangeListener> propertyChangeListeners = new ArrayList<>();

    /* These are supplied by Alvis data model */

    public void setSequences(Iterable<Sequence> sequences) {
        this.sequences = sequences;
    }

    public void setSequenceGroups(Map<Sequence, Integer> groups) {
        this.sequenceGroups = groups;
    }

    public void setColorModel(SequenceBundleColorModel colorModel) {
        this.colorModel = colorModel;
    }

    private PWContext getContext() {
        return this.pwc;
    }

    public void setTree(PhyloTree tree) {
        getContext().trees().setTree(tree);
    }

    public String getHighlightColorRGB() {
        Color c = colorModel.getSelectionColor();
        return c.getRed() + "," + c.getGreen() + "," + c.getBlue();
    }

    /*
    after making any change to the selected nodes, or the Alvis group
    assignment or colours, you need to call this method
     */
    @SuppressWarnings("unchecked")
    public void update() {
        if (sequences == null) return;

        PhyloTree tree = (PhyloTree) getContext().trees().getTree();
        List<PhyloNode> leaves = tree.getAllLeaves();
        for (PhyloNode n : leaves) {

            int seqpos = 0;
            for (Sequence s : sequences) {
                if (s.getName().equals(n.getLabel())) {
                    int g = sequenceGroups.get(s);
                    Color c = colorModel.get(g);
                    String rgb = c.getRed() + "," + c.getGreen() + "," + c.getBlue();
                    n.setAnnotation("alvisgrpcol", rgb);
                    if (selectedNodes.contains(seqpos)) {
                        //n.setAnnotation("lcol", getHighlightColorRGB());
                        n.setAnnotation("ncol", getHighlightColorRGB());
                        n.setAnnotation("nsh", "triangle");
                        // n.setAnnotation("bcol", getHighlightColorRGB());
                    } else {
                        n.setAnnotation("ncol", rgb);
                        n.setAnnotation("lcol", rgb);
                        n.setAnnotation("bcol", null);
                        n.setAnnotation("nsh", null);
                    }
                }
                seqpos++;
            }
        }
    }

    public int[] getSelectedIndices() {
        int[] out = new int[selectedNodes.size()];
        int pos = 0;
        for (int index : selectedNodes) out[pos++] = index;
        return out;
    }

    public void setSelectedIndices(int[] selectedIndices, boolean fireEvent) {
        if (sequences == null) return;

        boolean change = false;
        if (selectedIndices.length == 0) {
            if (!selectedNodes.isEmpty()) {
                selectedNodes.clear();
                change = true;
            }
        } else {
            // add new selected to list
            for (int i : selectedIndices) {
                if (!selectedNodes.contains(i)) {
                    selectedNodes.add(i);
                    change = true;
                }
            }

            // remove missing from list
            Iterator<Integer> it = selectedNodes.iterator();

            while (it.hasNext()) {
                int index = it.next();
                boolean found = false;
                for (int i = 0; i < selectedIndices.length; i++) {
                    if (selectedIndices[i] == index) {
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    it.remove();
                    change = true;
                }
            }
        }

        if (change) {
            update();
            if (fireEvent) {
                for (PropertyChangeListener l : propertyChangeListeners) {
                    l.propertyChange(new PropertyChangeEvent(this, "selectedNodes", null, getSelectedIndices()));
                }
            }
        }

    }

    /* Alvis should use this method - it will suppress firing of event */
    public void setSelectedIndices(int[] selectedIndices) {
        setSelectedIndices(selectedIndices, false);
    }

    public void setSelectedNode(PhyloNode node, boolean add) {
        if (this.sequences == null) return;

        // if no node selected
        if (node == null) {
            // if we're not adding nodes
            if (!add) {
                // clear selection
                setSelectedIndices(new int[0], true);
            }
        } else {
            // get the sequence number of the selected nodes
            PhyloTree tree = node.getTree();
            List<PhyloNode> leaves = tree.getAllLeaves(node);
            List<String> labels = new ArrayList<>();
            for (PhyloNode n : leaves) labels.add(n.getLabel());

            // collect the sequence numbers
            Set<Integer> newSelection = new HashSet<>();

            // if we're adding to the selection, keep the current selection
            if (add) newSelection.addAll(this.selectedNodes);

            Iterator<Sequence> it = sequences.iterator();
            int offset = 0;
            while (it.hasNext()) {
                String sequenceName = it.next().getName();
                if (labels.contains(sequenceName)) {
                    newSelection.add(offset);
                }
                offset++;
            }

            int[] selected = new int[newSelection.size()];
            offset = 0;
            for (int s : newSelection) {
                selected[offset++] = s;
            }

            Arrays.sort(selected);
            setSelectedIndices(selected, true);
        }
    }


    public void addTreeSelectionListener(PropertyChangeListener listener) {
        if (!this.propertyChangeListeners.contains(listener)) {
            this.propertyChangeListeners.add(listener);
        }
    }

    public void removeTreeSelectionListener(PropertyChangeListener listener) {
        Iterator<PropertyChangeListener> it = this.propertyChangeListeners.iterator();
        while (it.hasNext()) if (it.next() == listener) it.remove();
    }

	@Override
	public PhyloUI getUI() {
		return this.getContext().ui();
	}
	
	
}
