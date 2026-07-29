package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;

import java.util.List;

/**
 * @author zfl
 * @date 2025/3/19 21:12
 */
public interface ILoanFundDao extends IBaseDao {

    /**
     * 查询用户指定借据
     *
     * @param uid    用户id
     * @param billNo 借据号
     * @return 借据对象
     */
    LoanFundDO findLoanFund(String uid, String billNo);

    /**
     * 保存资金借据
     *
     * @param loanFundDO 资金借据
     */
    void save(LoanFundDO loanFundDO);

    /**
     * 保存资金借据
     *
     * @param loanFundDOList 资金借据
     */
    void saveAll(List<LoanFundDO> loanFundDOList);

    /**
     * 按订单号查询信贷账户下的所有借据
     *
     * @param uid        用户id
     * @param billNoList 借据号列表
     * @return 借据对象列表
     */
    List<LoanFundDO> findLoanList(String uid, List<String> billNoList);

    /**
     * 根据uid查询
     * @param uid uid
     * @return loanFundDOList
     */
    List<LoanFundDO> findByUid(String uid);

}
