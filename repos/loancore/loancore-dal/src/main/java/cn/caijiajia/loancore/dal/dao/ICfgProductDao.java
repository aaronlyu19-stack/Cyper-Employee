package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.CfgProductDO;

import java.util.Optional;

/**
 * <pre>
 * 产品配置存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ICfgProductDao extends IBaseDao {

    /**
     * 保存产品配置
     *
     * @param cfgProductDO 产品配置
     */
    void save(CfgProductDO cfgProductDO);

    /**
     * 根据产品编码查询产品配置
     *
     * @param productCode 产品编码
     * @return 产品配置
     */
    Optional<CfgProductDO> findByProductCode(String productCode);
}
