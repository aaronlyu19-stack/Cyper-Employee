package cn.caijiajia.user.service.dataMigration;

import cn.caijiajia.user.job.DataMigrationIdProductionJob;
import cn.caijiajia.user.mapper.ThirdPartyPlatformInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 清理third_party_platform_info表中的数据，以便空跑失败后进行重置
 */
@Service
public class ThirdPartyPlatformInfoDeleteHandler implements DataMigrationHandler {
	@Autowired
	private ThirdPartyPlatformInfoMapper thirdPartyPlatformInfoMapper;

	@Override
	public void handler(DataMigrationIdProductionJob.DataMigrationIdDto dto) {
		thirdPartyPlatformInfoMapper.deleteByPrimaryKey(dto.getId());
	}
}
