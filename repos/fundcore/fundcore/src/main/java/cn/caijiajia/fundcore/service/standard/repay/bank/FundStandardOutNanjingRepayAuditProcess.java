package cn.caijiajia.fundcore.service.standard.repay.bank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.CommonRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.fundcore.enums.StatusEnum.SUCCESS;
import static cn.caijiajia.fundcore.enums.TransCodeEnum.REPAY_SYNC;

/**
 * 南京银行新系统还款审核
 *
 * @author liuchenglong
 * @date 2024/02/28/11:04
 */
@Slf4j
@Service
public class FundStandardOutNanjingRepayAuditProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CommonRepayService commonRepayService;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            commonRepayService.putStagePlansIfAbsent(repayTransBo);

            CommonResult repayAuditResult = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(),
                    REPAY_SYNC, JSON.toJSONString(repayTransBo), CommonResult.class);

            if (repayAuditResult != null && Objects.equals(repayAuditResult.getStatus(), SUCCESS)) {
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("还款审核未成功，等待重试");
        } catch (Exception e) {
            log.warn("还款审核异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("还款审核异常");
        }
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
