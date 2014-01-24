#/bin/bash

find . -name '*.java' | grep -v -e Value | xargs rm

jjtree AQLParser.jjt && javacc AQLParser.jj

find . -name '*.java' | grep -v -e Value | xargs -I{} sed -i 's/\.visit.*(/\.visit(/g' {}

#javac *.java 

