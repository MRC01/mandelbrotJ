/*
 * File: MBMain.java
 *
 * Main function for graphing the Mandelbrot set
*/

package mandelbrot;

import java.io.*;
import javax.swing.*;

public class MBMain extends Object
{
	static final double	STARTX = -2.1,
						STARTY = 1.2,
						HEIGHT = 2.4,
						SLOW = 0.05,
						FAST = 0.50;
	static final int	ITERS = 1024,
						XSIZE = 1200,
						YSIZE = 1000;
	JFrame	f;
	MBPanel	mp;

	int		Sx, Sy,				// SCREEN POSITION OF PIXEL
			MaxSx, MaxSy,		// SCREEN SIZE
			iters,				// NUMBER OF ITERATIONS
			count,				// THIS ITERATION
			tCount,				// THREAD COUNT
			row, rowBlock;

	double	aspect,				// aspect RATIO (SCREEN & WORLD)
			Wx, Wy,				// WORLD POSITION OF PIXEL
			Zx, Zy, Zx2, Zy2,	// THE WORLD POINT TO ITERATE
			height,	width,		// WORLD BOX SIZE
			temp,
			xscale, yscale,		// WORLD:SCREEN SIZE RATIO
			stx, sty, enx, eny;	// WORLD BOX BOUNDARIES

	MBWorker	worker[];

	protected static void PrintHelp() {
		System.out.println("mandelbrot {x y height xSize ySize iters threads}");
		System.out.println("\tx y: the upper left coordinate (default -2.1 1.2)");
		System.out.println("\theight: vertical coordinate range (default 2.4)");
		System.out.println("\txSize ySize: size in pixels of display window");
		System.out.println("\titers: iteration count before assuming convergence");
		System.out.println("\tthreads: how many threads to use for processing");
		System.out.println("\tshade: if specified, grey-shade instead of color");
		System.out.println("The entire set resides within x=(-2, 1/2), y=(-1.2, 1.2).");
		System.out.println("The width of the domain rectangle will be height*aspect ratio.");
		System.out.println("All parameters are optional");
		System.out.println("Commands while displayed:");
		System.out.println("\tp: print current region parameters");
		System.out.println("\t?: print this help screen");
		System.out.println("\t0: set default view");
		System.out.println("\th,j,k,l: same as Vi - left, down, up, right (shift faster)");
		System.out.println("\tu,m: zoom out and in (shift faster)");
		System.out.println("\ti,I: iterations: less (faster) / more (slower)");
		System.out.println("\ts,c: shaded / colored");
	}

	void PrintRegion() {
		System.out.printf("x: %e\n\ry: %e\n\rheight: %e\n\riters: %d\n\r", stx, sty, height, iters);
	}

	void SetDefaultParams() {
		stx = STARTX;
		sty = STARTY;
		height = HEIGHT;
		iters = ITERS;
		tCount = Runtime.getRuntime().availableProcessors();
		System.out.printf("Threads: %d\r\n", tCount);
	}

	void ComputeRegion() {
		width = height * aspect;
		enx = stx + width;
		eny = sty - height;
		xscale = (enx - stx) / MaxSx;
		yscale = (eny - sty) / MaxSy;
	}

	public static void main(String args[]) throws Exception
	{
		MBMain		me;

		if(args.length == 2 && args[1].equals("?")) {
			PrintHelp();
			System.exit(1);
		}
		/* Set parameters to default, then override if specified
		 * We can't later override screen window size or shape,
		 *	since it's created only once up front.
		*/
		me = new MBMain();
		me.run(args);
	}

	protected void run(String args[]) throws Exception
	{
		int		ch, i;
		boolean	skipRedraw;

		MaxSx = XSIZE;
		MaxSy = YSIZE;
		SetDefaultParams();
		if(args.length > 2) {
			stx = Double.parseDouble(args[1]);
			sty = Double.parseDouble(args[2]);
		}
		if(args.length > 3)
			height = Double.parseDouble(args[3]);
		if(args.length > 5) {
			MaxSx = Integer.parseInt(args[4]);
			MaxSy = Integer.parseInt(args[5]);
		}
		if(args.length > 6)
			iters = Integer.parseInt(args[6]);
		if(args.length > 7)
			tCount = Integer.parseInt(args[7]);
		aspect = (double)MaxSx / (double)MaxSy;

		ComputeRegion();

		// Create the graphics
		f = new JFrame("Mandelbrot");
		f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		f.setSize(MaxSx, MaxSy);
		mp = new MBPanel();
		mp.init(MaxSx, MaxSy);
		f.add(mp);

		// Set up the worker threads
		worker = new MBWorker[tCount];
		rowBlock = MaxSy / tCount;
		for(i = 0; i < tCount; i++) {
			worker[i] = new MBWorker();
			worker[i].pan = mp;
			worker[i].main = this;
			row = rowBlock * i;
			worker[i].yStart = row;
			if(i == tCount - 1) {
				/* The last thread goes to the end of the screen,
				 * so it has a few extra rows if screen size is not an exact multiple of thread count.
				*/
				worker[i].yEnd = MaxSy;
			}
			else
				worker[i].yEnd = row + rowBlock;
		}

		// Show the graphics
		f.pack();
		f.setVisible(true);

		// Re-compute & re-draw the view based on user input
		skipRedraw = false;
		ch = 0;
		while(Character.toUpperCase(ch) != 'Q')
		{
			if(!skipRedraw) {
				ComputeRegion();

				// Fire the threads
				for(i = 0; i < tCount; i++)
					worker[i].start();
				// Wait for the threads to complete
				for(i = 0; i < tCount; i++)
					worker[i].join();

				// Show the image that the threads created
				mp.swapBuf();
				mp.showPanel();
			}
			skipRedraw = false;
			ch = System.in.read();
			switch(ch)
			{
			case '0': SetDefaultParams(); break;
			case 'p':
				PrintRegion();
				skipRedraw = true;
				break;
			case '?':
				PrintHelp();
				skipRedraw = true;
				break;
			// move left
			case 'h': stx -= SLOW * width; break;
			case 'H': stx -= FAST * width; break;
			// move right
			case 'l': stx += SLOW * width; break;
			case 'L': stx += FAST * width; break;
			// move down
			case 'j': sty -= SLOW * height; break;
			case 'J': sty -= FAST * height; break;
			// move up
			case 'k': sty += SLOW * height; break;
			case 'K': sty += FAST * height; break;
			// zoom out (move out)
			case 'u':
				stx -= width * (SLOW / 2.0);
				sty += height * (SLOW / 2.0);
				height += height * SLOW;
				break;
			case 'U':
				stx -= width * (FAST / 2.0);
				sty += height * (FAST / 2.0);
				height += height * FAST;
				break;
			// zoom in (move in)
			case 'm':
				stx += width * (SLOW / 2.0);
				sty -= height * (SLOW / 2.0);
				height -= height * SLOW;
				break;
			case 'M':
				stx += width * (FAST / 2.0);
				sty -= height * (FAST / 2.0);
				height -= height * FAST;
				break;
			// shrink/grow iterations
			case 'i': iters /= 2; break;
			case 'I': iters *= 2; break;
			// change color scheme
			case 's': mp.modeColor = false; break;
			case 'c': mp.modeColor = true; break;
			}
		}
		// Close the JFrame
		f.dispose();
		PrintRegion();
	}
}
