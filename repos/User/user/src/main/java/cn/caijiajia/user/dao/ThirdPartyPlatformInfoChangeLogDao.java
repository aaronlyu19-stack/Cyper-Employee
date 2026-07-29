package cn.caijiajia.user.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.user.domain.ThirdPartyPlatformInfoChangeLog;
import cn.caijiajia.user.mapper.ThirdPartyPlatformInfoChangeLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 第三方平台信息变更Dao
 */
@Repository
public class ThirdPartyPlatformInfoChangeLogDao {

	@Autowired
	private ThirdPartyPlatformInfoChangeLogMapper thirdPartyPlatformInfoChangeLogMapper;


	/**
	 * 批量保存
	 *
	 * @param thirdPartyPlatformInfoChangeLogList thirdPartyPlatformInfoChangeLogList
	 * @return int
	 */
	public int batchSave(List<ThirdPartyPlatformInfoChangeLog> thirdPartyPlatformInfoChangeLogList) {
		return thirdPartyPlatformInfoChangeLogMapper.saveAllByHints(thirdPartyPlatformInfoChangeLogList, new Hints<>().ignoreNullValue(true));
	}

}
