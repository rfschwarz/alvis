alphafun = function(a, npix){
  if (npix==1){
    return(a);
  } else {
    return(a + (1-a)*alphafun(a, npix-1));
  }
}

plot(function(x){alphafun(x,150)})
