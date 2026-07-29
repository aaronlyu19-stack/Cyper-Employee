package cn.caijiajia.user.service.dataMigration;

import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.UserBindThirdPartyPlatformUser;
import cn.caijiajia.user.job.DataMigrationIdProductionJob;
import cn.caijiajia.user.mapper.UserBindThirdPartyPlatformUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 清理user_bind_third_party_platform_user表中的公众号数据，以便空跑失败后进行重置
 */
@Service
public class UserBindThirdPartyPlatformUserDeleteGzhHandler implements DataMigrationHandler {

	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;

	@Override
	public void handler(DataMigrationIdProductionJob.DataMigrationIdDto dto) {
		// 清理user_bind_third_party_platform_user表中的公众号数据，以便空跑失败后进行重置
		UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = userBindThirdPartyPlatformUserMapper.selectByPrimaryKey(dto.getId());
		if (Objects.equals(userBindThirdPartyPlatformUser.getAppType(), ThirdPartyPlatformAppTypeEnum.GZH.name())) {
			userBindThirdPartyPlatformUserMapper.deleteByPrimaryKey(dto.getId());
		}
	}
}
