package cn.sunline.cls.own.batch.common;

import java.util.List;

import org.springframework.util.CollectionUtils;

public class DataProcUtils {
	/**
	 * list增加空格
	 * @param data
	 * @return
	 */
	public static String append(List<Long> data) {
		try {
			if (CollectionUtils.isEmpty(data)) {
				return "";
			}
			StringBuilder builder = new StringBuilder();
			data.forEach(it -> {
				builder.append(it).append(" ");
			});
			return builder.toString();
		} catch (Exception ex) {
			return "";
		}
	}
}
