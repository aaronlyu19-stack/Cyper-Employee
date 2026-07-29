package cn.caijiajia.user.utils;

import cn.caijiajia.config.starter.core.rule.RuleContext;
import cn.caijiajia.config.starter.core.threadlocal.RuleDataThreadLocal;
import cn.caijiajia.user.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;

/**
 * 手机号截取
 */
@Slf4j
public class MobileUtil {
	/**
	 * 手机号去除后缀
	 * @param mobile mobile
	 * @return 去除后缀的手机号
	 */
	public static String mobileRemoveSuffix(String mobile) {
		try {
			if (StringUtils.isBlank(mobile)) {
				return mobile;
			}
			String[] split = mobile.split("_");
			if (split.length != 2) {
				return mobile;
			}

			if (Arrays.asList("1", "2", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29").contains(split[1])) {

				if (switchIsOpen(split[0])) {
					log.info("{}：删除手机号后缀成功", mobile);
					return split[0];
				} else {
					return mobile;
				}
			} else {
				return mobile;
			}
		} catch (Exception e) {
			log.error("系统异常", e);
			return mobile;
		}
	}

	private static boolean switchIsOpen(String mobile) {
		Configs config = ApplicationContextProvider.getBean(Configs.class);

		RuleContext context = RuleDataThreadLocal.getContext();
		if (context == null) {
			RuleDataThreadLocal.setContext(new HashMap<>());
			context = RuleDataThreadLocal.getContext();
		}

		try {
			context.put("mobileRemoveSuffix_mobile", mobile);
			return Objects.equals(config.getMobileRemoveSuffix(), 1);
		}finally {
			context.remove("mobileRemoveSuffix_mobile");
		}

	}

}
