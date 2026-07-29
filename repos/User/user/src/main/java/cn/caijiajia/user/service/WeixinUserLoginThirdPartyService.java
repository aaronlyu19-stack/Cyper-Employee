package cn.caijiajia.user.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.common.constant.ErrorMsgs;
import cn.caijiajia.user.common.constant.ThirdPartyPlatformEnum;
import cn.caijiajia.user.common.req.AppWxLoginBindReq;
import cn.caijiajia.user.common.req.WeixinRegisterReq;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.common.resp.WeixinUserInfoResp;
import cn.caijiajia.user.constants.BindStatusEnum;
import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.*;
import cn.caijiajia.user.mapper.ThirdPartyPlatformInfoMapper;
import cn.caijiajia.user.mapper.UserBindThirdPartyPlatformUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * WeixinUserLoginThirdPartyService
 */
@Slf4j
@Service
public class WeixinUserLoginThirdPartyService {

	@Autowired
	private ThirdPartyPlatformInfoMapper thirdPartyPlatformInfoMapper;
	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;
	@Autowired
	private ThirdPartyPlatformInfoChangeLogService thirdPartyPlatformInfoChangeLogService;
	/**
	 * bindInRegister
	 *
	 * @param weixinRegisterReq weixinRegisterReq
	 * @param userVo            userVo
	 */
	public void bindInRegister(WeixinRegisterReq weixinRegisterReq, UserVo userVo) {
		AppWxLoginBindReq req = new AppWxLoginBindReq();
		req.setThirdPartyPlatform(ThirdPartyPlatformEnum.WEIXIN.name());
		req.setAppType(ThirdPartyPlatformAppTypeEnum.APP.name());
		req.setAppId("appId:" + UUID.randomUUID());
		req.setOpenId(weixinRegisterReq.getOpenId());
		req.setUnionId(weixinRegisterReq.getUnionId());
		req.setUid(userVo.getUid());
		appWxLoginBind(req);
	}

	private void appWxLoginBind(AppWxLoginBindReq req) {
		// 插入或更新第三方用户主表
		ThirdPartyPlatformInfoExample example = new ThirdPartyPlatformInfoExample();
		example.createCriteria()
				.andOpenIdEqualTo(req.getOpenId())
				.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.APP.name());

		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(example);

		ThirdPartyPlatformInfo thirdPartyPlatformInfo = null;
		if (!thirdPartyPlatformInfos.isEmpty()) {
			thirdPartyPlatformInfos.sort((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()));
			thirdPartyPlatformInfo = thirdPartyPlatformInfos.get(0);
		}

		if (thirdPartyPlatformInfo == null) {
			// 不存在插入一条
			ThirdPartyPlatformInfo userInfo = new ThirdPartyPlatformInfo();
			BeanUtils.copyProperties(req, userInfo);
			userInfo.setUid(null);
			thirdPartyPlatformInfoMapper.insertSelective(userInfo);
			// 发布创建事件
			thirdPartyPlatformInfoChangeLogService.sendThirdInfoCreateChangeLog(userInfo);
		} else {
			ThirdPartyPlatformInfo userInfoForUpdate = new ThirdPartyPlatformInfo();
			userInfoForUpdate.setId(thirdPartyPlatformInfo.getId());
			boolean needUpdate = false;
			// 主表数据一般是不更新的，只有两个字段需要更新。（userSetting、userInfo）
			if (StringUtils.isNotBlank(req.getUserInfo()) && !Objects.equals(req.getUserInfo(), thirdPartyPlatformInfo.getUserInfo())) {
				userInfoForUpdate.setUserInfo(req.getUserInfo());
				needUpdate = true;
			}
			if (StringUtils.isNotBlank(req.getUserSetting()) && !Objects.equals(req.getUserSetting(), thirdPartyPlatformInfo.getUserSetting())) {
				userInfoForUpdate.setUserSetting(req.getUserSetting());
				needUpdate = true;
			}
			if (needUpdate) {
				thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(userInfoForUpdate);
				// 发送更新事件
				thirdPartyPlatformInfoChangeLogService.sendThirdInfoUpdateChangeLog(thirdPartyPlatformInfo, userInfoForUpdate);
			}
		}

		// 插入或更新绑定状态
		UserBindThirdPartyPlatformUserExample userBindThirdPartyPlatformUserExample = new UserBindThirdPartyPlatformUserExample();
		userBindThirdPartyPlatformUserExample.createCriteria()
				.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.APP.name())
				.andOpenIdEqualTo(req.getOpenId())
				.andUidEqualTo(req.getUid());
		List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(userBindThirdPartyPlatformUserExample);
		UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = null;
		if (!userBindThirdPartyPlatformUsers.isEmpty()) {
			userBindThirdPartyPlatformUsers.sort((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()));
			userBindThirdPartyPlatformUser = userBindThirdPartyPlatformUsers.get(0);
		}
		if (userBindThirdPartyPlatformUser == null) {
			UserBindThirdPartyPlatformUser insert = new UserBindThirdPartyPlatformUser();
			insert.setThirdPartyPlatform(ThirdPartyPlatformEnum.WEIXIN.name());
			insert.setAppType(ThirdPartyPlatformAppTypeEnum.APP.name());
			insert.setUid(req.getUid());
			insert.setOpenId(req.getOpenId());
			insert.setBindStatus(BindStatusEnum.BIND.name());
			insert.setBindAt(new Date());
			userBindThirdPartyPlatformUserMapper.insertSelective(insert);
		} else {
			if (Objects.equals(userBindThirdPartyPlatformUser.getBindStatus(), BindStatusEnum.BIND.name())) {
				log.warn("用户已绑定微信：{}", req);
				throw new CjjClientException(ErrorCodes.ERR_WEIXIN_REGISTER, ErrorMsgs.ERR_WEIXIN_REGISTER);
			} else {
				UserBindThirdPartyPlatformUser update = new UserBindThirdPartyPlatformUser();
				update.setId(userBindThirdPartyPlatformUser.getId());
				update.setBindStatus(BindStatusEnum.BIND.name());
				update.setBindAt(new Date());
				userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(update);
			}
		}

		List<WeixinUserInfoResp> weixinUserInfoResps = userBindThirdPartyPlatformUserMapper.selectBindInfoByAppTypeAndUnionId(ThirdPartyPlatformEnum.WEIXIN.name(), ThirdPartyPlatformAppTypeEnum.APP.name(), req.getUnionId());
		for (WeixinUserInfoResp weixinUserInfoResp : weixinUserInfoResps) {
			if (weixinUserInfoResp.getBindStatus()) {
				if (Objects.equals(weixinUserInfoResp.getUid(), req.getUid()) && Objects.equals(weixinUserInfoResp.getOpenId(), req.getOpenId())) {
					// uid和openid，与本次绑定的一致，（正常）
				} else {
					// 同一个openid下，只允许有一个绑定关系。（不正常）
					log.error("同一个unionid绑定了多个uid:{}", weixinUserInfoResp);
				}
			}
		}
	}

	/**
	 * 微信解绑
	 *
	 * @param uid uid
	 */
	public void unbind(String uid) {
		List<WeixinUserInfoResp> weixinUserInfoResps = userBindThirdPartyPlatformUserMapper.selectBindInfoByAppTypeAndUid(ThirdPartyPlatformEnum.WEIXIN.name(), ThirdPartyPlatformAppTypeEnum.APP.name(), uid);
		for (WeixinUserInfoResp weixinUserInfoResp : weixinUserInfoResps) {
			// 将已绑定的，解绑。
			if (weixinUserInfoResp.getBindStatus()) {
				UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
				forUpdate.setId(new Long(weixinUserInfoResp.getId()));
				forUpdate.setBindStatus(BindStatusEnum.UNBIND.name());
				userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(forUpdate);
			}
		}
	}


	/**
	 * 根据unionId查询绑定信息
	 *
	 * @param unionId unionId
	 * @param uid     uid
	 * @return WeixinUserInfoResp
	 */
	public WeixinUserInfoResp getWeixinUserInfo(String unionId, String uid) {
		if (StringUtils.isBlank(uid) && StringUtils.isBlank(unionId)) {
			throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS);
		}

		List<WeixinUserInfoResp> weixinUserInfoResps = userBindThirdPartyPlatformUserMapper.selectBindInfoByAppTypeAndUnionidAndUid(ThirdPartyPlatformEnum.WEIXIN.name(), ThirdPartyPlatformAppTypeEnum.APP.name(), unionId, uid);
		if (CollectionUtils.isEmpty(weixinUserInfoResps)) {
			return null;
		}

		// 优先返回有效的微信绑定信息
		WeixinUserInfoResp effectiveWeixinInfo = weixinUserInfoResps.stream().filter(userWeixinInfo -> BooleanUtils.isTrue(userWeixinInfo.getBindStatus())).findFirst().orElse(null);
		WeixinUserInfoResp userWeixinInfo = effectiveWeixinInfo == null ? weixinUserInfoResps.get(0) : effectiveWeixinInfo;
		return WeixinUserInfoResp.builder()
				.id(userWeixinInfo.getId())
				.openId(userWeixinInfo.getOpenId())
				.unionId(userWeixinInfo.getUnionId())
				.uid(userWeixinInfo.getUid())
				.userInfo(userWeixinInfo.getUserInfo())
				.createdAt(userWeixinInfo.getCreatedAt())
				.updatedAt(userWeixinInfo.getUpdatedAt())
				.bindAt(userWeixinInfo.getBindAt())
				.bindStatus(userWeixinInfo.getBindStatus())
				.build();
	}

	/**
	 * 根据unionId查询绑定信息
	 *
	 * @param uid uid
	 * @return List<WeixinUserInfoResp>
	 */
	public List<WeixinUserInfoResp> getWeixinUserInfos(String uid) {
		return userBindThirdPartyPlatformUserMapper.selectBindInfoByAppTypeAndUid(ThirdPartyPlatformEnum.WEIXIN.name(), ThirdPartyPlatformAppTypeEnum.APP.name(), uid)
				.stream()
				.filter(WeixinUserInfoResp::getBindStatus)
				.collect(Collectors.toList());
	}

	/**
	 * getUserWeixinInfosByUnionIds
	 *
	 * @param unionIds unionIds
	 * @return List<UserWeixinInfo>
	 */
	public List<UserWeixinInfo> getUserWeixinInfosByUnionIds(List<String> unionIds) {
		List<WeixinUserInfoResp> weixinUserInfoResps = userBindThirdPartyPlatformUserMapper.selectBindInfoByAppTypeAndUnionIds(ThirdPartyPlatformEnum.WEIXIN.name(), ThirdPartyPlatformAppTypeEnum.APP.name(), unionIds);
		return weixinUserInfoResps.stream().map(uir -> {
			UserWeixinInfo result = new UserWeixinInfo();
			BeanUtils.copyProperties(uir, result);
			return result;
		}).collect(Collectors.toList());
	}

	/**
	 * getUserWeixinInfosByUnionIds
	 *
	 * @param uid uid
	 * @return List<UserWeixinInfo>
	 */
	public List<UserWeixinInfo> getUserWeixinInfosByUid(String uid) {
		List<WeixinUserInfoResp> weixinUserInfoResps = userBindThirdPartyPlatformUserMapper.selectBindInfoByAppTypeAndUid(ThirdPartyPlatformEnum.WEIXIN.name(), ThirdPartyPlatformAppTypeEnum.APP.name(), uid);
		return weixinUserInfoResps.stream().map(uir -> {
			UserWeixinInfo result = new UserWeixinInfo();
			BeanUtils.copyProperties(uir, result);
			return result;
		}).collect(Collectors.toList());
	}


	/**
	 * 删除APP微信登录绑定
	 *
	 * @param uid uid
	 */
	public void deleteAppWxLoginBindByUid(String uid) {
		List<WeixinUserInfoResp> weixinUserInfoResps = userBindThirdPartyPlatformUserMapper.selectBindInfoByAppTypeAndUid(ThirdPartyPlatformEnum.WEIXIN.name(),ThirdPartyPlatformAppTypeEnum.APP.name(), uid);
		for (WeixinUserInfoResp weixinUserInfoResp : weixinUserInfoResps) {
			userBindThirdPartyPlatformUserMapper.deleteByPrimaryKey(new Long(weixinUserInfoResp.getId()));
		}
	}
}
