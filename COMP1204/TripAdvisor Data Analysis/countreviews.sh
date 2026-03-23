#!/bin/bash
cd $1
grep -c '<Overall>' hotel_* | sed 's/.dat:/ /' | sort -k2nr