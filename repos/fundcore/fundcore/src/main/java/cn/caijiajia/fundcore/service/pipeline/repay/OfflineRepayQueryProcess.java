package cn.caijiajia.fundcore.service.pipeline.repay;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditRepayBo;
import cn.caijiajia.fundcore.bo.common.CreditRepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.OfflineRepayBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.yuecai.BizFlowConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.yuecai.ycenum.YcTransCodeEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.repay.CreditRepayService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 1.3业务流无需更改
 */
@Slf4j
@Component
public class OfflineRepayQueryProcess extends AutoNameProcess<OfflineRepayBo> {
    @Autowired
    private CreditRepayService creditRepayService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private TransLogService transLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<OfflineRepayBo> processContext, OfflineRepayBo offlineRepayBo) {
        if (!bfFlowService.checkCurrentProcessExecuteTime(processContext.getBizSerial(), getName(), processContext.getFacts(), 1)) {
            return createPausedProcessResult("等待一会再查询还款结果");
        }
        //流水号
        CreditRepayBo creditRepayBo = CreditRepayBo.builder()
                .applyNo(offlineRepayBo.getCreditRepayResult().getApplyNo())
                .uid(offlineRepayBo.getUid())
                .bank(offlineRepayBo.getBank())
                .orderNo(offlineRepayBo.getOrderNo())
                .build();

        CreditRepayResult result = creditRepayService.queryCreditRepay(creditRepayBo);
        if (result == null) {
            result = CreditRepayResult.builder()
                    .uid(offlineRepayBo.getUid()).bank(offlineRepayBo.getBank())
                    .applyNo(creditRepayBo.getApplyNo())
                    .status(StatusEnum.PROCESS)
                    .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                    .retMsg(String.format(ErrorResponse.RESPONSE_BLANK_MSG, YcTransCodeEnum.REPAY_QUERY.getServiceName()))
                    .build();
        }
        if (result.getStatus() == StatusEnum.FAIL) {
            //如果查询失败，重新发起线下还款流程
            processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.FAIL);
            return createSuccessProcessResult();
        } else if (result.getStatus() == StatusEnum.SUCCESS) {
            //更新分期计划fundStatus=PayOff
            for (Integer stageNo : offlineRepayBo.getStageList()) {
                boolean flag = (CollectionUtils.isNotEmpty(offlineRepayBo.getNotifyPlans())
                        && offlineRepayBo.getNotifyPlans().get(0).getStatus().equals(StageOrderStatus.PAY_OFF.toString()))
                        || CollectionUtils.isEmpty(offlineRepayBo.getNotifyPlans());
                stagePlanService.updateStagePlanFundStatusPayOff(
                        creditRepayBo.getOrderNo(), stageNo, flag);
                if ((stageNo.equals(stagePlanService.getStagePlan(offlineRepayBo.getOrderNo(), stageNo).getTotalStage())
                        && CollectionUtils.isNotEmpty(offlineRepayBo.getNotifyPlans())
                        && offlineRepayBo.getNotifyPlans().get(0).getStatus().equals(StageOrderStatus.PAY_OFF.toString()))
                        || (CollectionUtils.isEmpty(offlineRepayBo.getNotifyPlans()) && stageNo.equals(stagePlanService.getStagePlan(offlineRepayBo.getOrderNo(), stageNo).getTotalStage()))) {
                    stageOrderService.updateFundStatusToPayOff(offlineRepayBo.getOrderNo());
                }
                updateTransLog(offlineRepayBo);
            }
            offlineRepayBo.setCreditRepayResult(result);
            processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.SUCCESS);

            return createSuccessProcessResult();
        } else if (result.getStatus() == StatusEnum.NOT_EXIST) {
            boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(processContext.getBizSerial(), getName(), processContext.getFacts(), 120);
            if (isOverTimeLimit) {
                log.warn("流水号{},还款结果查询超出限定时间", offlineRepayBo.getBizSeiral());
                //超过限定时间，根据流程图SUCCESS分支结束
                processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
        }
        // 设置输入项，重试查询
        processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.PROCESS);
        return createPausedProcessResult("查询授信结果失败，等待再次查询");
    }

    /**
     * 修改部分对账的状态
     *
     * @param offlineRepayBo
     */
    public void updateTransLog(OfflineRepayBo offlineRepayBo) {
        if (StringUtils.isNotBlank(offlineRepayBo.getBizSeiral())) {
            TransLogExample transLogExample = new TransLogExample();
            TransLogExample.Criteria criteria = transLogExample.createCriteria()
                    .andStageOrderNoEqualTo(offlineRepayBo.getOrderNo())
                    .andBeginStageEqualTo(offlineRepayBo.getStageList().get(0))
                    .andEndStageEqualTo(offlineRepayBo.getStageList().get(0))
                    .andTransTypeEqualTo(TransType.PART_REPAY.name())
                    .andBatchNoEqualTo(offlineRepayBo.getBizSeiral());
            if (transLogService.getCommonSwitch()) {
                criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            }
            TransLog updateTransLog = new TransLog();
            updateTransLog.setResult(TransResultStatus.SUCCESS.toString());
            updateTransLog.setSerialNo(offlineRepayBo.getCreditRepayResult().getApplyNo());
            updateTransLog.setMerchDate(new Date());
            transLogMapper.updateByExampleSelective(updateTransLog, transLogExample);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}

