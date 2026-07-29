package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.RepayInfoPushBo;
import cn.caijiajia.fundcore.bo.common.RepayPushInfoResult;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_INFO_PUSH_STATUS;
import static cn.caijiajia.fundcore.service.fundcore.infopush.GwPreInfoPushService.COMMONPUSHINFORESULT;

@Service
@Order(value = Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class RepayPrePushResultProcess implements BizFlowPreInfoPushResultProcess<RepayInfoPushBo> {
    @Autowired
    private StagePlanService stagePlanService;
    @Override
    public ProcessResult process(RepayInfoPushBo commonInfoPushBo, ProcessContext processContext) {
        RepayPushInfoResult attch = commonInfoPushBo.getAttch(COMMONPUSHINFORESULT, RepayPushInfoResult.class);
        if(attch==null){
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).message("还款试算失败").build();
        }else {
            if(attch.getStatus().equals(StatusEnum.SUCCESS)){
                commonInfoPushBo.setRepayAmount(attch.getAmount());
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).message("还款试算失败").build();
            }else {
                //判断是否已经分期结束或者成功如果是这样则世界成功
                if(!commonInfoPushBo.getAllRepay()){
                   //如果不是判断对应分期是否已经结束如果结束则直接返回
                    StagePlan stagePlanByStagePlanNo = stagePlanService.getStagePlanByStagePlanNo(commonInfoPushBo.getStagePlanList().get(0).getStagePlanNo());
                    if(stagePlanByStagePlanNo.getFundStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())){
                        processContext.addFact(FACT_INFO_PUSH_STATUS,StatusEnum.SUCCESS);
                        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).message("还款试算失败").build();
                    }
                }
                log.warn("预先还款试算失败响应结果为={}", JSONObject.toJSONString(attch));
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).message("还款试算失败").build();

            }
        }
    }
}
