/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import java.awt.event.ActionEvent;
import java.io.File;
import javax.swing.AbstractAction;
import javax.swing.JFileChooser;
import alvis.*;
import alvis.Alvis.AlignmentFormat;
import alvis.Alvis.AlignmentType;
import cama.AlignmentReader;
import cama.BioJavaHelper;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import javax.swing.filechooser.FileFilter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.ProgressMonitor;
import javax.swing.SwingWorker;

import org.biojava.bio.BioException;
import org.biojava.bio.program.sax.ClustalWAlignmentSAXParser;
import org.biojava.bio.program.sax.FastaSequenceSAXParser;
import org.biojava.bio.seq.DNATools;
import org.biojava.bio.seq.ProteinTools;
import org.biojava.bio.seq.RNATools;
import org.biojava.bio.seq.Sequence;
import org.biojava.bio.seq.io.CharacterTokenization;
import org.biojava.bio.alignment.Alignment;
import org.biojava.bio.symbol.AlphabetManager;
import org.biojava.bio.symbol.FiniteAlphabet;
import org.biojava.bio.symbol.IllegalSymbolException;
import org.biojava.bio.symbol.SimpleAlphabet;
import org.biojava.bio.symbol.Symbol;
import org.xml.sax.XMLReader;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionImportAlignment extends AbstractAction {
    
    class GenericFileFilter extends FileFilter {
            private Set<String> extensions;
            private String description;

            public GenericFileFilter( String description, Collection<String> extensions) {
                    this.description = description;
                    if ( extensions != null) {
                            this.extensions = new HashSet<>(extensions);
                    }
            }

            private String getExtension(File f) {
                    int index = f.getName().lastIndexOf('.');
                    if ( index < 0) return null;

                    return f.getName().substring(index+1);
            }

            @Override
            public boolean accept(File f) {
                    if (f.isDirectory() || extensions==null) {
                            return true;
                    }
                    return extensions.contains(getExtension(f));
            }

            @Override
            public String getDescription() {
                    return description;
            }

    }

    class CharComparator implements Comparator {

            private Map<Character, Integer> counts;

            public CharComparator( Map<Character, Integer> counts) {
                    this.counts = counts;
            }

            @Override
            public int compare(Object o1, Object o2) {
                    if ( o1 instanceof Character 
                                    && o2 instanceof Character) {
                            Character c1 = (Character)o1;
                            Character c2 = (Character)o2;

                            return counts.get(c1) > counts.get(c2) ? -1 : 1;
                    }
                    return 0;
            }

    }

    static File currentDirectory=new File("./");
    
    public ActionImportAlignment() {
        super("Import alignment...");
    }

    private FiniteAlphabet guessAlphabet( File f) throws IOException {
            Reader r = new FileReader( f);
            Map<Character, Integer> counts = new HashMap<>();
            int chars = 0;
            int c = r.read();

            List<Character> characters = new ArrayList<>();
            while ( c != -1) {


                    Character character = (char)c;

                    if ( character == ' ' 
                            || character == '\t'
                            || character == '\n') {
                            c = r.read();
                            continue;
                    }

                    character = ((String.valueOf(character)).toUpperCase()).charAt(0);

                    if ( !characters.contains(character))
                            characters.add( character);



                    chars++;
                    if ( !counts.containsKey(character)) {
                            counts.put(character, 1);
                    }
                    else {
                            counts.put(character, counts.get(character)+1);
                    }

                    c = r.read();
            }


            List<FiniteAlphabet> alphabets = new ArrayList<>();
            alphabets.add( RNATools.getRNA());
            alphabets.add( DNATools.getDNA());
            alphabets.add( ProteinTools.getAlphabet());

            List<FiniteAlphabet> temp = new ArrayList<>();

            Collections.sort(characters,  new CharComparator(counts));

            List<Character> cc = new ArrayList<>();
            double pp = 0;
            for ( Character character : characters) {
                    pp += ((double)counts.get(character)/(double)chars);
                    if ( pp < 0.5) {
                            cc.add( character);
                    }
                    else {
                            break;
                    }
            }

            for ( Character key : cc) {
                    //System.out.println(  ((double)counts.get(key)/(double)chars) + "  " + key);

                            for ( FiniteAlphabet a : alphabets) {
                                    try {
                                            a.getTokenization("token").parseToken(String.valueOf(key));
                                            temp.add(a);
                                    } catch (IllegalSymbolException e) {
                                    } catch (BioException e) {
                                    }
                            }
                            alphabets = temp;
                            temp = new ArrayList<>();
                            if ( alphabets.isEmpty())
                                    break;

            }

            if ( alphabets.size() > 0) {
                    return alphabets.get(0);
            }

            return null;
    }

    public void presentException( Exception e) {
        String msg = e.getLocalizedMessage();
        JOptionPane.showMessageDialog(Alvis.getInstance().getMainFrame(), msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
	JFileChooser fileChooser = new JFileChooser(currentDirectory);
	fileChooser.setAcceptAllFileFilterUsed(false);
		
	ArrayList<String> fastaList = new ArrayList<>();
	fastaList.add( "fas");
	fastaList.add( "fasta");
	fastaList.add( "txt");
		
	ArrayList<String> clustalList = new ArrayList<>();
	clustalList.add( "aln");
	clustalList.add( "txt");
		
	FileFilter biojavaFastaFilter = new GenericFileFilter( "Fasta Alignment", null);
	FileFilter biojavaClustalFilter = new GenericFileFilter( "Clustal Alignment", clustalList);
		
		
        fileChooser.addChoosableFileFilter( biojavaFastaFilter);
	fileChooser.addChoosableFileFilter( biojavaClustalFilter);
	fileChooser.setFileFilter(biojavaFastaFilter);
		
		
	int returnVal = fileChooser.showOpenDialog( Alvis.getInstance().getMainFrame() );
	currentDirectory = fileChooser.getCurrentDirectory();
		
	if ( returnVal == JFileChooser.APPROVE_OPTION) {
            AlignmentFormat format;
            if (fileChooser.getFileFilter().equals(biojavaFastaFilter)) {
                format = AlignmentFormat.FASTA;
            } else {
		format = AlignmentFormat.CLUSTAL;
            }
			
            Object[] possibilities = {"DNA", "RNA", "Amino Acid", "From File"};
            Object option = possibilities[2];
			
            try {
                    FiniteAlphabet alphabet = guessAlphabet(fileChooser.getSelectedFile());
                    if ( alphabet != null) {
                            if ( alphabet == RNATools.getRNA()) {
                                    option = possibilities[1];
                            }
                            if ( alphabet == DNATools.getDNA()) {
                                    option = possibilities[0];
                            }
                    }
            } catch (IOException e1) {
                    // TODO Auto-generated catch block
                    e1.printStackTrace();
            }

            String s = (String)JOptionPane.showInputDialog(Alvis.getInstance().getMainFrame(), "Choose sequence type", "Sequence type", JOptionPane.PLAIN_MESSAGE, null,possibilities,option);

            //If a string was returned, say so.
            AlignmentType type = AlignmentType.DNA;
            if ((s != null) && (s.length() > 0)) {
                if ( s.equals("DNA")) {
                        type = AlignmentType.DNA;
                }
                else if ( s.equals("RNA")) {
                        type = AlignmentType.RNA;
                }
                else if ( s.equals("Amino Acid")) {
                        type = AlignmentType.AminoAcid;
                }
                else if ( s.equals("From File")) {
                        type = AlignmentType.Custom;
                }
                try {
                        CAMAAlignmentProcessing processing = new CAMAAlignmentProcessing(fileChooser.getSelectedFile(), format, type);
                        processing.processFile();
                } catch (NoSuchElementException e2) {
                        presentException(e2);
                } catch (IOException e2) {
                        presentException(e2);
                } catch (CustomAlphabetAbortedException e2) {
                        JOptionPane.showMessageDialog(Alvis.getInstance().getMainFrame(),
                                    "Could not read alphabet file.\nPlease provide the alphabet in the following format:\n" +
                                    "A A-Annotation\n" +
                                    "B B-Annotation\n" +
                                    "....",
                                    "Wrong alphabet format",
                                    JOptionPane.ERROR_MESSAGE);
                } catch (BioException e2) {
                        presentException(e2);
                } // end try catch
            } // end if
        } // end if
    } // end method

    public class CustomAlphabetAbortedException extends Exception {}
    
    class CAMAAlignmentProcessing {

            //private CAMAConfiguration config;

            private AlignmentFormat format;
            private AlignmentType type;
            private File file;

            private ReadAlignmentTask readAlignmentTask;

            private ProgressMonitor progressMonitor;

            public CAMAAlignmentProcessing( File file, AlignmentFormat format,  AlignmentType type) {
                    this.format = format;
                    this.type = type;
                    this.file = file;
            }

            public void processFile() throws IOException, CustomAlphabetAbortedException, NoSuchElementException, BioException {
                    FiniteAlphabet alph = null;
                    switch (this.type) {
                    case RNA:{
                            alph = RNATools.getRNA();
                    }
                            break;
                    case DNA:{
                            alph = DNATools.getDNA();
                    }
                            break;
                    case AminoAcid:{
                            alph = ProteinTools.getAlphabet();
                    }
                            break;
                    case Custom:{

                            JFileChooser fileChooser = new JFileChooser(currentDirectory);
                            int returnVal = fileChooser.showOpenDialog(Alvis.getInstance().getMainFrame());

                            if ( returnVal == JFileChooser.APPROVE_OPTION) {
                                    File f = fileChooser.getSelectedFile();

                                    BufferedReader breader = new BufferedReader(new FileReader(f));
                                    String line = breader.readLine();
                                    Map<Character, Symbol> map = new HashMap<Character, Symbol>();
                                    Set<Symbol> symbols = new HashSet<Symbol>();
                                    currentDirectory = fileChooser.getCurrentDirectory();
                                    Symbol gap = AlphabetManager.getGapSymbol();
                                    //symbols.add( gap);
                                    map.put(AlvisDataModel.GAP_CHAR, gap);

                                    while ( line != null) {
                                            if ( line.length() > 0) {
                                                    String s = line.substring(0, 1);
                                                    String s2 = null;
                                                    if ( line.length() > 2) {
                                                            s2 = line.substring(2);
                                                    }
                                                    Symbol sym = null;
                                                    if ( s2 != null) {
                                                            sym = AlphabetManager.createSymbol(s2);
                                                    }
                                                    else {
                                                            sym = AlphabetManager.createSymbol(s);
                                                    }
                                                    map.put( s.charAt(0), sym);
                                                    symbols.add(sym);	
                                            }
                                            line = breader.readLine();
                                    }
                                    alph = new SimpleAlphabet(symbols);
                                    CharacterTokenization tokenization = new CharacterTokenization(alph, true);
                                    ((SimpleAlphabet)alph).putTokenization("token", tokenization);
                                    for (Entry<Character, Symbol> entry : map.entrySet()) {
                                            tokenization.bindSymbol(entry.getValue(), entry.getKey() );
                                    }


                            }
                            else {
                                    throw new CustomAlphabetAbortedException();
                            }
                    }
                            break;

                    default:
                            break;
                    }


                    //config.setAlphabetIndex(BioJavaHelper.createNonatomicAlphabetIndex( alph));

                    XMLReader parser = null;

                    switch (format) {
                    case FASTA:
                            parser = new FastaSequenceSAXParser();
                            break;
                    case CLUSTAL:
                            parser = new ClustalWAlignmentSAXParser();
                            break;
                    default:
                            break;
                    }

                    openAlignment(alph, parser);

            }

            public void openAlignment( FiniteAlphabet alphabet, XMLReader parser ) throws IOException, NoSuchElementException, BioException {  
                    progressMonitor = new ProgressMonitor(Alvis.getInstance().getMainFrame(), "Initializing...", null, 0, 1);
                    progressMonitor.setNote("Reading file...");
                    progressMonitor.setMillisToPopup(0);
                    progressMonitor.setMillisToDecideToPopup(0);
                    readAlignmentTask = new ReadAlignmentTask(alphabet, parser);
                    //statusComponent.setStatus( StatusComponent.PROGRESS_STATUS );
                    //statusComponent.setIndeterminateProgress( true);
                    readAlignmentTask.execute();

            }

            class ReadAlignmentTask extends SwingWorker<Alignment, Void> {

                    private FiniteAlphabet alphabet;
                    private XMLReader parser;
                    private Sequence[] sequenceOrder;
                    private MultipleAlignment camaAlignment;

                    public ReadAlignmentTask( FiniteAlphabet alphabet, XMLReader parser) {
                            this.alphabet = alphabet;
                            this.parser = parser;
                    }

                    @Override
                    protected Alignment doInBackground() throws Exception {
                            AlignmentReader clustalReader = new AlignmentReader(file, alphabet, parser);
                            Alignment bjAlignment = clustalReader.readAlignment();
                            this.sequenceOrder = clustalReader.getSequenceOrder();

                            String[] labelOrder = new String[sequenceOrder.length];
                            for ( int i = 0; i < sequenceOrder.length; i++) {
                                    labelOrder[i] = sequenceOrder[i].getName();
                            }

                            this.camaAlignment = BioJavaHelper.convertAlignment(bjAlignment, labelOrder, true);

                            return bjAlignment;
                    }

                    public Sequence[] getSequencOrder() {
                            return sequenceOrder;
                    }

                    public MultipleAlignment getMultipleAlignment() {
                            return this.camaAlignment;
                    }

                    public void done() {
                            try {
								    Alvis.getInstance().getDataModel().setBjAlignment(this.get());
                                    Alvis.getInstance().getDataModel().setAlignment(this.getMultipleAlignment());
                                    progressMonitor.setProgress(1);

                            } catch (InterruptedException e) {
                                    String title = "Invalid file format";
                                    String message = "Could not open Alignment file.";


                                    JOptionPane.showMessageDialog(Alvis.getInstance().getMainFrame(),
                                                message,
                                                title,
                                                JOptionPane.ERROR_MESSAGE);
                            } catch (ExecutionException e) {

                                    String title = "Reading Error";
                                    String message = "Could not open Alignment file.";
                                    e.printStackTrace();
                                    if ( e.getCause() != null 
                                                    && e.getCause().getMessage() != null
                                                    && e.getCause().getMessage().startsWith("All SymbolLists must be the same length")) {
                                            message = "Sequences must have equal lengths.";
                                    }
                                    else {
                                            message = "Alignment could not be opened.\n Please check if you selected the right format\nand selected/provided the corresponding alphabet.";
                                    }


                                    JOptionPane.showMessageDialog(Alvis.getInstance().getMainFrame(),
                                                message,
                                                title,
                                                JOptionPane.ERROR_MESSAGE);
                            }
                    }

            }
	
    }    
}
