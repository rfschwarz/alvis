/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package org.phylowidget.alvis;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.nio.Buffer;
import org.phylowidget.PhyloTree;
import static org.phylowidget.tree.TreeIO.parseReader;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class PhyloWidgetTools {
	public static PhyloTree loadTree(File file) throws Exception{ // seriously? great exception handling phylowidget...
		PhyloTree tree = new PhyloTree();
		parseReader(tree, new BufferedReader(new FileReader(file)));
		return tree;
	}
}
