package cn.caijiajia.fundcore.service.fundcore.refund;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.fundcore.bo.refund.RefundTransBo;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AibankdcpRefundService extends AbstractRefundService {


    /**
     * 还款请求时修改分期计划
     * 退货请求只有以下一种情况修改，其余不修改，只记录translog，后续job拉起
     * ===划重点===
     * 部分退货，还款日发起退货，且当期资金状态为lending,客户账状态为payoff
     *
     * @param
     * @return
     */
    @Override
    protected void updateStagePlan(IncomeNotify incomeNotify, RefundTransBo refundTransBo) {
        try {
            if (!refundTransBo.isRefundAll()) {
                List<StagePlan> stagePlans = this.stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList()));
                JSONObject ext = JSONObject.parseObject(incomeNotify.getExt());
                Date refundTime = DateUtils.parseDate(ext.getString("refundTime"));
                stagePlans = stagePlans.stream().filter(x -> StagePlanStatus.LENDING.name().equals(x.getHbStatus()) && DateUtils.compareDate(refundTime, x.getRepayDate()) == 0).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(stagePlans)) {
                    StagePlan target = stagePlans.get(0);
                    boolean flag = incomeNotify.getNotifyPlans().stream().anyMatch(x -> x.getStageNo().equals(target.getStageNo()) && StagePlanStatus.PAY_OFF.name().equals(x.getStatus()));
                    if (flag) {

                        //主动创建一条还款流水
                        updateStagePlanHbPayOff(target.getStageOrderNo(), target.getStageNo(), target.getRepayDate(), true);

                        String bizSerial = addTranslog(target,incomeNotify.getUid(),incomeNotify.getBank());

                        createRepayBizFlowTask(incomeNotify.getBank(), Arrays.asList(target), getStageOrder(incomeNotify), bizSerial, refundTransBo.isRefundAll(), null);
                    }

                }
            }
        } catch (ParseException e) {
            log.warn("转换refundTime异常,{}", JSON.toJSONString(incomeNotify), e);
        }
    }

    @Override
    protected List<StagePlan> getStagePlans(IncomeNotify incomeNotify, RefundTransBo refundTransBo) {
        StagePlanExample example = new StagePlanExample();
        example.createCriteria()
                .andStageOrderNoEqualTo(incomeNotify.getStageOrderNo())
                .andFundStatusEqualTo(StagePlanStatus.LENDING.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

        return this.stagePlanService.getStagePlanByExample(example);
    }

    @Override
    protected void recordRefundInfo(IncomeNotify incomeNotify, RefundTransBo refundTransBo) {

        //幂等部分退货，只记录一次
//        if (!refundTransBo.isRefundAll()) {
//            this.transLogService.selectTransLogsWithBlobs()
//        }

        int beginStage = incomeNotify.getNotifyPlans().stream().min(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo)).get().getStageNo();
        int endStage = incomeNotify.getNotifyPlans().stream().max(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo)).get().getStageNo();
        //和本地数据过滤
        int minStage = this.stagePlanService.getStagePlanByStageOrderNo(incomeNotify.getStageOrderNo()).stream().filter(x -> StagePlanStatus.LENDING.name().equals(x.getHbStatus())).min(Comparator.comparing(StagePlan::getStageNo)).get().getStageNo();

        beginStage = beginStage < minStage ? minStage : beginStage;

        TransLog transLog = buildTransLog(incomeNotify, TransType.REFUND.name(), beginStage, endStage, StatusEnum.INIT.name(), refundTransBo.getHoldDate());
        transLogService.insertTransLog(transLog);
    }

    @Override
    public List<Integer> getStageOfPasteTag(IncomeNotify req, List<StagePlan> stagePlans, boolean isRefundAll) {

        try {
            if (!isRefundAll) {
                List<Integer> localLendingStageNos = stagePlans.stream()
                        .filter(x->StagePlanStatus.LENDING.name().equals(x.getHbStatus()))
                        .map(StagePlan::getStageNo)
                        .collect(Collectors.toList());
                boolean anyLending = req.getNotifyPlans().stream()
                        .anyMatch(x -> x.getStatus().equals(StagePlanStatus.LENDING.name()));
                if (anyLending) {
                    return req.getNotifyPlans().stream()
                            .filter(x->localLendingStageNos.contains(x.getStageNo()))
                            .map(IncomeNotify.NotifyPlan::getStageNo)
                            .collect(Collectors.toList());
                }
            }
        } catch (Exception e) {
            log.warn("解析日期expectHoldTime发生错误，{}", JSONObject.parseObject(req.getExt()).getString("expectHoldTime"));
            throw CommonExceptionFactory.requestValidException;
        }

        return null;
    }

    protected String addTranslog(StagePlan stagePlan,String uid,String bank) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UuidUtils.getUuid());
        transLog.setBizSerial(UuidUtils.getUuid());
        transLog.setTransType(TransType.REPAY.name());
        transLog.setSubTransType(TransType.REFUND.name());
        transLog.setStageOrderNo(stagePlan.getStageOrderNo());
        transLog.setBeginStage(stagePlan.getStageNo());
        transLog.setEndStage(stagePlan.getStageNo());
        transLog.setResult(StatusEnum.UNKNOWN.name());
        transLog.setUid(uid);
        transLog.setAmount(stagePlan.getTotalAmount());
        transLog.setReconState(ReconResultStatus.UNRECON.toString());
        transLog.setBank(bank);
        transLog.setMerchDate(new Date());
        this.transLogService.insertTransLog(transLog);
        return transLog.getBizSerial();
    }
}
