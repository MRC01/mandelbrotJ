/*
 * File: MBWorker.java
 *
 * Processing thread for computing the Mandelbrot set
*/

package mandelbrot;

/* MBWorker is a "reusable" thread.
	You set it up once, and you can call start() and join() repeatedly.
	Every time you call start(), it fires a new Thread to do the work.
*/
public class MBWorker
{
	public int		yStart, yEnd;
	public MBPanel	pan;
	public MBMain	main;

	public void start()
	{
		myThread = new MBThread();
		myThread.w = this;
		myThread.start();
	}

	public void join() throws Exception
	{
		myThread.join();
	}

	protected MBThread	myThread;

	/* MBThread is the one-time-use Thread used by MBWorker,
		which creates a new one every start().
	*/
	protected class MBThread extends Thread
	{
		MBWorker	w;

		public void run()
		{
			int		x, y, count;
			double	Wx, Wy, Zx, Zy, x2, y2;
			int		c;

			// Compute each point & set in the points buffer
			for(y = w.yStart; y < w.yEnd; y++) {
				for(x = 0; x < pan.xSize; x++) {
					Wx = x * w.main.xscale + w.main.stx;
					Wy = y * w.main.yscale + w.main.sty;
					Zx = Zy = x2 = y2 = 0;
					count = 0;
					while(x2 + y2 < 4.0 && count < w.main.iters) {
						x2 = Zx * Zx;
						y2 = Zy * Zy;
						Zy = (Zx + Zx) * Zy + Wy;
						Zx = x2 - y2 + Wx;
						count++;
					}
					if(count == w.main.iters)
						// Converged - color black
						c = w.pan.COLOR_BLACK;
					else
						// Diverged - color based on iteration count
						c = w.pan.getColorForCount(count);
					w.pan.setPoint(x, y, c);
				}
			}
		}
	}
}
