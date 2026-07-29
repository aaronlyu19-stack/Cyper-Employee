package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.CfgParameterDO;

import java.util.Optional;

/**
 * <pre>
 * 参数片存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ICfgParameterDao extends IBaseDao {

    /**
     * 保存参数片
     *
     * @param cfgParameterDO 参数片
     */
    void save(CfgParameterDO cfgParameterDO);

    /**
     * 根据参数编号查询参数
     *
     * @param parameterNo 参数片编号
     * @return 参数片
     */
    Optional<CfgParameterDO> findByParameterNo(String parameterNo);
}
