package cn.caijiajia.user.service;
import java.util.Date;

import cn.caijiajia.user.common.constant.ThirdPartyPlatformEnum;
import cn.caijiajia.user.common.req.ThirdIdsSaveOrUpdateReq;
import cn.caijiajia.user.common.resp.ThirdIdsGetResp;
import cn.caijiajia.user.constants.ThirdPartyPlatformStatusEnum;
import cn.caijiajia.user.domain.ThirdPartyPlatformUser;
import cn.caijiajia.user.domain.ThirdPartyPlatformUserExample;
import cn.caijiajia.user.mapper.ThirdPartyPlatformUserMapper;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ThirdIdsRecordService {

	@Autowired
	private ThirdPartyPlatformUserMapper thirdPartyPlatformUserMapper;


	/**
	 * 添加或更新第三方平台用户信息
	 */
	private void addOrUpdateUserInfo(String key, String value, ThirdPartyPlatformUser thirdPartyPlatformUser) {
		String userInfo = thirdPartyPlatformUser.getUserInfo();
		JSONObject userInfoJson;
		if (StringUtils.isNotBlank(userInfo)) {
			userInfoJson = JSONObject.parseObject(userInfo);
		} else {
			userInfoJson = new JSONObject();
		}
		userInfoJson.put(key, JSONObject.parseObject(value));
		thirdPartyPlatformUser.setUserInfo(userInfoJson.toJSONString());
	}

	private void addStatus(ThirdPartyPlatformStatusEnum statusEnum, ThirdPartyPlatformUser thirdPartyPlatformUser) {
		String status = thirdPartyPlatformUser.getStatus();
		if (StringUtils.isNotBlank(status)) {
			String[] split = status.split(",");
			List<String> statusList = new ArrayList<>(Arrays.asList(split));
			if(!statusList.contains(statusEnum.getCode())){
				statusList.add(statusEnum.getCode());
				thirdPartyPlatformUser.setStatus(StringUtils.join(statusList, ","));
			}
		} else {
			thirdPartyPlatformUser.setStatus(statusEnum.getCode());
		}
	}


	/**
	 * 抖音私信授权绑定状态
	 */
	public void saveOrUpdateDouyinSiXinBindStatus(JSONObject jsonObject) {
		String appid = jsonObject.getString("client_key");
		String openId = jsonObject.getString("from_user_id");
		String siXinBindInfo = jsonObject.getString("content");

		// 根据appid/openid查询用户信息
		ThirdPartyPlatformUserExample example = new ThirdPartyPlatformUserExample();
		example.createCriteria().andAppIdEqualTo(appid).andOpenIdEqualTo(openId).andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.DOUYIN.name());
		List<ThirdPartyPlatformUser> thirdPartyPlatformUsers = thirdPartyPlatformUserMapper.selectByExampleWithBLOBs(example);
		if (thirdPartyPlatformUsers != null && !thirdPartyPlatformUsers.isEmpty()) {
			ThirdPartyPlatformUser thirdPartyPlatformUser = thirdPartyPlatformUsers.get(0);
			// 更新用户信息
			addOrUpdateUserInfo("siXinBindInfo", siXinBindInfo, thirdPartyPlatformUser);
			// 更新状态
			addStatus(ThirdPartyPlatformStatusEnum.SI_XIN_BIND, thirdPartyPlatformUser);
			thirdPartyPlatformUser.setUpdatedAt(new Date());
			thirdPartyPlatformUserMapper.updateByPrimaryKeySelective(thirdPartyPlatformUser);
		}
	}

	/**
	 * 第三方平台用户保存或更新
	 * 目前只有华为登录在调用。
	 * @param req req
	 */
	@Deprecated
	public void saveOrUpdateThirdPartyPlatformUser(ThirdIdsSaveOrUpdateReq req) {
		ThirdPartyPlatformUserExample example = new ThirdPartyPlatformUserExample();
		example.createCriteria().andAppIdEqualTo(req.getAppId()).andUnionIdEqualTo(req.getUnionId());
		List<ThirdPartyPlatformUser> thirdPartyPlatformUsers = thirdPartyPlatformUserMapper.selectByExampleWithBLOBs(example);
		ThirdPartyPlatformUser userInfo = new ThirdPartyPlatformUser();

		if (CollectionUtils.isEmpty(thirdPartyPlatformUsers)) {
			//插入一条
			BeanUtils.copyProperties(req, userInfo);
			thirdPartyPlatformUserMapper.insertSelective(userInfo);
		} else {
			//修改
			//判断u数据库的id是否和传入的uid一致
			ThirdPartyPlatformUser thirdIdsInfo = thirdPartyPlatformUsers.get(0);

			// 这行代码有问题，可以注释掉
			if (StringUtils.isBlank(req.getUid()) && StringUtils.isNotBlank(thirdIdsInfo.getUid())) {
				userInfo.setUid(thirdIdsInfo.getUid());
			}

			if (Objects.equals(thirdIdsInfo.getUid(), req.getUid())) {
				//update updateTime
				userInfo.setId(thirdIdsInfo.getId());
				userInfo.setUpdatedAt(new Date());
				thirdPartyPlatformUserMapper.updateByPrimaryKeySelective(userInfo);
			} else {
				//update uid and updatedTime
				userInfo.setId(thirdIdsInfo.getId());
				userInfo.setUid(req.getUid());
				userInfo.setUpdatedAt(new Date());
				thirdPartyPlatformUserMapper.updateByPrimaryKeySelective(userInfo);
			}

		}

	}

	public void updateWechatUnFollow(String appId, String openId) {
		ThirdPartyPlatformUserExample example = new ThirdPartyPlatformUserExample();
		example.createCriteria().andAppIdEqualTo(appId).andOpenIdEqualTo(openId);

		ThirdPartyPlatformUser thirdPartyPlatformInfo = new ThirdPartyPlatformUser();
		thirdPartyPlatformInfo.setStatus(ThirdPartyPlatformStatusEnum.UNFOLLOW.getCode());
		thirdPartyPlatformUserMapper.updateByExampleSelective(thirdPartyPlatformInfo, example);
	}


	/**
	 * 移动应用/公众号解绑
	 *
	 * @param uid
	 * @param appType
	 */
	public void updateUnBind(String uid, String appType, String status) {

		ThirdPartyPlatformUserExample newExample = new ThirdPartyPlatformUserExample();
		newExample.createCriteria().andUidEqualTo(uid).andAppIdEqualTo(appType);

		ThirdPartyPlatformUser thirdPartyPlatformUser = new ThirdPartyPlatformUser();
		thirdPartyPlatformUser.setStatus(status);

		thirdPartyPlatformUserMapper.updateByExampleSelective(thirdPartyPlatformUser, newExample);

	}


	/**
	 * 根据uid查询绑定的第三方用户
	 *
	 * @param thirdPartyPlatform
	 * @param uid
	 * @return
	 */
	public List<ThirdIdsGetResp> getThirdPartyPlatformUserByUid(String thirdPartyPlatform, String uid) {
		ThirdPartyPlatformUserExample example = new ThirdPartyPlatformUserExample();
		example.createCriteria().andThirdPartyPlatformEqualTo(thirdPartyPlatform).andUidEqualTo(uid);
		List<ThirdPartyPlatformUser> thirdPartyPlatformUsers = thirdPartyPlatformUserMapper.selectByExampleWithBLOBs(example);

		return thirdPartyPlatformUsers.stream().map(info -> {
			ThirdIdsGetResp res = ThirdIdsGetResp.builder().build();
			BeanUtils.copyProperties(info, res);
			return res;
		}).collect(Collectors.toList());
	}


	/**
	 * 根据uid/appId/thirdPartyPlatform查询绑定的第三方用户
	 *
	 * @param appId
	 * @param thirdPartyPlatform
	 * @param uid
	 * @return
	 */
	public ThirdIdsGetResp getUserThirdInfoByUidAndAppIdAndThirdPartyPlatform(String appId, String thirdPartyPlatform, String uid) {
		ThirdPartyPlatformUserExample example = new ThirdPartyPlatformUserExample();
		example.createCriteria().andThirdPartyPlatformEqualTo(thirdPartyPlatform).andUidEqualTo(uid).andAppIdEqualTo(appId);
		List<ThirdPartyPlatformUser> thirdPartyPlatformUsers = thirdPartyPlatformUserMapper.selectByExampleWithBLOBs(example);

		if (CollectionUtils.isEmpty(thirdPartyPlatformUsers)) return null;
		ThirdIdsGetResp res = ThirdIdsGetResp.builder().build();
		BeanUtils.copyProperties(thirdPartyPlatformUsers.get(0), res);

		return res;
	}

	/**
	 * 根据uid查询最新绑定的第三方用户
	 *
	 * @param thirdPartyPlatform
	 * @param uid
	 * @return
	 */
	public ThirdIdsGetResp getLastedThirdPartyPlatformUserByUid(String thirdPartyPlatform, String uid) {
		ThirdPartyPlatformUserExample example = new ThirdPartyPlatformUserExample();
		example.createCriteria().andThirdPartyPlatformEqualTo(thirdPartyPlatform).andUidEqualTo(uid);
		example.setOrderByClause("updated_at desc limit 1");
		List<ThirdPartyPlatformUser> thirdPartyPlatformUsers = thirdPartyPlatformUserMapper.selectByExampleWithBLOBs(example);

		if (CollectionUtils.isEmpty(thirdPartyPlatformUsers)) return null;
		ThirdIdsGetResp res = ThirdIdsGetResp.builder().build();
		BeanUtils.copyProperties(thirdPartyPlatformUsers.get(0), res);
		return res;
	}

	/**
	 * 根据uid查询最新绑定的第三方用户
	 *
	 * @param thirdPartyPlatform
	 * @param uid
	 * @return
	 */
	public ThirdIdsGetResp getLastedThirdPartyPlatformUserByUidAndAppid(String thirdPartyPlatform, String uid, String appid) {
		ThirdPartyPlatformUserExample example = new ThirdPartyPlatformUserExample();
		example.createCriteria().andThirdPartyPlatformEqualTo(thirdPartyPlatform).andUidEqualTo(uid).andAppIdEqualTo(appid);
		example.setOrderByClause("updated_at desc limit 1");
		List<ThirdPartyPlatformUser> thirdPartyPlatformUsers = thirdPartyPlatformUserMapper.selectByExampleWithBLOBs(example);

		if (CollectionUtils.isEmpty(thirdPartyPlatformUsers)) return null;
		ThirdIdsGetResp res = ThirdIdsGetResp.builder().build();
		BeanUtils.copyProperties(thirdPartyPlatformUsers.get(0), res);
		return res;
	}

	public boolean getDouyinDouyinSiXinBindStatus(String uid, String appid) {
		ThirdIdsGetResp lastedThirdPartyPlatformUserByUidAndAppid = getLastedThirdPartyPlatformUserByUidAndAppid(ThirdPartyPlatformEnum.DOUYIN.name(), uid, appid);
		if (lastedThirdPartyPlatformUserByUidAndAppid != null && StringUtils.isNotBlank(lastedThirdPartyPlatformUserByUidAndAppid.getStatus())) {
			// 是否包含绑定状态
			if(lastedThirdPartyPlatformUserByUidAndAppid.getStatus().contains(ThirdPartyPlatformStatusEnum.SI_XIN_BIND.getCode())){
				if(StringUtils.isNotBlank(lastedThirdPartyPlatformUserByUidAndAppid.getUserInfo())){
					// 是否包含私信授权信息
					JSONObject siXinBindInfo = JSONObject.parseObject(lastedThirdPartyPlatformUserByUidAndAppid.getUserInfo()).getJSONObject("siXinBindInfo");
					if(siXinBindInfo != null && StringUtils.isNotBlank(siXinBindInfo.getString("expire_time"))){
						String expireTime = siXinBindInfo.getString("expire_time");
						// 是否过期
						if(StringUtils.isNotBlank(expireTime)){
							Date date = new Date(Long.parseLong(expireTime) * 1000);
							if(date.after(new Date())){
								return true;
							}
						}
					}
				}
			}
		}
		return false;
	}

}
