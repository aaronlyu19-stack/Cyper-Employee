package cn.caijiajia.user.service.dataMigration;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.constant.ThirdPartyPlatformEnum;
import cn.caijiajia.user.constants.BindStatusEnum;
import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.*;
import cn.caijiajia.user.job.DataMigrationIdProductionJob;
import cn.caijiajia.user.mapper.ThirdPartyPlatformInfoMapper;
import cn.caijiajia.user.mapper.ThirdPartyPlatformUserFollowMapper;
import cn.caijiajia.user.mapper.UserBindThirdPartyPlatformUserMapper;
import cn.caijiajia.user.mapper.WeixinUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 微信关注绑定数据迁移
 */
@Service
@Slf4j
public class WxFollowBindDataMigrationHandler implements DataMigrationHandler {

	@Autowired
	private WeixinUserMapper weixinUserMapper;
	@Autowired
	private ThirdPartyPlatformInfoMapper thirdPartyPlatformInfoMapper;
	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;
	@Autowired
	private ThirdPartyPlatformUserFollowMapper thirdPartyPlatformUserFollowMapper;
	@Autowired
	private DistributedLock distributedLock;

	@Override
	public void handler(DataMigrationIdProductionJob.DataMigrationIdDto dto) {
		WeixinUser weixinUser = weixinUserMapper.selectById(Math.toIntExact(dto.getId()));
		if (weixinUser != null) {
			try {
				distributedLock.lock("WxFollowBindDataMigrationHandler" + weixinUser.getOpenId());
				// 判断主表中是否有数据存在。
				// 不存在则插入。
				ThirdPartyPlatformInfoExample thirdPartyPlatformInfoExample = new ThirdPartyPlatformInfoExample();
				thirdPartyPlatformInfoExample.createCriteria()
						.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
						.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.GZH.name())
						.andOpenIdEqualTo(weixinUser.getOpenId());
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
					thirdPartyPlatformInfo.setCreatedAt(weixinUser.getCreatedAt());
					thirdPartyPlatformInfo.setUpdatedAt(weixinUser.getUpdatedAt());
					thirdPartyPlatformInfo.setUserInfo(weixinUser.getUserInfo());
					thirdPartyPlatformInfoMapper.insertSelective(thirdPartyPlatformInfo);
				}

				// 如果uid不为空，判断关联表中数据是否存在。
				// 不存在则插入。
				// 存在的话，理论上来说uid是一致的，所以不需要更新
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
						userBindThirdPartyPlatformUser.setBindStatus((weixinUser.getBindStatus() != null && weixinUser.getBindStatus() == 1) ? BindStatusEnum.BIND.name() : BindStatusEnum.UNBIND.name());
						userBindThirdPartyPlatformUser.setBindAt(weixinUser.getBindAt());
						userBindThirdPartyPlatformUser.setCreatedAt(weixinUser.getCreatedAt());
						userBindThirdPartyPlatformUser.setUpdatedAt(weixinUser.getUpdatedAt());
						userBindThirdPartyPlatformUserMapper.insertSelective(userBindThirdPartyPlatformUser);
					}
				}

				// 如果关注状态不为空，判断关注表中是否有数据存在
				// 不存在则插入
				// 如果存在，理论上来说状态是一致的。
				if (StringUtils.isNotBlank(weixinUser.getStatus())) {
					ThirdPartyPlatformUserFollowExample thirdPartyPlatformUserFollowExample = new ThirdPartyPlatformUserFollowExample();
					thirdPartyPlatformUserFollowExample.createCriteria()
							.andOpenIdEqualTo(weixinUser.getOpenId());
					List<ThirdPartyPlatformUserFollow> thirdPartyPlatformUserFollows = thirdPartyPlatformUserFollowMapper.selectByExample(thirdPartyPlatformUserFollowExample);
					if (thirdPartyPlatformUserFollows.isEmpty()) {
						ThirdPartyPlatformUserFollow thirdPartyPlatformUserFollow = new ThirdPartyPlatformUserFollow();
						thirdPartyPlatformUserFollow.setOpenId(weixinUser.getOpenId());
						thirdPartyPlatformUserFollow.setFollowStatus(weixinUser.getStatus());
						thirdPartyPlatformUserFollow.setFirstFollowAt(weixinUser.getFirstFollowAt());
						thirdPartyPlatformUserFollow.setLastUnfollowAt(weixinUser.getLastUnfollowAt());
						thirdPartyPlatformUserFollow.setCreatedAt(weixinUser.getCreatedAt());
						thirdPartyPlatformUserFollow.setUpdatedAt(weixinUser.getUpdatedAt());
						thirdPartyPlatformUserFollowMapper.insertSelective(thirdPartyPlatformUserFollow);
					}
				}
			} finally {
				distributedLock.unlock("WxFollowBindDataMigrationHandler" + weixinUser.getOpenId());
			}
		}
	}
}
