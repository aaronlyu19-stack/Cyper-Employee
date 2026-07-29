package cn.caijiajia.user.service;

import cn.caijiajia.user.common.req.ThirdIdsSaveOrUpdateReq;
import cn.caijiajia.user.common.resp.ThirdIdsGetResp;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.utils.doubleWriter.DoubleReaderUtils;
import cn.caijiajia.user.utils.doubleWriter.DoubleWriterUtils;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * ThirdIdsRecordService的代理类。
 */
@Service
public class ThirdIdsRecordProxyService {

	@Autowired
	private ThirdIdsRecordService thirdIdsRecordService;

	@Autowired
	private ThirdIdsRecordNewService thirdIdsRecordNewService;

	@Autowired
	private SwitchConfig switchConfig;

	/**
	 * 抖音私信授权绑定状态
	 * @param jsonObject jsonObject
	 */
	public void saveOrUpdateDouyinSiXinBindStatus(JSONObject jsonObject) {
		DoubleWriterUtils.doubleWriterNoReturn(
				"ThirdIdsRecordProxyService.saveOrUpdateDouyinSiXinBindStatus"
				, switchConfig.getUserThirdUserMiniAppBindDoubleWriter()
				, () -> thirdIdsRecordService.saveOrUpdateDouyinSiXinBindStatus(jsonObject)
				, () -> thirdIdsRecordNewService.saveOrUpdateDouyinSiXinBindStatus(jsonObject)
		);
	}

	/**
	 * 第三方平台用户保存或更新
	 *
	 * @param req req
	 */
	public void saveOrUpdateThirdPartyPlatformUser(ThirdIdsSaveOrUpdateReq req) {
		DoubleWriterUtils.doubleWriterNoReturn(
				"ThirdIdsRecordProxyService.saveOrUpdateThirdPartyPlatformUser"
				, switchConfig.getUserThirdUserMiniAppBindDoubleWriter()
				, () -> thirdIdsRecordService.saveOrUpdateThirdPartyPlatformUser(req)
				, () -> thirdIdsRecordNewService.saveOrUpdateThirdPartyPlatformUser(req)
		);
	}

	/**
	 * 根据uid查询绑定的第三方用户
	 *
	 * @param thirdPartyPlatform thirdPartyPlatform
	 * @param uid                uid
	 * @return List<ThirdIdsGetResp>
	 */
	public List<ThirdIdsGetResp> getThirdPartyPlatformUserByUid(String thirdPartyPlatform, String uid) {
		return DoubleReaderUtils.doubleReaderReturnListObject("ThirdIdsRecordProxyService.getThirdPartyPlatformUserByUid"
				, switchConfig.getUserThirdUserMiniAppBindSwitch()
				, () -> thirdIdsRecordService.getThirdPartyPlatformUserByUid(thirdPartyPlatform, uid)
				, () -> thirdIdsRecordNewService.getThirdPartyPlatformUserByUid(thirdPartyPlatform, uid)
				, "openId"
				, Arrays.asList("unionId")
		);
	}


	/**
	 * 根据uid/appId/thirdPartyPlatform查询绑定的第三方用户
	 *
	 * @param appId              appId
	 * @param thirdPartyPlatform thirdPartyPlatform
	 * @param uid                uid
	 * @return ThirdIdsGetResp
	 */
	public ThirdIdsGetResp getUserThirdInfoByUidAndAppIdAndThirdPartyPlatform(String appId, String thirdPartyPlatform, String uid) {
		return DoubleReaderUtils.doubleReaderReturnObject("ThirdIdsRecordProxyService.getUserThirdInfoByUidAndAppIdAndThirdPartyPlatform"
				, switchConfig.getUserThirdUserMiniAppBindSwitch()
				, () -> thirdIdsRecordService.getUserThirdInfoByUidAndAppIdAndThirdPartyPlatform(appId, thirdPartyPlatform, uid)
				, () -> thirdIdsRecordNewService.getUserThirdInfoByUidAndAppIdAndThirdPartyPlatform(appId, thirdPartyPlatform, uid)
				, Arrays.asList("openId")
		);
	}

	/**
	 * 根据uid查询最新绑定的第三方用户
	 *
	 * @param thirdPartyPlatform thirdPartyPlatform
	 * @param uid                uid
	 * @return ThirdIdsGetResp
	 */
	public ThirdIdsGetResp getLastedThirdPartyPlatformUserByUid(String thirdPartyPlatform, String uid) {
		return DoubleReaderUtils.doubleReaderReturnObject("ThirdIdsRecordProxyService.getLastedThirdPartyPlatformUserByUid"
				, switchConfig.getUserThirdUserMiniAppBindSwitch()
				, () -> thirdIdsRecordService.getLastedThirdPartyPlatformUserByUid(thirdPartyPlatform, uid)
				, () -> thirdIdsRecordNewService.getLastedThirdPartyPlatformUserByUid(thirdPartyPlatform, uid)
				, Arrays.asList("unionId")
		);
	}

	/**
	 * getDouyinDouyinSiXinBindStatus
	 *
	 * @param uid   uid
	 * @param appid appid
	 * @return boolean
	 */
	public boolean getDouyinDouyinSiXinBindStatus(String uid, String appid) {
		return DoubleReaderUtils.doubleReaderReturnBoolean("ThirdIdsRecordProxyService.getDouyinDouyinSiXinBindStatus"
				, switchConfig.getUserThirdUserMiniAppBindSwitch()
				, () -> thirdIdsRecordService.getDouyinDouyinSiXinBindStatus(uid, appid)
				, () -> thirdIdsRecordNewService.getDouyinDouyinSiXinBindStatus(uid, appid)
		);
	}
}
