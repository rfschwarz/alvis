/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package alvis.algorithm;

import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.Progressable;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.SwingWorker;

/**
 *
 * @author Roland Schwarz <roland@schwarzlab.de>
 */
public class ReadFASTATask extends SwingWorker<List<Sequence>, Void> {

    private final Reader inputReader;
    DefaultProgressable progressable = new DefaultProgressable("Importing alignment...", true);

    public ReadFASTATask(File file) throws FileNotFoundException {
        this.inputReader = new FileReader(file);
    }

    public ReadFASTATask(Reader input) {
        this.inputReader = input;
    }

    public List<Sequence> parse() throws Exception {
        return doInBackground();
    }

    @Override
    protected List<Sequence> doInBackground() throws Exception {
        FASTAReader reader = new FASTAReader(this.inputReader);
        LinkedHashMap<String, String> rawSequences = reader.read();

        ArrayList<Sequence> sequences = new ArrayList<>();
        for (Map.Entry<String, String> entry : rawSequences.entrySet()) {
            Sequence seq = new Sequence(entry.getKey(), entry.getValue());
            sequences.add(seq);
        }
        SequenceTools.makeEqualLength(sequences);
        
        return sequences;
    }

    @Override
    public void done() {
        progressable.setState(Progressable.STATE_IDLE);
    }

    public DefaultProgressable getProgressable() {
        return progressable;
    }

    public class CustomAlphabetAbortedException extends Exception {
    }
}
