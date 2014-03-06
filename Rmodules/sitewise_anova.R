
sitewise_anova = function(X, groups, alignmentColumns, fdr) {
  pvals=apply(X, 2, function(x) {
    AOV = aov(x~groups)
    pval = summary(AOV)[[1]][1,"Pr(>F)"]
    return(pval)
  })
  BUM=fitBumModel(pvals,plot=FALSE)
  scores = scoreFunction(BUM, fdr)
  agg=aggregate(scores, list(pos=alignmentColumns), sum)
  finalScores=agg$x
  names(finalScores)=agg$pos
  return(finalScores)
}

