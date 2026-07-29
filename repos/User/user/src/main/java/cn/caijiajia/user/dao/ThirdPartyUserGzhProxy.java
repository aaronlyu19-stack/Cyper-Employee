package cn.caijiajia.user.dao;

import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.domain.WeixinUser;
import cn.caijiajia.user.mapper.WeixinUserMapper;
import cn.caijiajia.user.service.ThirdPartyGzhFollowAndBindService;
import cn.caijiajia.user.utils.doubleWriter.DoubleReaderUtils;
import cn.caijiajia.user.utils.doubleWriter.DoubleWriterUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 第三方账号，公众号关注绑定代理。
 */
@Service
@Slf4j
public class ThirdPartyUserGzhProxy {
	@Autowired
	private ThirdPartyGzhFollowAndBindService thirdPartyGzhFollowAndBindService;
	@Autowired
	private WeixinUserMapper weixinUserMapper;
	@Autowired
	private SwitchConfig switchConfig;


	/**
	 * 保存微信公众号信息
	 *
	 * @param weixin weixin
	 * @return int
	 */
	public int save(WeixinUser weixin) {
		return DoubleWriterUtils.doubleWriterReturnInt(
				"ThirdPartyUserGzhProxy.save"
				, switchConfig.getUserThirdPartyGzhDoubleWriter()
				, () -> weixinUserMapper.save(weixin)
				, () -> thirdPartyGzhFollowAndBindService.save(weixin));
	}

	/**
	 * 关注公众号
	 *
	 * @param weixinUser weixinUser
	 * @return int
	 */
	public int follow(WeixinUser weixinUser) {
		return DoubleWriterUtils.doubleWriterReturnInt(
				"ThirdPartyUserGzhProxy.follow"
				, switchConfig.getUserThirdPartyGzhDoubleWriter()
				, () -> weixinUserMapper.follow(weixinUser)
				, () -> thirdPartyGzhFollowAndBindService.follow(weixinUser));
	}

	/**
	 * 取消关注
	 *
	 * @param openId   openId
	 * @param bindFrom bindFrom
	 * @return int
	 */
	public int unfollow(String openId, String bindFrom) {
		return DoubleWriterUtils.doubleWriterReturnInt(
				"ThirdPartyUserGzhProxy.unfollow"
				, switchConfig.getUserThirdPartyGzhDoubleWriter()
				, () -> weixinUserMapper.unfollow(openId, bindFrom)
				, () -> thirdPartyGzhFollowAndBindService.unfollow(openId, bindFrom));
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
		return DoubleWriterUtils.doubleWriterReturnInt(
				"ThirdPartyUserGzhProxy.updateUidAndBindatByUnionidAndBindfrom"
				, switchConfig.getUserThirdPartyGzhDoubleWriter()
				, () -> weixinUserMapper.updateUidAndBindatByUnionidAndBindfrom(uid, unionId, bindAt, bindFrom)
				, () -> thirdPartyGzhFollowAndBindService.updateUidAndBindatByUnionidAndBindfrom(uid, unionId, bindAt, bindFrom));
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
		return DoubleWriterUtils.doubleWriterReturnInt(
				"ThirdPartyUserGzhProxy.updateUidByUnionidAndBindfrom"
				, switchConfig.getUserThirdPartyGzhDoubleWriter()
				, () -> weixinUserMapper.updateUidByUnionidAndBindfrom(uid, unionId, bindFrom)
				, () -> thirdPartyGzhFollowAndBindService.updateUidByUnionidAndBindfrom(uid, unionId, bindFrom));
	}

	/**
	 * updateWxBindStatus
	 *  无调用量
	 * @param uid        uid
	 * @param bindStatus bindStatus
	 * @return int
	 */
	public int updateWxBindStatus(String uid, Integer bindStatus) {
		return DoubleWriterUtils.doubleWriterReturnInt(
				"ThirdPartyUserGzhProxy.updateWxBindStatus"
				, switchConfig.getUserThirdPartyGzhDoubleWriter()
				, () -> weixinUserMapper.updateWxBindStatus(uid, bindStatus)
				, () -> thirdPartyGzhFollowAndBindService.updateWxBindStatus(uid, bindStatus));
	}

	/**
	 * delWechatData
	 *
	 * @param uid uid
	 * @return int
	 */
	public int delWechatData(String uid) {
		return DoubleWriterUtils.doubleWriterReturnInt(
				"ThirdPartyUserGzhProxy.delWechatData"
				, switchConfig.getUserThirdPartyGzhDoubleWriter()
				, () -> weixinUserMapper.delWechatData(uid)
				, () -> thirdPartyGzhFollowAndBindService.delWechatData(uid));
	}

	/**
	 * updateUnionIdById
	 * 无使用方
	 * @param unionId unionId
	 * @param id      id
	 */
	public void updateUnionIdById(String unionId, Long id) {
		DoubleWriterUtils.doubleWriterNoReturn(
				"ThirdPartyUserGzhProxy.updateUnionIdById"
				, switchConfig.getUserThirdPartyGzhDoubleWriter()
				, () -> weixinUserMapper.updateUnionIdById(unionId, id)
				, () -> thirdPartyGzhFollowAndBindService.updateUnionIdById(unionId, id));
	}

	/**
	 * updateUid
	 * 无调用
	 * @param uid     uid
	 * @param unionId unionId
	 * @return int
	 */
	public int updateUid(String uid, String unionId) {
		return DoubleWriterUtils.doubleWriterReturnInt(
				"ThirdPartyUserGzhProxy.updateUid"
				, switchConfig.getUserThirdPartyGzhDoubleWriter()
				, () -> weixinUserMapper.updateUid(uid, unionId)
				, () -> thirdPartyGzhFollowAndBindService.updateUid(uid, unionId));


	}

	/**
	 * getUidByUnionId
	 *
	 * @param unionId    unionId
	 * @param bindStatus bindStatus
	 * @return String
	 */
	public String getUidByUnionId(String unionId, Integer bindStatus) {
		return DoubleReaderUtils.doubleReaderReturnString(
				"ThirdPartyUserGzhProxy.getUidByUnionId"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.getUidByUnionId(unionId, bindStatus)
				, () -> thirdPartyGzhFollowAndBindService.getUidByUnionId(unionId, bindStatus));
	}

	/**
	 * getOpenIdByUidAndBindFrom
	 *
	 * @param uid      uid
	 * @param bindFrom bindFrom
	 * @return String
	 */
	public String getOpenIdByUidAndBindFrom(String uid, String bindFrom) {
		return DoubleReaderUtils.doubleReaderReturnString(
				"ThirdPartyUserGzhProxy.getOpenIdByUidAndBindFrom"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.getOpenIdByUidAndBindFrom(uid, bindFrom)
				, () -> thirdPartyGzhFollowAndBindService.getOpenIdByUidAndBindFrom(uid, bindFrom));
	}

	/**
	 * getOpenIdByUnionIdAndBindFrom
	 *
	 * @param unionId  unionId
	 * @param bindFrom bindFrom
	 * @return String
	 */
	public String getOpenIdByUnionIdAndBindFrom(String unionId, String bindFrom) {
		return DoubleReaderUtils.doubleReaderReturnString(
				"ThirdPartyUserGzhProxy.getOpenIdByUnionIdAndBindFrom"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.getOpenIdByUnionIdAndBindFrom(unionId, bindFrom)
				, () -> thirdPartyGzhFollowAndBindService.getOpenIdByUnionIdAndBindFrom(unionId, bindFrom));
	}

	/**
	 * getByOpenId
	 *
	 * @param openId openId
	 * @return WeixinUser
	 */
	public WeixinUser getByOpenId(String openId) {
		return DoubleReaderUtils.doubleReaderReturnObject(
				"ThirdPartyUserGzhProxy.getByOpenId"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.getByOpenId(openId)
				, () -> thirdPartyGzhFollowAndBindService.getByOpenId(openId)
				, Arrays.asList("uid", "nickname"));
	}

	/**
	 * getWinxinUserByOpenId
	 *
	 * @param openId openId
	 * @return WeixinUser
	 */
	public WeixinUser getWinxinUserByOpenId(String openId) {
		return DoubleReaderUtils.doubleReaderReturnObject(
				"ThirdPartyUserGzhProxy.getWinxinUserByOpenId"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.getWinxinUserByOpenId(openId)
				, () -> thirdPartyGzhFollowAndBindService.getWinxinUserByOpenId(openId)
				, Arrays.asList("unionId", "uid"));
	}

	/**
	 * getBindFromByUid
	 *
	 * @param uid        uid
	 * @param bindStatus bindStatus
	 * @return List<String>
	 */
	public List<String> getBindFromByUid(String uid, Integer bindStatus) {
		return DoubleReaderUtils.doubleReaderReturnListString(
				"ThirdPartyUserGzhProxy.getBindFromByUid"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.getBindFromByUid(uid, bindStatus)
				, () -> thirdPartyGzhFollowAndBindService.getBindFromByUid(uid, bindStatus)
		);
	}

	/**
	 * getBindFollowFromByUid
	 * 无调用量
	 * @param uid uid
	 * @return List<Map < String, String>>
	 */
	public List<Map<String, String>> getBindFollowFromByUid(String uid) {
		return DoubleReaderUtils.doubleReaderReturnListObject(
				"ThirdPartyUserGzhProxy.getBindFollowFromByUid"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.getBindFollowFromByUid(uid)
				, () -> thirdPartyGzhFollowAndBindService.getBindFollowFromByUid(uid)
				, "bindFrom"
				, Arrays.asList("bindFrom", "status")
		);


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
		return DoubleReaderUtils.doubleReaderReturnInt(
				"ThirdPartyUserGzhProxy.countBindByUidAndBindFrom"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.countBindByUidAndBindFrom(uid, bindFrom, bindStatus)
				, () -> thirdPartyGzhFollowAndBindService.countBindByUidAndBindFrom(uid, bindFrom, bindStatus));
	}

	/**
	 * countHbBindByUidAndBindFrom
	 * 无调用量
	 * @param uid        uid
	 * @param bindFroms  bindFroms
	 * @param bindStatus bindStatus
	 * @return int
	 */
	public int countHbBindByUidAndBindFrom(String uid, List<String> bindFroms, Integer bindStatus) {
		return DoubleReaderUtils.doubleReaderReturnInt(
				"ThirdPartyUserGzhProxy.countHbBindByUidAndBindFrom"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.countHbBindByUidAndBindFrom(uid, bindFroms, bindStatus)
				, () -> thirdPartyGzhFollowAndBindService.countHbBindByUidAndBindFrom(uid, bindFroms, bindStatus));
	}

	/**
	 * countFollowedHbWeixin
	 *
	 * @param uid      uid
	 * @param bindFrom bindFrom
	 * @return int
	 */
	public int countFollowedHbWeixin(String uid, String bindFrom) {
		return DoubleReaderUtils.doubleReaderReturnInt(
				"ThirdPartyUserGzhProxy.countFollowedHbWeixin"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.countFollowedHbWeixin(uid, bindFrom)
				, () -> thirdPartyGzhFollowAndBindService.countFollowedHbWeixin(uid, bindFrom));

	}

	/**
	 * countWxBindStatus
	 *
	 * @param uid        uid
	 * @param bindStatus bindStatus
	 * @return int
	 */
	public int countWxBindStatus(String uid, Integer bindStatus) {
		return DoubleReaderUtils.doubleReaderReturnInt(
				"ThirdPartyUserGzhProxy.countWxBindStatus"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.countWxBindStatus(uid, bindStatus)
				, () -> thirdPartyGzhFollowAndBindService.countWxBindStatus(uid, bindStatus));

	}

	/**
	 * getOpenidByUid
	 * 无调用量
	 * @param uid uid
	 * @return List<String>
	 */
	public List<String> getOpenidByUid(String uid) {
		return DoubleReaderUtils.doubleReaderReturnListString(
				"ThirdPartyUserGzhProxy.getOpenidByUid"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.getOpenidByUid(uid)
				, () -> thirdPartyGzhFollowAndBindService.getOpenidByUid(uid)
		);
	}

	/**
	 * selectByUnionIds
	 *
	 * @param unionIds unionIds
	 * @return List<WeixinUser>
	 */
	public List<WeixinUser> selectByUnionIds(List<String> unionIds) {
		return DoubleReaderUtils.doubleReaderReturnListObject(
				"ThirdPartyUserGzhProxy.selectByUnionIds"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.selectByUnionIds(unionIds)
				, () -> thirdPartyGzhFollowAndBindService.selectByUnionIds(unionIds)
				, "createdAt"
				, Arrays.asList("nickname")
		);
	}


	/**
	 * selectByUid
	 *
	 * @param uid uid
	 * @return List<WeixinUser>
	 */
	public List<WeixinUser> selectByUid(String uid) {
		return DoubleReaderUtils.doubleReaderReturnListObject(
				"ThirdPartyUserGzhProxy.selectByUid"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.selectByUid(uid)
				, () -> thirdPartyGzhFollowAndBindService.selectByUid(uid)
				, "createdAt"
				, Arrays.asList("nickname")
		);
	}

	/**
	 * getFollowInfoByOpenidAndAppId
	 *
	 * @param openId openId
	 * @param appId  appId
	 * @return String
	 */
	public String getFollowInfoByOpenidAndAppId(String openId, String appId) {
		return DoubleReaderUtils.doubleReaderReturnString(
				"ThirdPartyUserGzhProxy.getFollowInfoByOpenidAndAppId"
				, switchConfig.getUserThirdPartyGzhCheck()
				, () -> weixinUserMapper.getFollowInfoByOpenidAndAppId(openId, appId)
				, () -> thirdPartyGzhFollowAndBindService.getFollowInfoByOpenidAndAppId(openId, appId)
		);
	}
}
