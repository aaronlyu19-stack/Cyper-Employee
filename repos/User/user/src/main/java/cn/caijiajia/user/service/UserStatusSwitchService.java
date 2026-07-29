package cn.caijiajia.user.service;

import cn.caijiajia.config.starter.core.rule.RuleContext;
import cn.caijiajia.config.starter.core.threadlocal.RuleDataThreadLocal;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserRegistry;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * 用户状态开关相关服务
 */
@Service
@Slf4j
public class UserStatusSwitchService {
	@Autowired
	private SwitchConfig switchConfig;

	/**
	 * 写入normal状态开关
	 *
	 * @param uid uid
	 * @return 是否写入normal状态
	 */
	public boolean writeNormalStateSwitch(String uid) {
		RuleContext context = RuleDataThreadLocal.getContext();
		if (context == null) {
			RuleDataThreadLocal.setContext(new HashMap<>());
			context = RuleDataThreadLocal.getContext();
		}

		try {
			context.put("writeNormalState_uid", uid);
			Integer userWriteNormalStateSwitch = switchConfig.getUserWriteNormalStateSwitch();
			log.debug("userWriteNormalStateSwitch:{}", userWriteNormalStateSwitch);
			return Objects.equals(userWriteNormalStateSwitch, 1);
		} finally {
			context.remove("writeNormalState_uid");
		}

	}

	/**
	 * null等状态是否转换成Normal
	 *
	 * @param user user
	 * @return true/false
	 */
	public boolean nullNoPasswordToNormalSwitch(User user) {
		if (user == null || StringUtils.isBlank(user.getUid())) {
			return false;
		}
		return nullNoPasswordToNormalSwitch(user.getUid());
	}

	/**
	 * null等状态是否转换成Normal
	 *
	 * @param userRegistry userRegistry
	 * @return true/false
	 */
	public boolean nullNoPasswordToNormalSwitch(UserRegistry userRegistry) {
		if (userRegistry == null || StringUtils.isBlank(userRegistry.getUid())) {
			return false;
		}
		return nullNoPasswordToNormalSwitch(userRegistry.getUid());
	}

	/**
	 * null等状态是否转换成Normal
	 *
	 * @param userRegistryList userRegistryList
	 * @return true/false
	 */
	public boolean nullNoPasswordToNormalSwitch(List<UserRegistry> userRegistryList) {
		if (userRegistryList == null || userRegistryList.isEmpty() || StringUtils.isBlank(userRegistryList.get(0).getUid())) {
			return false;
		}
		return nullNoPasswordToNormalSwitch(userRegistryList.get(0).getUid());
	}


	/**
	 * null等状态是否转换成Normal
	 *
	 * @param uid uid
	 * @return true/false
	 */
	private boolean nullNoPasswordToNormalSwitch(String uid) {
		RuleContext context = RuleDataThreadLocal.getContext();
		if (context == null) {
			RuleDataThreadLocal.setContext(new HashMap<>());
			context = RuleDataThreadLocal.getContext();
		}

		try {
			context.put("nullNoPasswordToNormal_uid", uid);
			Integer nullNoPasswordToNormalSwitch = switchConfig.getNullNoPasswordToNormalSwitch();
			log.debug("nullNoPasswordToNormalSwitch:{}", nullNoPasswordToNormalSwitch);
			return Objects.equals(nullNoPasswordToNormalSwitch, 1);
		} finally {
			context.remove("nullNoPasswordToNormal_uid");
		}
	}
}
