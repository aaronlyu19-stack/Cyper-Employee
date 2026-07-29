package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.AccountDO;

import java.util.List;

/**
 * <pre>
 * 信贷账户存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface IAccountDao extends IBaseDao {

    /**
     * 保存信贷账户
     *
     * @param account 信贷账户
     */
    void save(AccountDO account);

    /**
     * 查询信贷账户列表
     *
     * @param uid 用户id
     * @return 信贷账户列表
     */
    List<AccountDO> findAccountList(String uid);

    /**
     * 根据贷款账户号查询信贷账户
     *
     * @param uid        用户id
     * @param loanAcctNo 信贷账户号
     * @return 信贷账户
     */
    AccountDO findAccountByLoanAcctNo(String uid, String loanAcctNo);

    /**
     * 根据信贷账户id查询信贷账户
     *
     * @param uid       用户id
     * @param accountId 信贷账户id
     * @return 信贷账户
     */
    AccountDO findAccountByAccountId(String uid, String accountId);

    /**
     * 根据客户号查询信贷账户列表
     *
     * @param uid        用户id
     * @param customerNo 客户号
     * @return 信贷账户列表
     */
    List<AccountDO> findAccountList(String uid, String customerNo);

    /**
     * 删除信贷账户
     * @param accountDO 信贷账户
     */
    void deleteAccount(AccountDO accountDO);
}
