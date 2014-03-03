source("~/Documents/Projects/r-functions-source/trunk/lib-kernel.r")
fisher.alvis = read.table("../test//test_small2.fisher", sep=",", header=TRUE, row.names=1)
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

K = fisher.alvis %*% t(fisher.alvis)#read.table("../test/K.txt", sep=",", header=FALSE);
K = kernel.norm(K)
K = as.matrix(K)
EIG = eigen(K)
EIG$values

## specc
x=K
nc=2
d <- 1/sqrt(rowSums(x))
l <- d * x %*% diag(d)
xi <- eigen(l)$vectors[,1:nc]
yi <- xi/sqrt(rowSums(xi^2))
res <- kmeans(yi, nc, 200)
##

Kprime = fisher.alvis %*% t(fisher.alvis)
EIGprime = eigen(Kprime)
EIGprime$values




########
fisher.joerg = read.table("../test/joerg.fisher", sep=",", header=TRUE, row.names=1)
fisher.joerg=as.matrix(fisher.joerg)
fisher.joerg=apply(fisher.joerg,2,function(x){x-mean(x)})
groups.joerg = read.table("../test/joerg.groups", sep=",", row.names=1)
groups = as.factor(groups.joerg[,1])
names(groups)=rownames(groups.joerg)
pvals=apply(fisher.joerg, 2, function(x) {
  AOV = aov(x~groups)
  pval = summary(AOV)[[1]][1,"Pr(>F)"]
  return(pval)
})
BUM=fitBumModel(pvals)
scores = scoreFunction(BUM, 0.001)
alignmentPositions=as.numeric(sapply(strsplit(names(scores), "_"), function(x){x[[2]]}))
agg=aggregate(scores, list(pos=alignmentPositions), sum)
finalScores=agg$x
names(finalScores)=agg$pos
sort(finalScores)
