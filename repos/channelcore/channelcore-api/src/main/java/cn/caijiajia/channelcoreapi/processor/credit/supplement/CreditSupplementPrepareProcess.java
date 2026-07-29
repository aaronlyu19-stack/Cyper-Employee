package cn.caijiajia.channelcoreapi.processor.credit.supplement;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.imagedata.ImageDataService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 授信补件准备
 *
 * @author liuchenglong
 * @date 2025-04-29 13:35
 */
@Slf4j
@Service
public class CreditSupplementPrepareProcess extends BaseProcess<CreditApplyContext> {

    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private ImageDataService imageDataService;

    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        final String channel = creditApplyContext.getChannel();
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        // 加载渠道配置
        final CreditConfig creditConfig = channelConfigService.getCreditConfig(channel);
        creditApplyContext.setCreditConfig(creditConfig);
        // 如是base64场景的进件，则先保存图片（Base64比较大，不保存到进件纪录中，先保存，避免因为重试，从数据库进件纪录中加载不到Base64）
        imageDataService.saveCreditImageByBase64(creditApplyBO, creditConfig);
        // 进件资料校验
        ValidateUtil.validate(creditApplyContext);
        creditApplyService.checkCreditApplyData(creditApplyBO);
        return createSuccessProcessResult();
    }

    @Override
    protected void handException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
    }

    @Override
    public String getName() {
        return "授信补件准备";
    }
}
