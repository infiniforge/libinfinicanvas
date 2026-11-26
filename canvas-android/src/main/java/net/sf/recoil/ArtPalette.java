// Generated automatically with "fut". Do not edit.
package net.sf.recoil;

class ArtPalette extends MultiPalette
{

	@Override void setLinePalette(RECOIL recoil, int y)
	{
		if (y == 0)
			recoil.setStPalette(this.content, 0x8000, 16);
		else if (this.contentOffset < 0x9000 && this.content[this.contentOffset] == 0 && (this.content[this.contentOffset + 1] & 0xff) == y) {
			recoil.setStPalette(this.content, this.contentOffset, 16, 1);
			this.contentOffset += 32;
		}
	}
}
