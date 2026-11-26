// Generated automatically with "fut". Do not edit.
package net.sf.recoil;

class Nl3Stream extends RleStream
{

	@Override int readValue()
	{
		int e = readNl3Char(false);
		if (e < 0x20)
			return -1;
		if (e < 0x7f)
			return e - 0x20;
		if (e < 0xa0)
			return -1;
		if (e < 0xe0)
			return e - 65;
		if (e == 0xfd)
			return 159;
		if (e == 0xfe)
			return 160;
		return -1;
	}

	protected @Override boolean readCommand()
	{
		int b = readValue();
		if (b < 0 || b > 127)
			return false;
		this.repeatValue = b & 0x3f;
		if (b < 64)
			this.repeatCount = 1;
		else {
			b = readValue();
			if (b < 0)
				return false;
			this.repeatCount = b + 2;
		}
		return true;
	}
}
