#/bin/bash

find . -name '*.java' | grep -v -e Value | grep -v -e PrintVisitor | grep -v -e SelectionVisitor | xargs rm

jjtree AQLParser.jjt && javacc AQLParser.jj

find . -name '*.java' | grep -v -e Value | grep -v -e PrintVisitor | grep -v -e SelectionVisitor | xargs -I{} sed -i 's/\.visit.*(/\.visit(/g' {}

#javac *.java 

