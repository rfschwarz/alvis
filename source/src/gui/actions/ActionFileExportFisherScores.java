/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.Alvis;
import alvis.AlvisDataModel;
import alvis.algorithms.FisherScoring.FisherScoresMatrix;
import com.general.gui.dialog.DialogFactory;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileWriter;
import javax.swing.AbstractAction;
import org.biojava.bio.seq.io.SymbolTokenization;
import org.biojava.bio.symbol.FiniteAlphabet;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionFileExportFisherScores extends AbstractAction implements PropertyChangeListener{
	public ActionFileExportFisherScores() {
		super("Export Fisher scores...");
		Alvis.getInstance().getDataModel().addPropertyChangeListener(AlvisDataModel.PROPERTY_FISHER_SCORES, this);
		setEnabled(Alvis.getInstance().getDataModel().getFisherScores()!=null);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		FisherScoresMatrix dataMatrix=Alvis.getInstance().getDataModel().getFisherScores();			
		if (dataMatrix==null || dataMatrix.rows==0 || dataMatrix.columns==0) {
			DialogFactory.showErrorMessage(Alvis.getInstance().getMainFrame(), "No Fisher scores found to export!", "Error");
			return;
		}

		File file = DialogFactory.showFileSaveDialog(Alvis.getInstance().getMainFrame());
		if (file==null) return;

		try {
			FileWriter writer=new FileWriter(file);
			FiniteAlphabet alphabet = dataMatrix.getAlphabet();
			SymbolTokenization tokenization = alphabet.getTokenization("token");

			StringBuilder header=new StringBuilder();

			for (int j=0;j<dataMatrix.columns;j++) {
				header.append(",");
				header.append(tokenization.tokenizeSymbol(dataMatrix.getSymbolForColumn(j)));
				header.append("_");
				header.append(j / alphabet.size());
			}
			//header.append(tokenization.tokenizeSymbol(index.symbolForIndex((dataMatrix.columns()-1) % symbolCount)));
			header.append("\n");
			writer.write(header.toString());
			// generate fisher scores comma separated values file
			for (int i=0; i < dataMatrix.rows; i++) {
				StringBuilder fisherScores=new StringBuilder();
				Sequence s = Alvis.getInstance().getDataModel().getAlignment().getSequence(i);
				fisherScores.append(s.getName());
				fisherScores.append(",");
				for (int j=0; j<dataMatrix.columns-1; j++) {
					fisherScores.append(dataMatrix.get(i, j));
					fisherScores.append(",");
				}
				fisherScores.append(dataMatrix.get(i,dataMatrix.columns-1));
				fisherScores.append("\n");
				writer.write(fisherScores.toString());
			}

			writer.close();
		} catch (Exception ex) {
			DialogFactory.showErrorMessage(Alvis.getInstance().getMainFrame(), ex.getMessage(), "Error:");
		}
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		setEnabled(Alvis.getInstance().getDataModel().getFisherScores()!=null);
	}
}

