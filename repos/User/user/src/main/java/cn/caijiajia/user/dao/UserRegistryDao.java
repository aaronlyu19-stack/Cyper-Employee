package cn.caijiajia.user.dao;

import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.domain.UserRegistry;
import cn.caijiajia.user.domain.UserRegistryJxd;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户注册dao
 * @author : zds
 * @date : 2024/6/20 10:05
 */
@Service
@Slf4j
public class UserRegistryDao {
	public static final String CLOSED_ACCOUNT_STATUS = "CLOSED";
	public static final String CHANGE_MOBILE = "CHANGE_MOBILE";
	public static final String API_REPLACE = "API_REPLACE";

	@Autowired
	private UserRegistryDaoWithStatusConvert userRegistryDaoWithStatusConvert;

	@Autowired
	private SwitchConfig switchConfig;

	/**
	 * 根据手机号查询一个正常状态的用户信息。
	 * @param mobile 手机号
	 * @return 用户
	 */
	public UserRegistry getOneNormalByMobile(String mobile) {
		List<UserRegistry> userRegistries = getNormalByMobile(mobile);
		if (userRegistries.isEmpty()) {
			return null;
		}
		// 极端异常存在多条（一般不存在），取创建时间最新的一条。
		userRegistries.sort((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()));
		return userRegistries.get(0);

	}

	/**
	 * 根据手机号查询正常状态的用户信息。
	 * @param mobile 手机号
	 * @return 用户列表
	 */
	public List<UserRegistry> getNormalByMobile(String mobile) {
		// 测试点
		List<UserRegistry> userRegistries = userRegistryDaoWithStatusConvert.selectByMobile(mobile);
		if (Objects.equals(switchConfig.getUserCompatibilityStateSwitch(), 1)) {
			log.info("getNormalByMobile走新逻辑");
			userRegistries = userRegistries.stream().filter(ur -> (
					ur.getStatus() == null
							|| Meta.Status.NO_PASSWORD.name().equals(ur.getStatus())
							|| Meta.Status.CREATED.name().equals(ur.getStatus())
							|| Meta.Status.NORMAL.name().equals(ur.getStatus()))).collect(Collectors.toList());
		}else{
			log.info("getNormalByMobile走老逻辑");
			userRegistries.removeIf(userRegistry -> CLOSED_ACCOUNT_STATUS.equals(userRegistry.getStatus()) || CHANGE_MOBILE.equals(userRegistry.getStatus()));
		}

		return userRegistries;
	}


	/**
	 * 根据uid获取用户信息
	 * @param uid uid
	 * @return 用户信息
	 */
	public UserRegistry getOneByUid(String uid) {
		List<UserRegistry> userRegistries = userRegistryDaoWithStatusConvert.selectByUid(uid);
		if (userRegistries.isEmpty()) {
			return null;
		} else {
			return userRegistries.get(0);
		}
	}

	/**
	 * 保存一条用户信息
	 * @param userRegistry 用户信息
	 */
	public void saveUserRegistry(UserRegistry userRegistry) {
		userRegistryDaoWithStatusConvert.insertSelective(userRegistry);
	}


	/**
	 * 根据uid注销用户
	 * @param uids uidList
	 */
	public void closeUserByUids(Collection<String> uids) {
		for (String uid : uids) {
			userRegistryDaoWithStatusConvert.updateStatusByUid(CLOSED_ACCOUNT_STATUS, uid);
		}
	}

	/**
	 * 根据uid将用户状态改成CHANGE_MOBILE
	 * @param uids uidList
	 */
	public void changeMobileByUids(Collection<String> uids) {
		for (String uid : uids) {
			userRegistryDaoWithStatusConvert.updateStatusByUid(CHANGE_MOBILE, uid);
		}
	}

	/**
	 * 根据uid将用户状态改成API_REPLACE
	 * @param uids uidList
	 */
	public void apiReplaceByUids(Collection<String> uids) {
		for (String uid : uids) {
			userRegistryDaoWithStatusConvert.updateStatusByUid(API_REPLACE, uid);
		}
	}

	/**
	 * updateStatusByUid
	 * @param updatedStatus updatedStatus
	 * @param uid uid
	 * @return int
	 */
	public int updateStatusByUid(String updatedStatus, String uid){
		return userRegistryDaoWithStatusConvert.updateStatusByUid(updatedStatus, uid);
	}

	/**
	 * 更新手机号
	 * @param uid uid
	 * @param mobile 新手机号
	 */
	public void updateMobileByUid(String uid, String mobile) {
		userRegistryDaoWithStatusConvert.updateMobileAndMobileMd5ByUid(mobile, DigestUtils.md5Hex(mobile), uid);
	}

	/**
	 * 更新手机号和状态
	 * @param uid uid
	 * @param mobile 新手机号
	 * @param status status
	 */
	public void updateMobileAndStatusByUid(String uid, String mobile,String status){
		userRegistryDaoWithStatusConvert.updateMobileAndMobileMd5AndStatusByUid(mobile, DigestUtils.md5Hex(mobile), status, uid);
	}


	/**
	 * 根据uid获取所有用户信息
	 * @param uid uid
	 * @return 用户列表
	 */
	public List<UserRegistry> getAllByUid(String uid) {
		return userRegistryDaoWithStatusConvert.selectAllByUid(uid);
	}

	/**
	 * 根据uid删除用户信息
	 * @param uid uid
	 */
	public void deleteByUid(String uid) {
		userRegistryDaoWithStatusConvert.deleteByUid(uid);
	}

	/**
	 * 根据id查询假注册数据
	 * @param id id
	 * @return 假注册数据
	 */
	public UserRegistry selectByPrimaryKey(Long id){
		return userRegistryDaoWithStatusConvert.selectByPrimaryKey(id);
	}

	/**
	 * 根据uid和mobile查询
	 * @param uid uid
	 * @param mobile mobile
	 * @return return
	 */
	public List<UserRegistry> queryAllByUidAndMobileOrderByCreatedAtDesc(String uid, String mobile) {
		return userRegistryDaoWithStatusConvert.queryAllByUidAndMobileOrderByCreatedAtDesc(uid, mobile);
	}
	/**
	 * 根据uid和mobile查询
	 * @param uidCollection uidCollection
	 * @param mobileCollection mobileCollection
	 * @return return
	 */
	public List<UserRegistry> queryAllByUidInAndMobileIn(Collection<String> uidCollection, Collection<String> mobileCollection) {
		return userRegistryDaoWithStatusConvert.queryAllByUidInAndMobileIn(uidCollection, mobileCollection);
	}

	/**
	 * 根据uid和mobile查询
	 * @param uidCollection uidCollection
	 * @param mobileCollection mobileCollection
	 * @return return
	 */
	public List<UserRegistry> queryAllByUidInAndMobileInV2(Collection<String> uidCollection, Collection<String> mobileCollection) {
		return userRegistryDaoWithStatusConvert.queryAllByUidInAndMobileInV2(uidCollection, mobileCollection);
	}


	/**
	 * 根据手机号查询
	 * @param mobile mobile
	 * @return return
	 */
	public List<UserRegistry> selectByMobileOrderByUpdatedAt(String mobile) {
		return userRegistryDaoWithStatusConvert.selectByMobileOrderByUpdatedAt(mobile);
	}

	/**
	 * updateByPrimaryKey
	 * @param record record
	 * @return int
	 */
	public int updateByPrimaryKey(UserRegistry record){
		return userRegistryDaoWithStatusConvert.updateByPrimaryKey(record);
	}


	/**
	 * 极限贷状态转换
	 * @param userRegistryJxd userRegistryJxd
	 */
	public void userStatusConvertForJxd(UserRegistryJxd userRegistryJxd){
		userRegistryDaoWithStatusConvert.userStatusConvertForJxd(userRegistryJxd);
	}

	/**
	 * 极限贷状态转换
	 * @param userRegistryJxds userRegistryJxds
	 */
	public void userStatusConvertForJxd(List<UserRegistryJxd> userRegistryJxds){
		userRegistryDaoWithStatusConvert.userStatusConvertForJxd(userRegistryJxds);
	}

}
