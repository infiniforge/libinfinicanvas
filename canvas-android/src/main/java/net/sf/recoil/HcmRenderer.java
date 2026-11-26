// Generated automatically with "fut". Do not edit.
package net.sf.recoil;

class HcmRenderer extends GtiaRenderer
{

	protected @Override int getPlayfieldByte(int y, int column)
	{
		return this.content[0x810 + (y << 5) + column] & 0xff;
	}
}
