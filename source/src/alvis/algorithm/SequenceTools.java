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
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author Roland Schwarz (roland@schwarzlab.de)
 */
public class SequenceTools {

    public static AlvisDataModel.AlignmentType identifyAlphabet(List<Sequence> sequences) {
        AlvisDataModel.AlignmentType alignmentType;

        // collect all symbols
        Set<Character> symbolSet = new HashSet<>();
        for (Sequence seq : sequences) {
            String strSeq = seq.getAlignedSequence();
            symbolSet.addAll(strSeq.chars().mapToObj(e -> (char) e).collect(Collectors.toList()));
        }
        symbolSet.remove(AlvisDataModel.GAP_CHAR);

        // compare with alphabets
        if (SequenceAlphabet.NUCLEOTIDES.containsAll(symbolSet)) {
            alignmentType = AlvisDataModel.AlignmentType.DNA;
        } else if (SequenceAlphabet.RNA.containsAll(symbolSet)) {
            alignmentType = AlvisDataModel.AlignmentType.RNA;
        } else if (SequenceAlphabet.AMINOACIDS.containsAll(symbolSet)) {
            alignmentType = AlvisDataModel.AlignmentType.AminoAcid;
        } else {
            alignmentType = AlvisDataModel.AlignmentType.Custom;
        }

        return alignmentType;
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
            String[] lineElements = line.split("\\s+");
            alphabet.addCharacter(lineElements[0].charAt(0));
        }
        return alphabet;
    }

    public static void makeEqualLength(List<Sequence> sequences) {
        int maxLength = 0;
        for (Sequence sequence : sequences) {
            maxLength = Math.max(maxLength, sequence.length());
        }

        for (Sequence sequence : sequences) {
            sequence.fillUpWithGaps(maxLength);
        }
    }

}
