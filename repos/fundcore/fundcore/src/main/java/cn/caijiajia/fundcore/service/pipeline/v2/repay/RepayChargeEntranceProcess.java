package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款入账入口-资方
 */
@Slf4j
@Service
public class RepayChargeEntranceProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        try {
            //检查是否已经记录
            TransLog transLog = transLogService.selectTransLogByBizSerial(repayTransBo.getRepayReq().getBizSerial());
            if (transLog == null) {
                //记录入账信息
                operatorDataBaseFactory.findConcreteService(repayTransBo.getBank()).doBeforeRepayCharge(context);
            }
        } catch (Exception e) {
            log.warn(String.format("还款入账记录%s还款异常", repayTransBo.getRepayApplyNo()), e);
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("还款入账记录异常");
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
