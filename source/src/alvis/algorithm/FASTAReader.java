/*
 * Copyright (C) 2023 rfs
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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.LinkedHashMap;

/**
 *
 * @author Roland Schwarz (roland@schwarzlab.de)
 */
public class FASTAReader {

    private final BufferedReader inputReader;

    public FASTAReader(Reader input) {
        if (input instanceof BufferedReader bufferedReader)
            this.inputReader = bufferedReader;
        else
            this.inputReader = new BufferedReader(input);
    }

    public FASTAReader(File file) throws FileNotFoundException {
        this(new BufferedReader(new FileReader(file)));
    }
    
    /**
     *
     * @return
     * @throws IOException
     */
    public LinkedHashMap<String,String> read() throws IOException {
        // Read FASTA file and store results in LinkedHashMap in order of appearance in the file.
        LinkedHashMap<String, String> sequences = new LinkedHashMap<>();
        String line;
        String currentLabel = null;
        String currentSeq = "";
        while ((line = this.inputReader.readLine()) != null) {
            line = line.trim();
            if (line.startsWith("#")) { // comment line
                continue;
            }
            if (line.startsWith(">")) { // new sequence label
                if (currentLabel != null) { // this is not the first sequence
                    sequences.put(currentLabel, currentSeq);
                }
                currentLabel = line.substring(1);
                currentSeq = "";
            } else { // sequence content
                currentSeq += line;
            }
        }
        if (currentLabel != null) { // add final sequence
            sequences.put(currentLabel, currentSeq);
        }
        
        return sequences;
    }
}
