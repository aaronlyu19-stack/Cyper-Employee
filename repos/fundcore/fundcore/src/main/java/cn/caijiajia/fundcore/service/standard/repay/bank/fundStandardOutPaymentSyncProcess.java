package cn.caijiajia.fundcore.service.standard.repay.bank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.CommonRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 支付信息同步接口
 * @author liuhai
 * @Date : 2025/9/8
 */
@Slf4j
@Service
public class fundStandardOutPaymentSyncProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private CommonRepayService commonRepayService;
    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        //本地还款计划获取
        commonRepayService.putStagePlansIfAbsent(repayTransBo);
        repayTransBo.getDataJson().put("paymentNotifyNo", sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY));
        CommonResult result = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.PAYMENT_NOTIFY, JSON.toJSONString(repayTransBo), CommonResult.class);
        //非阻塞同步,记录同步异常信息
        if (result == null || StatusEnum.SUCCESS != result.getStatus()) {
            log.warn("同步支付信息异常,对应还款流水为 {}", repayTransBo.getBizSerial());
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
