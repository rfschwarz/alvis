/*
 * Copyright (C) 2023 Roland Schwarz (roland@schwarzlab.de)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package alvis.algorithm;

import alvis.AlvisDataModel;
import de.biozentrum.bioinformatik.sequence.Sequence;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import de.biozentrum.bioinformatik.sequence.Symbol;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 *
 * @author Roland Schwarz (roland@schwarzlab.de)
 */
public class SequenceTools {

    public static SequenceAlphabet identifyAlphabet(List<Sequence> sequences) {
        SequenceAlphabet alignment;

        // collect all symbols
        Set<Symbol> symbolSet = new HashSet<>();
        for (Sequence seq : sequences) {
            String strSeq = seq.getAlignedSequence();
            //symbolSet.addAll(strSeq.chars().mapToObj(e -> (char) e).collect(Collectors.toList()));
            for (int i=0;i<strSeq.length();i++) {
                symbolSet.add(new Symbol(strSeq.charAt(i)));
            }
        }
//        symbolSet.remove(new Symbol(AlvisDataModel.GAP_CHAR));

        // compare with alphabets
        if (SequenceAlphabet.DNA.containsAll(symbolSet)) {
            alignment = SequenceAlphabet.DNA;
        } else if (SequenceAlphabet.RNA.containsAll(symbolSet)) {
            alignment = SequenceAlphabet.RNA;
        } else if (SequenceAlphabet.AMINOACIDS.containsAll(symbolSet)) {
            alignment = SequenceAlphabet.AMINOACIDS;
        } else {
            alignment = null;
        }

        return alignment;
    }

    public static SequenceAlphabet readCustomAlphabetFile(File file) throws FileNotFoundException, IOException {
        BufferedReader breader = new BufferedReader(new FileReader(file));
        SequenceAlphabet alphabet = new SequenceAlphabet();
        String line;
        while ((line = breader.readLine()) != null) {
            line = line.trim();
            if (line.startsWith("#")) { // comment line
                continue;
            }
            String[] lineElements = line.split("\\t+");
            if (lineElements.length>2) {
                alphabet.add(lineElements[0].charAt(0), lineElements[1], lineElements[2]);
            } else if (lineElements.length>1) {
                alphabet.add(lineElements[0].charAt(0), lineElements[1]);
            } else if (lineElements.length>0) {
                alphabet.add(lineElements[0].charAt(0), "");
            }
        }
        return alphabet;
    }

    public static void makeEqualLength(List<Sequence> sequences, Character fillSymbol) {
        int maxLength = 0;
        for (Sequence sequence : sequences) {
            maxLength = Math.max(maxLength, sequence.length());
        }

        for (Sequence sequence : sequences) {
            sequence.fill(maxLength, fillSymbol);
        }
    }

}
