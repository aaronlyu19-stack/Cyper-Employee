package cn.caijiajia.channelcoreapi.repository.mapper;

import cn.caijiajia.channelcoreapi.repository.po.AccessRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <pre>
 * 撞库记录mapper
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@Mapper
public interface AccessRecordMapper extends BaseMapper<AccessRecord> {

}
