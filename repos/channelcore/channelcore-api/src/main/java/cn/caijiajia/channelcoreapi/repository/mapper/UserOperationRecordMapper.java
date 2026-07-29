package cn.caijiajia.channelcoreapi.repository.mapper;

import cn.caijiajia.channelcoreapi.repository.po.UserOperationRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户操作记录
 *
 * @author wangtaotao
 * @date 2025/2/18 17:09
 */
@Mapper
public interface UserOperationRecordMapper extends BaseMapper<UserOperationRecord> {
}
