package cn.caijiajia.loancore.component.processor.logincome.refund;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanComponentType;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.LoanComponentChangeBO;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;

/**
 * 应退款事件LoanChangeBO构建Processor
 *
 * @author wangzhicheng
 **/
@Component
public class RefundLoanChangeProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        context.setLoanChangeBO(buildLoanChangeBO(context.getPreLoanDO(), context.getLoanLog()));
        return ExecuteStatus.CONTINUE;
    }

    private LoanChangeBO buildLoanChangeBO(LoanDO loanDO, LoanLogDTO loanLog) {
        LoanChangeBO loanChangeBO = new LoanChangeBO();
        loanChangeBO.setBillNo(loanLog.getBillNo());
        loanChangeBO.setAssetId(loanLog.getAssetId());
        loanChangeBO.setChannel(loanLog.getChannel());
        loanChangeBO.setProductCd(loanLog.getProductCd());
        loanChangeBO.setPreCutDayExceedStatus(loanLog.getPreCutdayExceedStatus());
        loanChangeBO.setPostCutDayExceedStatus(loanLog.getPostCutdayExceedStatus());
        loanChangeBO.setLoanComponentChangeBOS(Collections.singletonList(buildLoanComponentChangeBO(loanDO, loanLog)));
        return loanChangeBO;
    }

    private LoanComponentChangeBO buildLoanComponentChangeBO(LoanDO loanDO, LoanLogDTO postLoanLog){
        LoanComponentChangeBO loanComponentChangeBO = new LoanComponentChangeBO();
        loanComponentChangeBO.setComponentType(LoanComponentType.REFUND);
        loanComponentChangeBO.setAmountBO(
                AmountBO.builder()
                        .preVal(Optional.ofNullable(loanDO.getSchRefundAmt()).orElse(0))
                        .postVal(postLoanLog.getRefundedAmount().intValue())
                        .build());
        return loanComponentChangeBO;
    }
}
