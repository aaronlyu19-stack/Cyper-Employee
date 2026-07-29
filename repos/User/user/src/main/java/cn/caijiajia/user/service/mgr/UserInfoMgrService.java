package cn.caijiajia.user.service.mgr;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.*;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.constants.BindStatusEnum;
import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.dao.UserChangeLogDao;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.dao.UserRegistryDao;
import cn.caijiajia.user.domain.*;
import cn.caijiajia.user.mapper.*;
import cn.caijiajia.user.utils.MobileUtil;
import cn.caijiajia.user.utils.StatusAvailableUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户中心查询平台service
 */
@Service
public class UserInfoMgrService {
	@Autowired
	private UserChangeLogDao userChangeLogDao;
	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;
	@Autowired
	private ThirdPartyPlatformInfoMapper thirdPartyPlatformInfoMapper;
	@Autowired
	private ThirdPartyPlatformUserFollowMapper thirdPartyPlatformUserFollowMapper;
	@Autowired
	private UserDao userDao;
	@Autowired
	private UserRegistryDao userRegistryDao;
	@Autowired
	private UserDeletedBackupMapper userDeletedBackupMapper;
	@Autowired
	private UserLoginRecordMapper userLoginRecordMapper;
	@Autowired
	private LongSessionMapper longSessionMapper;
	@Autowired
	private SessionMapper sessionMapper;
	@Autowired
	private Configs configs;


	/**
	 * 根据openid查询历史上或当前绑定过的uid
	 *
	 * @param openid openid
	 * @return 历史上或当前绑定过的uid
	 */
	public List<String> queryOpenIdAssociatedUids(String openid) {
		// 从change_log表中查询绑定过这个openid的历史用户
		//List<UserChangeLog> bindOpenid = userChangeLogDao.findByTypeNewValue("openid", openid);

		// 从绑定表中查询当前绑定或解绑的用户
		UserBindThirdPartyPlatformUserExample example = new UserBindThirdPartyPlatformUserExample();
		example.createCriteria().andOpenIdEqualTo(openid).andBindStatusEqualTo(BindStatusEnum.BIND.name());
		List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(example);

		//List<String> collect = bindOpenid.stream().map(UserChangeLog::getUid).collect(Collectors.toList());
		List<String> collect1 = userBindThirdPartyPlatformUsers.stream().map(UserBindThirdPartyPlatformUser::getUid).collect(Collectors.toList());

		// 汇总
		//collect.addAll(collect1);
		//return collect;
		return collect1;
	}

	/**
	 * 根据unionid查询历史上或当前绑定过的uid
	 *
	 * @param unionid unionid
	 * @return 历史上或当前绑定过的uid
	 */
	public List<String> queryUnionIdAssociatedUids(String unionid) {
		// 先根据unionid，查询所有的openid
		ThirdPartyPlatformInfoExample thirdPartyPlatformInfoExample = new ThirdPartyPlatformInfoExample();
		thirdPartyPlatformInfoExample.createCriteria().andUnionIdEqualTo(unionid);
		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(thirdPartyPlatformInfoExample);

		List<String> result = new ArrayList<>();

		List<String> openids = thirdPartyPlatformInfos.stream().map(ThirdPartyPlatformInfo::getOpenId).distinct().collect(Collectors.toList());
		for (String openid : openids) {
			// 根据openid查询所有关联的用户
			result.addAll(queryOpenIdAssociatedUids(openid));
		}
		result = result.stream().distinct().collect(Collectors.toList());
		return result;
	}

	/**
	 * 根据uid列表，查询用户列表信息。
	 *
	 * @param uids uids
	 * @return 用户信息
	 */
	public List<UserInfoResp> queryUserListInfoByUids(List<String> uids) {
		List<User> listByUids = userDao.findListByUidsV2(uids);
		Map<String, List<User>> userGroupByUid = listByUids.stream().collect(Collectors.groupingBy(User::getUid));

		List<UserRegistry> userRegistries = userRegistryDao.queryAllByUidInAndMobileInV2(uids, null);
		Map<String, List<UserRegistry>> userRegistryGroupByUid = userRegistries.stream().collect(Collectors.groupingBy(UserRegistry::getUid));

		// 合并uid
		List<String> collect = listByUids.stream().map(User::getUid).collect(Collectors.toList());
		collect.addAll(userRegistries.stream().map(UserRegistry::getUid).collect(Collectors.toList()));

		// 去重
		List<String> uids2 = collect.stream().distinct().collect(Collectors.toList());
		return uids2.stream().map(uid -> {
			UserInfoResp userInfoResp = new UserInfoResp();
			userInfoResp.setUid(uid);
			List<User> users = userGroupByUid.get(uid);
			List<UserRegistry> userRegistries1 = userRegistryGroupByUid.get(uid);
			// 手机号
			String mobile = null;
			// 状态
			String status = null;
			if (CollectionUtils.isNotEmpty(users)) {
				mobile = users.get(0).getMobile();
				status = users.get(0).getStatus() == null ? Meta.Status.NORMAL.name() : users.get(0).getStatus().name();
			} else {
				if (CollectionUtils.isNotEmpty(userRegistries1)) {
					mobile = userRegistries1.get(0).getMobile();
					status = userRegistries1.get(0).getStatus() == null ? Meta.Status.CREATED.name() : userRegistries1.get(0).getStatus();
				}
			}
			userInfoResp.setMobile(MobileUtil.mobileRemoveSuffix(mobile));
			userInfoResp.setStatus(status);

			userInfoResp.setLeaveMobileTime(CollectionUtils.isEmpty(userRegistries1) ? null : userRegistries1.get(0).getCreatedAt());
			userInfoResp.setRegisterTime(CollectionUtils.isEmpty(users) ? null : users.get(0).getCreatedAt());
			return userInfoResp;
		}).collect(Collectors.toList());
	}


	/**
	 * 根据UID查询用户明细
	 *
	 * @param uid 用户ID
	 * @return UserDetailResp 用户详情响应结果
	 */
	public UserDetailInfo getUserDetail(String uid) {
		// 先查一下用户是否已经删除。
		List<UserDeletedBackup> userDeletedBackups = userDeletedBackupMapper.selectByUid(uid);
		if (CollectionUtils.isNotEmpty(userDeletedBackups)) {
			throw new CjjClientException(ErrorCodes.ERR_CODE_6077, "根据《个保法》要求，此用户通过客服进线已物理删除用户信息。", "根据《个保法》要求，此用户通过客服进线已物理删除用户信息。");
		}
		List<UserInfoResp> userInfoResps = queryUserListInfoByUids(Collections.singletonList(uid));
		if (userInfoResps.isEmpty()) {
			return null;
		}
		UserDetailInfo result = new UserDetailInfo();
		UserInfoResp userInfoResp = userInfoResps.get(0);
		BeanUtils.copyProperties(userInfoResp,result);
		result.setMobile(MobileUtil.mobileRemoveSuffix(result.getMobile()));
		if (Objects.equals(userInfoResp.getStatus(), Meta.Status.CLOSED.name())) {
			// 注销时间。
			User userBasic = userDao.getUserBasic(uid);
			if (userBasic != null) {
				result.setCancelTime(userBasic.getUpdatedAt());
			}
		}

		// 首次登录时间、首次登录APP、首次登录设备。
		UserLoginRecord firstLoginByUid = userLoginRecordMapper.getFirstLoginByUid(uid);
		if (firstLoginByUid != null) {
			result.setFirstLoginTime(firstLoginByUid.getCreatedAt());
			result.setFirstLoginApp(firstLoginByUid.getAppName());
			result.setFirstLoginDevice(firstLoginByUid.getCjjId());
		}

		// 会话更新时间。
		List<LongSession> longSessions = longSessionMapper.selectByUid(uid);
		if (CollectionUtils.isNotEmpty(longSessions)) {
			longSessions.sort((o1, o2) -> o2.getUpdatedAt().compareTo(o1.getUpdatedAt()));
			LongSession longSession = longSessions.get(0);
			result.setSessionUpdateTime(longSession.getUpdatedAt());
		}
		return result;
	}


	/**
	 * 根据uid获取用户信息
	 * @param uid uid
	 * @return 用户信息
	 */
	public UserVo getUserInfoByUid(String uid){
		List<User> listByUids = userDao.findListByUidsV2(Collections.singletonList(uid));
		if (CollectionUtils.isEmpty(listByUids)) {
			return null;
		}else{
			UserVo userVo = new UserVo();
			BeanUtils.copyProperties(listByUids.get(0), userVo);
			userVo.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(userVo.getStatus()));
			userVo.setMobile(MobileUtil.mobileRemoveSuffix(userVo.getMobile()));
			return userVo;
		}
	}


	/**
	 * 检查用户是否已被删除
	 *
	 * @param uid 用户ID
	 * @return boolean 用户是否已被删除
	 */
	public boolean isUserDeleted(String uid) {
		List<UserDeletedBackup> userDeletedBackups = userDeletedBackupMapper.selectByUid(uid);
		return CollectionUtils.isNotEmpty(userDeletedBackups);
	}

	/**
	 * 根据uid获取各个渠道的首登记录
	 * @param uid uid
	 * @return List<UserLoginRecord>
	 */
	public List<UserLoginRecordResp> firstLoginByChannel(String uid){
		List<UserLoginRecord> userLoginRecords = userLoginRecordMapper.firstLoginByChannel(uid);
		return userLoginRecords.stream().map(ulr -> {
			UserLoginRecordResp userLoginRecordResp = new UserLoginRecordResp();
			BeanUtils.copyProperties(ulr, userLoginRecordResp);
			userLoginRecordResp.setLoginAt(ulr.getCreatedAt());
			return userLoginRecordResp;
		}).collect(Collectors.toList());
	}

	/**
	 * 根据uid获取最新的登录记录
	 * @param uid uid
	 * @return 最新的登录记录
	 */
	public UserLoginRecordResp lastLoginRecord(String uid){
		UserLoginRecord userLoginRecord = userLoginRecordMapper.lastLoginRecord(uid);
		if (userLoginRecord == null) {
			return null;
		}
		UserLoginRecordResp resp = new UserLoginRecordResp();
		BeanUtils.copyProperties(userLoginRecord, resp);
		resp.setLoginAt(userLoginRecord.getCreatedAt());
		return resp;
	}

	/**
	 * 根据uid查询session列表
	 * @param uid uid
	 * @return SessionInfoResp
	 */
	public List<SessionInfoResp> queryUserSessionList(String uid) {
		List<Session> sessionByUid = sessionMapper.findSessionByUid(uid);
		List<LongSession> longSessions = longSessionMapper.selectByUid(uid);
		// 根据app分组
		Map<String, List<Session>> shortSessionAppNameGroup = sessionByUid.stream().collect(Collectors.groupingBy(Session::getAppName));
		Map<String, List<LongSession>> longSessionAppNameGroup = longSessions.stream().collect(Collectors.groupingBy(LongSession::getAppName));
		// 获取所有的app类型
		Set<String> appNameSet = new HashSet<>(shortSessionAppNameGroup.keySet());
		appNameSet.addAll(longSessionAppNameGroup.keySet());

		return appNameSet.stream().map(s -> {
			SessionInfoResp resp = new SessionInfoResp();
			Session session = shortSessionAppNameGroup.get(s) == null ? null : shortSessionAppNameGroup.get(s).get(0);
			LongSession longSession = longSessionAppNameGroup.get(s) == null ? null : longSessionAppNameGroup.get(s).get(0);

			resp.setAppName(s);
			resp.setDeviceId(session == null ? (longSession == null ? null : longSession.getDeviceId()) : session.getDeviceId());
			resp.setLongSessionLastRefreshTime(longSession == null ? null : longSession.getUpdatedAt());
			resp.setLongSessionExpireTime(longSession == null ? null : DateUtils.addMinutes(longSession.getUpdatedAt(), configs.getLongSessionTimeout()));
			resp.setIsLongSessionExpired(longSession == null || new Date().after(DateUtils.addMinutes(longSession.getUpdatedAt(), configs.getLongSessionTimeout())));

			resp.setShortSessionLastRefreshTime(session == null ? null : session.getUpdatedAt());
			resp.setShortSessionExpireTime(session == null ? null : DateUtils.addMinutes(session.getUpdatedAt(), configs.getShortSessionTimeout()));
			resp.setIsShortSessionExpired(session == null || new Date().after(DateUtils.addMinutes(session.getUpdatedAt(), configs.getShortSessionTimeout())));
			return resp;
		}).collect(Collectors.toList());
	}

	/**
	 * 根据uid查询用户微信绑定信息。
	 * @param uid uid
	 * @param appType app类型。
	 * @return 微信绑定信息。
	 */
	public List<WxBindInfo> queryWxBindInfoByUid(String uid, String appType) {
		UserBindThirdPartyPlatformUserExample example = new UserBindThirdPartyPlatformUserExample();
		example.createCriteria().andUidEqualTo(uid).andAppTypeEqualTo(appType).andBindStatusEqualTo(BindStatusEnum.BIND.name());
		List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(example);
		if (CollectionUtils.isEmpty(userBindThirdPartyPlatformUsers)) {
			return new ArrayList<>();
		}
		List<String> openidLists = userBindThirdPartyPlatformUsers.stream().map(UserBindThirdPartyPlatformUser::getOpenId).collect(Collectors.toList());
		Map<String, List<UserBindThirdPartyPlatformUser>> groupByOpenId = userBindThirdPartyPlatformUsers.stream().collect(Collectors.groupingBy(UserBindThirdPartyPlatformUser::getOpenId));

		ThirdPartyPlatformInfoExample thirdPartyPlatformInfoExample = new ThirdPartyPlatformInfoExample();
		thirdPartyPlatformInfoExample.createCriteria().andOpenIdIn(openidLists);
		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(thirdPartyPlatformInfoExample);
		if (CollectionUtils.isEmpty(thirdPartyPlatformInfos)) {
			return new ArrayList<>();
		}
		List<WxBindInfo> wxBindInfoList = thirdPartyPlatformInfos.stream().map(tppi -> {
			WxBindInfo wxBindInfo = new WxBindInfo();
			BeanUtils.copyProperties(tppi, wxBindInfo);
			List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers1 = groupByOpenId.get(tppi.getOpenId());
			if (userBindThirdPartyPlatformUsers1 != null) {
				UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = userBindThirdPartyPlatformUsers1.get(0);
				wxBindInfo.setBindTime(userBindThirdPartyPlatformUser.getBindAt());
			}
			return wxBindInfo;
		}).collect(Collectors.toList());

		if (Objects.equals(appType, ThirdPartyPlatformAppTypeEnum.GZH.name())) {
			ThirdPartyPlatformUserFollowExample thirdPartyPlatformUserFollowExample = new ThirdPartyPlatformUserFollowExample();
			thirdPartyPlatformUserFollowExample.createCriteria().andOpenIdIn(openidLists);
			List<ThirdPartyPlatformUserFollow> thirdPartyPlatformUserFollows = thirdPartyPlatformUserFollowMapper.selectByExample(thirdPartyPlatformUserFollowExample);
			Map<String, List<ThirdPartyPlatformUserFollow>> followInfoGroupByOpenId = thirdPartyPlatformUserFollows.stream().collect(Collectors.groupingBy(ThirdPartyPlatformUserFollow::getOpenId));
			for (WxBindInfo wxBindInfo : wxBindInfoList) {
				List<ThirdPartyPlatformUserFollow> thirdPartyPlatformUserFollows1 = followInfoGroupByOpenId.get(wxBindInfo.getOpenId());
				if (thirdPartyPlatformUserFollows1 != null) {
					wxBindInfo.setSubscribe(thirdPartyPlatformUserFollows1.get(0).getFollowStatus());
					wxBindInfo.setSubscribeTime(thirdPartyPlatformUserFollows1.get(0).getFirstFollowAt());
				} else {
					wxBindInfo.setSubscribe("UNFOLLOWED");
				}
			}
		}
		return wxBindInfoList;
	}

}
