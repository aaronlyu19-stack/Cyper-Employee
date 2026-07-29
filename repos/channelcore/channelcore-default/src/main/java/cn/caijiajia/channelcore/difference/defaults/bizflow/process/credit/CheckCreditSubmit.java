package cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 检查授信提交
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Service("checkCreditSubmit")
public class CheckCreditSubmit extends BaseChannelProcess {

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        processContext.addFact(BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.Y.name());
        String creditSubmit = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CREDIT_SUBMIT.getCode(), Indicator.N.name());
        if (Indicator.Y.name().equals(creditSubmit)) {
            return createSuccessProcessResult();
        }
        return createCallbackProcessResult("等待异步授信提交");
    }

    @Override
    public String getName() {
        return "检查授信提交";
    }
}
