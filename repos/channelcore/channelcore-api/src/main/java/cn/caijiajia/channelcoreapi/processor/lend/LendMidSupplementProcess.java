package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;


/**
 * 贷中补件
 *
 * @author liuchenglong
 * @date 2025-02-20 11:08
 */
@Slf4j
@Service
public class LendMidSupplementProcess extends BaseLendSubmitAsyncProcess {

    @Autowired
    private CreditCoreService creditCoreService;
    @Autowired
    private CreditApplyService creditApplyService;

    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        super.loadIfAbsent(lendSubmitContext);
        this.supplement(lendSubmitContext.getLendSubmitBO(), lendSubmitContext.getLendConfig());
        return createSuccessProcessResult();
    }

    private void supplement(LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        // lbs资信采集
        if (lendSubmitBO.getLbsInfo() != null) {
            creditCoreService.lbsCollect(lendSubmitBO);
        }
        // 身份证ocr识别&校验
        creditApplyService.ocrIdentificationInfo(lendSubmitBO, lendConfig);
        // 影像件上传
        creditApplyService.supplyIdentificationInfo(lendSubmitBO, lendConfig);
        // 补件提交
        creditApplyService.supplyCreditApplyInfo(lendSubmitBO);

    }

    @Override
    protected boolean retryOnException(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext, Exception exception) {
        log.error("贷中补件异常", exception);
        if (exception instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) exception;
            final ResponseEnum responseEnum = ResponseEnum.getErrorResponseEnum(apiBizException.getErrorCode());
            if (responseEnum == ResponseEnum.ID_CARD_OCR_FAIL
                    || responseEnum == ResponseEnum.ID_CARD_OCR_CHECK_FAIL
                    || Objects.equals(responseEnum, ResponseEnum.PARAM_ERROR)) {
                return false;
            }
        }
        return super.retryOnException(processContext, lendSubmitContext, exception);
    }
    @Override
    public String getName() {
        return "贷中补件";
    }
}
