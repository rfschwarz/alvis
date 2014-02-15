package cama;

import de.biozentrum.bioinformatik.MAFactory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import org.biojava.bio.BioException;
import org.biojava.bio.seq.Sequence;
import org.biojava.bio.seq.io.SymbolTokenization;
import org.biojava.bio.symbol.AlphabetIndex;
import org.biojava.bio.symbol.FiniteAlphabet;
import org.biojava.bio.symbol.IllegalSymbolException;
import org.biojava.bio.symbol.Symbol;
import org.biojava.bio.symbol.SymbolList;
import org.biojava.utils.ChangeListener;
import org.biojava.utils.ChangeType;
import org.biojavax.bio.seq.RichSequence;
import org.biojavax.bio.seq.RichSequenceIterator;

import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import java.util.Collections;
import java.util.Comparator;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.biojava.bio.alignment.Alignment;
import org.biojava.bio.alignment.SimpleAlignment;
import org.biojava.bio.seq.DNATools;
import org.biojava.bio.seq.ProteinTools;
import org.biojava.bio.seq.RNATools;
import org.biojava.bio.seq.io.CharacterTokenization;
import org.biojava.bio.symbol.Alphabet;
import org.biojava.bio.symbol.AlphabetManager;
import org.biojava.bio.symbol.AtomicSymbol;
import org.biojava.bio.symbol.SimpleAlphabet;
import org.biojava.utils.ChangeVetoException;

public class BioJavaHelper {
	public static Alignment createAlignment( RichSequenceIterator iterator, List<RichSequence> sequenceOrder) throws NoSuchElementException, BioException {
		Map<String, SymbolList> map = new HashMap<>();
		while ( iterator.hasNext()) {
			RichSequence seq = iterator.nextRichSequence();
			map.put(seq.getName(), seq);
			sequenceOrder.add(seq);
		}
		
		return new SimpleAlignment(map);
	}
	
	private static class SymbolComparator implements Comparator<Symbol>{
		private SymbolTokenization tokenizer;
		public SymbolComparator(SymbolTokenization tokenizer ){
			this.tokenizer = tokenizer;
		}

		@Override
		public int compare(Symbol o1, Symbol o2) {
			try {
				String s1 = tokenizer.tokenizeSymbol(o1);
				String s2 = tokenizer.tokenizeSymbol(o2);
				return s1.compareTo(s2);
			} catch (IllegalSymbolException ex) {
				throw new ClassCastException();
			}
		}
	} 
	private static class SortedNonatomicAlphabetIndex extends NonatomicAlphabetIndex {
		public SortedNonatomicAlphabetIndex( FiniteAlphabet alphabet) {
			super(alphabet);
			try {
				Collections.sort(symbols,new SymbolComparator(alphabet.getTokenization("token")));
			}catch(BioException ex){
				throw new RuntimeException("Bioexception in constructor");
			}
		}
	}
	private static class NonatomicAlphabetIndex implements AlphabetIndex {
		
		List<Symbol> symbols;
		private FiniteAlphabet alphabet;
		
		public NonatomicAlphabetIndex( FiniteAlphabet alphabet) {
			this.alphabet = alphabet;
			this.symbols = new ArrayList<>(alphabet.size());
			SymbolTokenization tokenization;
			try {
				tokenization =  alphabet.getTokenization("token");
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
		
		@Override
		public FiniteAlphabet getAlphabet() {
			return alphabet;
		}

		@Override
		public int indexForSymbol(Symbol arg0) throws IllegalSymbolException {
			return symbols.indexOf( arg0);
		}

		@Override
		public Symbol symbolForIndex(int arg0) throws IndexOutOfBoundsException {
			return symbols.get(arg0);
		}

		@Override
		public void addChangeListener(ChangeListener arg0) {
			// TODO Auto-generated method stub
			
		}

		@Override
		public void addChangeListener(ChangeListener arg0, ChangeType arg1) {
			// TODO Auto-generated method stub
			
		}

		@Override
		public boolean isUnchanging(ChangeType arg0) {
			// TODO Auto-generated method stub
			return false;
		}

		@Override
		public void removeChangeListener(ChangeListener arg0) {
			// TODO Auto-generated method stub
			
		}

		@Override
		public void removeChangeListener(ChangeListener arg0, ChangeType arg1) {
			// TODO Auto-generated method stub
			
		}
		
	}
	
	public static Set<Symbol> getAllSymbols( FiniteAlphabet alphabet) {
		Set<Symbol> set = new HashSet<>();
		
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
	public static AlphabetIndex createSortedNonatomicAlphabetIndex( FiniteAlphabet alphabet) {
		return new BioJavaHelper.SortedNonatomicAlphabetIndex(alphabet);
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
		ArrayList<de.biozentrum.bioinformatik.sequence.Sequence> sequences = new ArrayList<>();
		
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
	
	public static FiniteAlphabet convertAlphabet(SequenceAlphabet alphabet){
		if (alphabet.equals(SequenceAlphabet.AMINOACIDS)){
			return ProteinTools.getAlphabet();
		} else if (alphabet.equals(SequenceAlphabet.NUCLEOTIDES)) {
			return DNATools.getDNA();
		} else if (alphabet.equals(SequenceAlphabet.RNA)) {
			return RNATools.getRNA();
		} else { 
			SimpleAlphabet newalphabet = new SimpleAlphabet();
			CharacterTokenization tokenizer = new CharacterTokenization(newalphabet, false);
			newalphabet.putTokenization("token", tokenizer);
			for (Character c:alphabet){
				AtomicSymbol symbol = AlphabetManager.createSymbol(String.valueOf(c).toUpperCase(), null);
				try {
					newalphabet.addSymbol(symbol);
					tokenizer.bindSymbol(symbol, c);					
				} catch (IllegalSymbolException | ChangeVetoException ex) {
					ex.printStackTrace();
				} 
			}
			return newalphabet;
		}
		
	}
}
