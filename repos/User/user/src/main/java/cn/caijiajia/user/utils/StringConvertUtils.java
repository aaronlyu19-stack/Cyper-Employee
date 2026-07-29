package cn.caijiajia.user.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * 字符串转换工具
 */
public class StringConvertUtils {

	/**
	 * 防脱敏
	 * @param string 入参字符串
	 * @return 响应
	 */
	public static String antiDesensitization(String string) {
		if (StringUtils.isBlank(string)) {
			return string;
		}
		StringBuilder sb = new StringBuilder();
		char[] charArray = string.toCharArray();
		for (int i = 0; i < charArray.length; i++) {
			if (i == charArray.length - 1) {
				sb.append(charArray[i]);
			} else {
				sb.append(charArray[i]).append(",");
			}
		}
		return sb.toString();
	}

}
