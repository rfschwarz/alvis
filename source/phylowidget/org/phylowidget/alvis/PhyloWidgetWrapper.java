package org.phylowidget.alvis;

import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.sequencebundle.SequenceBundleColorModel;
import org.phylowidget.PWContext;
import org.phylowidget.PhyloTree;
import org.phylowidget.PhyloWidget;
import org.phylowidget.tree.PhyloNode;

import java.awt.*;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Author: Asif Tamuri (tamuri@ebi.ac.uk)
 * Date: 14/02/2014 18:28
 */
public class PhyloWidgetWrapper extends PhyloWidget {

    private List<Sequence> sequences = new ArrayList<>();
    private Map<Sequence, Integer> sequenceGroups = new HashMap<>();
    private SequenceBundleColorModel colorModel;

    public void setTree(PhyloTree tree) {
        super.pwc.trees().setTree(tree);
    }

    public void setSequences(Iterable<Sequence> sequences) {
        this.sequences.clear();
        for (Sequence s : sequences) {
            this.sequences.add(s);
        }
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

    public void update() {
        List leaves = getContext().trees().getTree().getAllLeaves();
        for (Object leaf : leaves) {
            PhyloNode n = (PhyloNode) leaf;
            String name = n.getLabel();

            for (Sequence s : sequences) {
                if (s.getName().equals(name) && sequenceGroups.containsKey(s)) {
                    int g = sequenceGroups.get(s);
                    Color c = colorModel.get(g);
                    String rgb = c.getRed() + "," + c.getGreen() + "," + c.getBlue();
                    n.setAnnotation("ncol", rgb);
                    n.setAnnotation("lcol", rgb);
                }
            }
        }
    }

    public int[] getSelectedIndices() {
        return new int[0];
    }

    public void setSelectedIndices() {

    }

    public void addTreeSelectionListener(PropertyChangeListener listener) {

    }

    public void removeTreeSelectionListener(PropertyChangeListener listener) {

    }
}
