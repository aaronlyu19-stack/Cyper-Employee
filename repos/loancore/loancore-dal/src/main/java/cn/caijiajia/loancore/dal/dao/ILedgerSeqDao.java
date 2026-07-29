package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;

import java.util.List;

/**
 * <pre>
 * 借据事件时序存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ILedgerSeqDao extends IBaseDao {

    /**
     * 保存借据事件时序
     *
     * @param ledgerSeq 借据事件时序
     */
    void save(LedgerSeqDO ledgerSeq);

    /**
     * 查询借据事件时序
     *
     * @param uid 用户ID
     * @return 借据事件时序
     */
    List<LedgerSeqDO> findLedgerSeqList(String uid);

    /**
     * 查询借据事件时序
     *
     * @param uid    用户ID
     * @param billNo 账单号
     * @return 借据事件时序
     */
    LedgerSeqDO findLedgerSeq(String uid, String billNo);

    /**
     * 查询借据事件时序
     *
     * @param uid    用户ID
     * @param billNos 账单号
     * @return 借据事件时序
     */
    List<LedgerSeqDO> findLedgerSeq(String uid, List<String> billNos);

}
