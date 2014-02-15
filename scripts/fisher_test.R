fisher.alvis = read.table("../test//test.fisher", sep=",", header=TRUE, row.names=1)
fisher.cama = read.table("../test//test_cama.fisher", sep=",", header=TRUE, row.names=1)


fisher.alvis = as.matrix(fisher.alvis)
fisher.cama = as.matrix(fisher.cama)

which(fisher.alvis[1,]>0)
which(fisher.cama[1,]>0)
