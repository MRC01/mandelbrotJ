#!/usr/bin/env bash

# disable terminal buffering for instant key response
stty raw -echo
java -jar mandelbrot.jar $*
# restore normal terminal
stty cooked echo
