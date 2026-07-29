package cn.caijiajia.user.service.dataMigration;

import cn.caijiajia.user.job.DataMigrationIdProductionJob;
import cn.caijiajia.user.mapper.ThirdPartyPlatformUserFollowMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 清理third_party_platform_user_follow表中的数据，以便空跑失败后进行重置
 */
@Service
public class ThirdPartyPlatformUserFollowDeleteHandler implements DataMigrationHandler {

	@Autowired
	private ThirdPartyPlatformUserFollowMapper thirdPartyPlatformUserFollowMapper;

	@Override
	public void handler(DataMigrationIdProductionJob.DataMigrationIdDto dto) {
		thirdPartyPlatformUserFollowMapper.deleteByPrimaryKey(dto.getId());
	}
}
