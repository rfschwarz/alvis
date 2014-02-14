package org.phylowidget.alvis;

import org.phylowidget.PWContext;
import org.phylowidget.PWPlatform;
import org.phylowidget.PhyloWidget;

import javax.swing.*;
import java.awt.*;

/**
 * Author: Asif Tamuri (tamuri@ebi.ac.uk)
 * Date: 14/02/2014 18:15
 */
public class Test {

    private void run() {
        JFrame f = new JFrame("Alvis-PhyloWidget Test");
        JPanel p = new JPanel();
        p.setLayout(new BorderLayout());
        f.getContentPane().add("Center", p);
        f.setSize(1000, 1000);

        PhyloWidget pw = new PhyloWidget();
        pw.init();
        p.add(pw, BorderLayout.CENTER);

        PWContext pwc = (PWContext) PWPlatform.getInstance().registerApp(pw);
        pwc.config().setMenus("context-subtree.xml;dock.xml;toolbar-alvis.xml");

        pw.setTree("((A, (B, C)), (D, (E, F)));");

        f.setVisible(true);
        pwc.ui().zoomToFull();
    }

    public static void main(String[] args) {
        Test t = new Test();
        t.run();
    }
}
