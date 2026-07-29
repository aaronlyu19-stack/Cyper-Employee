package cn.caijiajia.user.service;

import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.dao.UserRegistryDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserRegistry;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 假注册表数据修复
 */
@Service
@Slf4j
public class UserRegisterDataFixService {
	@Autowired
	private Configs configs;

	@Autowired
	private SwitchConfig switchConfig;

	@Autowired
	private UserRegistryDao userRegistryDao;

	@Autowired
	private UserDao userDao;


	public void dataFix(Integer start, Integer end) {
		if (StringUtils.isBlank(configs.getDataFixIds())) {
			log.info("需要修复的数据列表为空");
			return;
		}
		String[] ids = configs.getDataFixIds().split(",");
		if (start == null) {
			start = 0;
		}
		if (end == null) {
			end = ids.length;
		}
		ids = Arrays.copyOfRange(ids, start, end);
		for (String id : ids) {
			UserRegistry userRegistry = userRegistryDao.selectByPrimaryKey(Long.parseLong(id));
			if (userRegistry != null && StringUtils.isBlank(userRegistry.getStatus())) {
				// 状态正常。
				List<UserRegistry> normalByMobile = userRegistryDao.getNormalByMobile(userRegistry.getMobile());
				// 手机号存在多个正常的uid
				if (normalByMobile.size() > 1) {
					List<String> uids = normalByMobile.stream().map(UserRegistry::getUid).collect(Collectors.toList());
					// 这些uid是否在真注册表中存在
					List<User> usersByUids = getUsersByUids(uids);
					if (usersByUids.isEmpty()) {
						// 都不存在，保留创建时间最大的，或id最大的
						normalByMobile.sort((o1, o2) ->
								o2.getCreatedAt().compareTo(o1.getCreatedAt()) == 0
										? o2.getId().compareTo(o1.getId())
										: o2.getCreatedAt().compareTo(o1.getCreatedAt()));
						for (int i = 1; i < normalByMobile.size(); i++) {
							UserRegistry userRegistry1 = normalByMobile.get(i);
							// 将uid注销
							closeUserByUid(userRegistry1.getUid());
						}

					} else {
						// 部分存在，保留真注册表中存在的。
						List<String> collect = usersByUids.stream().map(User::getUid).collect(Collectors.toList());
						for (String uid : uids) {
							if (!collect.contains(uid)) {
								// 将uid注销
								closeUserByUid(uid);
							}
						}
					}
				}
			}
		}
		log.info("[数据修复完成]");
	}

	private void closeUserByUid(String uid) {
		if (Objects.equals(switchConfig.getDataFixCloseSwitch(), 1)) {
			userRegistryDao.closeUserByUids(Collections.singletonList(uid));
		}
		log.info("[数据修复]：{}：注销成功", uid);
	}


	private List<User> getUsersByUids(List<String> uids) {
		List<User> result = new ArrayList<>();

		for (String uid : uids) {
			User oneByUid = userDao.findOneByUid(uid);
			if (oneByUid != null) {
				result.add(oneByUid);
			}
		}

		return result;
	}

}
