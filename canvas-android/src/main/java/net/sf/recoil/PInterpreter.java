// Generated automatically with "fut". Do not edit.
package net.sf.recoil;
import java.util.Arrays;

class PInterpreter extends Stream
{
	final byte[] screen = new byte[768];
	private int screenOffset;
	private boolean newLineWorks;
	private int bottomOffset;

	private static final int LET_S = 1;

	private static final int LET_D = 2;

	private static final int FOR_F = 4;

	private static final int POKE_D = 8;
	private int bottomCode;

	private int readNumber()
	{
		for (;;) {
			switch (readByte()) {
			case 0x15:
			case 0x16:
			case 0x1b:
			case 0x1c:
			case 0x1d:
			case 0x1e:
			case 0x1f:
			case 0x20:
			case 0x21:
			case 0x22:
			case 0x23:
			case 0x24:
			case 0x25:
			case 0x2a:
				break;
			case 0x7e:
				if (this.contentOffset > this.contentLength - 5)
					return -1;
				int exp = readByte();
				int m0 = readByte();
				int m1 = readByte();
				this.contentOffset += 2;
				if (exp > 0x90 || m0 >= 0x80)
					return -1;
				if (exp <= 0x80)
					return 0;
				return ((m0 | 0x80) << 8 | m1) >> (0x90 - exp);
			default:
				return -1;
			}
		}
	}

	private int printString(int offset)
	{
		for (;;) {
			if (offset >= this.contentLength)
				return -1;
			int c = this.content[offset++] & 0xff;
			if (c == 0xb)
				break;
			if (this.screenOffset >= 768)
				return -1;
			if (c == 0xc0)
				c = 0xb;
			else if ((c & 0x7f) >= 0x40)
				return -1;
			this.screen[this.screenOffset++] = (byte) c;
			this.newLineWorks = (this.screenOffset & 0x1f) != 0;
		}
		return offset;
	}

	private boolean print()
	{
		for (;;) {
			switch (readByte()) {
			case 0xb:
				this.contentOffset = printString(this.contentOffset);
				if (this.contentOffset < 0)
					return false;
				break;
			case 0xc1:
				int row = readNumber();
				if (row < 0 || row > 21 || readByte() != 0x1a)
					return false;
				int column = readNumber();
				if (column < 0 || column > 31)
					return false;
				this.screenOffset = row << 5 | column;
				this.newLineWorks = true;
				break;
			case 0x0:
			case 0x19:
				break;
			case 0x76:
				this.contentOffset--;
				if (this.content[this.contentOffset - 1] != 0x19) {
					if (this.newLineWorks)
						this.screenOffset = (this.screenOffset & ~0x1f) + 32;
					this.newLineWorks = true;
				}
				return true;
			default:
				return false;
			}
		}
	}

	private boolean dPeek(int expectedX, int expectedAddress)
	{
		return readByte() == 0x14 && readNumber() == expectedX && readByte() == 0x15 && readByte() == 0xd3 && readNumber() == expectedAddress && readByte() == 0x15 && readNumber() == 256 && readByte() == 0x17 && readByte() == 0xd3 && readNumber() == expectedAddress + 1;
	}

	private boolean let()
	{
		switch (readByte()) {
		case 0x26:
			if (readByte() != 0xd || readByte() != 0x14 || readByte() != 0xb)
				return false;
			this.bottomOffset = this.contentOffset;
			for (;;) {
				switch (readByte()) {
				case -1:
					return false;
				case 0xb:
					return true;
				default:
					break;
				}
			}
		case 0x38:
			this.bottomCode |= 1;
			return dPeek(3, 16400);
		case 0x29:
			this.bottomCode |= 2;
			return dPeek(727, 16396);
		default:
			return false;
		}
	}

	private boolean doIf()
	{
		return readByte() == 0xc6 && readByte() == 0x26 && readByte() == 0xd && readByte() == 0xdd && readNumber() == 64 && readByte() == 0xde && readByte() == 0xe3;
	}

	private boolean doFor()
	{
		this.bottomCode |= 4;
		return readByte() == 0x2b && readByte() == 0x14 && readNumber() == 0 && readByte() == 0xdf && readNumber() == 63;
	}

	private boolean poke()
	{
		this.bottomCode |= 8;
		return readByte() == 0x29 && readByte() == 0x15 && readByte() == 0x2b && readByte() == 0x15 && readByte() == 0x10 && readByte() == 0x2b && readByte() == 0x12 && readNumber() == 31 && readByte() == 0x11 && readByte() == 0x1a && readByte() == 0xd3 && readByte() == 0x10 && readByte() == 0x38 && readByte() == 0x15 && readByte() == 0x2b && readByte() == 0x11;
	}

	private boolean next()
	{
		if (readByte() == 0x2b && this.bottomOffset > 0 && this.bottomCode == 15) {
			this.screenOffset = 704;
			return printString(this.bottomOffset) >= 0;
		}
		return false;
	}

	final boolean run()
	{
		this.contentOffset = 0x74;
		Arrays.fill(this.screen, (byte) 0);
		this.screenOffset = 0;
		this.newLineWorks = true;
		this.bottomOffset = -1;
		this.bottomCode = 0;
		for (;;) {
			if (this.contentOffset > this.contentLength - 8)
				return false;
			if (readByte() == 0x76)
				return true;
			this.contentOffset += 3;
			switch (readByte()) {
			case 0xe4:
			case 0xe5:
			case 0xfb:
			case 0xfd:
				break;
			case 0xe3:
			case 0xec:
			case 0xf2:
				return true;
			case 0xf5:
				if (!print())
					return false;
				break;
			case 0xf1:
				if (!let())
					return false;
				break;
			case 0xfa:
				if (!doIf())
					return false;
				break;
			case 0xeb:
				if (!doFor())
					return false;
				break;
			case 0xf4:
				if (!poke())
					return false;
				break;
			case 0xf3:
				if (!next())
					return false;
				break;
			default:
				return false;
			}
			if (readByte() != 0x76)
				return false;
		}
	}
}
