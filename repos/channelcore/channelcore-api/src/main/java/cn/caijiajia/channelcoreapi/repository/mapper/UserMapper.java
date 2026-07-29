package cn.caijiajia.channelcoreapi.repository.mapper;

import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <pre>
 * 用户映射mapper
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@Mapper
public interface UserMapper extends BaseMapper<UserMapping> {
}
