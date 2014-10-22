#!/bin/bash
rm -rf ../dist/data
rm -rf ../dist/Rmodules
rm -rf ../dist/examples

cp -r ../data ../dist
cp -r ../Rmodules ../dist
cp -r ../examples ../dist

tar --exclude=metabric --exclude=Yoder2014 -czvf /tmp/alvis.tgz ../dist

scp /tmp/alvis.tgz rfs@ebi-001.ebi.ac.uk:~/public_html

rm /tmp/alvis.tgz
