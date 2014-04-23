#!/bin/python
import sys

with open(sys.argv[1],'r') as fd:
    content = fd.readlines()

i=1
for line in content:
   print ">s%d" % i
   print line,
   i+=1


