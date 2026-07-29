package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.CfgProductLogDO;

/**
 * <pre>
 * 产品配置日志存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ICfgProductLogDao extends IBaseDao {

    /**
     * 保存产品配置日志
     *
     * @param cfgProductLogDO 产品配置日志
     */
    void save(CfgProductLogDO cfgProductLogDO);

}
