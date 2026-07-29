package cn.caijiajia.channelcore.difference.defaults.bizflow.process.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 检查是否签约
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Service("checkSignStatus")
public class CheckSignStatus extends BaseChannelProcess {

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        String bindCardSigning = FactsUtils.getFactsString(processContext.getFacts(), BizFact.BIND_CARD_SIGNING.getCode(), Indicator.N.name());
        if (Indicator.Y.name().equals(bindCardSigning)) {
            return createSuccessProcessResult();
        }
        return createCallbackProcessResult("等待绑卡签约验证");
    }

    @Override
    public String getName() {
        return "检查是否签约";
    }
}
