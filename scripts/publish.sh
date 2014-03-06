#!/bin/bash
cp -r ../data ../dist
cp -r ../Rmodules ../dist
tar cvf /tmp/alvis.tgz ../dist
scp /tmp/alvis.tgz rfs@ebi-001.ebi.ac.uk:~/public_html
rm /tmp/alvis.tgz
