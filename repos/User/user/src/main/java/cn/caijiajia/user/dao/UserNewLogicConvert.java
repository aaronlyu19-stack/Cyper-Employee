package cn.caijiajia.user.dao;

import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.constants.UserAttrTypeEnum;
import cn.caijiajia.user.constants.UserEventEnum;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserChangeLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * UserSuffixNewLogicDao
 * @author : zds
 * @date : 2025/5/7 17:58
 */
@Service
@Slf4j
public class UserNewLogicConvert {

	@Autowired
	private UserChangeLogDao userChangeLogDao;

	@Autowired
	private SwitchConfig switchConfig;


	/**
	 * where u.mobile = #{mobile} and u.status is null
	 *
	 * where u.mobile = #{mobile} and u.status is null
	 * @param mobile mobile
	 * @param users 新逻辑数据
	 * @return uid
	 */
	public User findByMobileAndStatusIsNull(String mobile, List<User> users) {
		if (users.size() > 1) {
			log.info("mobile去除唯一键空跑失败：findByMobileAndStatusIsNull : 查询到的结果大于1：mobile:{},{}", mobile, users);
		}
		return users.isEmpty() ? null : users.get(0);
	}

	/**
	 * where u.mobile = #{mobile}
	 *
	 * where u.mobile = #{mobile}
	 * @param mobile mobile
	 * @param users 新逻辑数据
	 * @return uid
	 */
	// 测试点
	public User findByMobile(String mobile, List<User> users) {

		List<User> closedAndNormalUser = users.stream().filter(u ->
				u.getStatus() == Meta.Status.CLOSED
						|| u.getStatus() == null
						|| u.getStatus() == Meta.Status.NO_PASSWORD
						|| u.getStatus() == Meta.Status.NORMAL
		).collect(Collectors.toList());

		if (closedAndNormalUser.size() == 1 && closedAndNormalUser.get(0).getMobile().endsWith("_1")) {
			// 对于老数据，如果只有一条_1的数据，那么直接返回空。
			return null;
		}

		if (Objects.equals(switchConfig.getReRegisterWithoutOldUidSwitch(), 1)) {
			// 备选方案，理论上不让走这里
			List<User> closedUser1 = closedAndNormalUser.stream().filter(u -> u.getStatus() == Meta.Status.CLOSED).collect(Collectors.toList());
			if (closedAndNormalUser.size() == closedUser1.size() && !closedAndNormalUser.isEmpty()) {
				// 无正常状态，判断是否重新注册过
				List<User> collect = closedUser1.stream().sorted((o1, o2) -> o2.getUpdatedAt().compareTo(o1.getUpdatedAt())).collect(Collectors.toList());
				User user = collect.get(0);
				List<UserChangeLog> registerEvent = userChangeLogDao.findByTypeNewValueEventCreateAtGreater(UserAttrTypeEnum.mobile.name(), mobile, UserEventEnum.registerEvent.name(), user.getCreatedAt());
				// 排除掉自己
				registerEvent = registerEvent.stream().filter(ucl -> !Objects.equals(ucl.getUid(), user.getUid())).collect(Collectors.toList());
				if (CollectionUtils.isNotEmpty(registerEvent)) {
					// 说明手机号被重新注册过
					log.info("[注销后重新注册不返回老uid兼容逻辑]，mobile:{}", mobile);
					return null;
				}
			}
		}

		List<User> normalUser = users.stream().filter(user -> user.getStatus() == null || user.getStatus() == Meta.Status.NO_PASSWORD || user.getStatus() == Meta.Status.NORMAL).collect(Collectors.toList());
		if (normalUser.size() > 1) {
			log.info("mobile去除唯一键空跑失败：findByMobile : 查询到的结果大于1：mobile:{}, {}", mobile, users);
		}
		if (!normalUser.isEmpty()) {
			return normalUser.get(0);
		}
		List<User> closedUser = users.stream().filter(user -> user.getStatus() == Meta.Status.CLOSED).sorted((o1, o2) -> o2.getUpdatedAt().compareTo(o1.getUpdatedAt())).collect(Collectors.toList());

		if (!closedUser.isEmpty()) {
			return closedUser.get(0);
		}

		return null;
	}

	/**
	 * where mobile in(#{mobile}, concat(#{mobile}, '_1')) AND status='CLOSED'
	 *
	 * where mobile like concat(#{mobile,jdbcType=VARCHAR},'%') AND status = 'CLOSED'
	 * @param mobile mobile
	 * @param users 新逻辑数据
	 * @return uid
	 */
	public List<User> findByMobileAndStatusClosed(String mobile, List<User> users) {
		return users;
	}

	/**
	 * where mobile like concat(#{likeMobile,jdbcType=VARCHAR},'%')
	 *
	 * where mobile like concat(#{mobile,jdbcType=VARCHAR},'%')
	 * @param mobile mobile
	 * @param users 新逻辑数据
	 * @return uid
	 */
	public List<User> findByMobileLike(String mobile, List<User> users) {
		return users;
	}
}
