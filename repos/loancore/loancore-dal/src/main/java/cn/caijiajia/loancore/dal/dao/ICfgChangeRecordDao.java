package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.CfgChangeRecordDO;

import java.util.Optional;

/**
 * <pre>
 * 配置变更日志存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ICfgChangeRecordDao extends IBaseDao {

    /**
     * 保存配置变更日志
     *
     * @param cfgChangeRecordDO 配置变更日志
     */
    void save(CfgChangeRecordDO cfgChangeRecordDO);

    /**
     * 根据变更编号查询配置变更日志
     *
     * @param changeNo 变更编号
     * @return 配置变更日志
     */
    Optional<CfgChangeRecordDO> findByChangeNo(String changeNo);
}
