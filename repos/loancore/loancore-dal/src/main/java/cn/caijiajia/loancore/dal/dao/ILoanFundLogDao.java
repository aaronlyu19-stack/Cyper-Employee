package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanFundLogDO;

import java.util.List;

/**
 * @author zfl
 * @date 2025/3/19 21:12
 */
public interface ILoanFundLogDao extends IBaseDao {

    /**
     * 保存资金借据日志
     *
     * @param loanFundLogDO 资金借据日志
     */
    void save(LoanFundLogDO loanFundLogDO);

    /**
     * 保存资金借据日志
     *
     * @param loanFundLogDOList 资金借据日志
     */
    void saveAll(List<LoanFundLogDO> loanFundLogDOList);

    /**
     * 根据uid查询
     *
     * @param uid 用户id
     * @return List<LoanFundLogDO>
     */
    List<LoanFundLogDO> findByUid(String uid);

    /**
     * 根据uid查询
     *
     * @param uid      用户id
     * @param adjustId 调整id
     * @return List<LoanFundLogDO>
     */
    List<LoanFundLogDO> findByUid(String uid, String adjustId);

    /**
     * 查询借据日志列表
     *
     * @param uid      用户id
     * @param adjustId 借据调整id
     * @return 借据日志列表
     */
    List<LoanFundLogDO> findLoanLogList(String uid, String adjustId);
}
