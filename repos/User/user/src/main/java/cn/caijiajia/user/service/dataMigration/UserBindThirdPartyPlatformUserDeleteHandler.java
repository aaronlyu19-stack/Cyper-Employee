package cn.caijiajia.user.service.dataMigration;

import cn.caijiajia.user.job.DataMigrationIdProductionJob;
import cn.caijiajia.user.mapper.UserBindThirdPartyPlatformUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 清理user_bind_third_party_platform_user表中的数据，以便空跑失败后进行重置
 */
@Service
public class UserBindThirdPartyPlatformUserDeleteHandler implements DataMigrationHandler {

	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;

	@Override
	public void handler(DataMigrationIdProductionJob.DataMigrationIdDto dto) {
		userBindThirdPartyPlatformUserMapper.deleteByPrimaryKey(dto.getId());
	}
}
