package cn.caijiajia.user.dao;

import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserRegistry;
import cn.caijiajia.user.domain.UserRegistryJxd;
import cn.caijiajia.user.mapper.UserRegistryMapper;
import cn.caijiajia.user.service.UserStatusSwitchService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 将用户状态为API_REPLACE转换成CHANGE_MOBILE
 * @author : zds
 * @date : 2025/3/20 21:30
 */
@Service
public class UserRegistryDaoWithStatusConvert {
	@Autowired
	private Configs configs;
	@Autowired
	private UserRegistryMapper userRegistryMapper;
	@Autowired
	private UserDao userDao;
	@Autowired
	private UserStatusSwitchService userStatusSwitchService;

	/**
	 * 根据主键查询
	 * @param id id
	 * @return return
	 */
	public UserRegistry selectByPrimaryKey(Long id) {
		UserRegistry userRegistry = userRegistryMapper.selectByPrimaryKey(id);
		userStatusConvert(userRegistry);
		return userRegistry;
	}

	/**
	 * 根据手机号查询
	 * @param mobile mobile
	 * @return return
	 */
	public List<UserRegistry> selectByMobile(String mobile) {
		List<UserRegistry> userRegistries = userRegistryMapper.selectByMobile(mobile);
		userStatusConvert(userRegistries);
		return userRegistries;
	}

	/**
	 * 根据手机号查询
	 * @param mobile mobile
	 * @return return
	 */
	public List<UserRegistry> selectByMobileOrderByUpdatedAt(String mobile) {
		List<UserRegistry> userRegistries = userRegistryMapper.selectByMobileOrderByUpdatedAt(mobile);
		userStatusConvert(userRegistries);
		return userRegistries;
	}

	/**
	 * 根据uid查询
	 * @param uid uid
	 * @return return
	 */
	public List<UserRegistry> selectByUid(String uid) {
		List<UserRegistry> userRegistries = userRegistryMapper.selectByUid(uid);
		userStatusConvert(userRegistries);
		return userRegistries;
	}

	/**
	 * 根据uid查询
	 * @param uid uid
	 * @return return
	 */
	public List<UserRegistry> selectAllByUid(String uid) {
		List<UserRegistry> userRegistries = userRegistryMapper.selectAllByUid(uid);
		userStatusConvert(userRegistries);
		return userRegistries;
	}

	/**
	 * 根据uid和mobile查询
	 * @param uid uid
	 * @param mobile mobile
	 * @return return
	 */
	public List<UserRegistry> queryAllByUidAndMobileOrderByCreatedAtDesc(String uid, String mobile) {
		List<UserRegistry> userRegistries = userRegistryMapper.queryAllByUidAndMobileOrderByCreatedAtDesc(uid, mobile);
		userStatusConvert(userRegistries);
		return userRegistries;
	}

	/**
	 * 根据uid和mobile查询
	 * @param uidCollection uidCollection
	 * @param mobileCollection mobileCollection
	 * @return return
	 */
	public List<UserRegistry> queryAllByUidInAndMobileIn(Collection<String> uidCollection, Collection<String> mobileCollection) {
		List<UserRegistry> userRegistries = userRegistryMapper.queryAllByUidInAndMobileIn(uidCollection, mobileCollection);
		userStatusConvert(userRegistries);
		return userRegistries;
	}

	/**
	 * 根据uid和mobile查询
	 * @param uidCollection uidCollection
	 * @param mobileCollection mobileCollection
	 * @return return
	 */
	public List<UserRegistry> queryAllByUidInAndMobileInV2(Collection<String> uidCollection, Collection<String> mobileCollection) {
		List<UserRegistry> userRegistries = userRegistryMapper.queryAllByUidInAndMobileIn(uidCollection, mobileCollection);
		if (userRegistries != null && !userRegistries.isEmpty()) {
			List<UserRegistry> blankStatusUsers = userRegistries.stream().filter(ur -> StringUtils.isBlank(ur.getStatus())).collect(Collectors.toList());
			if(!blankStatusUsers.isEmpty()){
				List<String> uids = blankStatusUsers.stream().map(UserRegistry::getUid).collect(Collectors.toList());
				List<User> listByUids = userDao.findListByUids(uids);
				Set<String> uidSet = listByUids.stream().map(User::getUid).collect(Collectors.toSet());
				for (UserRegistry blankStatusUser : blankStatusUsers) {
					if (!uidSet.contains(blankStatusUser.getUid())) {
						blankStatusUser.setStatus(Meta.Status.CREATED.name());
					}else{
						blankStatusUser.setStatus(Meta.Status.NORMAL.name());
					}
				}
			}
		}
		return userRegistries;
	}

	/**
	 * insertSelective
	 * @param record record
	 * @return return
	 */
	public int insertSelective(UserRegistry record){
		return userRegistryMapper.insertSelective(record);
	}

	/**
	 * updateStatusByUid
	 * @param updatedStatus updatedStatus
	 * @param uid uid
	 * @return int
	 */
	public int updateStatusByUid(String updatedStatus, String uid){
		return userRegistryMapper.updateStatusByUid(updatedStatus, uid);
	}

	/**
	 * updateMobileAndMobileMd5ByUid
	 * @param updatedMobile updatedMobile
	 * @param updatedMobileMd5 updatedMobileMd5
	 * @param uid uid
	 * @return int
	 */
	public int updateMobileAndMobileMd5ByUid(String updatedMobile,String updatedMobileMd5,String uid){
		return userRegistryMapper.updateMobileAndMobileMd5ByUid(updatedMobile, updatedMobileMd5, uid);
	}

	/**
	 * updateMobileAndMobileMd5AndStatusByUid
	 * @param updatedMobile updatedMobile
	 * @param updatedMobileMd5 updatedMobileMd5
	 * @param status status
	 * @param uid uid
	 * @return int
	 */
	public int updateMobileAndMobileMd5AndStatusByUid(String updatedMobile, String updatedMobileMd5, String status, String uid) {
		return userRegistryMapper.updateMobileAndMobileMd5AndStatusByUid(updatedMobile, updatedMobileMd5, status, uid);
	}


	/**
	 * deleteByUid
	 * @param uid uid
	 * @return int
	 */
	public int deleteByUid(String uid){
		return userRegistryMapper.deleteByUid(uid);
	}

	/**
	 * updateByPrimaryKey
	 * @param record record
	 * @return int
	 */
	public int updateByPrimaryKey(UserRegistry record){
		return userRegistryMapper.updateByPrimaryKey(record);
	}

	/**
	 * 极限贷状态转换
	 * @param userRegistryJxd userRegistryJxd
	 */
	public void userStatusConvertForJxd(UserRegistryJxd userRegistryJxd){
		if(userRegistryJxd != null){
			UserRegistry userRegistry = new UserRegistry();
			BeanUtils.copyProperties(userRegistryJxd, userRegistry);
			userStatusConvert(userRegistry);
			userRegistryJxd.setStatus(userRegistry.getStatus());
		}
	}

	/**
	 * 极限贷状态转换
	 * @param userRegistryJxds userRegistryJxds
	 */
	public void userStatusConvertForJxd(List<UserRegistryJxd> userRegistryJxds){
		if(userRegistryJxds != null && !userRegistryJxds.isEmpty()){
			// 转换成UserRegistry
			List<UserRegistry> userRegistryList = userRegistryJxds.stream().map(urj -> {
				UserRegistry userRegistry = new UserRegistry();
				BeanUtils.copyProperties(urj, userRegistry);
				return userRegistry;
			}).collect(Collectors.toList());
			// 设置UserRegistry的状态
			userStatusConvert(userRegistryList);
			Map<String, UserRegistry> uidToStatusMap = userRegistryList.stream().collect(Collectors.toMap(UserRegistry::getUid, e -> e));
			// 将状态设置回jxd
			for (UserRegistryJxd userRegistryJxd : userRegistryJxds) {
				userRegistryJxd.setStatus(uidToStatusMap.get(userRegistryJxd.getUid()).getStatus());
			}
		}
	}


	private void userStatusConvert(UserRegistry userRegistry) {
		if (Objects.equals(configs.getUserStatusConvert(), 1)) {
			if (userRegistry != null && Objects.equals(userRegistry.getStatus(), Meta.Status.API_REPLACE.name())) {
				userRegistry.setStatus(Meta.Status.CHANGE_MOBILE.name());
			}
		}
		// 测试点
		if (userStatusSwitchService.nullNoPasswordToNormalSwitch(userRegistry)) {
			if (userRegistry != null && StringUtils.isBlank(userRegistry.getStatus())) {
				// 老数据状态为空，那么需要去真注册表中查询一下，如果真注册表中存在，就是NORMAL，不存在就是CREATED
				User oneByUid = userDao.findOneByUid(userRegistry.getUid());
				if (oneByUid == null) {
					userRegistry.setStatus(Meta.Status.CREATED.name());
				}else{
					userRegistry.setStatus(Meta.Status.NORMAL.name());
				}
			}
		}else{
			// 回滚状态
		    if(userRegistry != null
					&& (Objects.equals(userRegistry.getStatus(),Meta.Status.CREATED.name()) || Objects.equals(userRegistry.getStatus(),Meta.Status.NORMAL.name()))){
				userRegistry.setStatus(null);
		    }

//			if(userRegistry != null && Objects.equals(userRegistry.getStatus(),Meta.Status.MOBILE_INVALID.name())){
//				userRegistry.setStatus(Meta.Status.CHANGE_MOBILE.name());
//			}

		}
	}

	private void userStatusConvert(List<UserRegistry> userRegistryList) {
		if (Objects.equals(configs.getUserStatusConvert(), 1)) {
			if (userRegistryList != null && !userRegistryList.isEmpty()) {
				for (UserRegistry userRegistry : userRegistryList) {
					if (userRegistry != null && Objects.equals(userRegistry.getStatus(), Meta.Status.API_REPLACE.name())) {
						userRegistry.setStatus(Meta.Status.CHANGE_MOBILE.name());
					}
				}
			}
		}
		// 测试点
		if (userStatusSwitchService.nullNoPasswordToNormalSwitch(userRegistryList)) {
			if (userRegistryList != null && !userRegistryList.isEmpty()) {
				List<UserRegistry> blankStatusUsers = userRegistryList.stream().filter(ur -> StringUtils.isBlank(ur.getStatus())).collect(Collectors.toList());
				if(!blankStatusUsers.isEmpty()){
					List<String> uids = blankStatusUsers.stream().map(UserRegistry::getUid).collect(Collectors.toList());
					List<User> listByUids = userDao.findListByUids(uids);
					Set<String> uidSet = listByUids.stream().map(User::getUid).collect(Collectors.toSet());
					for (UserRegistry blankStatusUser : blankStatusUsers) {
						if (!uidSet.contains(blankStatusUser.getUid())) {
							blankStatusUser.setStatus(Meta.Status.CREATED.name());
						}else{
							blankStatusUser.setStatus(Meta.Status.NORMAL.name());
						}
					}
				}
			}
		}else{
		    if(userRegistryList != null && !userRegistryList.isEmpty()){
				for (UserRegistry userRegistry : userRegistryList) {
					// 回滚状态
					if(userRegistry != null
							&& (Objects.equals(userRegistry.getStatus(),Meta.Status.CREATED.name()) || Objects.equals(userRegistry.getStatus(),Meta.Status.NORMAL.name()))){
						userRegistry.setStatus(null);
					}
//					if(userRegistry != null && Objects.equals(userRegistry.getStatus(),Meta.Status.MOBILE_INVALID.name())){
//						userRegistry.setStatus(Meta.Status.CHANGE_MOBILE.name());
//					}
				}
		    }
		}
	}
}
