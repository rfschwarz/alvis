/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package alvis.algorithm;

import cama.BioJavaHelper;
import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.Progressable;
import de.biozentrum.bioinformatik.MAFactory;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import org.biojava.bio.seq.DNATools;
import org.biojava.bio.seq.RNATools;
import org.biojava.bio.symbol.SimpleSymbolList;
import org.biojava.bio.symbol.Symbol;
import org.biojava.bio.symbol.SymbolList;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class TranslateAlignmentTask extends SwingWorker<MultipleAlignment, Integer> {

	final DefaultProgressable progressable;
	final MultipleAlignment alignment;
	
	public TranslateAlignmentTask(MultipleAlignment alignment) {
		this.alignment = alignment;
		progressable = new DefaultProgressable(this, "Translating alignment...", false);
		progressable.setMinimum(0);
		progressable.setMaximum(alignment.getSequenceCount());
	}

	@Override
	protected MultipleAlignment doInBackground() throws Exception {
		progressable.setState(Progressable.STATE_RUNNING);
		MultipleAlignment newAlignment = MAFactory.createMultipleAlignment();

		int progress=1;
		for (Sequence seq:alignment) {
			System.out.println(seq.getSequence().length());
			SymbolList sl = BioJavaHelper.convertSequence(seq);
			ArrayList<Symbol> slList = new ArrayList<>(sl.toList());
			int i=0;
			int ngaps=0;
			while (i<slList.size()) {
				Symbol s = slList.get(i);
				if (s.equals(DNATools.getDNA().getGapSymbol())) {
					slList.remove(i);
					ngaps++;
				} else {
					i++;
				}
			}
			sl = new SimpleSymbolList(slList.toArray(new Symbol[]{}), slList.size(), sl.getAlphabet());
			SymbolList slRNA = DNATools.transcribeToRNA(sl);
			SymbolList slProt = new SimpleSymbolList(RNATools.translate(slRNA));
			Sequence seqProt = BioJavaHelper.convertSequence(slProt, seq.getName(), true);
			newAlignment.addSequence(seqProt);
			publish(progress++);
		}
		return newAlignment;
		
	}

	@Override
	protected void process(List<Integer> chunks) {
		if (chunks.size() > 0) {
			int last_i = chunks.get(chunks.size() - 1);
			progressable.setValue(last_i);
		}
	}

	@Override
	protected void done() {
		progressable.setState(Progressable.STATE_IDLE);
	}

	/**
	 * @return the progressable
	 */
	public DefaultProgressable getProgressable() {
		return progressable;
	}

}
