/*
 * File: MBPanel.java
 *
 * Draws the Mandelbrot set
*/

package mandelbrot;

import java.awt.*;
import java.awt.image.*;
import javax.swing.*;

/**
  * This is the JPanel that handles the graphics
*/
class MBPanel extends JPanel
{
	public static final int
				COLOR_BLACK = 0,
				COLOR_WHITE = (255 << 16) | (255 << 8) | 255,
				COLOR_GREY_LIGHT = (128 << 16) | (128 << 8) | 128,
				COLOR_GREY_DARK = (64 << 16) | (64 << 8) | 64;

	public void init(int xs, int ys)
	{
		int		i, s;

		modeColor = true;
		xSize = xs;
		ySize = ys;
		bufImg = new BufferedImage[2];
		bufImg[0] = new BufferedImage(xSize, ySize, BufferedImage.TYPE_INT_RGB);
		bufImg[1] = new BufferedImage(xSize, ySize, BufferedImage.TYPE_INT_RGB);
		idxImgScr = 0;
		idxImgBuf = 1;
		setBackground(Color.BLACK);

		// use greyshade in steps because the gradations are hard to differentiate
		shades = new int[SHADECOUNT];
		for(i = 0; i < SHADECOUNT; i++) {
			s = 255 - (i * SHADESTEP);
			shades[i] = (s << 16) | (s << 8) | s;
		}
		// generate the sequence of colors
		colors = new int[COLORCOUNT];
		for(i = 0; i < COLORCOUNT; i++) {
			colors[i] = (colorPalette[i][0] << 16) | (colorPalette[i][1] << 8) | (colorPalette[i][2]);
		}
	}

	public int getColorForCount(int c)
	{
		return modeColor ? getColor(c) : getShade(c);
	}

	/* Call this to set a point to a color.
		NOTE: this only sets the off-screen (non-displayed) buffer;
		it's thread-safe and does not access graphics.
	*/
	public void setPoint(int x, int y, int c)
	{
		bufImg[idxImgBuf].setRGB(x, y, c);
	}

	/* Call this to swap the image buffers.
		Do this after processing a new screen image.
	*/
	public void swapBuf()
	{
		idxImgScr = (idxImgScr == 0 ? 1 : 0);
		idxImgBuf = (idxImgBuf == 0 ? 1 : 0);
	}

	// Call this to tell Java to show the screen
	public void showPanel()
	{
		repaint();
	}

	public Dimension getPreferredSize()
	{
		return new Dimension(xSize, ySize);
	}

	protected final int	SHADECOUNT = 64,
						SHADESTEP = 4,
						COLORCOUNT = 24;

	static int 	shades[],
				colors[],
				colorPalette[][] = {
				{255, 0, 0}			// red1
				, {192, 0, 0}		// red2
				, {128, 0, 0}		// red3
				, {64, 0, 0}		// red4
				, {255, 128, 0}		// orange1
				, {192, 86, 0}		// orange2
				, {128, 64, 0}		// orange3
				, {64, 32, 0}		// orange4
				, {255, 255, 0}		// yellow1
				, {192, 192, 0}		// yellow2
				, {128, 128, 0}		// yellow3
				, {64, 64, 0}		// yellow4
				, {0, 255, 0}		// green1
				, {0, 192, 0}		// green2
				, {0, 128, 0}		// green3
				, {0, 64, 0}		// green4
				, {0, 0, 255}		// blue1
				, {0, 0, 192}		// blue2
				, {0, 0, 128}		// blue3
				, {0, 0, 64}		// blue4
				, {128, 0, 255}		// purple1
				, {86, 0, 192}		// purple2
				, {64, 0, 128}		// purple3
				, {32, 0, 64}		// purple4
				};

	int				xSize, ySize,
					idxImgScr, idxImgBuf;
	BufferedImage	bufImg[];
	boolean			modeColor;

	// Java Swing calls this to draw the screen.
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		// draw the computed, buffered Mandelbrot data
		g.drawImage(bufImg[idxImgScr], 0, 0, null);
		// draw the X & Y axes
	}

	/* Return a shade that depends on count
	 * WARNING: must be thread-safe after initialization.
	*/
	protected int getShade(int count) {
		return shades[count % SHADECOUNT];
	}

	/* Return a color that depends on count.
	 * Run through ROYGBP with 4 shades of each.
	 * WARNING: must be thread-safe
	*/
	protected int getColor(int count) {
		return colors[count % COLORCOUNT];
	}
}
