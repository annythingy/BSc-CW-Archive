#!/bin/bash

n1="$(grep -c '<Overall>' $1/$2.dat)"
n2="$(grep -c '<Overall>' $1/$3.dat)"
mean1="$(echo "$(grep '<Overall>' $1/$2.dat | awk 'BEGIN{FS="<Overall>"} {sum += $2} END{print sum}')/$n1" | bc -l)"
mean2="$(echo "$(grep '<Overall>' $1/$3.dat | awk 'BEGIN{FS="<Overall>"} {sum += $2} END{print sum}')/$n2" | bc -l)"
reviews1="$(grep -o '<Overall>.*' $1/$2.dat | grep -o '[0-9]*')"
reviews2="$(grep -o '<Overall>.*' $1/$3.dat | grep -o '[0-9]*')"

#sum1 and sum2 are initially given the value of 0 to make starting the loop possible
sum1=0;
sum2=0;

for R in $reviews1
	do
	sum1=$(echo "$sum1+(($R-$mean1)^2)" | bc -l)
done

for R in $reviews2
	do
	sum2=$(echo "$sum2+(($R-$mean2)^2)" | bc -l)
done

var1=$(echo "$sum1/($n1-1)" | bc -l)
var2=$(echo "$sum2/($n2-1)" | bc -l)

s=$(echo "sqrt((($n1-1)*$var1+($n2-1)*$var2)/($n1+$n2-2))" | bc -l)
t=$(echo "(($mean1-$mean2) / (sqrt((($n1-1)*$var1+($n2-1)*$var2)/($n1+$n2-2)) * sqrt((1/$n1) + (1/$n2))))" | bc -l)

printf "t: %1.2f\n" $t
printf "Mean %s: %1.2f, SD: %1.2f\n" $2 $mean1 $(echo "sqrt($var1)" | bc -l)
printf "Mean %s: %1.2f, SD: %1.2f\n" $3 $mean2 $(echo "sqrt($var2)" | bc -l)
#To make sure the absolute value of t is used: in case it turns out to be a negative number, it gets swapped with its opposite
echo | awk -v t=$t -v cv=$4 'BEGIN{if (t < 0) {t=-t}} {if (t > cv) {print "1"} else {print "0"} }'