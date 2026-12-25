# mandelbrotJ
Mandelbrot set grapher in Java

After resurrecting my old Mandelbrot grapher from the 1980s in C, I was inspired to port it to Java.
This way it can run on any computer.
It works in any version of Java 1.8 or later and uses Java's built-in Swing for graphics.

To compile:

javac mandelbrot/*.java

To build the JAR:

jar -cfe mandelbrot.jar mandelbrot.MBMain mandelbrot/*.class

To run it:

java -jar mandelbrot.jar

# Exploring the graph

Both versions are interactive; by pressing keys you can explore the graph:
move around, zoom in and out, change the color scheme and iterations.
The C version responds instantly to key presses,
but the Java version requires you to hit ENTER after each key.
This is because Java makes it difficult near impossible to read console input without buffering.
To fix this I wrote the shell script **mbrun.sh**.
It uses stty commands to disable console buffering,
then runs the app, then resets the console back to normal.
This makes keyboard commands in the app respond instantly.

# Resolution

The C version of this program uses **long double**, which on Linux with cc
is an 80-bit floating point.
Java doesn't support this data type.
Its highest resolution float is **double**, which is 64 bits.
This limits how far you can zoom into the graph,
to a height of around 10^-12.
When you reach this limit the graph starts to appear "chunky",
because the floating point precision is bigger than the screen pixels.

# Performance

Performance is similar, though the Java version is slightly **faster**.
This is mainly due to the interface between computing and graphing the data.
In both versions, C and Java, the graphics libraries are not multi-threaded.
Thus all graphics are done on the main thread,
while processing (computing the individual points of the graph) is done on worker threads.
This requires buffering results in memory.

In C, the buffer is on the heap.
Each thread has its own buffer where it writes its data.
When all the threads are done,
the main thread reads the buffers and sets points on the screen.

In Java, the buffer is a **java.awt.image.BufferedImage**.
Each thread writes its data to the Buffered Image,
then the main thread tells Java graphics to draw it.
This eliminates the need to read the buffer and set the points manually.
Because graphics are not multi-threaded, it creates 2 of these BufferedImages.
At any given time, one is being displayed while the other is being loaded with data.
The graphics system never "sees" the second buffer while threads are writing to it.
Each time computation completes, it swaps the buffers.

# Threading

Both versions are multi-threaded.
In Java, the Thread class cannot be re-used or re-started.
It is "single-use" - once it completes, it should be disposed.
Yet each thread also needs some state: the range of rows it should process,
and pointers to the panel and main classes.
This state adds a performance penalty to re-creating threads.
To avoid this, the **MBWorker** class is a wrapper that acts like a re-usable thread.
It stores the state and delegates thread **start()** and **join()** to a lightweight disposable Thread subclass.
Java makes it easy to ask the system how many cores are available.
It sets the default equal to this, thus should be close to optimal on any system.
