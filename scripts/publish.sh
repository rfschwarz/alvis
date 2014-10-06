#!/bin/bash
cp -r ../data ../dist
cp -r ../Rmodules ../dist
cp -r ../examples ../dist
tar --exclude=metabric -czvf /tmp/alvis.tgz ../dist
scp /tmp/alvis.tgz rfs@ebi-001.ebi.ac.uk:~/public_html
rm /tmp/alvis.tgz
