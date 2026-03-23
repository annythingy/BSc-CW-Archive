#!/bin/bash
for f in "$1"/*.dat; do
	count="$(grep -c '<Overall>' $f)"
	score="$(grep '<Overall>' $f | awk 'BEGIN{FS="<Overall>"} {sum += $2} END{print sum}')"
	echo "$(basename $f ".dat") $(echo "$score/$count" | bc -l)"
done | sort -k2nr | awk '{printf "%s %1.2f\n", $1, $2}'