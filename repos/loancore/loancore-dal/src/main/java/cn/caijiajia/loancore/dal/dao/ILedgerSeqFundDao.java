package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqFundDO;

import java.util.List;

/**
 * <pre>
 * 借据事件时序存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ILedgerSeqFundDao extends IBaseDao {

    /**
     * 保存借据事件时序
     *
     * @param ledgerSeqFund 借据事件时序
     */
    void
    save(LedgerSeqFundDO ledgerSeqFund);

    /**
     * 保存借据事件时序
     *
     * @param ledgerSeqFundList 借据事件时序
     */
    void
    saveAll(List<LedgerSeqFundDO> ledgerSeqFundList);

    /**
     * 查询借据事件时序
     *
     * @param uid 用户ID
     * @return 借据事件时序
     */
    List<LedgerSeqFundDO> findLedgerSeqFundList(String uid);

    /**
     * 查询借据事件时序
     *
     * @param uid    用户ID
     * @param billNo 账单号
     * @return 借据事件时序
     */
    LedgerSeqFundDO findLedgerSeqFund(String uid, String billNo);

    /**
     * 查询借据事件时序
     *
     * @param uid     用户ID
     * @param billNos 账单号
     * @return 借据事件时序
     */
    List<LedgerSeqFundDO> findLedgerSeqFund(String uid, List<String> billNos);

}
