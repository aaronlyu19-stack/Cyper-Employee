package cn.caijiajia.user.utils;

import cn.caijiajia.user.common.constant.Meta;

/**
 * 判断状态是否有效
 */
public class StatusAvailableUtil {
	/**
	 * 判断用户状态是否可用
	 *
	 * @param status status
	 * @return 是否可用
	 */
	public static Boolean userStatusIsAvailable(String status) {
		if (status == null
				|| Meta.Status.NO_PASSWORD.name().equals(status)
				|| Meta.Status.CREATED.name().equals(status)
				|| Meta.Status.NORMAL.name().equals(status)) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 判断用户状态是否可用
	 *
	 * @param status status
	 * @return 是否可用
	 */
	public static Boolean userStatusIsAvailable(Meta.Status status) {
		if (status == null
				|| Meta.Status.NO_PASSWORD == status
				|| Meta.Status.CREATED == status
				|| Meta.Status.NORMAL == status) {
			return true;
		} else {
			return false;
		}
	}

}
