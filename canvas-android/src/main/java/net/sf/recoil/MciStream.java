// Generated automatically with "fut". Do not edit.
package net.sf.recoil;

class MciStream extends RleStream
{

	protected @Override boolean readCommand()
	{
		if (this.contentOffset < 2)
			return false;
		int b = this.content[this.contentOffset--] & 0xff;
		for (int e = 8; e >= 0; e--) {
			if (b == (this.content[0x81 + e] & 0xff)) {
				switch (this.content[0x78 + e]) {
				case 0x0:
					this.repeatCount = 2;
					this.repeatValue = this.content[0x85 + e] & 0xff;
					return true;
				case 0x7:
					if (this.contentOffset < 2)
						return false;
					this.repeatCount = 2 + (this.content[this.contentOffset--] & 0xff);
					this.repeatValue = this.content[0x4f] & 0xff;
					return true;
				case 0xb:
					this.repeatCount = 3;
					this.repeatValue = this.content[0x4f] & 0xff;
					return true;
				case 0x11:
					if (this.contentOffset < 3)
						return false;
					this.repeatCount = 2 + (this.content[this.contentOffset--] & 0xff);
					this.repeatValue = this.content[this.contentOffset--] & 0xff;
					return true;
				case 0x17:
					if (this.contentOffset < 2)
						return false;
					this.repeatCount = 3;
					this.repeatValue = this.content[this.contentOffset--] & 0xff;
					return true;
				case 0x19:
					if (this.contentOffset < 2)
						return false;
					b = this.content[this.contentOffset--] & 0xff;
					break;
				default:
					break;
				}
				break;
			}
		}
		this.repeatCount = 1;
		this.repeatValue = b;
		return true;
	}
}
