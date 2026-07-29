package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.AccountConfigDO;

/**
 * <pre>
 * 信贷账户配置存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface IAccountConfigDao extends IBaseDao {

    /**
     * 保存信贷账户配置
     *
     * @param accountConfig 信贷账户配置
     */
    void save(AccountConfigDO accountConfig);

    /**
     * 更新信贷账户配置
     *
     * @param accountConfig 信贷账户配置
     */
    void update(AccountConfigDO accountConfig);

    /**
     * 根据信贷账户ID查询信贷账户配置
     *
     * @param accountId 信贷账户ID
     * @return 贷账户配置
     */
    AccountConfigDO findAccountConfig(String accountId);

}
