package org.phylowidget.alvis;

import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.sequencebundle.SequenceBundleColorModel;
import org.phylowidget.PWContext;
import org.phylowidget.PWPlatform;
import org.phylowidget.PhyloTree;
import org.phylowidget.tree.TreeIO;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Author: Asif Tamuri (tamuri@ebi.ac.uk)
 * Date: 14/02/2014 18:15
 */
public class Test {
    private static final String TEST_TREE_1 = "((A, (B, C)), (D, (E, F)));";
    private static final String TEST_TREE_2 = "((A,((B,C),(D,E))),(F,((G,H),(I,J))));";

    private void run() {
        JFrame f = new JFrame("Alvis-PhyloWidget Test");
        JPanel p = new JPanel();
        p.setLayout(new BorderLayout());
        f.getContentPane().add("Center", p);
        f.setSize(1000, 1000);

        final PhyloWidgetWrapper pw = PhyloWidgetManager.getPhyloWidgetWrapper();
        pw.init();
        p.add(pw, BorderLayout.CENTER);

        PWContext pwc = (PWContext) PWPlatform.getInstance().registerApp(pw);
        // context-subtree.xml
        pwc.config().setMenus("context-alvis.xml;dock.xml;toolbar-alvis.xml");


        // Example: setting the tree
        PhyloTree tree = (PhyloTree) TreeIO.parseNewickString(new PhyloTree(), TEST_TREE_2);
        pw.setTree(tree);

        // Example: setting the sequences. NOTE: tree leaf names are expected to equal sequence names!
        List<Sequence> sequences = new ArrayList<>();
        Sequence A = new Sequence("A", "TCAGTCAGTCAGTCAGTCAG");
        Sequence B = new Sequence("B", "TCAGTCAGTCAGTCAGTCAG");
        Sequence C = new Sequence("C", "TCAGTCAGTCAGTCAGTCAG");
        Sequence D = new Sequence("D", "TCAGTCAGTCAGTCAGTCAG");
        Sequence E = new Sequence("E", "TCAGTCAGTCAGTCAGTCAG");
        Sequence F = new Sequence("F", "TCAGTCAGTCAGTCAGTCAG");
        Sequence G = new Sequence("G", "TCAGTCAGTCAGTCAGTCAG");
        Sequence H = new Sequence("H", "TCAGTCAGTCAGTCAGTCAG");
        Sequence I = new Sequence("I", "TCAGTCAGTCAGTCAGTCAG");
        Sequence J = new Sequence("J", "TCAGTCAGTCAGTCAGTCAG");
        sequences.add(A);
        sequences.add(B);
        sequences.add(C);
        sequences.add(D);
        sequences.add(E);
        sequences.add(F);
        sequences.add(G);
        sequences.add(H);
        sequences.add(I);
        sequences.add(J);
        pw.setSequences(sequences);

        Map<Sequence, Integer> groups = new HashMap<>();
        groups.put(A, 0);
        groups.put(B, 1);
        groups.put(C, 1);
        groups.put(D, 2);
        groups.put(E, 3);
        groups.put(F, 3);
        groups.put(G, 2);
        groups.put(H, 2);
        groups.put(I, 1);
        groups.put(J, 0);
        pw.setSequenceGroups(groups);

        SequenceBundleColorModel colorModel = new SequenceBundleColorModel();
        colorModel.put(0, Color.BLUE);
        colorModel.put(1, Color.CYAN);
        colorModel.put(2, Color.GREEN);
        colorModel.put(3, Color.ORANGE);
        pw.setColorModel(colorModel);

        pw.addTreeSelectionListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                int[] s = (int[]) evt.getNewValue();
                System.out.print("selected: [ ");
                for (int value : s) System.out.printf("%s ", value);
                System.out.println("]");
            }
        });



        // pw.setTree(TEST_TREE_1);


        f.setVisible(true);
        pwc.ui().zoomToFull();
        pw.update();


        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        int[] sel = new int[]{0, 2, 4};
        pw.setSelectedIndices(sel);

    }

    public static void main(String[] args) {
        Test t = new Test();
        t.run();
    }
}
