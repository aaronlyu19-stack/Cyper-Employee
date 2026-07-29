package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ILoanSyncSeqDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanSyncSeqDO;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

/**
 * 借据同步序列 DAO ZHX 存储模式实现
 *
 * <p>注意：ZHX 存储模式下暂不支持此功能</p>
 *
 * @author Claude Code
 * @date 2026/01/20
 */
@Component
public class ZHXLoanSyncSeqDaoImpl implements ILoanSyncSeqDao {

    @Override
    public void save(LoanSyncSeqDO loanSyncSeq) {
        throw new UnsupportedOperationException("ZHX 存储模式暂不支持借据同步序列保存操作");
    }

    @Override
    public LoanSyncSeqDO findLoanSyncSeq(String uid, String billNo) {
        throw new UnsupportedOperationException("ZHX 存储模式暂不支持借据同步序列查询操作");
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
