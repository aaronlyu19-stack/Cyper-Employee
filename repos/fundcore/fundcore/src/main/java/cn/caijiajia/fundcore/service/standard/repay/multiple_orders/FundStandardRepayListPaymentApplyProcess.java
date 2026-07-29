package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.payment.PaymentService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.payment.common.resp.UserPayResultResp;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 多订单还款调用payment扣款
 *
 * @author 黄士民
 * @date 2024/10/22 10:49
 */
@Service
public class FundStandardRepayListPaymentApplyProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private PaymentService paymentService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {

        paymentService.repayListPaymentRepay(repayListTransBo);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
