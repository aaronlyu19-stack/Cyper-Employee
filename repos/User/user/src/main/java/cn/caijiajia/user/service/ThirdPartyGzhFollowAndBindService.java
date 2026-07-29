package cn.caijiajia.user.service;

import cn.caijiajia.user.common.constant.ThirdPartyPlatformEnum;
import cn.caijiajia.user.common.resp.WeixinUserInfoResp;
import cn.caijiajia.user.constants.BindStatusEnum;
import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.*;
import cn.caijiajia.user.mapper.ThirdPartyPlatformInfoMapper;
import cn.caijiajia.user.mapper.ThirdPartyPlatformUserFollowMapper;
import cn.caijiajia.user.mapper.ThirdPartyWxFollowAndBindMapper;
import cn.caijiajia.user.mapper.UserBindThirdPartyPlatformUserMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 公众号关注绑定
 */
@Service
public class ThirdPartyGzhFollowAndBindService {

	@Autowired
	private ThirdPartyWxFollowAndBindMapper thirdPartyWxFollowAndBindMapper;
	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;
	@Autowired
	private ThirdPartyPlatformUserFollowMapper thirdPartyPlatformUserFollowMapper;
	@Autowired
	private ThirdPartyPlatformInfoMapper thirdPartyPlatformInfoMapper;
	@Autowired
	private ThirdPartyPlatformInfoChangeLogService thirdPartyPlatformInfoChangeLogService;

	/**
	 * 保存微信公众号信息
	 *
	 * @param weixin weixin
	 * @return int
	 */
	public int save(WeixinUser weixin) {
		ThirdPartyPlatformInfoExample thirdPartyPlatformInfoExample = new ThirdPartyPlatformInfoExample();
		thirdPartyPlatformInfoExample.createCriteria()
				.andOpenIdEqualTo(weixin.getOpenId())
				.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name());

		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(thirdPartyPlatformInfoExample);
		if (thirdPartyPlatformInfos.isEmpty()) {
			ThirdPartyPlatformInfo thirdPartyPlatformInfo = new ThirdPartyPlatformInfo();
			thirdPartyPlatformInfo.setThirdPartyPlatform(ThirdPartyPlatformEnum.WEIXIN.name());
			thirdPartyPlatformInfo.setAppType(ThirdPartyPlatformAppTypeEnum.GZH.name());
			thirdPartyPlatformInfo.setAppId(weixin.getBindFrom());
			thirdPartyPlatformInfo.setOpenId(weixin.getOpenId());
			thirdPartyPlatformInfo.setUnionId(weixin.getUnionId());
			thirdPartyPlatformInfo.setUid(weixin.getUid());
			thirdPartyPlatformInfo.setCreatedAt(weixin.getCreatedAt());
			thirdPartyPlatformInfo.setUpdatedAt(weixin.getUpdatedAt());
			thirdPartyPlatformInfo.setNickname(weixin.getNickname());
			thirdPartyPlatformInfo.setUserInfo(weixin.getUserInfo());
			thirdPartyPlatformInfoMapper.insertSelective(thirdPartyPlatformInfo);
			// 发布创建事件
			thirdPartyPlatformInfoChangeLogService.sendThirdInfoCreateChangeLog(thirdPartyPlatformInfo);
		} else {
			ThirdPartyPlatformInfo thirdPartyPlatformInfo = thirdPartyPlatformInfos.get(0);
			ThirdPartyPlatformInfo forUpdate = new ThirdPartyPlatformInfo();
			forUpdate.setId(thirdPartyPlatformInfo.getId());
			forUpdate.setUid(weixin.getUid());
			forUpdate.setUserInfo(weixin.getUserInfo());
			forUpdate.setNickname(weixin.getNickname());
			thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(forUpdate);
			// 发送更新事件
			thirdPartyPlatformInfoChangeLogService.sendThirdInfoUpdateChangeLog(thirdPartyPlatformInfo, forUpdate);
		}

		if (StringUtils.isNotBlank(weixin.getUid())) {
			UserBindThirdPartyPlatformUserExample userBindThirdPartyPlatformUserExample = new UserBindThirdPartyPlatformUserExample();
			userBindThirdPartyPlatformUserExample.createCriteria()
					.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
					.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name())
					.andOpenIdEqualTo(weixin.getOpenId());

			List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(userBindThirdPartyPlatformUserExample);
			if (userBindThirdPartyPlatformUsers.isEmpty()) {
				UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = new UserBindThirdPartyPlatformUser();
				userBindThirdPartyPlatformUser.setThirdPartyPlatform(ThirdPartyPlatformEnum.WEIXIN.name());
				userBindThirdPartyPlatformUser.setAppType(ThirdPartyPlatformAppTypeEnum.GZH.name());
				userBindThirdPartyPlatformUser.setUid(weixin.getUid());
				userBindThirdPartyPlatformUser.setOpenId(weixin.getOpenId());
				userBindThirdPartyPlatformUser.setBindStatus(BindStatusEnum.BIND.name());
				userBindThirdPartyPlatformUser.setBindAt(weixin.getBindAt());
				userBindThirdPartyPlatformUser.setCreatedAt(weixin.getCreatedAt());
				userBindThirdPartyPlatformUser.setUpdatedAt(weixin.getUpdatedAt());
				userBindThirdPartyPlatformUserMapper.insertSelective(userBindThirdPartyPlatformUser);
			} else {
				UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = userBindThirdPartyPlatformUsers.get(0);
				UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
				forUpdate.setId(userBindThirdPartyPlatformUser.getId());
				forUpdate.setUid(weixin.getUid());
				forUpdate.setBindStatus(weixin.getBindStatus() == null ? null : (weixin.getBindStatus() == 1 ? BindStatusEnum.BIND.name() : BindStatusEnum.UNBIND.name()));
				forUpdate.setBindAt(weixin.getBindAt());
				userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(forUpdate);
			}
		}
		return 1;
	}

	/**
	 * 关注公众号
	 *
	 * @param weixinUser weixinUser
	 * @return int
	 */
	public int follow(WeixinUser weixinUser) {
		ThirdPartyPlatformInfoExample thirdPartyPlatformInfoExample = new ThirdPartyPlatformInfoExample();
		thirdPartyPlatformInfoExample.createCriteria()
				.andOpenIdEqualTo(weixinUser.getOpenId())
				.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name());

		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(thirdPartyPlatformInfoExample);
		if (thirdPartyPlatformInfos.isEmpty()) {
			ThirdPartyPlatformInfo thirdPartyPlatformInfo = new ThirdPartyPlatformInfo();
			thirdPartyPlatformInfo.setThirdPartyPlatform(ThirdPartyPlatformEnum.WEIXIN.name());
			thirdPartyPlatformInfo.setAppType(ThirdPartyPlatformAppTypeEnum.GZH.name());
			thirdPartyPlatformInfo.setAppId(weixinUser.getBindFrom());
			thirdPartyPlatformInfo.setOpenId(weixinUser.getOpenId());
			thirdPartyPlatformInfo.setUnionId(weixinUser.getUnionId());
			thirdPartyPlatformInfo.setUid(weixinUser.getUid());
			thirdPartyPlatformInfo.setNickname(weixinUser.getNickname());
			thirdPartyPlatformInfo.setUserInfo(weixinUser.getUserInfo());
			thirdPartyPlatformInfo.setCreatedAt(weixinUser.getCreatedAt());
			thirdPartyPlatformInfo.setUpdatedAt(weixinUser.getUpdatedAt());
			thirdPartyPlatformInfoMapper.insertSelective(thirdPartyPlatformInfo);
			// 发布创建事件
			thirdPartyPlatformInfoChangeLogService.sendThirdInfoCreateChangeLog(thirdPartyPlatformInfo);
		}else{
			ThirdPartyPlatformInfo thirdPartyPlatformInfo = thirdPartyPlatformInfos.get(0);
			boolean needUpdate = false;
			ThirdPartyPlatformInfo forUpdate = new ThirdPartyPlatformInfo();
			forUpdate.setId(thirdPartyPlatformInfo.getId());
			// unionid可能会发生变化。
			if (StringUtils.isNotBlank(weixinUser.getUnionId())
					&& !Objects.equals(weixinUser.getUnionId(), thirdPartyPlatformInfo.getUnionId())) {
				forUpdate.setUnionId(weixinUser.getUnionId());
				needUpdate = true;
			}
			// uid变化
			if (StringUtils.isNotBlank(weixinUser.getUid())
					&& !Objects.equals(thirdPartyPlatformInfo.getUid(), weixinUser.getUid())) {
				forUpdate.setUid(weixinUser.getUid());
				needUpdate = true;
			}
			if(needUpdate){
				thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(forUpdate);
				// 发送更新事件
				thirdPartyPlatformInfoChangeLogService.sendThirdInfoUpdateChangeLog(thirdPartyPlatformInfo, forUpdate);
			}
		}

		ThirdPartyPlatformUserFollowExample thirdPartyPlatformUserFollowExample = new ThirdPartyPlatformUserFollowExample();
		thirdPartyPlatformUserFollowExample.createCriteria().andOpenIdEqualTo(weixinUser.getOpenId());
		List<ThirdPartyPlatformUserFollow> thirdPartyPlatformUserFollows = thirdPartyPlatformUserFollowMapper.selectByExample(thirdPartyPlatformUserFollowExample);
		if (thirdPartyPlatformUserFollows.isEmpty()) {
			ThirdPartyPlatformUserFollow thirdPartyPlatformUserFollow = new ThirdPartyPlatformUserFollow();
			thirdPartyPlatformUserFollow.setOpenId(weixinUser.getOpenId());
			thirdPartyPlatformUserFollow.setFollowStatus("FOLLOWING");
			thirdPartyPlatformUserFollow.setFirstFollowAt(new Date());
			thirdPartyPlatformUserFollow.setCreatedAt(weixinUser.getCreatedAt());
			thirdPartyPlatformUserFollow.setUpdatedAt(weixinUser.getUpdatedAt());
			thirdPartyPlatformUserFollowMapper.insertSelective(thirdPartyPlatformUserFollow);
		} else {
			ThirdPartyPlatformUserFollow thirdPartyPlatformUserFollow = thirdPartyPlatformUserFollows.get(0);
			ThirdPartyPlatformUserFollow forUpdate = new ThirdPartyPlatformUserFollow();
			forUpdate.setId(thirdPartyPlatformUserFollow.getId());
			forUpdate.setFollowStatus("FOLLOWING");
			if (thirdPartyPlatformUserFollow.getFirstFollowAt() == null) {
				forUpdate.setFirstFollowAt(thirdPartyPlatformUserFollow.getCreatedAt());
			}
			thirdPartyPlatformUserFollowMapper.updateByPrimaryKeySelective(forUpdate);
		}

		if (StringUtils.isNotBlank(weixinUser.getUid())) {
			UserBindThirdPartyPlatformUserExample userBindThirdPartyPlatformUserExample = new UserBindThirdPartyPlatformUserExample();
			userBindThirdPartyPlatformUserExample.createCriteria()
					.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
					.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name())
					.andOpenIdEqualTo(weixinUser.getOpenId());

			List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(userBindThirdPartyPlatformUserExample);
			if (userBindThirdPartyPlatformUsers.isEmpty()) {
				UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = new UserBindThirdPartyPlatformUser();
				userBindThirdPartyPlatformUser.setThirdPartyPlatform(ThirdPartyPlatformEnum.WEIXIN.name());
				userBindThirdPartyPlatformUser.setAppType(ThirdPartyPlatformAppTypeEnum.GZH.name());
				userBindThirdPartyPlatformUser.setUid(weixinUser.getUid());
				userBindThirdPartyPlatformUser.setOpenId(weixinUser.getOpenId());
				userBindThirdPartyPlatformUser.setBindStatus((weixinUser.getBindStatus() == null || weixinUser.getBindStatus() == 1) ? BindStatusEnum.BIND.name() : BindStatusEnum.UNBIND.name());
				userBindThirdPartyPlatformUser.setBindAt((weixinUser.getBindStatus() != null && weixinUser.getBindStatus() == 1) ? new Date() : null);
				userBindThirdPartyPlatformUser.setCreatedAt(new Date());
				userBindThirdPartyPlatformUser.setUpdatedAt(new Date());
				userBindThirdPartyPlatformUserMapper.insertSelective(userBindThirdPartyPlatformUser);
			} else {
				UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = userBindThirdPartyPlatformUsers.get(0);
				UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
				forUpdate.setId(userBindThirdPartyPlatformUser.getId());
				forUpdate.setUid(weixinUser.getUid());
//				forUpdate.setBindStatus((weixinUser.getBindStatus() != null && weixinUser.getBindStatus() == 1) ? BindStatusEnum.BIND.name() : BindStatusEnum.UNBIND.name());
				forUpdate.setBindAt((weixinUser.getBindStatus() != null && weixinUser.getBindStatus() == 1) ? new Date() : null);
				userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(forUpdate);
			}
		}

		return 1;
	}

	/**
	 * 取消关注
	 *
	 * @param openId   openId
	 * @param bindFrom bindFrom
	 * @return int
	 */
	public int unfollow(String openId, String bindFrom) {
		ThirdPartyPlatformUserFollowExample thirdPartyPlatformUserFollowExample = new ThirdPartyPlatformUserFollowExample();
		thirdPartyPlatformUserFollowExample.createCriteria()
				// 这张表没有appid
				.andOpenIdEqualTo(openId);
		List<ThirdPartyPlatformUserFollow> thirdPartyPlatformUserFollows = thirdPartyPlatformUserFollowMapper.selectByExample(thirdPartyPlatformUserFollowExample);
		if (thirdPartyPlatformUserFollows.isEmpty()) {
			return 0;
		} else {
			ThirdPartyPlatformUserFollow thirdPartyPlatformUserFollow = thirdPartyPlatformUserFollows.get(0);
			ThirdPartyPlatformUserFollow forUpdate = new ThirdPartyPlatformUserFollow();
			forUpdate.setId(thirdPartyPlatformUserFollow.getId());
			forUpdate.setFollowStatus("UNFOLLOWED");
			forUpdate.setLastUnfollowAt(new Date());
			return thirdPartyPlatformUserFollowMapper.updateByPrimaryKeySelective(forUpdate);
		}
	}

	/**
	 * updateUidAndBindatByUnionidAndBindfrom
	 *
	 * @param uid      uid
	 * @param unionId  unionId
	 * @param bindAt   bindAt
	 * @param bindFrom bindFrom
	 * @return int
	 */
	public int updateUidAndBindatByUnionidAndBindfrom(String uid, String unionId, Date bindAt, String bindFrom) {
		ThirdPartyPlatformInfoExample thirdPartyPlatformInfoExample = new ThirdPartyPlatformInfoExample();
		thirdPartyPlatformInfoExample.createCriteria()
				.andUnionIdEqualTo(unionId)
				.andAppIdEqualTo(bindFrom)
				.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name());

		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(thirdPartyPlatformInfoExample);
		if (thirdPartyPlatformInfos.isEmpty()) {
			return 0;
		} else {
			ThirdPartyPlatformInfo thirdPartyPlatformInfo = thirdPartyPlatformInfos.get(0);

			if (StringUtils.isNotBlank(uid) && !Objects.equals(uid, thirdPartyPlatformInfo.getUid())) {
				ThirdPartyPlatformInfo forUpdate = new ThirdPartyPlatformInfo();
				forUpdate.setId(thirdPartyPlatformInfo.getId());
				forUpdate.setUid(uid);
				thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(forUpdate);
				// 发送更新事件
				thirdPartyPlatformInfoChangeLogService.sendThirdInfoUpdateChangeLog(thirdPartyPlatformInfo, forUpdate);
			}

			UserBindThirdPartyPlatformUserExample userBindThirdPartyPlatformUserExample = new UserBindThirdPartyPlatformUserExample();
			userBindThirdPartyPlatformUserExample.createCriteria()
					.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
					.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name())
					.andOpenIdEqualTo(thirdPartyPlatformInfo.getOpenId());

			List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(userBindThirdPartyPlatformUserExample);

			if (userBindThirdPartyPlatformUsers.isEmpty()) {
				return 0;
			} else {
				UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
				forUpdate.setId(userBindThirdPartyPlatformUsers.get(0).getId());
				forUpdate.setUid(uid);
				forUpdate.setBindAt(bindAt);
				return userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(forUpdate);
			}
		}
	}

	/**
	 * updateUidByUnionidAndBindfrom
	 *
	 * @param uid      uid
	 * @param unionId  unionId
	 * @param bindFrom bindFrom
	 * @return int
	 */
	public int updateUidByUnionidAndBindfrom(String uid, String unionId, String bindFrom) {
		ThirdPartyPlatformInfoExample thirdPartyPlatformInfoExample = new ThirdPartyPlatformInfoExample();
		thirdPartyPlatformInfoExample.createCriteria()
				.andUnionIdEqualTo(unionId)
				.andAppIdNotEqualTo(bindFrom)
				.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name());

		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(thirdPartyPlatformInfoExample);
		if (thirdPartyPlatformInfos.isEmpty()) {
			return 0;
		} else {
			int count = 0;
			for (ThirdPartyPlatformInfo thirdPartyPlatformInfo : thirdPartyPlatformInfos) {

				if (!Objects.equals(uid, thirdPartyPlatformInfo.getUid())) {
					ThirdPartyPlatformInfo forUpdate = new ThirdPartyPlatformInfo();
					forUpdate.setId(thirdPartyPlatformInfo.getId());
					forUpdate.setUid(uid);
					thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(forUpdate);
					// 发送更新事件
					thirdPartyPlatformInfoChangeLogService.sendThirdInfoUpdateChangeLog(thirdPartyPlatformInfo, forUpdate);
				}

				UserBindThirdPartyPlatformUserExample userBindThirdPartyPlatformUserExample = new UserBindThirdPartyPlatformUserExample();
				userBindThirdPartyPlatformUserExample.createCriteria()
						.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
						.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name())
						.andOpenIdEqualTo(thirdPartyPlatformInfo.getOpenId());
				List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(userBindThirdPartyPlatformUserExample);

				if (CollectionUtils.isNotEmpty(userBindThirdPartyPlatformUsers)) {
					UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
					forUpdate.setId(userBindThirdPartyPlatformUsers.get(0).getId());
					forUpdate.setUid(uid);
					count += userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(forUpdate);
				}
			}
			return count;
		}

	}

	/**
	 * updateWxBindStatus
	 *
	 * @param uid        uid
	 * @param bindStatus bindStatus
	 * @return int
	 */
	public int updateWxBindStatus(String uid, Integer bindStatus) {
		List<WeixinUserInfoResp> weixinUserInfoResps = userBindThirdPartyPlatformUserMapper.selectBindInfoByAppTypeAndUid(ThirdPartyPlatformEnum.WEIXIN.name(), ThirdPartyPlatformAppTypeEnum.GZH.name(), uid);
		int count = 0;
		for (WeixinUserInfoResp weixinUserInfoResp : weixinUserInfoResps) {
			UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
			forUpdate.setId(Long.valueOf(weixinUserInfoResp.getId()));
			forUpdate.setBindStatus(bindStatus == 1 ? BindStatusEnum.BIND.name() : BindStatusEnum.UNBIND.name());
			count += userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(forUpdate);
		}
		return count;
	}

	/**
	 * delWechatData
	 *
	 * @param uid uid
	 * @return int
	 */
	public int delWechatData(String uid) {
		List<WeixinUserInfoResp> weixinUserInfoResps = userBindThirdPartyPlatformUserMapper.selectBindInfoByAppTypeAndUid(ThirdPartyPlatformEnum.WEIXIN.name(),ThirdPartyPlatformAppTypeEnum.GZH.name(), uid);
		List<String> openidList = weixinUserInfoResps.stream().map(WeixinUserInfoResp::getOpenId).collect(Collectors.toList());
		openidList.add(uid);

		UserBindThirdPartyPlatformUserExample userBindThirdPartyPlatformUserExample = new UserBindThirdPartyPlatformUserExample();
		userBindThirdPartyPlatformUserExample.createCriteria()
				.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name())
				.andOpenIdIn(openidList);
		userBindThirdPartyPlatformUserMapper.deleteByExample(userBindThirdPartyPlatformUserExample);

		ThirdPartyPlatformUserFollowExample thirdPartyPlatformUserFollowExample = new ThirdPartyPlatformUserFollowExample();
		thirdPartyPlatformUserFollowExample.createCriteria().andOpenIdIn(openidList);
		thirdPartyPlatformUserFollowMapper.deleteByExample(thirdPartyPlatformUserFollowExample);

		ThirdPartyPlatformInfoExample thirdPartyPlatformInfoExample = new ThirdPartyPlatformInfoExample();
		thirdPartyPlatformInfoExample.createCriteria()
				.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name())
				.andOpenIdIn(openidList);
		return thirdPartyPlatformInfoMapper.deleteByExample(thirdPartyPlatformInfoExample);
	}

	/**
	 * updateUnionIdById
	 *
	 * @param unionId unionId
	 * @param id      id
	 */
	public void updateUnionIdById(String unionId, Long id) {
		// job拉起，无需修改
	}

	/**
	 * updateUid
	 *
	 * @param uid     uid
	 * @param unionId unionId
	 * @return int
	 */
	public int updateUid(String uid, String unionId) {
		// 无调用
		return 0;
	}

	/**
	 * getUidByUnionId
	 *
	 * @param unionId    unionId
	 * @param bindStatus bindStatus
	 * @return String
	 */
	public String getUidByUnionId(String unionId, Integer bindStatus) {
		return thirdPartyWxFollowAndBindMapper.getUidByUnionId(unionId, bindStatus);
	}

	/**
	 * getOpenIdByUidAndBindFrom
	 *
	 * @param uid      uid
	 * @param bindFrom bindFrom
	 * @return String
	 */
	public String getOpenIdByUidAndBindFrom(String uid, String bindFrom) {
		return thirdPartyWxFollowAndBindMapper.getOpenIdByUidAndBindFrom(uid, bindFrom);
	}

	/**
	 * getOpenIdByUnionIdAndBindFrom
	 *
	 * @param unionId  unionId
	 * @param bindFrom bindFrom
	 * @return String
	 */
	public String getOpenIdByUnionIdAndBindFrom(String unionId, String bindFrom) {
		return thirdPartyWxFollowAndBindMapper.getOpenIdByUnionIdAndBindFrom(unionId, bindFrom);
	}

	/**
	 * getByOpenId
	 *
	 * @param openId openId
	 * @return WeixinUser
	 */
	public WeixinUser getByOpenId(String openId) {
		return thirdPartyWxFollowAndBindMapper.getByOpenId(openId);
	}

	/**
	 * getWinxinUserByOpenId
	 *
	 * @param openId openId
	 * @return WeixinUser
	 */
	public WeixinUser getWinxinUserByOpenId(String openId) {
		return thirdPartyWxFollowAndBindMapper.getWinxinUserByOpenId(openId);
	}

	/**
	 * getBindFromByUid
	 *
	 * @param uid        uid
	 * @param bindStatus bindStatus
	 * @return List<String>
	 */
	public List<String> getBindFromByUid(String uid, Integer bindStatus) {
		return thirdPartyWxFollowAndBindMapper.getBindFromByUid(uid, bindStatus);
	}

	/**
	 * getBindFollowFromByUid
	 *
	 * @param uid uid
	 * @return List<Map < String, String>>
	 */
	public List<Map<String, String>> getBindFollowFromByUid(String uid) {
		return thirdPartyWxFollowAndBindMapper.getBindFollowFromByUid(uid);
	}

	/**
	 * countBindByUidAndBindFrom
	 *
	 * @param uid        uid
	 * @param bindFrom   bindFrom
	 * @param bindStatus bindStatus
	 * @return int
	 */
	public int countBindByUidAndBindFrom(String uid, String bindFrom, Integer bindStatus) {
		return thirdPartyWxFollowAndBindMapper.countBindByUidAndBindFrom(uid, bindFrom, bindStatus);
	}

	/**
	 * countHbBindByUidAndBindFrom
	 *
	 * @param uid        uid
	 * @param bindFroms  bindFroms
	 * @param bindStatus bindStatus
	 * @return int
	 */
	public int countHbBindByUidAndBindFrom(String uid, List<String> bindFroms, Integer bindStatus) {
		return thirdPartyWxFollowAndBindMapper.countHbBindByUidAndBindFrom(uid, bindFroms, bindStatus);
	}

	/**
	 * countFollowedHbWeixin
	 *
	 * @param uid      uid
	 * @param bindFrom bindFrom
	 * @return int
	 */
	public int countFollowedHbWeixin(String uid, String bindFrom) {
		return thirdPartyWxFollowAndBindMapper.countFollowedHbWeixin(uid, bindFrom);
	}

	/**
	 * countWxBindStatus
	 *
	 * @param uid        uid
	 * @param bindStatus bindStatus
	 * @return int
	 */
	public int countWxBindStatus(String uid, Integer bindStatus) {
		return thirdPartyWxFollowAndBindMapper.countWxBindStatus(uid, bindStatus);
	}

	/**
	 * getOpenidByUid
	 *
	 * @param uid uid
	 * @return List<String>
	 */
	public List<String> getOpenidByUid(String uid) {
		return thirdPartyWxFollowAndBindMapper.getOpenidByUid(uid);
	}

	/**
	 * selectByUnionIds
	 *
	 * @param unionIds unionIds
	 * @return List<WeixinUser>
	 */
	public List<WeixinUser> selectByUnionIds(List<String> unionIds) {
		return thirdPartyWxFollowAndBindMapper.selectByUnionIds(unionIds);
	}


	/**
	 * selectByUid
	 *
	 * @param uid uid
	 * @return List<WeixinUser>
	 */
	public List<WeixinUser> selectByUid(String uid) {
		return thirdPartyWxFollowAndBindMapper.selectByUid(uid);
	}

	/**
	 * getFollowInfoByOpenidAndAppId
	 *
	 * @param openId openId
	 * @param appId  appId
	 * @return String
	 */
	public String getFollowInfoByOpenidAndAppId(String openId, String appId) {
		return thirdPartyWxFollowAndBindMapper.getFollowInfoByOpenidAndAppId(openId, appId);
	}

}
