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
package de.biozentrum.bioinformatik.sequence;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;

/**
 *
 * @author Roland Schwarz (roland@schwarzlab.de)
 */
public class Symbol implements Serializable, Comparable<Symbol>{
    private static final long serialVersionUID = 9L;
    public final static Symbol DEFAULT_GAP_SYMBOL = new Symbol('-', "Gap", "Alignment gap");
    
    private final Character value;
    private final Collection<Symbol> matches;
    private final String name;
    private final String description;

    public Symbol(char value) {
        this(value, String.valueOf(value));
    }
    
    public Symbol(char value, String name) {
        this(value, name, "", null);
    }
    
    public Symbol(char value, String name, String description) {
        this(value, name, description, null);
    }

    public Symbol(char value, String name, String description, Symbol[] matches) {
        this.value = value;
        this.name = name;
        this.description = description;
        if (matches==null) {
            this.matches = null;
        } else {
            this.matches = Arrays.asList(matches);
        }
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Character toChar() {
        return this.value;
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.value);
    }

    public Collection<Symbol> getMatches() {
        return matches;
    }
    
    public boolean isAmbiguous() {
        boolean ambiguous;
        if (this.matches==null) {
            ambiguous=false;
        } else {
            ambiguous = !this.matches.isEmpty();
        }
        return ambiguous;
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 23 * hash + this.value;
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Symbol other = (Symbol) obj;
        return this.value.equals(other.value);
    }

    @Override
    public int compareTo(Symbol o) {
        return this.value.compareTo(o.value);
    }

}
