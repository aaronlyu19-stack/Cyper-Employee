package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.CfgLoanDO;

import java.util.Optional;

/**
 * <pre>
 * 账务配置存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ICfgLoanDao extends IBaseDao {

    /**
     * 保存账务配置
     *
     * @param cfgLoanDO 产品配置
     */
    void save(CfgLoanDO cfgLoanDO);

    /**
     * 根据产品编号、资产编号、渠道查询账务配置
     *
     * @param productCode 产品编号
     * @param assetId     资产编号
     * @param channel     渠道
     * @return 账务配置
     */
    Optional<CfgLoanDO> findByProductCodeAndAssetIdAndChannel(String productCode, String assetId, String channel);
}
