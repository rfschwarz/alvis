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
    private Set<Integer> selectedNodes = new HashSet<>();
    private List<PropertyChangeListener> propertyChangeListeners = new ArrayList<>();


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
        return super.pwc;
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
        PhyloTree tree = (PhyloTree) getContext().trees().getTree();
        List<PhyloNode> leaves = tree.getAllLeaves();
        for (PhyloNode n : leaves) {

            int seqpos = 0;
            for (Sequence s : sequences) {
                if (s.getName().equals(n.getLabel()) && sequenceGroups.containsKey(s)) {
                    int g = sequenceGroups.get(s);
                    Color c = colorModel.get(g);
                    String rgb = c.getRed() + "," + c.getGreen() + "," + c.getBlue();
                    n.setAnnotation("alvisgrpcol", rgb);
                    if (selectedNodes.contains(seqpos)) {
                        n.setAnnotation("lcol", getHighlightColorRGB());
                        n.setAnnotation("ncol", getHighlightColorRGB());
                        // n.setAnnotation("bcol", getHighlightColorRGB());

                    } else {
                        n.setAnnotation("ncol", rgb);
                        n.setAnnotation("lcol", rgb);
                        n.setAnnotation("bcol", null);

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


    public void setSelectedNode(PhyloNode selectedNode) {
        if (selectedNode == null) {
            setSelectedIndices(new int[0], true);
        } else {
            PhyloTree tree = selectedNode.getTree();
            List<PhyloNode> leaves = tree.getAllLeaves(selectedNode);
            List<String> labels = new ArrayList<>();
            for (PhyloNode n : leaves) labels.add(n.getLabel());
            int[] selected = new int[leaves.size()];
            int pos = 0;
            int offset = 0;
            Iterator<Sequence> it = sequences.iterator();
            while (it.hasNext()) {
                Sequence s = it.next();
                String name = s.getName();
                if (labels.contains(name)) {
                    selected[pos++] = offset;
                }
                offset++;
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

    public void setSelectedNode(PhyloNode node, boolean add) {
        if (node == null) {
            // don't do anything
        } else {
            if (!add) {
                setSelectedNode(node);
            } else {
                PhyloTree tree = node.getTree();
                List<PhyloNode> leaves = tree.getAllLeaves(node);
                List<String> labels = new ArrayList<>();
                for (PhyloNode n : leaves) labels.add(n.getLabel());
                int[] selected = new int[leaves.size()];
                int pos = 0;
                int offset = 0;
                Iterator<Sequence> it = sequences.iterator();
                while (it.hasNext()) {
                    Sequence s = it.next();
                    String name = s.getName();
                    if (labels.contains(name)) {
                        selected[pos++] = offset;
                    }
                    offset++;
                }
                Arrays.sort(selected);

                Set<Integer> mergedSet = new HashSet<>();
                for (int i : selected) {
                    mergedSet.add(i);
                }
                for (int i : selectedNodes) {
                    mergedSet.add(i);
                }
                int[] newsel = new int[mergedSet.size()];
                pos = 0;
                for (int i : mergedSet) {
                    newsel[pos++] = i;
                }
                setSelectedIndices(newsel, true);
            }
        }
    }
}
