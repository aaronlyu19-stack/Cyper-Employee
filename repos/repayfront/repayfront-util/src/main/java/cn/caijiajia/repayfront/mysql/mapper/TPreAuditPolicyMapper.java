package cn.caijiajia.repayfront.mysql.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.repayfront.mysql.domain.TPreAuditPolicy;
import org.apache.ibatis.annotations.Mapper;

/**
 * 预审规则表 Mapper
 * 使用 dal-jdbc-mybatis-plus 通用 DAO
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Mapper
public interface TPreAuditPolicyMapper extends BaseMapper<TPreAuditPolicy> {
}