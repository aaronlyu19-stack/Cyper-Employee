package cn.caijiajia.repayfront.mysql.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.repayfront.mysql.domain.TBizMapChangeLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 白名单变更记录表 Mapper
 * 使用 dal-jdbc-mybatis-plus 通用 DAO
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Mapper
public interface TBizMapChangeLogMapper extends BaseMapper<TBizMapChangeLog> {
}