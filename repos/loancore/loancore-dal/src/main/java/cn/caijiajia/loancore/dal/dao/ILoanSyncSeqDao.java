package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanSyncSeqDO;

import java.util.List;

/**
 * <pre>
 * 借据同步序列存储层接口
 * </pre>
 *
 * @author Claude Code
 * @date 2026/01/19
 */
public interface ILoanSyncSeqDao extends IBaseDao {

    /**
     * 保存借据同步序列
     *
     * @param loanSyncSeq 借据同步序列
     */
    void save(LoanSyncSeqDO loanSyncSeq);

    /**
     * 查询借据同步序列
     *
     * @param uid    用户ID
     * @param billNo 账单��
     * @return 借据同步序列
     */
    LoanSyncSeqDO findLoanSyncSeq(String uid, String billNo);

}
