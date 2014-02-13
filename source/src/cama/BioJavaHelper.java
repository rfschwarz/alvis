package cama;

import de.biozentrum.bioinformatik.MAFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import org.biojava.bio.BioException;
import org.biojava.bio.seq.Sequence;
import org.biojava.bio.seq.io.CharacterTokenization;
import org.biojava.bio.seq.io.SymbolTokenization;
import org.biojava.bio.symbol.AlphabetIndex;
import org.biojava.bio.symbol.AlphabetManager;
import org.biojava.bio.symbol.FiniteAlphabet;
import org.biojava.bio.symbol.IllegalSymbolException;
import org.biojava.bio.symbol.Symbol;
import org.biojava.bio.symbol.SymbolList;
import org.biojava.utils.ChangeListener;
import org.biojava.utils.ChangeType;
import org.biojavax.bio.seq.RichSequence;
import org.biojavax.bio.seq.RichSequenceIterator;

import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import org.biojava.bio.alignment.Alignment;
import org.biojava.bio.alignment.SimpleAlignment;
import org.biojava.bio.seq.DNATools;
import org.biojava.bio.seq.ProteinTools;
import org.biojava.bio.seq.RNATools;

public class BioJavaHelper {
	public static Alignment createAlignment( RichSequenceIterator iterator, List<RichSequence> sequenceOrder) throws NoSuchElementException, BioException {
		Map<String, SymbolList> map = new HashMap<String, SymbolList>();
		while ( iterator.hasNext()) {
			RichSequence seq = iterator.nextRichSequence();
			map.put(seq.getName(), seq);
			sequenceOrder.add(seq);
		}
		
		return new SimpleAlignment(map);
	}
	
	private static class NonatomicAlphabetIndex implements AlphabetIndex {
		
		private FiniteAlphabet alphabet;
		private List<Symbol> symbols;
		private SymbolTokenization tokenization;
		
		public NonatomicAlphabetIndex( FiniteAlphabet alphabet) {
			this.alphabet = alphabet;
			this.symbols = new ArrayList<Symbol>(alphabet.size());
			try {
				this.tokenization =  alphabet.getTokenization("token");
			} catch (BioException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			
			Iterator<Symbol> iterator = alphabet.iterator();
			
			while ( iterator.hasNext()) {
				symbols.add( iterator.next());
			}
			
			Set<Symbol> allSymbols = getAllSymbols(alphabet);
			for ( Symbol s : allSymbols) {
				if ( !symbols.contains(s)) {
					symbols.add(s);
				}
				
			}
			

			/*if ( this.tokenization != null) {
				Collections.sort(this.symbols, new Comparator<Symbol>() {
					
					public int compare(Symbol o1, Symbol o2) {
						try {
							return tokenization.tokenizeSymbol(o1).compareToIgnoreCase(tokenization.tokenizeSymbol(o2));
						} catch (IllegalSymbolException e) {
							//passiert nicht!! hoffentlich :-)
						}
						return 0;
					}
				});
			}*/
			
			 
		}
		
		public FiniteAlphabet getAlphabet() {
			return alphabet;
		}

		public int indexForSymbol(Symbol arg0) throws IllegalSymbolException {
			return symbols.indexOf( arg0);
		}

		public Symbol symbolForIndex(int arg0) throws IndexOutOfBoundsException {
			return symbols.get(arg0);
		}

		public void addChangeListener(ChangeListener arg0) {
			// TODO Auto-generated method stub
			
		}

		public void addChangeListener(ChangeListener arg0, ChangeType arg1) {
			// TODO Auto-generated method stub
			
		}

		public boolean isUnchanging(ChangeType arg0) {
			// TODO Auto-generated method stub
			return false;
		}

		public void removeChangeListener(ChangeListener arg0) {
			// TODO Auto-generated method stub
			
		}

		public void removeChangeListener(ChangeListener arg0, ChangeType arg1) {
			// TODO Auto-generated method stub
			
		}
		
	}
	
	public static Set<Symbol> getAllSymbols( FiniteAlphabet alphabet) {
		Set<Symbol> set = new HashSet<Symbol>();
		
		String possibleSymbols = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
		try {
			SymbolTokenization tokenization = alphabet.getTokenization("token");
			for ( int i = 0; i < possibleSymbols.length(); i++) {
				String token = possibleSymbols.substring(i, i+1);
				try {
					Symbol s = tokenization.parseToken(token);
					set.add(s);
				}
				catch (Exception e) {
					
				}
			}
		} catch (BioException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return set;
	}
	
	public static AlphabetIndex createNonatomicAlphabetIndex( FiniteAlphabet alphabet) {
		return new BioJavaHelper.NonatomicAlphabetIndex(alphabet);
	}
	
        public static de.biozentrum.bioinformatik.sequence.Sequence convertSequence(Sequence sequence) {
            return convertSequence(sequence, false);
        }
        
        public static de.biozentrum.bioinformatik.sequence.Sequence convertSequence(Sequence sequence, boolean enforceUpperCase) {
            if (enforceUpperCase) {
		return new de.biozentrum.bioinformatik.sequence.Sequence(sequence.getName(), sequence.seqString().toUpperCase());
            } else {
		return new de.biozentrum.bioinformatik.sequence.Sequence(sequence.getName(), sequence.seqString());                
            }
	}
	
        public static MultipleAlignment convertAlignment( Alignment alignment, String[] labelOrder) {
            return convertAlignment(alignment, labelOrder, false);
        }
        
	public static MultipleAlignment convertAlignment( Alignment alignment, String[] labelOrder, boolean enforceUpperCase) {
		ArrayList<de.biozentrum.bioinformatik.sequence.Sequence> sequences = new ArrayList<de.biozentrum.bioinformatik.sequence.Sequence>();
		
		FiniteAlphabet alph = null;
		for ( String label : labelOrder) {
			Sequence seq = (Sequence)alignment.symbolListForLabel(label);
			if ( alph == null) {
				alph = (FiniteAlphabet)seq.getAlphabet();
			}
			sequences.add(convertSequence(seq, enforceUpperCase));
		}
		
		MultipleAlignment mul =  MAFactory.createMultipleAlignment(sequences);
		mul.setAlphabet(convertAlphabet(alph));
		return mul;
	}
	
        public static de.biozentrum.bioinformatik.sequence.SequenceAlphabet convertAlphabet( FiniteAlphabet alphabet) {
            return convertAlphabet(alphabet,false);
        }
        
	public static de.biozentrum.bioinformatik.sequence.SequenceAlphabet convertAlphabet( FiniteAlphabet alphabet, boolean enforceUpperCase) {
		de.biozentrum.bioinformatik.sequence.SequenceAlphabet al = new de.biozentrum.bioinformatik.sequence.SequenceAlphabet();
                if (alphabet.equals(DNATools.getDNA())) { // DNA
                    al.addAll(de.biozentrum.bioinformatik.sequence.SequenceAlphabet.NUCLEOTIDES);
                } else if (alphabet.equals(ProteinTools.getAlphabet())) { // AA
                    al.addAll(de.biozentrum.bioinformatik.sequence.SequenceAlphabet.AMINOACIDS);
                } else if (alphabet.equals(RNATools.getRNA())) { // RNA
                    al.addAll(de.biozentrum.bioinformatik.sequence.SequenceAlphabet.RNA);
                } else { // CUSTOM
                    try {
                            SymbolTokenization tokenization = alphabet.getTokenization("token");
                            Iterator<Symbol> it = alphabet.iterator();
                            while (it.hasNext() ) {
                                    Symbol next = it.next();
                                    if (enforceUpperCase) {
                                        al.addCharacter( new Character( tokenization.tokenizeSymbol(next).toUpperCase().charAt(0)));
                                    } else {
                                        al.addCharacter( new Character( tokenization.tokenizeSymbol(next).charAt(0)));
                                    }
                            }
                    } catch (BioException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                    }
                }
		return al;
	}
}
