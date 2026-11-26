// Generated automatically with "fut". Do not edit.
package net.sf.recoil;

class IcnParser extends Stream
{

	private boolean skipWhitespaceAndComments()
	{
		boolean got = false;
		while (this.contentOffset < this.contentLength) {
			switch (this.content[this.contentOffset]) {
			case ' ':
			case '\t':
			case '\r':
			case '\n':
				this.contentOffset++;
				got = true;
				break;
			case '/':
				if (this.contentOffset >= this.contentLength - 3 || this.content[this.contentOffset + 1] != '*')
					return false;
				this.contentOffset += 3;
				do {
					if (++this.contentOffset > this.contentLength)
						return false;
				}
				while (this.content[this.contentOffset - 2] != '*' || this.content[this.contentOffset - 1] != '/');
				got = true;
				break;
			default:
				return got;
			}
		}
		return true;
	}

	final boolean expectAfterWhitespace(String s)
	{
		return skipWhitespaceAndComments() && expect(s);
	}

	final int parseHex()
	{
		if (!expectAfterWhitespace("0x"))
			return -1;
		return parseInt(16, 0xffff);
	}

	final int parseDefine(String s)
	{
		if (!expectAfterWhitespace("#define") || !expectAfterWhitespace(s))
			return -1;
		return parseHex();
	}
}
