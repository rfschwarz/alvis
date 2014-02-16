package org.phylowidget.alvis;

import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.sequencebundle.SequenceBundleColorModel;
import org.phylowidget.PWContext;
import org.phylowidget.PhyloTree;
import org.phylowidget.PhyloWidget;
import org.phylowidget.tree.PhyloNode;

import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.*;
import java.util.List;

/**
 * Author: Asif Tamuri (tamuri@ebi.ac.uk)
 * Date: 14/02/2014 18:28
 */
public class PhyloWidgetWrapper extends PhyloWidget {

    private Iterable<Sequence> sequences;
    private Map<Sequence, Integer> sequenceGroups;
    private SequenceBundleColorModel colorModel;

    private List<String> selectedNodes = new ArrayList<>();
    private List<PropertyChangeListener> selectNodesChangeListeners = new ArrayList<>();

    public void setTree(PhyloTree tree) {
        getContext().trees().setTree(tree);
    }

    public void setSequences(Iterable<Sequence> sequences) {
        this.sequences = sequences;
    }

    public void setSequenceGroups(Map<Sequence, Integer> groups) {
        this.sequenceGroups = groups;
    }

    public void setColorModel(SequenceBundleColorModel colorModel) {
        this.colorModel = colorModel;
    }

    public String getHighlightColorRGB() {
        Color c = colorModel.getSelectionMarkerColor();
        String rgb = c.getRed() + "," + c.getGreen() + "," + c.getBlue();
        return rgb;
    }

    private PWContext getContext() {
        return super.pwc;
    }

    @SuppressWarnings("unchecked")
    public void update() {
        List<PhyloNode> leaves = getContext().trees().getTree().getAllLeaves();
        for (PhyloNode n : leaves) {
            for (Sequence s : sequences) {
                if (s.getName().equals(n.getLabel()) && sequenceGroups.containsKey(s)) {
                    int g = sequenceGroups.get(s);
                    Color c = colorModel.get(g);
                    String rgb = c.getRed() + "," + c.getGreen() + "," + c.getBlue();
                    n.setAnnotation("ncol", rgb);
                    n.setAnnotation("ncolsave", rgb);
                    n.setAnnotation("lcol", rgb);
                    n.setAnnotation("lcolsave", rgb);
                }
            }
        }
    }

    public int[] getSelectedIndices() {
        int[] out = new int[this.selectedNodes.size()];
        int offset = 0;
        int pos = 0;
        for (Sequence s : this.sequences) {
            if (this.selectedNodes.contains(s.getName())) {
                out[pos++] = offset;
            }
            offset++;
        }

        return out;
    }

    public void setSelectedIndices(int[] selectedIndices) {



    }

    public List<String> getSelectedNodes() {
        return this.selectedNodes;
    }

    public void setSelectedNodes(List<String> nodes) {
        boolean change = false;

        if (nodes == null) {
            if (this.selectedNodes.size() > 0) change = true;
            this.selectedNodes.clear();
        } else {
            // remove missing items
            Iterator<String> it = this.selectedNodes.iterator();
            while (it.hasNext()) {
                String nodeLabel = it.next();

                if (!nodes.contains(nodeLabel)) {
                    it.remove();
                    change = true;
                }
            }

            // add missing items
            for (String n : nodes) {
                if (!this.selectedNodes.contains(n)) {
                    this.selectedNodes.add(n);
                    change = true;
                }
            }
        }

        if (change) {
            for (PropertyChangeListener l : this.selectNodesChangeListeners) {
                l.propertyChange(new PropertyChangeEvent(this, "selectedNodes", null, null));
            }
        }
    }

    public void addTreeSelectionListener(PropertyChangeListener listener) {
        if (!this.selectNodesChangeListeners.contains(listener)) {
            this.selectNodesChangeListeners.add(listener);
        }
    }

    public void removeTreeSelectionListener(PropertyChangeListener listener) {
        Iterator<PropertyChangeListener> it = this.selectNodesChangeListeners.iterator();

        while (it.hasNext()) {
            if (it.next() == listener) {
                it.remove();
            }
        }
    }
}
