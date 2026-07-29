package cn.caijiajia.loancore.component.processor.logincome.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.exception.RetryableException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 还款前置校验处理器
 * 校验扣款事件是否已完成入账，完成则读取extraInfo放入上下文
 *
 * @author zfl
 * @date 2026-02-10
 */
@Slf4j
@Component
public class LogRepayDeductCheckProcessor extends BaseCommonProcessor<LogIncomeContext> {

    /**
     * 扣款账务码
     */
    private static final String DEDUCT_CODE = "9020";

    @Autowired
    private DaoFactory daoFactory;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        String adjustId = context.getAdjustId();
        String uid = context.getUid();

        // 根据 adjustId + uid + loanCode=9020 查询扣款LoanCode
        List<LoanCodeDO> deductLoanCodes = daoFactory.getDao(ILoanCodeDao.class)
                .findByUidAndBizSerialAndLoanCode(uid, adjustId, DEDUCT_CODE);

        // 扣款未完成，抛出可重试异常
        if (CollectionUtils.isEmpty(deductLoanCodes)) {
            throw new RetryableException(
                    String.format("扣款事件未完成，adjustId=%s, uid=%s，等待重试", adjustId, uid));
        }

        // 扣款已完成，读取extraInfo放入上下文
        String extraInfo = deductLoanCodes.get(0).getExtraInfo();
        context.setExtraInfo(extraInfo);
        log.info("扣款校验通过，adjustId={}, uid={}, extraInfo={}", adjustId, uid, extraInfo);

        return ExecuteStatus.CONTINUE;
    }
}
