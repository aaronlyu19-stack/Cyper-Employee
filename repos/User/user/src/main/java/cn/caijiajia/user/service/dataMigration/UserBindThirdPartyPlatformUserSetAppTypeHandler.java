package cn.caijiajia.user.service.dataMigration;

import cn.caijiajia.user.common.constant.ThirdPartyPlatformEnum;
import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.UserBindThirdPartyPlatformUser;
import cn.caijiajia.user.job.DataMigrationIdProductionJob;
import cn.caijiajia.user.mapper.UserBindThirdPartyPlatformUserMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 绑定关系表增加了apptype，需要对他的值进行初始化
 */
@Service
public class UserBindThirdPartyPlatformUserSetAppTypeHandler implements DataMigrationHandler {

	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;

	@Override
	public void handler(DataMigrationIdProductionJob.DataMigrationIdDto dto) {
		UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser1 = userBindThirdPartyPlatformUserMapper.selectByPrimaryKey(dto.getId());
		if (userBindThirdPartyPlatformUser1 != null
				&& StringUtils.isBlank(userBindThirdPartyPlatformUser1.getThirdPartyPlatform())
				&& StringUtils.isBlank(userBindThirdPartyPlatformUser1.getAppType())
		) {

			UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = new UserBindThirdPartyPlatformUser();
			userBindThirdPartyPlatformUser.setThirdPartyPlatform(ThirdPartyPlatformEnum.WEIXIN.name());
			userBindThirdPartyPlatformUser.setAppType(ThirdPartyPlatformAppTypeEnum.MINI_APP.name());
			userBindThirdPartyPlatformUser.setUpdatedAt(userBindThirdPartyPlatformUser1.getUpdatedAt());
			userBindThirdPartyPlatformUser.setId(userBindThirdPartyPlatformUser1.getId());
			userBindThirdPartyPlatformUserMapper.updateByPrimaryKeySelective(userBindThirdPartyPlatformUser);
		}

	}
}
