// Generated automatically with "fut". Do not edit.
package net.sf.recoil;

class MppPaletteStream extends BitStream
{

	final int read()
	{
		int rgb;
		switch (this.content[4] & 3) {
		case 0:
			rgb = readBits(9);
			rgb = (rgb & 0x1c0) << 10 | (rgb & 0x38) << 5 | (rgb & 7);
			return rgb << 5 | rgb << 2 | (rgb >> 1 & 0x30303);
		case 1:
			rgb = readBits(12);
			rgb = (rgb & 0x700) << 9 | (rgb & 0x870) << 5 | (rgb & 0x87) << 1 | (rgb & 8) >> 3;
			return rgb << 4 | rgb;
		case 3:
			return RECOIL.getSteInterlacedColor(readBits(15));
		default:
			return 0;
		}
	}
}
