/*
 * Created on 17.04.2005
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package de.biozentrum.bioinformatik.sequence;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Objects;

/**
 * @author pseibel
 *
 * TODO To change the template for this generated type comment go to Window - Preferences - Java - Code Style - Code Templates
 */
public class SequenceAlphabet implements Collection<Symbol>, Serializable {

    private final static long serialVersionUID = 1L;
    public static final SequenceAlphabet DNA;
    public static final SequenceAlphabet AMINOACIDS;
    public static final SequenceAlphabet RNA;
    public static final SequenceAlphabet RNA_STRUCTURE;

    private final ArrayList<Symbol> symbols;

    static {
        DNA = new SequenceAlphabet("DNA");
        Symbol A = DNA.add('A', "Adenine");
        Symbol T = DNA.add('T', "Thymine");
        Symbol G = DNA.add('G', "Guanine");
        Symbol C = DNA.add('C', "Cytosine");
        DNA.add('M', "A|C", "A or C", new Symbol[]{A, C});//          A or C
        DNA.add('R', "A|G", "A or G", new Symbol[]{A, G});//          A or G
        DNA.add('W', "A|T", "A or T", new Symbol[]{A, T});//          A or T
        DNA.add('S', "C|G", "C or G", new Symbol[]{C, G});//          C or G
        DNA.add('Y', "C|T", "C or T", new Symbol[]{C, T});//          C or T
        DNA.add('K', "G|T", "G or T", new Symbol[]{G, T});//          G or T
        DNA.add('V', "A|C|G", "A, C or G", new Symbol[]{A, C, G});//        A or C or G
        DNA.add('H', "A|C|T", "A, C or T", new Symbol[]{A, C, T});//        A or C or T
        DNA.add('D', "A|G|T", "A, G or T", new Symbol[]{A, G, T});//        A or G or T
        DNA.add('B', "C|G|T", "C, G or T", new Symbol[]{C, G, T});//        C or G or T
        DNA.add('X', "A|C|G|T", "A, C, G or T", new Symbol[]{A, C, G, T});//      G or A or T or C
        DNA.add('N', "*", "A, C, G or T", new Symbol[]{A, C, G, T});//      G or A or T or C		
    }
    
    static {
        RNA = new SequenceAlphabet("RNA");
        RNA.add('A', "Adenine");
        RNA.add('U', "Uracil");
        RNA.add('G', "Guanine");
        RNA.add('C', "Cytosine");

        RNA_STRUCTURE = new SequenceAlphabet("RNA structure");
        RNA_STRUCTURE.add('.', "unpaired");
        RNA_STRUCTURE.add('(', "pair open");
        RNA_STRUCTURE.add(')', "pair close");
    }
    
    static {
        AMINOACIDS = new SequenceAlphabet("Protein");
        Symbol A = AMINOACIDS.add('A', "Ala", "Alanine");
        Symbol C = AMINOACIDS.add('C', "Cys", "Cysteine");
        Symbol D = AMINOACIDS.add('D', "Asp", "Aspartic acid");
        Symbol E = AMINOACIDS.add('E', "Glu", "Glutamic acid");
        Symbol F = AMINOACIDS.add('F', "Phe", "Phenylalanine");
        Symbol G = AMINOACIDS.add('G', "Gly", "Glycine");
        Symbol H = AMINOACIDS.add('H', "His", "Histidine");
        Symbol I = AMINOACIDS.add('I', "Ile", "Isoleucine");
        Symbol K = AMINOACIDS.add('K', "Lys", "Lysine");
        Symbol L = AMINOACIDS.add('L', "Leu", "Leucine");
        Symbol M = AMINOACIDS.add('M', "Met", "Methionine");
        Symbol N = AMINOACIDS.add('N', "Asn", "Asparagine");
        Symbol O = AMINOACIDS.add('O', "Pyl", "Pyrrolysine");
        Symbol P = AMINOACIDS.add('P', "Pro", "Proline");
        Symbol Q = AMINOACIDS.add('Q', "Gln", "Glutamine");
        Symbol R = AMINOACIDS.add('R', "Arg", "Arginine");
        Symbol S = AMINOACIDS.add('S', "Ser", "Serine");
        Symbol T = AMINOACIDS.add('T', "Thr", "Threonine");
        Symbol U = AMINOACIDS.add('U', "Sec", "Selenocysteine");
        Symbol V = AMINOACIDS.add('V', "Val", "Valine");
        Symbol W = AMINOACIDS.add('W', "Trp", "Tryptophan");
        Symbol Y = AMINOACIDS.add('Y', "Tyr", "Tyrosine");
        AMINOACIDS.add('B', "Asx", "Asp or Asn", new Symbol[]{D,N});
        AMINOACIDS.add('Z', "Glx", "Glu or Gln", new Symbol[]{E,Q});
        AMINOACIDS.add('X', "*", "Wildcard", new Symbol[]{A,C,D,E,F,G,H,I,K,L,M,N,O,P,Q,R,S,T,U,V,W,Y});
        
    }
    private final String name;
    private final HashMap<Character, Symbol> lookupTable = new HashMap<>();
    private Symbol gapSymbol=Symbol.DEFAULT_GAP_SYMBOL;

    public SequenceAlphabet() {
        this("<unspecified alphabet>");
    }
    
    public SequenceAlphabet(String name) {
        this.name = name;
        symbols = new ArrayList<>();
    }

    public void setGapSymbol(Symbol gapSymbol) {
        this.gapSymbol = gapSymbol;
    }

    public Symbol getGapSymbol() {
        return gapSymbol;
    }

    public String getName() {
        return this.name;
    }

    public Symbol findSymbol(Character c) {
        if (this.gapSymbol.toChar().equals(c)) {
            return this.gapSymbol;
        }
        return lookupTable.get(c);
    }
    
    @Override
    public String toString() {
        return this.name;
    }


    public Collection<Symbol> getImpl() {
        return this.symbols;
    }

    @Override
    public boolean add(Symbol o) {
        boolean added = false;
        if (!symbols.contains(o)) {
            if (symbols.add(o)) {
                lookupTable.put(o.toChar(), o);
                added=true;
            }
        }
        
        return added;
    }

    public Symbol add(char character, String name, String description, Symbol[] matches) {
        Symbol s = new Symbol(character, name, description, matches);
        if (this.add(s)){
            return s;
        } else {
            return null;
        }
    }

    public Symbol add(char character, String name, String description) {
        return this.add(character, name, description, null);
    }
    
    public Symbol add(char character, String name) {
        return this.add(character, name, "");
    }

    public Symbol add(char character) {
        return this.add(character, "");
    }

    public int indexOf(Symbol o) {
        return symbols.indexOf(o);
    }
    
    public int indexOf(char c) {
        return symbols.indexOf(new Symbol(c));
    }

    public Symbol characterAt(int index) {
        return symbols.get(index);
    }

    @Override
    public boolean equals(Object other) {
        boolean retval;
        if (!(other instanceof SequenceAlphabet)) {
            retval = super.equals(other);
        } else {
            SequenceAlphabet otherAlpha = (SequenceAlphabet) other;
            retval = this.symbols.equals(otherAlpha.getImpl());
        }
        return retval;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 37 * hash + Objects.hashCode(this.symbols);
        return hash;
    }

    // implement collection interface
    @Override
    public int size() {
        return symbols.size();
    }

    @Override
    public boolean isEmpty() {
        return symbols.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return symbols.contains(o);
    }

    @Override
    public Iterator<Symbol> iterator() {
        return symbols.iterator();
    }

    @Override
    public Object[] toArray() {
        return symbols.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return symbols.toArray(a);
    }

    @Override
    public boolean remove(Object o) {
        boolean removed = symbols.remove(o);
        if (removed & o instanceof Symbol) {
            lookupTable.remove(((Symbol)o).toChar());
        }
        return removed;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!this.contains(e) && !e.equals(this.gapSymbol)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends Symbol> c) {
        boolean allAdded = symbols.addAll(c);
        if (allAdded) {
            for (Symbol s:c) {
                lookupTable.put(s.toChar(), s);
            }
        }
        return allAdded;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean allRemoved = symbols.removeAll(c);
        if (allRemoved) {
            for (Object s:c) {
                if (s instanceof Symbol symbol) {
                    lookupTable.remove(symbol.toChar());
                }
            }
        }
        return allRemoved;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException("retainAll not implemented for SequenceAlphabet.");
    }

    @Override
    public void clear() {
        symbols.clear();
        lookupTable.clear();
    }
}
