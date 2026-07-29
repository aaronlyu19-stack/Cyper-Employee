package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.CfgParameterLogDO;

/**
 * <pre>
 * 参数片日志存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ICfgParameterLogDao extends IBaseDao {

    /**
     * 保存参数片配置日志
     *
     * @param cfgParameterLogDO 参数片配置日志
     */
    void save(CfgParameterLogDO cfgParameterLogDO);
}
