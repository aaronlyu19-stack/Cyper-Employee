package cn.caijiajia.loancore.component.processor.logincome.tag;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.dal.dao.ILoanTagDao;
import cn.caijiajia.loancore.dal.dao.ITermTagDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 打标回灌 - 标签数据加载处理器
 * <p>
 * 加载借据标签(loanTag)和分期标签(termTag)数据
 *
 * @author zfl
 * @date 2026-02-10
 */
@Slf4j
@Component
public class TagDataLoadProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private DaoFactory daoFactory;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        String uid = context.getUid();
        String billNo = context.getBillNo();

        // 加载借据标签
        LoanTagDO loanTagDO = daoFactory.getDao(ILoanTagDao.class).findLoanTag(uid, billNo);
        context.setPreLoanTagDO(loanTagDO);

        // 加载分期标签
        List<TermTagDO> termTagDOList = daoFactory.getDao(ITermTagDao.class).findTermTagList(uid, billNo);
        context.setPreTermTagDOList(termTagDOList);

        return ExecuteStatus.CONTINUE;
    }
}
