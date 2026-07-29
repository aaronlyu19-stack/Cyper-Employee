package cn.caijiajia.user.constants;

/**
 * 第三方信息变更流水枚举
 */
public interface ThirdInfoChangeLogEnum {
	/**
	 * 动作枚举
	 */
	enum Event {
		/**
		 * 创建
		 */
		CREATE,
		/**
		 * 更新
		 */
		UPDATE
	}

	/**
	 * 属性类型
	 */
	enum AttrType {
		/**
		 * 昵称
		 */
		NICKNAME,
		/**
		 * 用户信息
		 */
		USERINFO,
		/**
		 * 用户设置
		 */
		USERSETTING
	}

}
