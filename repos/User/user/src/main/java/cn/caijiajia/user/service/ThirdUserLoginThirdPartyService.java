package cn.caijiajia.user.service;

import cn.caijiajia.user.common.req.ThirdIdsSaveOrUpdateReq;
import cn.caijiajia.user.common.resp.ThirdUserBindResp;
import cn.caijiajia.user.constants.BindStatusEnum;
import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.ThirdPartyPlatformInfo;
import cn.caijiajia.user.domain.ThirdPartyPlatformInfoExample;
import cn.caijiajia.user.domain.UserBindThirdPartyPlatformUser;
import cn.caijiajia.user.domain.UserBindThirdPartyPlatformUserExample;
import cn.caijiajia.user.mapper.ThirdPartyPlatformInfoMapper;
import cn.caijiajia.user.mapper.UserBindThirdPartyPlatformUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * ThirdUserLoginThirdPartyService
 */
@Service
@Slf4j
public class ThirdUserLoginThirdPartyService {

	@Autowired
	private ThirdPartyPlatformInfoMapper thirdPartyPlatformInfoMapper;
	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;
	@Autowired
	private ThirdPartyPlatformInfoChangeLogService thirdPartyPlatformInfoChangeLogService;
	/**
	 * 根据openid，获取绑定的用户信息
	 *
	 * @param openId openId
	 * @return 绑定的用户信息
	 */
	public ThirdUserBindResp openIdBindInfo(String openId) {
		UserBindThirdPartyPlatformUserExample userBindThirdPartyPlatformUserExample = new UserBindThirdPartyPlatformUserExample();
		userBindThirdPartyPlatformUserExample.createCriteria()
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name())
				.andOpenIdEqualTo(openId)
				.andBindStatusEqualTo(BindStatusEnum.BIND.name());
		List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(userBindThirdPartyPlatformUserExample);
		UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser;
		if (userBindThirdPartyPlatformUsers.isEmpty()) {
			return null;
		} else {
			userBindThirdPartyPlatformUser = userBindThirdPartyPlatformUsers.get(0);
		}

		// 查询额外信息。
		ThirdPartyPlatformInfoExample example = new ThirdPartyPlatformInfoExample();
		example.createCriteria()
				.andOpenIdEqualTo(openId)
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name());
		List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(example);
		if (!thirdPartyPlatformInfos.isEmpty()) {
			thirdPartyPlatformInfos.sort((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()));
			ThirdPartyPlatformInfo thirdPartyPlatformInfo = thirdPartyPlatformInfos.get(0);
			ThirdUserBindResp thirdUserBindResp = new ThirdUserBindResp();
			thirdUserBindResp.setThirdPartyPlatform(thirdPartyPlatformInfo.getThirdPartyPlatform());
			thirdUserBindResp.setAppType(thirdPartyPlatformInfo.getAppType());
			thirdUserBindResp.setAppId(thirdPartyPlatformInfo.getAppId());
			thirdUserBindResp.setOpenId(thirdPartyPlatformInfo.getOpenId());
			thirdUserBindResp.setUnionId(thirdPartyPlatformInfo.getUnionId());
			thirdUserBindResp.setUid(userBindThirdPartyPlatformUser.getUid());
			thirdUserBindResp.setBindStatus(userBindThirdPartyPlatformUser.getBindStatus());
			thirdUserBindResp.setBindAt(userBindThirdPartyPlatformUser.getBindAt());
			return thirdUserBindResp;
		} else {
			return null;
		}
	}

	/**
	 * saveOrUpdateThirdPartyPlatfom
	 * @param req req
	 */
	public void saveOrUpdateThirdPartyPlatfom(ThirdIdsSaveOrUpdateReq req) {
		// 处理第三方用户主表
		ThirdPartyPlatformInfoExample example = new ThirdPartyPlatformInfoExample();
		example.createCriteria()
				.andOpenIdEqualTo(req.getOpenId())
				.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name());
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
			thirdPartyPlatformInfoMapper.insertSelective(userInfo);
			// 发布创建事件
			thirdPartyPlatformInfoChangeLogService.sendThirdInfoCreateChangeLog(userInfo);
		} else {
			if (Objects.equals(req.getUid(), thirdPartyPlatformInfo.getUid())) {
				// uid没变，那么啥都不用动，只更新一下update时间。
				ThirdPartyPlatformInfo userInfo = new ThirdPartyPlatformInfo();
				userInfo.setId(thirdPartyPlatformInfo.getId());
				userInfo.setUpdatedAt(new Date());
				thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(userInfo);
				// 发送更新事件
				thirdPartyPlatformInfoChangeLogService.sendThirdInfoUpdateChangeLog(thirdPartyPlatformInfo, userInfo);
			} else {
				// 更新uid。
				ThirdPartyPlatformInfo userInfo = new ThirdPartyPlatformInfo();
				userInfo.setId(thirdPartyPlatformInfo.getId());
				userInfo.setUid(req.getUid());
				userInfo.setUpdatedAt(new Date());
				thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(userInfo);
				// 发送更新事件
				thirdPartyPlatformInfoChangeLogService.sendThirdInfoUpdateChangeLog(thirdPartyPlatformInfo, userInfo);
			}
		}
	}

}
