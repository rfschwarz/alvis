source("~/Documents/Projects/r-functions-source/trunk/lib-kernel.r")
fisher.alvis = read.table("../test//test.fisher", sep=",", header=TRUE, row.names=1)
fisher.large.alvis = read.table("../test//test_large.fisher", sep=",", header=TRUE, row.names=1)
fisher.cama = read.table("../test//test_cama.fisher", sep=",", header=TRUE, row.names=1)


fisher.alvis = as.matrix(fisher.alvis)
fisher.large.alvis = as.matrix(fisher.large.alvis)
fisher.cama = as.matrix(fisher.cama)

which(fisher.alvis[1,]>0)
which(fisher.cama[1,]>0)

fisher.alvis[1,which(fisher.alvis[1,]>0)]
fisher.cama[1,which(fisher.cama[1,]>0)]

test = fisher.alvis[,colnames(fisher.cama)] # ordering is different
all(test==fisher.cama)

K = read.table("../test/testK.txt", sep=",", header=FALSE);
K = as.matrix(K)
EIG = eigen(K)
EIG$values

Kprime = fisher.large.alvis %*% t(fisher.large.alvis)
Kprime = kernel.norm(Kprime)
EIGprime = eigen(Kprime)
EIGprime$values
