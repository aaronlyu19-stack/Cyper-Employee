package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.constant.Constants;
import cn.caijiajia.loancore.dal.dao.ILoanSyncSeqDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanSyncSeqDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 借据同步序列管理器
 * </pre>
 *
 * @author Claude Code
 * @date 2026/01/19
 */
@Slf4j
@Component
public class LoanSyncManager {

    @Autowired
    private DaoFactory daoFactory;

    /**
     * 获取下一次流水变更事件序列
     *
     * @param uid    uid
     * @param billNo billNo
     * @return eventId自动加一
     */
    public LoanSyncSeqDO getNextLoanSyncSeq(String uid, String billNo) {
        LoanSyncSeqDO loanSyncSeq = getCurrentLoanSyncSeq(uid, billNo);
        if (loanSyncSeq == null) {
            return new LoanSyncSeqDO()
                    .setUid(uid)
                    .setBillNo(billNo)
                    .setEventId(Constants.DEFAULT_EVENT_ID);
        }
        plusEventId(loanSyncSeq);
        return loanSyncSeq;
    }

    /**
     * 获取当前同步序列
     *
     * @param uid    用户ID
     * @param billNo 借据号
     * @return 当前同步序列
     */
    public LoanSyncSeqDO getCurrentLoanSyncSeq(String uid, String billNo) {
        final ILoanSyncSeqDao loanSyncSeqDao = daoFactory.getDao(ILoanSyncSeqDao.class);
        return loanSyncSeqDao.findLoanSyncSeq(uid, billNo);
    }

    /**
     * eventId加1
     *
     * @param loanSyncSeq loanSyncSeq
     */
    public static void plusEventId(LoanSyncSeqDO loanSyncSeq) {
        loanSyncSeq.setEventId(loanSyncSeq.getEventId() + 1);
    }

    /**
     * eventId减1
     *
     * @param loanSyncSeq loanSyncSeq
     */
    public static void minusEventId(LoanSyncSeqDO loanSyncSeq) {
        loanSyncSeq.setEventId(loanSyncSeq.getEventId() - 1);
    }

    /**
     * 保存同步序列
     *
     * @param loanSyncSeq 同步序列
     */
    public void saveLoanSyncSeq(LoanSyncSeqDO loanSyncSeq) {
        final ILoanSyncSeqDao loanSyncSeqDao = daoFactory.getDao(ILoanSyncSeqDao.class);
        loanSyncSeqDao.save(loanSyncSeq);
    }
}
