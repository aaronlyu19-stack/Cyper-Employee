package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;

/**
 * <pre>
 * 系统状态相关数据访问层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ISystemStatusDao extends IBaseDao {

    /**
     * 保存系统状态
     *
     * @param systemStatus 系统状态
     */
    void save(SystemStatusDO systemStatus);

    /**
     * 查询系统状态
     *
     * @param org 机构
     * @return 系统状态
     */
    SystemStatusDO findSystemStatus(String org);

}
