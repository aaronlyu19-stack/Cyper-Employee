package cn.caijiajia.user.service;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.req.ThirdIdsSaveOrUpdateReq;
import cn.caijiajia.user.common.resp.ThirdUserBindResp;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.constants.BindStatusEnum;
import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.ThirdPartyPlatformUser;
import cn.caijiajia.user.domain.ThirdPartyPlatformUserExample;
import cn.caijiajia.user.domain.UserBindThirdPartyPlatformUser;
import cn.caijiajia.user.domain.UserBindThirdPartyPlatformUserExample;
import cn.caijiajia.user.event.UserBindOpenidEvent;
import cn.caijiajia.user.event.UserUnBindOpenidEvent;
import cn.caijiajia.user.mapper.ThirdPartyPlatformUserMapper;
import cn.caijiajia.user.mapper.UserBindThirdPartyPlatformUserMapper;
import cn.caijiajia.user.utils.doubleWriter.DoubleReaderUtils;
import cn.caijiajia.user.utils.doubleWriter.DoubleWriterUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 第三方用户登录
 */
@Service
@Slf4j
public class ThirdUserLoginService {

	@Autowired
	private ThirdPartyPlatformUserMapper thirdPartyPlatformUserMapper;

	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;

	@Autowired
	private UserService userService;

	@Autowired
	private DistributedLock distributedLock;

	@Autowired
	private ThirdUserLoginService self;

	@Autowired
	private ApplicationEventPublisher eventPublisher;

	@Autowired
	private SwitchConfig switchConfig;

	@Autowired
	private ThirdUserLoginThirdPartyService thirdUserLoginThirdPartyService;

	private static final String miniAppLoginAutoBindLock = "user:miniAppLoginAutoBind:%s";

	/**
	 * 根据openid，获取绑定的用户信息
	 *
	 * @param openId openId
	 * @return 绑定的用户信息
	 */
	public UserVo getUserInfoByOpenId(String openId) {
		// 根据openid，获取绑定的uid
		ThirdUserBindResp thirdIdsGetResp = DoubleReaderUtils.doubleReaderReturnObject(
				"ThirdUserLoginService.getUserInfoByOpenId"
				, switchConfig.getUserThirdUserMiniAppBindSwitch()
				, () -> openIdBindInfo(openId)
				, () -> thirdUserLoginThirdPartyService.openIdBindInfo(openId)
				, Arrays.asList("uid")
		);

		if (thirdIdsGetResp == null || StringUtils.isBlank(thirdIdsGetResp.getUid())) {
			return null;
		}
		try {
			// 根据uid查询用户信息，如果不存在返回空
			return userService.getUserInfo(thirdIdsGetResp.getUid());
		} catch (Exception e) {
			log.info("根据openid获取用户信息失败", e);
			return null;
		}
	}

	/**
	 * 根据openid，获取绑定的用户信息
	 *
	 * @param openId openId
	 * @return 绑定的用户信息
	 */
	private ThirdUserBindResp openIdBindInfo(String openId) {
		// 应该去绑定表中查询，但是数据还没迁过来，所以暂时查这张表。
		ThirdPartyPlatformUserExample example = new ThirdPartyPlatformUserExample();
		example.createCriteria().andOpenIdEqualTo(openId);
		List<ThirdPartyPlatformUser> thirdPartyPlatformUsers = thirdPartyPlatformUserMapper.selectByExample(example);
		if (!thirdPartyPlatformUsers.isEmpty()) {
			thirdPartyPlatformUsers.sort((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()));
			ThirdUserBindResp res = new ThirdUserBindResp();
			BeanUtils.copyProperties(thirdPartyPlatformUsers.get(0), res);
			return res;
		} else {
			return null;
		}
	}

	/**
	 * 小程序登录自动绑定
	 *
	 * @param req req
	 */
	public void miniAppLoginAutoBindThirdPartyPlatformUserForLock(ThirdIdsSaveOrUpdateReq req) {
		boolean lock = false;
		try {
			lock = distributedLock.tryLock(String.format(miniAppLoginAutoBindLock, req.getOpenId()));
			if (!lock) {
				throw new CjjServerException(422,
						"访问太频繁了，请稍后再试！");
			}
			self.miniAppLoginAutoBindThirdPartyPlatformUser(req);
		} finally {
			if (lock) {
				distributedLock.unlock(String.format(miniAppLoginAutoBindLock, req.getOpenId()));
			}
		}
	}

	/**
	 * 小程序登录自动绑定
	 *
	 * @param req req
	 */
	public void miniAppLoginAutoBindThirdPartyPlatformUser(ThirdIdsSaveOrUpdateReq req) {
		// 处理第三方账号主表
		DoubleWriterUtils.doubleWriterNoReturn(
				"ThirdUserLoginService.miniAppLoginAutoBindThirdPartyPlatformUser"
				, switchConfig.getUserThirdUserMiniAppBindDoubleWriter()
				, () -> saveOrUpdateThirdPartyPlatfom(req)
				, () -> thirdUserLoginThirdPartyService.saveOrUpdateThirdPartyPlatfom(req));

		// 处理绑定关系表
		UserBindThirdPartyPlatformUserExample example1 = new UserBindThirdPartyPlatformUserExample();
		example1.createCriteria()
				.andThirdPartyPlatformEqualTo(req.getThirdPartyPlatform())
				.andAppTypeEqualTo(req.getAppType())
				.andOpenIdEqualTo(req.getOpenId());
		List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(example1);
		UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = null;
		if (!userBindThirdPartyPlatformUsers.isEmpty()) {
			userBindThirdPartyPlatformUser = userBindThirdPartyPlatformUsers.get(0);
		}

		if (userBindThirdPartyPlatformUser == null) {
			// 绑定关系不存在，则插入。
			UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
			forUpdate.setThirdPartyPlatform(req.getThirdPartyPlatform());
			forUpdate.setAppType(req.getAppType());
			forUpdate.setUid(req.getUid());
			forUpdate.setOpenId(req.getOpenId());
			forUpdate.setBindStatus(BindStatusEnum.BIND.name());
			forUpdate.setBindAt(new Date());
			userBindThirdPartyPlatformUserMapper.insertSelective(forUpdate);
			// 发布用户绑定openid事件。
			publishUserBindOpenIdEvent(req, forUpdate.getBindAt());
		} else {
			if (Objects.equals(req.getUid(), userBindThirdPartyPlatformUser.getUid())) {
				// uid相同，但是未绑定，则修改为绑定状态
				if (!Objects.equals(BindStatusEnum.BIND.name(), userBindThirdPartyPlatformUser.getBindStatus())) {
					UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
					forUpdate.setId(userBindThirdPartyPlatformUser.getId());
					forUpdate.setBindStatus(BindStatusEnum.BIND.name());
					forUpdate.setBindAt(new Date());
					forUpdate.setUpdatedAt(new Date());
					userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(forUpdate);
					// 发布用户绑定openid事件。
					publishUserBindOpenIdEvent(req, forUpdate.getBindAt());
				}
			} else {
				// uid不相同，原来是绑定状态，发布老uid的解绑事件。
				if (Objects.equals(BindStatusEnum.BIND.name(), userBindThirdPartyPlatformUser.getBindStatus())) {
					// 发布老用户自动解绑openid事件。
					UserUnBindOpenidEvent userUnBindOpenidEvent = new UserUnBindOpenidEvent(this);
					userUnBindOpenidEvent.setUid(userBindThirdPartyPlatformUser.getUid());
					userUnBindOpenidEvent.setOpenId(userBindThirdPartyPlatformUser.getOpenId());
					userUnBindOpenidEvent.setUnBindAt(new Date());
					eventPublisher.publishEvent(userUnBindOpenidEvent);
				}
				// uid不相同，更新uid，并置为绑定状态。
				UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
				forUpdate.setId(userBindThirdPartyPlatformUser.getId());
				forUpdate.setUid(req.getUid());
				forUpdate.setBindStatus(BindStatusEnum.BIND.name());
				forUpdate.setBindAt(new Date());
				forUpdate.setUpdatedAt(new Date());
				userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(forUpdate);
				// 发布用户绑定openid事件。
				publishUserBindOpenIdEvent(req, forUpdate.getBindAt());
			}
		}
	}

	private void saveOrUpdateThirdPartyPlatfom(ThirdIdsSaveOrUpdateReq req) {
		// 处理第三方用户主表
		ThirdPartyPlatformUserExample example = new ThirdPartyPlatformUserExample();
		example.createCriteria().andOpenIdEqualTo(req.getOpenId()).andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name());
		List<ThirdPartyPlatformUser> thirdPartyPlatformUsers = thirdPartyPlatformUserMapper.selectByExampleWithBLOBs(example);
		ThirdPartyPlatformUser thirdPartyPlatformUser = null;
		if (!thirdPartyPlatformUsers.isEmpty()) {
			thirdPartyPlatformUsers.sort((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()));
			thirdPartyPlatformUser = thirdPartyPlatformUsers.get(0);
		}

		if (thirdPartyPlatformUser == null) {
			// 不存在插入一条
			ThirdPartyPlatformUser userInfo = new ThirdPartyPlatformUser();
			BeanUtils.copyProperties(req, userInfo);
			thirdPartyPlatformUserMapper.insertSelective(userInfo);
		} else {
			if (Objects.equals(req.getUid(), thirdPartyPlatformUser.getUid())) {
				// uid没变，那么啥都不用动，只更新一下update时间。
				ThirdPartyPlatformUser userInfo = new ThirdPartyPlatformUser();
				userInfo.setId(thirdPartyPlatformUser.getId());
				userInfo.setUpdatedAt(new Date());
				thirdPartyPlatformUserMapper.updateByPrimaryKeySelective(userInfo);
			} else {
				// 更新uid。
				ThirdPartyPlatformUser userInfo = new ThirdPartyPlatformUser();
				userInfo.setId(thirdPartyPlatformUser.getId());
				userInfo.setUid(req.getUid());
				userInfo.setUpdatedAt(new Date());
				thirdPartyPlatformUserMapper.updateByPrimaryKeySelective(userInfo);
			}
		}
	}

	/**
	 * 发布用户绑定openid事件。
	 *
	 * @param req req
	 */
	private void publishUserBindOpenIdEvent(ThirdIdsSaveOrUpdateReq req, Date bindAt) {
		UserBindOpenidEvent userBindOpenidEvent = new UserBindOpenidEvent(this);
		userBindOpenidEvent.setUid(req.getUid());
		userBindOpenidEvent.setOpenId(req.getOpenId());
		userBindOpenidEvent.setBizSerialNo(req.getBizSerialNo());
		userBindOpenidEvent.setBindAt(bindAt);
		eventPublisher.publishEvent(userBindOpenidEvent);
	}

	/**
	 * 第三方账号，解除小程序的登录绑定
	 *
	 * @param uids uid列表
	 */
	public void miniAppAutoUnBindThirdPartyPlatformUser(List<String> uids) {
		UserBindThirdPartyPlatformUserExample example = new UserBindThirdPartyPlatformUserExample();
		example.createCriteria()
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name())
				.andUidIn(uids)
				.andBindStatusEqualTo(BindStatusEnum.BIND.name());
		List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(example);

		for (UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser : userBindThirdPartyPlatformUsers) {
			UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
			forUpdate.setId(userBindThirdPartyPlatformUser.getId());
			forUpdate.setBindStatus(BindStatusEnum.UNBIND.name());
			forUpdate.setUpdatedAt(new Date());
			userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(forUpdate);
			// 发布用户解绑openid事件。
			UserUnBindOpenidEvent userUnBindOpenidEvent = new UserUnBindOpenidEvent(this);
			userUnBindOpenidEvent.setUid(userBindThirdPartyPlatformUser.getUid());
			userUnBindOpenidEvent.setOpenId(userBindThirdPartyPlatformUser.getOpenId());
			userUnBindOpenidEvent.setUnBindAt(new Date());
			eventPublisher.publishEvent(userUnBindOpenidEvent);
		}
	}


}
