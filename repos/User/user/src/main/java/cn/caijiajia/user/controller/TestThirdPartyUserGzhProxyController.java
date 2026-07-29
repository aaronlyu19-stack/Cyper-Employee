package cn.caijiajia.user.controller;

import cn.caijiajia.user.dao.ThirdPartyUserGzhProxy;
import cn.caijiajia.user.domain.WeixinUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 测试接口
 */
@RestController
@Profile({"local", "dev", "sit"})
public class TestThirdPartyUserGzhProxyController {
	@Autowired
	private ThirdPartyUserGzhProxy thirdPartyUserGzhProxy;

	/**
	 * 保存微信公众号信息
	 *
	 * @param weixin weixin
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/save")
	public int save(@RequestBody WeixinUser weixin) {
		return thirdPartyUserGzhProxy.save(weixin);
	}

	/**
	 * 关注公众号
	 *
	 * @param weixinUser weixinUser
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/follow")
	public int follow(@RequestBody WeixinUser weixinUser) {
		return thirdPartyUserGzhProxy.follow(weixinUser);
	}

	/**
	 * 取消关注
	 *
	 * @param params 包含openId和bindFrom的参数
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/unfollow")
	public int unfollow(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.unfollow(params.get("openId"), params.get("bindFrom"));
	}

	/**
	 * updateUidAndBindatByUnionidAndBindfrom
	 *
	 * @param params 包含uid, unionId, bindAt, bindFrom的参数
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/updateUidAndBindatByUnionidAndBindfrom")
	public int updateUidAndBindatByUnionidAndBindfrom(@RequestBody Map<String, Object> params) {
		return thirdPartyUserGzhProxy.updateUidAndBindatByUnionidAndBindfrom(
				(String) params.get("uid"),
				(String) params.get("unionId"),
				new Date((Long) params.get("bindAt")),
				(String) params.get("bindFrom")
		);
	}

	/**
	 * updateUidByUnionidAndBindfrom
	 *
	 * @param params 包含uid, unionId, bindFrom的参数
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/updateUidByUnionidAndBindfrom")
	public int updateUidByUnionidAndBindfrom(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.updateUidByUnionidAndBindfrom(
				params.get("uid"),
				params.get("unionId"),
				params.get("bindFrom")
		);
	}

	/**
	 * updateWxBindStatus
	 *
	 * @param params 包含uid和bindStatus的参数
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/updateWxBindStatus")
	public int updateWxBindStatus(@RequestBody Map<String, Object> params) {
		return thirdPartyUserGzhProxy.updateWxBindStatus(
				(String) params.get("uid"),
				(Integer) params.get("bindStatus")
		);
	}

	/**
	 * delWechatData
	 *
	 * @param params params
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/delWechatData")
	public int delWechatData(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.delWechatData(params.get("uid"));
	}

	/**
	 * updateUnionIdById
	 *
	 * @param params 包含unionId和id的参数
	 * @return void
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/updateUnionIdById")
	public void updateUnionIdById(@RequestBody Map<String, Object> params) {
		thirdPartyUserGzhProxy.updateUnionIdById(
				(String) params.get("unionId"),
				((Number) params.get("id")).longValue()
		);
	}


	/**
	 * getUidByUnionId
	 *
	 * @param params 包含unionId和bindStatus的参数
	 * @return String
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/getUidByUnionId")
	public String getUidByUnionId(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.getUidByUnionId(
				params.get("unionId"),
				Integer.valueOf(params.get("bindStatus"))
		);
	}

	/**
	 * getOpenIdByUidAndBindFrom
	 *
	 * @param params 包含uid和bindFrom的参数
	 * @return String
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/getOpenIdByUidAndBindFrom")
	public String getOpenIdByUidAndBindFrom(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.getOpenIdByUidAndBindFrom(
				params.get("uid"),
				params.get("bindFrom")
		);
	}

	/**
	 * getOpenIdByUnionIdAndBindFrom
	 *
	 * @param params 包含unionId和bindFrom的参数
	 * @return String
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/getOpenIdByUnionIdAndBindFrom")
	public String getOpenIdByUnionIdAndBindFrom(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.getOpenIdByUnionIdAndBindFrom(
				params.get("unionId"),
				params.get("bindFrom")
		);
	}

	/**
	 * getByOpenId
	 *
	 * @param openId openId
	 * @return WeixinUser
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/getByOpenId")
	public WeixinUser getByOpenId(@RequestParam("openId") String openId) {
		return thirdPartyUserGzhProxy.getByOpenId(openId);
	}

	/**
	 * getWinxinUserByOpenId
	 *
	 * @param openId openId
	 * @return WeixinUser
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/getWinxinUserByOpenId")
	public WeixinUser getWinxinUserByOpenId(@RequestParam("openId") String openId) {
		return thirdPartyUserGzhProxy.getWinxinUserByOpenId(openId);
	}

	/**
	 * getBindFromByUid
	 *
	 * @param params 包含uid和bindStatus的参数
	 * @return List<String>
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/getBindFromByUid")
	public List<String> getBindFromByUid(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.getBindFromByUid(
				params.get("uid"),
				Integer.valueOf(params.get("bindStatus"))
		);
	}

	/**
	 * getBindFollowFromByUid
	 *
	 * @param uid uid
	 * @return List<Map<String, String>>
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/getBindFollowFromByUid")
	public List<Map<String, String>> getBindFollowFromByUid(@RequestParam("uid") String uid) {
		return thirdPartyUserGzhProxy.getBindFollowFromByUid(uid);
	}

	/**
	 * countBindByUidAndBindFrom
	 *
	 * @param params 包含uid, bindFrom和bindStatus的参数
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/countBindByUidAndBindFrom")
	public int countBindByUidAndBindFrom(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.countBindByUidAndBindFrom(
				params.get("uid"),
				params.get("bindFrom"),
				Integer.valueOf(params.get("bindStatus"))
		);
	}

	/**
	 * countHbBindByUidAndBindFrom
	 *
	 * @param params 包含uid, bindFroms和bindStatus的参数
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/countHbBindByUidAndBindFrom")
	public int countHbBindByUidAndBindFrom(@RequestBody Map<String, Object> params) {
		return thirdPartyUserGzhProxy.countHbBindByUidAndBindFrom(
				(String) params.get("uid"),
				(List<String>) params.get("bindFroms"),
				(Integer) params.get("bindStatus")
		);
	}

	/**
	 * countFollowedHbWeixin
	 *
	 * @param params 包含uid和bindFrom的参数
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/countFollowedHbWeixin")
	public int countFollowedHbWeixin(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.countFollowedHbWeixin(
				params.get("uid"),
				params.get("bindFrom")
		);
	}

	/**
	 * countWxBindStatus
	 *
	 * @param params 包含uid和bindStatus的参数
	 * @return int
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/countWxBindStatus")
	public int countWxBindStatus(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.countWxBindStatus(
				params.get("uid"),
				Integer.valueOf(params.get("bindStatus"))
		);
	}

	/**
	 * getOpenidByUid
	 *
	 * @param uid uid
	 * @return List<String>
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/getOpenidByUid")
	public List<String> getOpenidByUid(@RequestParam("uid") String uid) {
		return thirdPartyUserGzhProxy.getOpenidByUid(uid);
	}

	/**
	 * selectByUnionIds
	 *
	 * @param unionIds unionIds
	 * @return List<WeixinUser>
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/selectByUnionIds")
	public List<WeixinUser> selectByUnionIds(@RequestBody List<String> unionIds) {
		return thirdPartyUserGzhProxy.selectByUnionIds(unionIds);
	}

	/**
	 * selectByUid
	 *
	 * @param uid uid
	 * @return List<WeixinUser>
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/selectByUid")
	public List<WeixinUser> selectByUid(@RequestParam("uid") String uid) {
		return thirdPartyUserGzhProxy.selectByUid(uid);
	}

	/**
	 * getFollowInfoByOpenidAndAppId
	 *
	 * @param params 包含openId和appId的参数
	 * @return String
	 */
	@PostMapping("/test/testThirdPartyUserGzhProxy/getFollowInfoByOpenidAndAppId")
	public String getFollowInfoByOpenidAndAppId(@RequestBody Map<String, String> params) {
		return thirdPartyUserGzhProxy.getFollowInfoByOpenidAndAppId(
				params.get("openId"),
				params.get("appId")
		);
	}
}