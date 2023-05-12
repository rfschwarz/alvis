/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package alvis.algorithm;

import alvis.Alvis;
import alvis.AlvisDataModel;
import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.Progressable;
import de.biozentrum.bioinformatik.MAFactory;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import java.io.BufferedReader;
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
//        SequenceAlphabet alphabet;
//
//        progressable.setState(Progressable.STATE_RUNNING);
//        switch (this.type) {
//            case RNA -> {
//                alphabet = SequenceAlphabet.RNA;
//            }
//            case DNA -> {
//                alphabet = SequenceAlphabet.NUCLEOTIDES;
//            }
//            case AminoAcid -> {
//                alphabet = SequenceAlphabet.AMINOACIDS;
//            }
//            case Custom -> {
//                if (customAlphabetReader != null) {
//                    BufferedReader breader = new BufferedReader(customAlphabetReader);
//                    alphabet = new SequenceAlphabet();
//                    String line;
//                    while ((line = breader.readLine()) != null) {
//                        line = line.trim();
//                        if (line.startsWith("#")) { // comment line
//                            continue;
//                        }
//                        String[] lineElements = line.split("\\s+");
//                        alphabet.addCharacter(lineElements[0].charAt(0));
//                    }
//                } else {
//                    throw new CustomAlphabetAbortedException();
//                }
//            }
//            default -> {
//                alphabet = null;
//            }
//        }

        FASTAReader reader = new FASTAReader(this.inputReader);
        LinkedHashMap<String, String> rawSequences = reader.read();

        ArrayList<Sequence> sequences = new ArrayList<>();
        for (Map.Entry<String, String> entry : rawSequences.entrySet()) {
            Sequence seq = new Sequence(entry.getKey(), entry.getValue());
            sequences.add(seq);
        }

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
