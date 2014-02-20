/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import alvis.algorithms.FisherScoring;
import cama.BioJavaHelper;
import alvis.algorithms.FisherScoring.FisherScoresMatrix;
import alvis.algorithms.HMMFisherScoresTask;
import alvis.algorithms.KernelTools;
import alvis.algorithms.ProfileHMMTools;
import com.general.gui.dialog.DialogFactory;
import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.Progressable;
import com.general.utils.GeneralUtils;
import com.traviswheeler.libs.DefaultLogger;
import com.traviswheeler.ninja.TreeBuilderManager;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.StringReader;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import org.biojava.bio.alignment.Alignment;
import org.biojava.bio.dp.ProfileHMM;
import org.biojava.bio.symbol.FiniteAlphabet;
import org.biojava.bio.symbol.SimpleSymbolList;
import org.biojava.bio.symbol.SymbolList;
import org.jblas.DoubleMatrix;
import org.jblas.MatrixFunctions;
import org.jblas.Singular;
import org.phylowidget.PhyloTree;
import org.phylowidget.alvis.PhyloWidgetTools;
import org.phylowidget.tree.TreeIO;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public final class AlvisDataLogic implements PropertyChangeListener{
	private Alvis alvis;
	
	/**
	 *
	 * @param alvis
	 */
	public AlvisDataLogic(Alvis alvis) {
		this.alvis = alvis;
		alvis.getDataModel().addPropertyChangeListener(this);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName().equals(AlvisDataModel.PROPERTY_ALIGNMENT)) {
			alignmentChanged();
		}
	}

	private void alignmentChanged() {
		if (alvis.getDataModel().getBjAlignment()!=null) {
			trainHMMAndComputeFisherScores();
		}
		alvis.getDataModel().getSequenceGroups().clear();
	}
	

	public void trainHMMAndComputeFisherScores() {
		final HMMFisherScoresTask worker = new HMMFisherScoresTask(alvis.getDataModel());
		alvis.getMainFrame().addProgressable(worker.getProgressable());
		worker.execute();
	}
}
