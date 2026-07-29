package cn.caijiajia.channelcoreapi.processor.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 进件异步流程统一异常处理
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Slf4j
@Component
public abstract class BaseAsyncCreditApplyProcess extends BaseCreditApplyProcess {

    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private CreditQueryService creditQueryService;

    @Override
    protected void handException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        // 组装授信结果
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.PROCESSING);
        if (!this.retryOnException(processContext, creditApplyContext, exception)) {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
        }
        super.setResultWithException(creditApplyBO, exception);
        // 更新授信记录
        creditApplyService.updateApplyRecord(creditApplyBO);
    }

    @Override
    protected boolean retryOnException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        super.loadCheck(creditApplyContext);
        final CreditApplyRecord creditApplyRecord = creditQueryService.findApplyRecord(creditApplyContext.getChannel(), creditApplyContext.getApplySerial());
        // 进件最多重试3天
        if (creditApplyRecord != null && LocalDateTime.now().isBefore(DateUtil.plus(creditApplyRecord.getCreatedAt(), 3, ChronoUnit.DAYS))) {
            return true;
        }
        return false;
    }

}
