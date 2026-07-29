package cn.caijiajia.channelcoreapi.processor.credit.supplement;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 授信补件身份证ocr
 *
 * @author liuchenglong
 * @date 2025-04-30 10:29
 */
@Slf4j
@Service
public class CreditSupplementIdCardOcrProcess extends BaseCreditSupplementProcess {

    @Autowired
    private CreditApplyService creditApplyService;

    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        // 进件业务对象检查
        super.loadCheck(creditApplyContext);

        // 验证进件业务对象
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        ValidateUtil.checkArgument(creditApplyBO != null, ResponseEnum.PARAM_ERROR, "进件业务对象为空");

        // 验证进件配置
        final CreditConfig creditConfig = creditApplyContext.getCreditConfig();
        ValidateUtil.checkArgument(creditConfig != null, ResponseEnum.PARAM_ERROR, "进件配置为空");

        // 执行身份证OCR识别
        creditApplyService.identificationOcr(creditApplyBO, creditConfig);
        log.info("授信补件身份证OCR完成, applySerial: {}, channel: {}",
                creditApplyContext.getApplySerial(), creditApplyContext.getChannel());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "授信补件身份证ocr";
    }
}
