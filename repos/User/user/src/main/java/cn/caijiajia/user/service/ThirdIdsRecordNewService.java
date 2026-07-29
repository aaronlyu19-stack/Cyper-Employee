package cn.caijiajia.user.service;

import cn.caijiajia.user.common.constant.ThirdPartyPlatformEnum;
import cn.caijiajia.user.common.req.ThirdIdsSaveOrUpdateReq;
import cn.caijiajia.user.common.resp.ThirdIdsGetResp;
import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.ThirdPartyPlatformInfo;
import cn.caijiajia.user.domain.ThirdPartyPlatformInfoExample;
import cn.caijiajia.user.mapper.ThirdPartyPlatformInfoMapper;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ThirdIdsRecordNewService
 */
@Service
public class ThirdIdsRecordNewService {

	@Autowired
	private ThirdPartyPlatformInfoMapper thirdPartyPlatformInfoMapper;
	@Autowired
	private ThirdPartyPlatformInfoChangeLogService thirdPartyPlatformInfoChangeLogService;

	/**
	 * 抖音私信授权绑定状态
	 * @param jsonObject jsonObject
	 */
	public void saveOrUpdateDouyinSiXinBindStatus(JSONObject jsonObject) {
		String appid = jsonObject.getString("client_key");
		String openId = jsonObject.getString("from_user_id");
		String siXinBindInfo = jsonObject.getString("content");

		// 根据appid/openid查询用户信息
		ThirdPartyPlatformInfoExample example = new ThirdPartyPlatformInfoExample();
		example.createCriteria()
				.andAppIdEqualTo(appid)
				.andOpenIdEqualTo(openId)
				.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.DOUYIN.name())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name());

		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(example);

		if (thirdPartyPlatformInfos != null && !thirdPartyPlatformInfos.isEmpty()) {
			ThirdPartyPlatformInfo thirdPartyPlatformInfo = thirdPartyPlatformInfos.get(0);
			// 更新用户信息
			addOrUpdateUserSetting("siXinBindInfo", siXinBindInfo, thirdPartyPlatformInfo);

			ThirdPartyPlatformInfo forUpdate = new ThirdPartyPlatformInfo();
			forUpdate.setId(thirdPartyPlatformInfo.getId());
			forUpdate.setUserSetting(thirdPartyPlatformInfo.getUserSetting());
			forUpdate.setUpdatedAt(new Date());
			thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(forUpdate);
			// 发送更新事件
			thirdPartyPlatformInfoChangeLogService.sendThirdInfoUpdateChangeLog(thirdPartyPlatformInfo, forUpdate);
		}

	}

	/**
	 * 添加或更新用户设置
	 */
	private void addOrUpdateUserSetting(String key, String value, ThirdPartyPlatformInfo thirdPartyPlatformInfo) {
		String userSetting = thirdPartyPlatformInfo.getUserSetting();
		JSONObject userSettingJson;
		if (StringUtils.isNotBlank(userSetting)) {
			userSettingJson = JSONObject.parseObject(userSetting);
		} else {
			userSettingJson = new JSONObject();
		}
		userSettingJson.put(key, JSONObject.parseObject(value));
		thirdPartyPlatformInfo.setUserSetting(userSettingJson.toJSONString());
	}


	/**
	 * 第三方平台用户保存或更新
	 * 目前只有华为登录在调用。
	 * @param req req
	 */
	@Deprecated
	public void saveOrUpdateThirdPartyPlatformUser(ThirdIdsSaveOrUpdateReq req) {
		ThirdPartyPlatformInfoExample example = new ThirdPartyPlatformInfoExample();
		example.createCriteria()
				.andAppIdEqualTo(req.getAppId())
				.andUnionIdEqualTo(req.getUnionId())
				.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.HW.name())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.APP.name());
		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(example);
		ThirdPartyPlatformInfo userInfo = new ThirdPartyPlatformInfo();

		if (CollectionUtils.isEmpty(thirdPartyPlatformInfos)) {
			//插入一条
			BeanUtils.copyProperties(req, userInfo);
			thirdPartyPlatformInfoMapper.insertSelective(userInfo);
			// 发布创建事件
			thirdPartyPlatformInfoChangeLogService.sendThirdInfoCreateChangeLog(userInfo);
		} else {
			//修改
			//判断u数据库的id是否和传入的uid一致
			ThirdPartyPlatformInfo thirdIdsInfo = thirdPartyPlatformInfos.get(0);

			if (Objects.equals(thirdIdsInfo.getUid(), req.getUid())) {
				//update updateTime
				userInfo.setId(thirdIdsInfo.getId());
				userInfo.setUpdatedAt(new Date());
				thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(userInfo);
				// 发送更新事件
				thirdPartyPlatformInfoChangeLogService.sendThirdInfoUpdateChangeLog(thirdIdsInfo, userInfo);
			} else {
				//update uid and updatedTime
				userInfo.setId(thirdIdsInfo.getId());
				userInfo.setUid(req.getUid());
				userInfo.setUpdatedAt(new Date());
				thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(userInfo);
				// 发送更新事件
				thirdPartyPlatformInfoChangeLogService.sendThirdInfoUpdateChangeLog(thirdIdsInfo, userInfo);
			}
		}
	}


	/**
	 * 根据uid查询绑定的第三方用户
	 *
	 * @param thirdPartyPlatform thirdPartyPlatform
	 * @param uid uid
	 * @return List<ThirdIdsGetResp>
	 */
	public List<ThirdIdsGetResp> getThirdPartyPlatformUserByUid(String thirdPartyPlatform, String uid) {
		ThirdPartyPlatformInfoExample example = new ThirdPartyPlatformInfoExample();
		example.createCriteria()
				.andThirdPartyPlatformEqualTo(thirdPartyPlatform)
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name())
				.andUidEqualTo(uid);
		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(example);

		return thirdPartyPlatformInfos.stream().map(info -> {
			ThirdIdsGetResp res = ThirdIdsGetResp.builder().build();
			BeanUtils.copyProperties(info, res);
			return res;
		}).collect(Collectors.toList());
	}


	/**
	 * 根据uid/appId/thirdPartyPlatform查询绑定的第三方用户
	 * 1. 触达根据appid，uid，获取用户微信的openid。
	 * 2. 还有一个wxgateway会调用，不知道干啥的，但是平台类型是抖音。
	 * 由于查询入参有appid，所以新增的数据不会对老逻辑有影响。
	 *
	 * @param appId              appId
	 * @param thirdPartyPlatform thirdPartyPlatform
	 * @param uid                uid
	 * @return return
	 */
	public ThirdIdsGetResp getUserThirdInfoByUidAndAppIdAndThirdPartyPlatform(String appId, String thirdPartyPlatform, String uid) {
		ThirdPartyPlatformInfoExample example = new ThirdPartyPlatformInfoExample();
		example.createCriteria()
				.andThirdPartyPlatformEqualTo(thirdPartyPlatform)
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name())
				.andUidEqualTo(uid)
				.andAppIdEqualTo(appId);
		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(example);

		if (CollectionUtils.isEmpty(thirdPartyPlatformInfos)) return null;
		ThirdIdsGetResp res = ThirdIdsGetResp.builder().build();
		BeanUtils.copyProperties(thirdPartyPlatformInfos.get(0), res);

		return res;
	}

	/**
	 * 根据uid查询最新绑定的第三方用户
	 * 1. 触达根据uid，获取unionid，以便去公众号表获取openid
	 *
	 * @param thirdPartyPlatform thirdPartyPlatform
	 * @param uid                uid
	 * @return ThirdIdsGetResp
	 */
	public ThirdIdsGetResp getLastedThirdPartyPlatformUserByUid(String thirdPartyPlatform, String uid) {
		ThirdPartyPlatformInfoExample example = new ThirdPartyPlatformInfoExample();
		example.createCriteria()
				.andThirdPartyPlatformEqualTo(thirdPartyPlatform)
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name())
				.andUidEqualTo(uid);
		example.setOrderByClause("updated_at desc limit 1");
		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(example);

		if (CollectionUtils.isEmpty(thirdPartyPlatformInfos)) return null;
		ThirdIdsGetResp res = ThirdIdsGetResp.builder().build();
		BeanUtils.copyProperties(thirdPartyPlatformInfos.get(0), res);
		return res;
	}

	/**
	 * 根据uid查询最新绑定的第三方用户
	 * @param thirdPartyPlatform thirdPartyPlatform
	 * @param uid uid
	 * @param appid appid
	 * @return ThirdIdsGetResp
	 */
	public ThirdIdsGetResp getLastedThirdPartyPlatformUserByUidAndAppid(String thirdPartyPlatform, String uid, String appid) {
		ThirdPartyPlatformInfoExample example = new ThirdPartyPlatformInfoExample();
		example.createCriteria()
				.andThirdPartyPlatformEqualTo(thirdPartyPlatform)
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name())
				.andUidEqualTo(uid)
				.andAppIdEqualTo(appid);
		example.setOrderByClause("updated_at desc limit 1");
		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(example);

		if (CollectionUtils.isEmpty(thirdPartyPlatformInfos)) return null;
		ThirdIdsGetResp res = ThirdIdsGetResp.builder().build();
		BeanUtils.copyProperties(thirdPartyPlatformInfos.get(0), res);
		return res;
	}

	/**
	 * 获取抖音私信状态
	 *
	 * @param uid   uid
	 * @param appid appid
	 * @return return
	 */
	public boolean getDouyinDouyinSiXinBindStatus(String uid, String appid) {
		ThirdIdsGetResp lastedThirdPartyPlatformUserByUidAndAppid = getLastedThirdPartyPlatformUserByUidAndAppid(ThirdPartyPlatformEnum.DOUYIN.name(), uid, appid);
		if (lastedThirdPartyPlatformUserByUidAndAppid != null && StringUtils.isNotBlank(lastedThirdPartyPlatformUserByUidAndAppid.getUserSetting())) {

			// 是否包含私信授权信息
			JSONObject siXinBindInfo = JSONObject.parseObject(lastedThirdPartyPlatformUserByUidAndAppid.getUserSetting()).getJSONObject("siXinBindInfo");
			if (siXinBindInfo != null && StringUtils.isNotBlank(siXinBindInfo.getString("expire_time"))) {
				String expireTime = siXinBindInfo.getString("expire_time");
				// 是否过期
				if (StringUtils.isNotBlank(expireTime)) {
					Date date = new Date(Long.parseLong(expireTime) * 1000);
					if (date.after(new Date())) {
						return true;
					}
				}
			}
		}
		return false;
	}
}
