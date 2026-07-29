package cn.caijiajia.channelcore.repository.mapper;

import cn.caijiajia.channelcore.repository.entity.UserApply;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户进件表(UserApply)表数据库访问层
 *
 * @author makejava
 * @since 2024-08-22 19:51:08
 */
@Mapper
public interface BusUserApplyMapper extends BaseMapper<UserApply> {


}

