// Generated automatically with "fut". Do not edit.
package net.sf.recoil;

class GedRenderer extends GtiaRenderer
{

	protected @Override int getPlayfieldByte(int y, int column)
	{
		return this.content[0xce6 + y * 40 + column] & 0xff;
	}
}
