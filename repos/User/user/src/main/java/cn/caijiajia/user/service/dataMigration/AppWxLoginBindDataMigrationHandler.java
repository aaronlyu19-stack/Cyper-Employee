package cn.caijiajia.user.service.dataMigration;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.constant.ThirdPartyPlatformEnum;
import cn.caijiajia.user.constants.BindStatusEnum;
import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.*;
import cn.caijiajia.user.job.DataMigrationIdProductionJob;
import cn.caijiajia.user.mapper.ThirdPartyPlatformInfoMapper;
import cn.caijiajia.user.mapper.UserBindThirdPartyPlatformUserMapper;
import cn.caijiajia.user.mapper.UserWeixinInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * app微信绑定数据迁移
 */
@Slf4j
@Service
public class AppWxLoginBindDataMigrationHandler implements DataMigrationHandler {

	@Autowired
	private UserWeixinInfoMapper userWeixinInfoMapper;
	@Autowired
	private ThirdPartyPlatformInfoMapper thirdPartyPlatformInfoMapper;
	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;
	@Autowired
	private DistributedLock distributedLock;

	@Override
	public void handler(DataMigrationIdProductionJob.DataMigrationIdDto dto) {
		UserWeixinInfo userWeixinInfo = userWeixinInfoMapper.selectByPrimaryKey(Math.toIntExact(dto.getId()));
		if (userWeixinInfo == null) {
			return;
		}
		try {
			distributedLock.lock("AppWxLoginBindDataMigrationHandler" + userWeixinInfo.getOpenId());
			// 根据openid查询出所有数据。
			UserWeixinInfoExample example = new UserWeixinInfoExample();
			example.createCriteria().andOpenIdEqualTo(userWeixinInfo.getOpenId());
			example.setOrderByClause("updated_at desc");
			List<UserWeixinInfo> userWeixinInfos = userWeixinInfoMapper.selectByExample(example);

			// 判断主表中是否存在这个openid的数据
			ThirdPartyPlatformInfoExample thirdPartyPlatformInfoExample = new ThirdPartyPlatformInfoExample();
			thirdPartyPlatformInfoExample.createCriteria()
					.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
					.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.APP.name())
					.andOpenIdEqualTo(userWeixinInfo.getOpenId());

			List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(thirdPartyPlatformInfoExample);
			if (thirdPartyPlatformInfos.isEmpty()) {
				UserWeixinInfo userWeixinInfo1 = userWeixinInfos.get(0);
				ThirdPartyPlatformInfo thirdPartyPlatformInfo = new ThirdPartyPlatformInfo();
				thirdPartyPlatformInfo.setThirdPartyPlatform(ThirdPartyPlatformEnum.WEIXIN.name());
				thirdPartyPlatformInfo.setAppType(ThirdPartyPlatformAppTypeEnum.APP.name());
				thirdPartyPlatformInfo.setAppId("appId:" + UUID.randomUUID());
				thirdPartyPlatformInfo.setOpenId(userWeixinInfo1.getOpenId());
				thirdPartyPlatformInfo.setUnionId(userWeixinInfo1.getUnionId());
				thirdPartyPlatformInfo.setUserInfo(userWeixinInfo1.getUserInfo());
				thirdPartyPlatformInfo.setCreatedAt(userWeixinInfo1.getCreatedAt());
				thirdPartyPlatformInfo.setUpdatedAt(userWeixinInfo1.getUpdatedAt());
				thirdPartyPlatformInfoMapper.insertSelective(thirdPartyPlatformInfo);
			}

			// 判断关联表中，是否存在uid和openid的关系。
			for (UserWeixinInfo weixinInfo : userWeixinInfos) {
				String uid = weixinInfo.getUid();
				String openId = weixinInfo.getOpenId();
				Boolean bindStatus = weixinInfo.getBindStatus();

				if (StringUtils.isNotBlank(uid)) {
					UserBindThirdPartyPlatformUserExample userBindThirdPartyPlatformUserExample = new UserBindThirdPartyPlatformUserExample();
					userBindThirdPartyPlatformUserExample.createCriteria()
							.andThirdPartyPlatformEqualTo(ThirdPartyPlatformEnum.WEIXIN.name())
							.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.APP.name())
							.andUidEqualTo(uid)
							.andOpenIdEqualTo(openId);

					List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(userBindThirdPartyPlatformUserExample);
					if (userBindThirdPartyPlatformUsers.isEmpty()) {
						// 不存在关联关系，则插入。
						UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = new UserBindThirdPartyPlatformUser();
						userBindThirdPartyPlatformUser.setThirdPartyPlatform(ThirdPartyPlatformEnum.WEIXIN.name());
						userBindThirdPartyPlatformUser.setAppType(ThirdPartyPlatformAppTypeEnum.APP.name());
						userBindThirdPartyPlatformUser.setUid(uid);
						userBindThirdPartyPlatformUser.setOpenId(openId);
						userBindThirdPartyPlatformUser.setBindStatus(bindStatus == Boolean.TRUE ? BindStatusEnum.BIND.name() : BindStatusEnum.UNBIND.name());
						userBindThirdPartyPlatformUser.setBindAt(weixinInfo.getBindAt());
						userBindThirdPartyPlatformUser.setCreatedAt(weixinInfo.getCreatedAt());
						userBindThirdPartyPlatformUser.setUpdatedAt(weixinInfo.getUpdatedAt());
						userBindThirdPartyPlatformUserMapper.insertSelective(userBindThirdPartyPlatformUser);
					} else {
						// 存在，则更新关系。
						UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = userBindThirdPartyPlatformUsers.get(0);
						// 更新
						UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
						forUpdate.setId(userBindThirdPartyPlatformUser.getId());
						forUpdate.setBindStatus(bindStatus == Boolean.TRUE ? BindStatusEnum.BIND.name() : BindStatusEnum.UNBIND.name());
						forUpdate.setBindAt(weixinInfo.getBindAt());
						userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(forUpdate);
					}
				}
			}

		} finally {
			distributedLock.unlock("AppWxLoginBindDataMigrationHandler" + userWeixinInfo.getOpenId());
		}

	}
}
