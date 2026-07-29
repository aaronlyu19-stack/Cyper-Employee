package cn.caijiajia.user.service.dataMigration;

import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.ThirdPartyPlatformInfo;
import cn.caijiajia.user.job.DataMigrationIdProductionJob;
import cn.caijiajia.user.mapper.ThirdPartyPlatformInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 清理third_party_platform_info表中的公众号数据
 */
@Service
public class ThirdPartyPlatformInfoDeleteGzhHandler implements DataMigrationHandler {
	@Autowired
	private ThirdPartyPlatformInfoMapper thirdPartyPlatformInfoMapper;

	@Override
	public void handler(DataMigrationIdProductionJob.DataMigrationIdDto dto) {
		// 清理third_party_platform_info表中的公众号数据
		ThirdPartyPlatformInfo thirdPartyPlatformInfo = thirdPartyPlatformInfoMapper.selectByPrimaryKey(dto.getId());
		if (Objects.equals(thirdPartyPlatformInfo.getAppType(), ThirdPartyPlatformAppTypeEnum.GZH.name())) {
			thirdPartyPlatformInfoMapper.deleteByPrimaryKey(dto.getId());
		}
	}
}
