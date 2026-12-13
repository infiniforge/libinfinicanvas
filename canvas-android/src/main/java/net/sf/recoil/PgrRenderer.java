// Generated automatically with "fut". Do not edit.
package net.sf.recoil;

class PgrRenderer extends GtiaRenderer
{
	int screenOffset;

	protected @Override int getPlayfieldByte(int y, int column)
	{
		return this.content[this.screenOffset + column] & 0xff;
	}
}
