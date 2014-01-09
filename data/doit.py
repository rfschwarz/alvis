#!/bin/python

with open('ADKlid_1809sequences.txt','r') as fd:
    content = fd.readlines()

i=1
for line in content:
   print ">s%d" % i
   print line,
   i+=1


