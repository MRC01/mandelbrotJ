# mandelbrotJ
Mandelbrot set grapher in Java

After resurrecting my old Mandelbrot grapher from the 1980s in C, I was inspired to port it to Java.
This way it can run on any computer.
It is multi-threaded. It automatically sets the threads to the number of cores available, unless overridden by the user.
It also uses graphics in Java Swing.

To compile:

javac mandelbrot/*.java

To build the JAR:

jar -cfe mandelbrot.jar mandelbrot.MBMain mandelbrot/*.class

To run it:

java -jar mandelbrot.jar

The shell script mbrun.sh is useful because (on Linux) it disables console buffering,
then runs the app, then resets the console back to normal.
This makes keyboard commands in the app respond instantly.
