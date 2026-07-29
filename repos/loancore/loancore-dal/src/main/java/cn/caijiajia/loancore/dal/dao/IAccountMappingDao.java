package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.AccountMappingDO;

import java.util.List;

/**
 * <pre>
 * 信贷账户映射存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface IAccountMappingDao extends IBaseDao {

    /**
     * 保存信贷账户映射
     *
     * @param accountMapping 信贷账户映射
     */
    void save(AccountMappingDO accountMapping);

    /**
     * 更新信贷账户映射
     *
     * @param accountMapping 信贷账户映射
     */
    void update(AccountMappingDO accountMapping);

    /**
     * 批量更新信贷账户映射
     *
     * @param accountMappingList 信贷账户映射
     */
    void update(List<AccountMappingDO> accountMappingList);

    /**
     * 批量保存信贷账户映射
     *
     * @param accountMappingList 信贷账户映射
     */
    void save(List<AccountMappingDO> accountMappingList);

    /**
     * 查询信贷账户映射
     *
     * @param productCd 产品编码
     * @param assetId   资产ID
     * @param channel   渠道
     * @return 信贷账户映射
     */
    AccountMappingDO findAccountMapping(String productCd, String assetId, String channel);

}
