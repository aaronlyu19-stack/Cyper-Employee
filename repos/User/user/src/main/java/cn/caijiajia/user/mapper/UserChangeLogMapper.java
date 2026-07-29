package cn.caijiajia.user.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.user.domain.UserChangeLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * UserChangeLogMapper
 */
@Mapper
public interface UserChangeLogMapper extends BaseMapper<UserChangeLog> {
}
