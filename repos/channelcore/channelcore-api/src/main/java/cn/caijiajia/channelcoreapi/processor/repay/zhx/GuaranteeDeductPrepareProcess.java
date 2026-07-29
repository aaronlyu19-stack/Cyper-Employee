package cn.caijiajia.channelcoreapi.processor.repay.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.processor.repay.RepaySubmitContext;
import org.springframework.stereotype.Service;

/**
 * 融担渠道代扣预处理
 *
 * @author liuchenglong
 * @date 2025-10-10 16:40
 */
@Service
public class GuaranteeDeductPrepareProcess extends BaseGuaranteeDeductProcess {
    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        repaySubmitBO.setCode(ResponseEnum.SUCCESS);
        //初始化数据
        repaySubmitService.initRepayRecord(repaySubmitBO);
        processContext.getFacts().put(BizFactConstant.CHANNEL.getCode(), repaySubmitBO.getChannel());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "融担渠道代扣预处理";
    }
}
