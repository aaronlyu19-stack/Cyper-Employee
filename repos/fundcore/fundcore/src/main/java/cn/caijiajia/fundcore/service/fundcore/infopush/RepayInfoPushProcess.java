package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayInfoPushBo;
import cn.caijiajia.fundcore.bo.common.RepayPushInfoResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_INFO_PUSH_STATUS;
import static cn.caijiajia.fundcore.enums.StatusEnum.FAIL;
import static cn.caijiajia.fundcore.service.fundcore.infopush.CommonPushGwService.CURR_TRANS_CODE_ENUM;
import static cn.caijiajia.fundcore.service.fundcore.infopush.GwPreInfoPushService.COMMONPUSHINFORESULT;

@Service
@Slf4j
public class RepayInfoPushProcess  implements CommonBizFlowPushResultProcess<RepayInfoPushBo,RepayPushInfoResult>{
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private InfoPushRecordService infoPushRecordService;
    @Autowired
    private Configs configs;
    @Override
    public ProcessResult process(RepayInfoPushBo repayInfoPushBo, RepayPushInfoResult repayPushInfoResult, ProcessContext processContext) {
        TransCodeEnum attch = repayInfoPushBo.getAttch(CURR_TRANS_CODE_ENUM, TransCodeEnum.class);
        //判断是否会还款状态成功 如果是还款查询成功则可以确保状态的成功如果是 还款的成功则要设置是否可以在还款成功之后直接设置为成功
        switch (attch){
            case REPAY:
             return repayProcess().process(repayInfoPushBo,repayPushInfoResult,processContext);
            case REPAY_QUERY:
              return repayQueryProcess().process(repayInfoPushBo,repayPushInfoResult,processContext);
             default:
                 throw new CjjServerException(1001,"还款信息推送不支持非还款或者还款查询结果 请求="+ JSONObject.toJSONString(repayInfoPushBo));
        }
    }

    private CommonBizFlowPushResultProcess <RepayInfoPushBo, RepayPushInfoResult> repayProcess(){
        return  (commonInfoPushBo, commonPushInfoResult, processContext) -> {
            Boolean canProcee = commonInfoPushBo.getAttch("canProcee", Boolean.class);
            if(canProcee!=null&&canProcee){
                //可以结束 则执行处理
                if(commonPushInfoResult.getStatus().equals(StatusEnum.SUCCESS)){
                    //处理状态
                    this.repaySuccess(commonInfoPushBo, commonPushInfoResult);
                }
                processContext.addFact(FACT_INFO_PUSH_STATUS,commonPushInfoResult.getStatus());
            }
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        };
    }

    private CommonBizFlowPushResultProcess <RepayInfoPushBo, RepayPushInfoResult> repayQueryProcess(){
        return  (commonInfoPushBo, commonPushInfoResult, processContext) -> {
            //获取状态更新时间
            ProcessResult processResult=ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            switch (commonPushInfoResult.getStatus()){
                case SUCCESS:
                    this.repaySuccess(commonInfoPushBo, commonPushInfoResult);
                    processResult=ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
                    break;
                case FAIL:
                    processResult=ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
                    break;
                case NOT_EXIST:
                    boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(processContext.getBizSerial(), "RepayInfoPushProcess", processContext.getFacts(), null);
                    if (isOverTimeLimit) {
                        commonPushInfoResult.setRetMsg("交易不存在");
                        commonPushInfoResult.setStatus(FAIL);
                        processResult=ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
                    }
                    break;
                default:
            }
            processContext.addFact(FACT_INFO_PUSH_STATUS,commonPushInfoResult.getStatus());
            return processResult;

        };
    }

    @Transactional
    public   void repaySuccess(RepayInfoPushBo commonInfoPushBo,RepayPushInfoResult repayPushInfoResult){
        try {
            InfoPushRecordIdentifier init = infoPushRecordService.init(commonInfoPushBo);
            commonInfoPushBo.attch(COMMONPUSHINFORESULT,repayPushInfoResult);
            infoPushRecordService.done(init,commonInfoPushBo);
        } finally {
            commonInfoPushBo.unAcctch(COMMONPUSHINFORESULT);
        }
        List <StagePlan> stagePlanList = commonInfoPushBo.getStagePlanList();
        if(commonInfoPushBo.getAllRepay()){
            stagePlanList= stagePlanService.getStagePlanByStageOrderNo(commonInfoPushBo.getStageOrder().getStageOrderNo()).stream().filter(plan -> !StagePlanStatusEnum.PAY_OFF.toString().equals(plan.getFundStatus())&&
                    !new DateTime(plan.getRepayDate()).plusDays(configs.getFundcoreRepayGracePeriod().getOrDefault(commonInfoPushBo.getBank(),3)).isBeforeNow()).sorted(Comparator.comparing(StagePlan::getStageNo)).collect(Collectors.toList());            StageOrder updateStageOrder=new StageOrder();
            updateStageOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStageOrder.setId(commonInfoPushBo.getStageOrder().getId());
            stageOrderService.updateByPrimaryKeySelective(updateStageOrder);
        }
        Integer repayAmount = commonInfoPushBo.getRepayAmount();
        for(StagePlan stagePlan:stagePlanList){
            StagePlan update=new StagePlan();
            update.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            update.setFundRepaidTime(new Date());
            update.setActualAmount(stagePlan.getPrincipal());
            update.setId(stagePlan.getId());
            repayAmount-=stagePlan.getPrincipal();
            stagePlanService.updateStagePlanSelective(update);
        }
        StagePlan stagePlan = stagePlanList.get(stagePlanList.size() - 1);
        StagePlan updateStagePlan=new StagePlan();
        updateStagePlan.setActualAmount(stagePlan.getPrincipal()+repayAmount);
        updateStagePlan.setId(stagePlan.getId());
        stagePlanService.updateStagePlanSelective(updateStagePlan);

    }
}
