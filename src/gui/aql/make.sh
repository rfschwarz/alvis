#/bin/bash

find . -name '*.java' | grep -v -e Value | grep -v -e PrintVisitor | xargs rm

jjtree AQLParser.jjt && javacc AQLParser.jj

find . -name '*.java' | grep -v -e Value | grep -v -e PrintVisitor | xargs -I{} sed -i 's/\.visit.*(/\.visit(/g' {}

#javac *.java 

