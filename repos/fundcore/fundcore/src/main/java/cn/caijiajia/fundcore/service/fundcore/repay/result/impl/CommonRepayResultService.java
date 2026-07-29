package cn.caijiajia.fundcore.service.fundcore.repay.result.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.factory.RepayLogServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.common.inter.IRepayLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.result.AbstractRepayResultService;
import cn.caijiajia.fundcore.service.fundcore.repay.syncplan.CommLightFundRepayPlanService;
import cn.caijiajia.fundcore.service.standard.benefit.FundStandardBenefitRepayRecordHandler;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 通用还款结果处理Service
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 17:34
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonRepayResultService extends AbstractRepayResultService {

    @Autowired
    private RepayLogServiceFactory repayLogServiceFactory;
    @Autowired
    private List<IRepayLogService> iRepayLogServiceList;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private Configs configs;
    @Autowired
    private FundStandardBenefitRepayRecordHandler fundStandardBenefitRepayRecordHandler;

    @Autowired
    private CommLightFundRepayPlanService commLightFundRepayPlanService;

    /**
     * 处理放款成功结果
     *
     * @param successResult
     */
    @Override
    public StatusEnum handleFundSuccess(RepayResult successResult, RepayTransBo repayTransBo) {
        try {
            String orderNo = Optional.ofNullable(successResult.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
            List<Integer> planNos = Optional.ofNullable(successResult.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
            if (!repayTransBo.getBank().equals(BankEnum.ZAFR.name())) {
                if (stagePlanService.isStagePlanFundPayOff(orderNo, planNos)) {
                    log.warn("还款资方结果已处理：" + JSONObject.toJSONString(successResult));
                    return StatusEnum.SUCCESS;
                }
            }

            // 还款成功，更新相关分期计划
            updatePlan2RepaySuccess(successResult, repayTransBo, planNos);

            // 还款成功后 通过事件刷新可用额度
            updateCreditLimitByEventListener(repayTransBo.getBank(), repayTransBo.getUid(), "handleFundSuccess", repayTransBo.getAssetId());

            fundStandardBenefitRepayRecordHandler.repaySuccessAfter(repayTransBo);
            return StatusEnum.SUCCESS;
        } catch (Exception e) {
            log.warn("处理还款成功数据出错", e);
        }
        return StatusEnum.FAIL;
    }

    @Override
    public StatusEnum handleFundSuccessV3(RepayResult successResult, RepayTransBo repayTransBo) {
        try {
            String orderNo = Optional.ofNullable(successResult.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
            List<Integer> planNos = Optional.ofNullable(successResult.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
            if (stagePlanService.isStagePlanFundPayOff(orderNo, planNos)) {
                log.warn("还款资方结果已处理：" + JSONObject.toJSONString(successResult));
                return StatusEnum.SUCCESS;
            }
            updatePlan2RepaySuccess(successResult, repayTransBo, planNos);
            return StatusEnum.SUCCESS;
        } catch (Exception e) {
            log.warn("处理还款成功数据出错", e);
        }
        return StatusEnum.FAIL;
    }

    private IRepayLogService findRepaySuccessServiceByBank(String bank) {
        BankEnum bankEnum = BankEnum.valueOf(bank);
        return ServiceSupportUtils.getAnalysisService(iRepayLogServiceList, bankEnum);
    }


    @Override
    public StatusEnum fundStandardHandleFundSuccess(RepayResult successResult, RepayTransBo repayTransBo) {
        try {

            List<Integer> planNos = Optional.ofNullable(successResult.getPlanNos())
                    .orElse(Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
            // 更新分期计划
            updatePlan2RepaySuccess(successResult, repayTransBo, planNos);

            if (TransType.REPAY.name().equals(repayTransBo.getTransType()) &&
                    commonConfigs.getFundRepayNotChangeFundStatus().contains(repayTransBo.getBank())) {
                log.warn("文件入帐，还款资方结果不处理：" + JSON.toJSONString(successResult));
                return StatusEnum.SUCCESS;
            }
            if (TransType.INCOME.name().equals(repayTransBo.getTransType()) &&
                    configs.getBankAssetidList().containsKey("incomeNotChangeStatus") && configs.getBankAssetidList().get("incomeNotChangeStatus").contains(repayTransBo.getBank())) {
                log.warn("文件入帐，入账接口资方结果不处理：" + JSON.toJSONString(successResult));
                return StatusEnum.SUCCESS;
            }
            // 还款成功后 通过事件刷新可用额度
            updateCreditLimitByEventListener(repayTransBo.getBank(), repayTransBo.getUid(), "handleFundSuccess", repayTransBo.getAssetId());
            //调用资方额度接口，刷新额度并发送消息
            syncCreditLimitByRepay(repayTransBo.getUid(), repayTransBo.getBank(), repayTransBo.getAssetId());
            return StatusEnum.SUCCESS;
        } catch (Exception e) {
            log.warn("处理还款成功数据出错", e);
            throw e;
        }
    }

    /**
     * 记录联合贷款资方入账日志
     *
     * @param processContext 进程上下文
     * @param repayTransBo repayTransBo
     */
    @Override
    public void recordJointLoanFundIncomeLog(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult result = repayTransBo.getRepayResult();
        TransLog transLog = new TransLog();
        transLog.setResult(result.getStatus().name());
        result.setSyncContractNoApplyNo(repayTransBo.getSyncContractNoApplyNo());
        result.setRepayWay(repayTransBo.getRepayWay());
        transLog.setRespInfo(JSON.toJSONString(result));
        transLog.setUid(repayTransBo.getUid());
        Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> transLog.setRespCode(result.getRetCode()));
        Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
            transLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
        });
        // 支付流水号
        Optional.ofNullable(result.getRepaymentNo()).ifPresent(transLog::setSerialNo);
        Optional.ofNullable(result.getRepayChannel()).ifPresent(transLog::setDeductChannel);
        Date merchDate = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
        transLog.setMerchDate(merchDate);
        // 如果repayTransBo的amount经过前置逻辑处理结果为0的情况下,更新为上游请求结果
        if (Optional.ofNullable(repayTransBo.getAmount()).filter(i -> i == 0).isPresent() && repayTransBo.getRepayReq() != null) {
            repayTransBo.setAmount(repayTransBo.getRepayReq().getRepayTotal());
        }
        Integer repayAmount = Optional.ofNullable(result.getRepayAmount())
                .filter(amount -> amount != 0L)
                .map(Long::intValue)
                .orElseGet(repayTransBo::getAmount);
        Optional.ofNullable(repayAmount).ifPresent(transLog::setAmount);
        transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());
    }

    private void updatePlan2RepaySuccess(RepayResult successResult, RepayTransBo repayTransBo, List<Integer> planNos) {

        String orderNo = Optional.ofNullable(successResult.getOrderNo())
                .orElse(repayTransBo.getRepayReq().getOrderNo());

        // 轻资产灰度
        // 根据资方和 uid 进行灰度
        // 为了统一轻资产的分期计划同步流程，保证所有的分期成分、状态等更新规则保持一致
        if (commLightFundRepayPlanService.syncGrayPlan(repayTransBo.getBank(), repayTransBo.getUid())) {
            log.info("CommLightFundRepayPlanService,轻资产标准分期计划变更");
            commLightFundRepayPlanService.updatePlanByRepaySuccess(successResult, repayTransBo);
            return;
        }
        // 判断分期已结清，无需更新
        if (!stagePlanService.isStagePlanFundPayOff(orderNo, planNos)) {
            // 更新 stagePlan, stageOrder, repayPlan
            repayLogServiceFactory.findConcreteServiceImpl(repayTransBo.getBank(), repayTransBo.getUid()).updateStagePlanFundStatus(successResult, repayTransBo);
        }

        // 二清还款计划 还款成功更新应还
        updateRepayPlanFundItem(repayTransBo);
    }

    @Override
    public void recordRepayListLog(ProcessContext<RepayListTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult result = repayTransBo.getRepayResult();
        TransLog transLog = new TransLog();
        if (result.getStatus() == StatusEnum.SUCCESS) {
            transLog.setResult(TransResultStatus.SUCCESS.toString());
        } else {
            transLog.setResult(TransResultStatus.FAILED.toString());
        }

        result.setRepayWay(repayTransBo.getRepayWay());
        transLog.setRespInfo(JSON.toJSONString(result));
        transLog.setUid(repayTransBo.getUid());
        Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> transLog.setRespCode(result.getRetCode()));
        Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
            transLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
        });
        // 支付流水号
        Optional.ofNullable(result.getRepaymentNo()).ifPresent(transLog::setSerialNo);
        Optional.ofNullable(result.getRepayChannel()).ifPresent(transLog::setDeductChannel);
        Date merchDate = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
        transLog.setMerchDate(merchDate);
        transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());
        // 发送还款结果消息
        sendRepayResultMqMsg(repayTransBo.getBizSerial(), repayTransBo);

        // 更新扣款记录
        fundDeductionRecordService.updateFundDeductionRecord(repayTransBo);
    }


}
