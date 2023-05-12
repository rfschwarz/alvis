/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gui.actions;

import alvis.AlvisDataModel;
import alvis.AlvisDataModel.AlignmentType;
import alvis.algorithm.ReadFASTATask;
import alvis.algorithm.ReadFASTATask.CustomAlphabetAbortedException;
import alvis.algorithm.SequenceTools;
import cama.BioJavaHelper;
import com.general.gui.dialog.DialogFactory;
import de.biozentrum.bioinformatik.MAFactory;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.GUIConstants;
import gui.MainFrame;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.AbstractAction;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileFilter;
import org.biojava.bio.seq.DNATools;
import org.biojava.bio.seq.ProteinTools;
import org.biojava.bio.seq.RNATools;
import org.biojava.bio.symbol.FiniteAlphabet;

/**
 *
 * @author Roland Schwarz (roland@schwarzlab.de)
 */
public class ActionFileImportAlignment extends AbstractAction {

    private final AlvisDataModel dataModel;
    private final MainFrame mainFrame;

    //static File currentDirectory = new File("./");

    public ActionFileImportAlignment(AlvisDataModel dataModel, MainFrame mainFrame) {
        super("Import alignment...");
        this.dataModel = dataModel;
        this.mainFrame = mainFrame;
    }

    public void presentException(Exception e) {
        String msg = e.getLocalizedMessage();
        DialogFactory.showErrorMessage(msg, "Error");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JFileChooser fileChooser = DialogFactory.createFileOpenDialog("Import sequences/alignment...", new FileFilter[]{GUIConstants.FASTA_FILE_FILTER});
        int returnVal = fileChooser.showOpenDialog(mainFrame);

        if (returnVal == JFileChooser.APPROVE_OPTION) {
            DialogFactory.lastDir = fileChooser.getCurrentDirectory();
            try {
                final ReadFASTATask parser = new ReadFASTATask(fileChooser.getSelectedFile());
                this.mainFrame.addProgressable(parser.getProgressable());
                parser.addPropertyChangeListener((PropertyChangeEvent evt) -> {
                    if (evt.getPropertyName().equals("state") && evt.getNewValue().equals(SwingWorker.StateValue.DONE)) {
                        mainFrame.removeProgressable(parser.getProgressable());
                        try {
                            // read sequences from FASTA
                            List<Sequence> sequences = parser.get();
                            SequenceTools.makeEqualLength(sequences);
                            
                            // identify alphabet
                            AlvisDataModel.AlignmentType alignmentType = SequenceTools.identifyAlphabet(sequences);
                            Object[] possibilities = {"DNA", "RNA", "Amino Acid", "From File"};
                            Object option;
                            switch(alignmentType) {
                                case DNA -> option=possibilities[0];
                                case RNA -> option=possibilities[1];
                                case AminoAcid -> option=possibilities[2];
                                case Custom -> option=possibilities[3];
                                default -> option=null;
                            }
                            
                            Object typeChosen = JOptionPane.showInputDialog(mainFrame, "Choose sequence type", "Sequence type", JOptionPane.PLAIN_MESSAGE, null, possibilities, option);
                            if (typeChosen != null) {
                                SequenceAlphabet alphabet=null;
                                if (typeChosen == possibilities[0]){
                                    alphabet = SequenceAlphabet.NUCLEOTIDES;
                                } else if (typeChosen == possibilities[1]) {
                                    alphabet = SequenceAlphabet.RNA;
                                } else if (typeChosen == possibilities[2]) {
                                    alphabet = SequenceAlphabet.AMINOACIDS;
                                } else {
                                    File customAlphabetFile = DialogFactory.showSingleFileOpenDialog();
                                    if (customAlphabetFile!=null) {
                                        alphabet = SequenceTools.readCustomAlphabetFile(customAlphabetFile);
                                    }
                                }
                                if (alphabet!=null) {
                                    MultipleAlignment multipleAlignment = MAFactory.createMultipleAlignment(sequences);
                                    multipleAlignment.setAlphabet(alphabet);
                                    dataModel.setAlignment(multipleAlignment);
                                }
                            }                            
                        } catch (InterruptedException ex) {
                            String title = "Invalid file format";
                            String message = "Could not open Alignment file.";
                            DialogFactory.showErrorMessage(message, title);

                        } catch (ExecutionException e1) {
                            String title, message;
                            if (e1.getCause() instanceof CustomAlphabetAbortedException) {
                                title = "Error in custom alphabet file";
                                message = """
                                                          Could not read alphabet file.
                                                          Please provide the alphabet in the following format:
                                                          A A-Annotation
                                                          B B-Annotation
                                                          ....""";
                            } else {
                                title = "Reading Error";
                                message = "Alignment could not be opened.\n Please check if you selected the right format\nand selected/provided the corresponding alphabet.\n";
                                message += "The parser said:\n";
                                message += e1.getMessage();
                            }
                            DialogFactory.showErrorMessage(message, title);
                        } catch (FileNotFoundException ex) {
                            DialogFactory.showErrorMessage(ex.getMessage(), "File not found!");
                        } catch (IOException ex) {
                            DialogFactory.showErrorMessage(ex.getMessage(), "Input/output error!");
                        }
                    }
                });
                parser.execute();
            } catch (FileNotFoundException ex) {
                DialogFactory.showErrorMessage(ex.getMessage(), "File not found!");
            }

        } // end if
    } // end method

}
