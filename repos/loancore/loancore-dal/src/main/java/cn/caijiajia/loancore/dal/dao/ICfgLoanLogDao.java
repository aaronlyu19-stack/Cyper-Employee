package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.CfgLoanLogDO;

/**
 * <pre>
 * 账务配置日志存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ICfgLoanLogDao extends IBaseDao {

    /**
     * 保存账务配置日志
     *
     * @param cfgLoanLogDO 账务配置日志
     */
    void save(CfgLoanLogDO cfgLoanLogDO);

}
