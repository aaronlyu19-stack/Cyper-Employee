
package cn.sunline.cls.base.facility.util;

import java.io.Serializable;
import java.net.InetAddress;
import org.hibernate.internal.util.BytesHelper;

/**
 * 简单id生成工具
 * 不带分隔符 32位
 * 带分隔符 36位
 */
public class SimpleUUIDUtils extends AbstractUUIDGenerator {
	public static final SimpleUUIDUtils DEFAULT = new SimpleUUIDUtils();

	protected String format(final int intval) {
		final String formatted = Integer.toHexString(intval);
		final StringBuilder sb = new StringBuilder("00000000");
		sb.replace(8 - formatted.length(), 8, formatted);
		return sb.toString();
	}

	protected String format(final short shortval) {
		final String formatted = Integer.toHexString(shortval);
		final StringBuilder sb = new StringBuilder("0000");
		sb.replace(4 - formatted.length(), 4, formatted);
		return sb.toString();
	}

	public Serializable generate(String sep) {
		if (sep == null) {
			sep = "";
		}
		return new StringBuilder(36)
				.append(format(getIP())).append(sep)
				.append(format(getJVM())).append(sep)
				.append(format(getHiTime())).append(sep)
				.append(format(getLoTime())).append(sep)
				.append(format(getCount())).toString();
	}

	public static final String generator() {
		return String.valueOf(SimpleUUIDUtils.DEFAULT.generate(null));
	}

	public static final String generator(final String separator) {
		return String.valueOf(SimpleUUIDUtils.DEFAULT.generate(separator));
	}

}

/**
 * 复制hibernateUUIDGenerator
 *
 * @author liruilin
 */
abstract class AbstractUUIDGenerator {
	private static final int IP;

	static {
		int ipadd;
		try {
			ipadd = BytesHelper.toInt(InetAddress.getLocalHost().getAddress());
		} catch (Exception e) {
			ipadd = 0;
		}
		IP = ipadd;
	}

	private static short counter = (short) 0;
	private static final int JVM = (int) (System.currentTimeMillis() >>> 8);

	public AbstractUUIDGenerator() {
	}

	/**
	 * Unique across JVMs on this machine (unless they load this class
	 * in the same quater second - very unlikely)
	 */
	protected int getJVM() {
		return JVM;
	}

	/**
	 * Unique in a millisecond for this JVM instance (unless there
	 * are > Short.MAX_VALUE instances created in a millisecond)
	 */
	protected short getCount() {
		synchronized (AbstractUUIDGenerator.class) {
			if (counter < 0) {
				counter = 0;
			}
			return counter++;
		}
	}

	/**
	 * Unique in a local network
	 */
	protected int getIP() {
		return IP;
	}

	/**
	 * Unique down to millisecond
	 */
	protected short getHiTime() {
		return (short) (System.currentTimeMillis() >>> 32);
	}

	protected int getLoTime() {
		return (int) System.currentTimeMillis();
	}
	
}