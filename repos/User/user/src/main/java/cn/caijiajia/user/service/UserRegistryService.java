package cn.caijiajia.user.service;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.req.BatchQueryUserRegistryReq;
import cn.caijiajia.user.common.req.QueryUserRegistryReq;
import cn.caijiajia.user.common.req.TraceBo;
import cn.caijiajia.user.common.resp.UserRegistryInfoResp;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.dao.UserRegistryDao;
import cn.caijiajia.user.domain.UserChannel;
import cn.caijiajia.user.domain.UserDeletedBackup;
import cn.caijiajia.user.domain.UserFirstLoginRecord;
import cn.caijiajia.user.domain.UserRegistry;
import cn.caijiajia.user.domain.UserRegistryJxd;
import cn.caijiajia.user.event.RegisterEvent;
import cn.caijiajia.user.mapper.UserChannelMapper;
import cn.caijiajia.user.mapper.UserDeletedBackupMapper;
import cn.caijiajia.user.mapper.UserFirstLoginRecordMapper;
import cn.caijiajia.user.mapper.UserRegistryJxdMapper;
import cn.caijiajia.user.utils.StatusAvailableUtil;
import cn.caijiajia.user.utils.StringConvertUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户全量注册相关service（从personas迁过来的）
 * @author : zds
 * @date : 2024/6/19 20:17
 */
@Service
@Slf4j
public class UserRegistryService {

	@Autowired
	private UserRegistryDao userRegistryDao;

	@Autowired
	private UserDeletedBackupMapper userDeletedBackupMapper;

	@Autowired
	private DistributedLock distributedLock;

	@Autowired
	private UserRegistryJxdMapper userRegistryJxdMapper;

	@Autowired
	private TrackingProducer trackingProducer;

	@Autowired
	private SwitchConfig switchConfig;

	@Autowired
	private UserStatusSwitchService userStatusSwitchService;

	@Autowired
	private Configs configs;

	@Autowired
	private UserFirstLoginRecordMapper userFirstLoginRecordMapper;

	@Autowired
	private UserChannelMapper userChannelMapper;

	private static final String USER_REGISTRY = "user_registry";
	public static final String CLOSED_ACCOUNT_STATUS = "CLOSED";
	public static final String CHANGE_MOBILE = "CHANGE_MOBILE";



	/**
	 * 根据uid获取用户注册信息
	 * @param uid uid
	 * @return 用户注册信息
	 */
	public UserRegistryResp getUserRegistry(String uid) {
		if(uid.startsWith("jxd")){
			List<UserRegistryJxd> userRegistryJxds = userRegistryJxdMapper.selectByUid(uid);
			if(userRegistryJxds.isEmpty()){
			    return null;
			}else{
				// 测试点
				UserRegistryJxd userRegistryJxd = userRegistryJxds.get(0);
				userRegistryDao.userStatusConvertForJxd(userRegistryJxd);
				UserRegistryResp resp = new UserRegistryResp();
				resp.setMobile(userRegistryJxd.getMobile());
				resp.setUid(userRegistryJxd.getUid());
				resp.setMobileMd5(DigestUtils.md5Hex(userRegistryJxd.getMobile()));
				resp.setStatus(userRegistryJxd.getStatus());
				resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(userRegistryJxd.getStatus()));
				resp.setCreatedAt(userRegistryJxd.getCreatedAt());
				resp.setUpdatedAt(userRegistryJxd.getUpdatedAt());
				return resp;
			}
		}else{
			UserRegistry oneByUid = userRegistryDao.getOneByUid(uid);
			if (oneByUid == null) {
				return null;
			}
			UserRegistryResp userRegistryResp = new UserRegistryResp();
			BeanUtils.copyProperties(oneByUid, userRegistryResp);
			userRegistryResp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(userRegistryResp.getStatus()));
			return userRegistryResp;
		}
	}


	/**
	 * 根据手机号获取用户注册信息
	 * @param mobile uid
	 * @return 用户注册信息
	 */
	public UserRegistryResp getUserRegistryByMobile(String mobile) {
		UserRegistry oneNormalByMobile = userRegistryDao.getOneNormalByMobile(mobile);
		if (oneNormalByMobile == null) {
			return null;
		}
		UserRegistryResp userRegistryResp = new UserRegistryResp();
		BeanUtils.copyProperties(oneNormalByMobile, userRegistryResp);
		userRegistryResp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(userRegistryResp.getStatus()));
		return userRegistryResp;
	}

	/**
	 * 根据uid、手机号查询用户信息
	 * @param queryUserRegistryReq 请求体
	 * @return 用户注册信息
	 */
	public UserRegistryResp queryUserRegistry(QueryUserRegistryReq queryUserRegistryReq) {
		if (StringUtils.isBlank(queryUserRegistryReq.getUid()) && StringUtils.isBlank(queryUserRegistryReq.getMobile())) {
			log.warn("queryUserRegistry 查询条件为空！");
			return null;
		}
		// 查jxd
		if(StringUtils.isNotBlank(queryUserRegistryReq.getUid()) && queryUserRegistryReq.getUid().startsWith("jxd")){
			// 测试点
			List<UserRegistryJxd> userRegistryJxds = userRegistryJxdMapper.selectByUidAndMobile(queryUserRegistryReq.getUid(), queryUserRegistryReq.getMobile());
			userRegistryDao.userStatusConvertForJxd(userRegistryJxds);

			if (!queryUserRegistryReq.isQueryAllStatus()) {
				// 测试点
				if (Objects.equals(switchConfig.getUserCompatibilityStateSwitch(), 1)) {
					log.info("queryUserRegistry走jxd新逻辑");
					userRegistryJxds = userRegistryJxds.stream().filter(ur -> (
							ur.getStatus() == null
									|| Meta.Status.NO_PASSWORD.name().equals(ur.getStatus())
									|| Meta.Status.CREATED.name().equals(ur.getStatus())
									|| Meta.Status.NORMAL.name().equals(ur.getStatus()))).collect(Collectors.toList());
				}else{
					log.info("queryUserRegistry走jxd老逻辑");
					userRegistryJxds.removeIf(user -> CLOSED_ACCOUNT_STATUS.equals(user.getStatus())
							|| CHANGE_MOBILE.equals(user.getStatus()));
				}
			}

			if(userRegistryJxds.isEmpty()){
				return null;
			}
			UserRegistryJxd userRegistryJxd = userRegistryJxds.get(0);
			UserRegistryResp resp = new UserRegistryResp();
			resp.setMobile(userRegistryJxd.getMobile());
			resp.setUid(userRegistryJxd.getUid());
			resp.setMobileMd5(DigestUtils.md5Hex(userRegistryJxd.getMobile()));
			resp.setStatus(userRegistryJxd.getStatus());
			resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(userRegistryJxd.getStatus()));
			resp.setCreatedAt(userRegistryJxd.getCreatedAt());
			resp.setUpdatedAt(userRegistryJxd.getUpdatedAt());
			return resp;
		}else{
			List<UserRegistry> userRegistries = userRegistryDao.queryAllByUidAndMobileOrderByCreatedAtDesc(queryUserRegistryReq.getUid(), queryUserRegistryReq.getMobile());
			if (!queryUserRegistryReq.isQueryAllStatus()) {
				// 测试点
				if (Objects.equals(switchConfig.getUserCompatibilityStateSwitch(), 1)) {
					log.info("queryUserRegistry走新逻辑");
					userRegistries = userRegistries.stream().filter(ur -> (
							ur.getStatus() == null
									|| Meta.Status.NO_PASSWORD.name().equals(ur.getStatus())
									|| Meta.Status.CREATED.name().equals(ur.getStatus())
									|| Meta.Status.NORMAL.name().equals(ur.getStatus()))).collect(Collectors.toList());
				}else{
					log.info("queryUserRegistry走老逻辑");
					userRegistries.removeIf(user -> CLOSED_ACCOUNT_STATUS.equals(user.getStatus())
							|| CHANGE_MOBILE.equals(user.getStatus()));
				}

			}
			if (!userRegistries.isEmpty()) {
				UserRegistryResp resp = new UserRegistryResp();
				UserRegistry userRegistry = userRegistries.get(0);
				BeanUtils.copyProperties(userRegistry, resp);
				resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(resp.getStatus()));
				return resp;
			}
		}


		return null;
	}

	/**
	 * 根据uid、手机号批量查询用户信息
	 * @param batchQueryUserRegistryReq 请求体
	 * @return 用户注册信息
	 */
	public List<UserRegistryResp> queryUserRegistryList(BatchQueryUserRegistryReq batchQueryUserRegistryReq) {
		if (batchQueryUserRegistryReq.getUids().isEmpty() && batchQueryUserRegistryReq.getMobiles().isEmpty()) {
			return new ArrayList<>();
		}
		if (batchQueryUserRegistryReq.getUids().size() > 1000) {
			throw new CjjServerException(422, "请求数据过大");
		}
		if (batchQueryUserRegistryReq.getMobiles().size() > 1000) {
			throw new CjjServerException(422, "请求数据过大");
		}
		List<UserRegistry> userRegistries = userRegistryDao.queryAllByUidInAndMobileIn(batchQueryUserRegistryReq.getUids(), batchQueryUserRegistryReq.getMobiles());
		if (!batchQueryUserRegistryReq.isQueryAllStatus()) {
			// 测试点
			if (Objects.equals(switchConfig.getUserCompatibilityStateSwitch(), 1)) {
				log.info("queryUserRegistryList走新逻辑");
				userRegistries = userRegistries.stream().filter(ur -> (
						ur.getStatus() == null
								|| Meta.Status.NO_PASSWORD.name().equals(ur.getStatus())
								|| Meta.Status.CREATED.name().equals(ur.getStatus())
								|| Meta.Status.NORMAL.name().equals(ur.getStatus()))).collect(Collectors.toList());
			}else{
				log.info("queryUserRegistryList走老逻辑");
				userRegistries.removeIf(user -> CLOSED_ACCOUNT_STATUS.equals(user.getStatus())
						|| CHANGE_MOBILE.equals(user.getStatus()));
			}

		}
		return userRegistries.stream().map(ur -> {
			UserRegistryResp resp = new UserRegistryResp();
			BeanUtils.copyProperties(ur, resp);
			resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(resp.getStatus()));
			return resp;
		}).collect(Collectors.toList());
	}


	/**
	 * 全量注册接口（真注册，假注册的时候调用）
	 * @param mobile mobile必填
	 * @param uid uid非必填（uid不可和老用户的冲突）
	 * @param createdAt 非必填
	 * @param traceBo 埋点相关
	 * @return 注册对象
	 */
	public UserRegistryResp userRegistry(String mobile, String uid, Date createdAt, TraceBo traceBo) {
		boolean lock = false;
		String lockKey = USER_REGISTRY + mobile;
		try {
			lock = distributedLock.tryLock(lockKey);
			if (!lock) {
				throw new CjjServerException(422, "访问太频繁了，请稍后再试！");
			}

			UserRegistryResp resp = new UserRegistryResp();
			UserRegistry getOne;
			if (StringUtils.isBlank(uid)) {
				getOne = userRegistryDao.getOneNormalByMobile(mobile);
			} else {
				getOne = userRegistryDao.getOneByUid(uid);
			}
			// 存在直接返回
			if (getOne != null) {
				BeanUtils.copyProperties(getOne, resp);
				return resp;
			}
			// 不存在，创建。
			if (StringUtils.isBlank(uid)) {
				uid = UUID.randomUUID().toString();
				createdAt = new Date();
			} else {
				// 如果是传进来的uid，判断uid是否已经存在
				UserRegistry oneByUid = userRegistryDao.getOneByUid(uid);
				if (oneByUid != null) {
					throw new CjjServerException(422, "uid已经存在");
				}
			}

			UserRegistry userRegistryNew = new UserRegistry();
			userRegistryNew.setMobile(mobile);
			userRegistryNew.setUid(uid);
			userRegistryNew.setMobileMd5(DigestUtils.md5Hex(mobile));
			if (Objects.equals(configs.getXdUserAutoCreatedAtDisabled(), 0)) {
				userRegistryNew.setCreatedAt(createdAt);
			}
			userRegistryNew.setUpdatedAt(new Date());
			// 测试点
			if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
				userRegistryNew.setStatus(Meta.Status.CREATED.name());
			}
			userRegistryDao.saveUserRegistry(userRegistryNew);
			BeanUtils.copyProperties(userRegistryNew, resp);
			// 发送（用户登录注册生成UID）服务端埋点。
			sendTrackingMessage(mobile, uid, createdAt, traceBo);
			return resp;

		} finally {
			if (lock) {
				distributedLock.unlock(lockKey);
			}
		}


	}

	private void sendTrackingMessage(String mobile, String uid, Date createdAt, TraceBo traceBo) {
		try {
			if (Objects.equals(switchConfig.getServerTracking(), 0)) {
				return;
			}
			TrackingMessage trackingMessage = TrackingMessage.builder()
					.bizActionCode("user_login_register_generateUid")
					.eventCode(TrackingEventCode.USER_SERVER_REGISTER_GENERATEUID)
					.eventVersion(1)
					.bizBehaviorId(traceBo == null ? null : traceBo.getBizBehaviorId())
					.uid(uid)
					.cjjId(ParameterThreadLocal.getCjjId())
					.ext1(mobile)
					.ext2(uid)
					.ext3(traceBo == null ? null : traceBo.getBizTraceId())
					.eventHierarchy(TrackingHierarchy.SERVER)
					.eventTime(createdAt == null ? new Date().getTime() : createdAt.getTime())
					.build();
			trackingProducer.sendAsync(trackingMessage);
		}catch (Exception e){
			log.info("上报服务端埋点异常", e);
		}
	}

	/**
	 * 小贷需要指定uid的用户注册。
	 * @param mobile mobile必填
	 * @param uid uid必填
	 * @param createdAt 必填
	 * @return 注册对象
	 */
	public UserRegistryResp userRegistryForXD(String mobile, String uid, Date createdAt) {
		boolean lock = false;
		String lockKey = USER_REGISTRY + mobile;
		try {
			lock = distributedLock.tryLock(lockKey);
			if (!lock) {
				throw new CjjServerException(422, "访问太频繁了，请稍后再试！");
			}
			UserRegistryResp resp = new UserRegistryResp();
			// 根据手机号查询
			UserRegistry getOne = userRegistryDao.getOneNormalByMobile(mobile);
			if (getOne != null) {
				if (!Objects.equals(uid, getOne.getUid())) {
					log.info("手机号和uid不匹配：{} {} {} {}", StringConvertUtils.antiDesensitization(mobile), uid, StringConvertUtils.antiDesensitization(getOne.getMobile()), getOne.getUid());
					throw new CjjServerException(422, "手机号和uid不匹配");
				}
				BeanUtils.copyProperties(getOne, resp);
				return resp;
			}
			// 根据uid查询
			getOne = userRegistryDao.getOneByUid(uid);
			if (getOne != null) {
				if (!Objects.equals(mobile, getOne.getMobile())) {
					log.info("手机号和uid不匹配：{} {} {} {}", StringConvertUtils.antiDesensitization(mobile), uid, StringConvertUtils.antiDesensitization(getOne.getMobile()), getOne.getUid());
					throw new CjjServerException(422, "手机号和uid不匹配");
				}
				BeanUtils.copyProperties(getOne, resp);
				return resp;
			}

			// 不存在，创建。
			UserRegistry userRegistryNew = new UserRegistry();
			userRegistryNew.setMobile(mobile);
			userRegistryNew.setUid(uid);
			userRegistryNew.setMobileMd5(DigestUtils.md5Hex(mobile));
			if (Objects.equals(configs.getXdUserAutoCreatedAtDisabled(), 0)) {
				userRegistryNew.setCreatedAt(createdAt);
			}
			userRegistryNew.setUpdatedAt(new Date());
			if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
				userRegistryNew.setStatus(Meta.Status.CREATED.name());
			}
			userRegistryDao.saveUserRegistry(userRegistryNew);
			BeanUtils.copyProperties(userRegistryNew, resp);
			return resp;
		} finally {
			if (lock) {
				distributedLock.unlock(lockKey);
			}
		}
	}


	/**
	 * api修改手机号
	 * @param uid 老用户的uid
	 * @param newMobile 新手机号
	 */
	public void apiReplace(String uid, String newMobile) {
		// 查询新手机号的信息。
		List<UserRegistry> normalByMobile = userRegistryDao.getNormalByMobile(newMobile);

		// 将老uid的手机号改成新手机号。
//		userRegistryDao.updateMobileByUid(uid, newMobile);
		userRegistryDao.updateMobileAndStatusByUid(uid, newMobile, Meta.Status.NORMAL.name());

		if (!normalByMobile.isEmpty()) {
			// 将原来的账户状态改成API_REPLACE
			userRegistryDao.apiReplaceByUids(normalByMobile.stream().map(UserRegistry::getUid).collect(Collectors.toList()));
		}
	}

	/**
	 * 修改手机号
	 * @param uid 老用户的uid
	 * @param newMobile 新手机号
	 */
	public void changeMobile(String uid, String newMobile) {
		// 查询新手机号的信息。
		List<UserRegistry> normalByMobile = userRegistryDao.getNormalByMobile(newMobile);

		// 将老uid的手机号改成新手机号。
//		userRegistryDao.updateMobileByUid(uid, newMobile);
		userRegistryDao.updateMobileAndStatusByUid(uid, newMobile, Meta.Status.NORMAL.name());

		if (!normalByMobile.isEmpty()) {
			// 将原来的账户状态改成CHANGE_MOBILE
			userRegistryDao.changeMobileByUids(normalByMobile.stream().map(UserRegistry::getUid).collect(Collectors.toList()));
		}
	}

	/**
	 * 修改手机号ForXd
	 * @param uid 老用户的uid
	 * @param newMobile 新手机号
	 */
	public void changeMobileForXd(String uid, String newMobile) {
		// 查询新手机号的信息。
		List<UserRegistry> normalByMobile = userRegistryDao.getNormalByMobile(newMobile);

		if (!normalByMobile.isEmpty()) {
			// 排除自己
			normalByMobile.removeIf(userRegistry -> Objects.equals(userRegistry.getUid(), uid));

			if (!normalByMobile.isEmpty()) {
				log.info("新手机号已被占用：{} {} {}", StringConvertUtils.antiDesensitization(newMobile), uid, normalByMobile.get(0).getUid());
				throw new CjjServerException(422, "新手机号已被占用");
			}
		}
		// 将老uid的手机号改成新手机号。
		userRegistryDao.updateMobileByUid(uid, newMobile);
	}



	/**
	 * 根据uid删除用户信息
	 * @param uid 用户uid
	 * @param operatorUid 操作人uid
	 */
	public void deleteUserRegistry(String uid, String operatorUid) {
		// 查询出待删除的用户信息
		List<UserRegistry> allByUid = userRegistryDao.getAllByUid(uid);
		// 删除
		userRegistryDao.deleteByUid(uid);
		// 保存到备份表中
		for (UserRegistry userRegistry : allByUid) {
			UserDeletedBackup userDeletedBackup = new UserDeletedBackup();
			userDeletedBackup.setMobile(userRegistry.getMobile());
			userDeletedBackup.setUid(userRegistry.getUid());
			userDeletedBackup.setOperatorUid(operatorUid == null ? "" : operatorUid);
			userDeletedBackup.setRegisterAt(userRegistry.getCreatedAt());
			userDeletedBackup.setCreatedAt(new Date());
			userDeletedBackup.setUpdatedAt(new Date());
			userDeletedBackupMapper.insertSelective(userDeletedBackup);
		}

	}

	/**
	 * 根据uid注销用户
	 * @param uid 用户uid
	 */
	public void closeUserByUids(String uid) {
		userRegistryDao.closeUserByUids(Collections.singletonList(uid));
	}

	/**
	 * 根据手机号查询用户注册表中的所有信息
	 * @param mobile 手机号
	 * @return 用户注册信息列表
	 */
	public List<UserRegistryInfoResp> getAllUserRegistryByMobile(String mobile) {
		List<UserRegistry> userRegistries = userRegistryDao.selectByMobileOrderByUpdatedAt(mobile);
		return userRegistries.stream().map(ur -> {
			UserRegistryInfoResp resp = new UserRegistryInfoResp();
			BeanUtils.copyProperties(ur, resp);
			resp.setRegisteredAt(ur.getCreatedAt());
			resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(resp.getStatus()));
			return resp;
		}).collect(Collectors.toList());
	}


}
