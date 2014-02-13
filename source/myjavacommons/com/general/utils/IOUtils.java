package com.general.utils;

import java.io.*;

/**
 * <p>Title: METATOOL Input File Generator</p>
 * <p>Description: Generates input files for METATOOL</p>
 * <p>Copyright: Copyright (c) 2003</p>
 * <p>Company: Biozentrum University Wuerzburg</p>
 * @author Roland Schwarz
 * @version 0.5
 */

public class IOUtils {
    public IOUtils() {
    }

    public static String readAll(File file) throws IOException{
        BufferedReader in = new BufferedReader(new FileReader(file));
        StringBuffer text=new StringBuffer();
        int c=0;
        while ((c = in.read())!=-1) {
            text.append((char)c);
        }
        return text.toString();
    }

    public static void writeTextToFile(String text, File file) throws IOException {
      BufferedWriter writer=new BufferedWriter(new FileWriter(file));
      writer.write(text);
      writer.flush();
    }

}
