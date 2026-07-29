package cn.caijiajia.fundcore.service.pipeline.v2.repay.aibankdcp;

import cn.caijiajia.bankgateway.common.resp.IncomeNotifyDetailResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.Status;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.PAY_OFF;


@Slf4j
@Service
public class AibankdcpRepayCheckProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private RepayDetailLogService repayDetailLogService;

    private static final String ACCOUNTING_STAGE = "accountingStage";
    private static final String BEFORE_LOAN = "BEFORE_LOAN";

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        JSONObject dataJson = repayTransBo.getDataJson();
        // 提前还当期跨日场景 (translog 失败 repayDetailLog 打hold标)
        if (dataJson.containsKey(ACCOUNTING_STAGE) && BEFORE_LOAN.equals(dataJson.getString(ACCOUNTING_STAGE))
                && isCrossDay(repayTransBo)) {
            updateRepayDetailLog(repayTransBo);
            updateTransLog(repayTransBo);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }
        // 还款检查输入项设置初始值
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);

        String orderNo = repayTransBo.getRepayReq().getOrderNo();
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);

        if (isRefund(repayTransBo)) {
            //recheck fundstatus是否payoff，多次退货可出现这种情况
            List<StagePlan> recheckStagePlans = stagePlans.stream().filter(x -> repayTransBo.getStageNoList().contains(x.getStageNo()) && StagePlanStatus.LENDING.name().equals(x.getFundStatus())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(recheckStagePlans)) {
                log.info("该笔申请分期已结清，无需再次同步资方，{}", JSON.toJSONString(repayTransBo));
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
        }

        // 当前订单的所有分期计划的hb_status是否等于payoff
        StageOrder stageOrderInfo = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        boolean allStagePlanIsPayOff = stagePlans.stream().allMatch(stagePlan -> stagePlan.getHbStatus().equals(PAY_OFF.name()));
        // 订单表的hb_status是否等于payoff
        boolean stageOrderIsPayOff = PAY_OFF.name().equals(stageOrderInfo.getHbStatus());

        if (repayTransBo.getStageNoList().size() > 1 || isLastStageNo(repayTransBo, orderNo) || allStagePlanIsPayOff || stageOrderIsPayOff) {
            setRepayExtParam(repayTransBo, true);
        } else {
            setRepayExtParam(repayTransBo, false);
        }
        // 判断是否是提前还当期 并打上标签
        if (checkIsRepayAdvance(repayTransBo)) {
            Map<String, Integer> resultMap = new HashMap<>(8);
            resultMap.put(RepayCheckEnum.REPAY_ADVANCE.toString(), 1);
            repayTransBo.setResultMap(resultMap);
        }

        return createSuccessProcessResult();
    }

    /**
     * 更新translog失败状态
     * @param repayTransBo
     */
    private void updateTransLog(RepayTransBo repayTransBo) {
        TransLog log = transLogService.getTransLogNoBlobByBizSerial(repayTransBo.getBizSerial());
        log.setMessage("DCP提前还当期跨期还款-hold账");
        log.setResult(StatusEnum.FAIL.name());
        transLogService.updateTransLogByBizSerial(log, repayTransBo.getBizSerial());
    }

    /**
     * 为提前还当期的跨日的场景打上hold标
     */
    private void updateRepayDetailLog(RepayTransBo repayTransBo) {
        String orderNo = repayTransBo.getOrderNo();
        String replaceBizSerial = repayTransBo.getBizSerial().replace("-" + orderNo, "");
        List<Integer> stageNoList = repayTransBo.getStageNoList();
        List<RepayDetailLogWithBLOBs> currentDetailLogs =
                repayDetailLogService.queryRepayDetailsWithBLOBS(repayTransBo.getOrderNo(), stageNoList, replaceBizSerial);
        if (CollectionUtils.isNotEmpty(currentDetailLogs) && stageNoList.size() == 1) {
            RepayDetailLogWithBLOBs repayDetailLogWithBlobs = currentDetailLogs.get(0);
            repayDetailLogWithBlobs.setRsvTxt1(IncomeNotifyDetailResp.IncomeStatus.HOLD.name());
            repayDetailLogService.updateDetailLogByBizSerialAndStageNoAndOrderNo(repayDetailLogWithBlobs, replaceBizSerial, stageNoList.get(0), orderNo);
        }
    }

    /**
     * 判断是否是提前还当期
     *
     * @param repayTransBo
     * @return
     */
    private boolean checkIsRepayAdvance(RepayTransBo repayTransBo) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(repayTransBo.getRepayReq().getStagePlans());
        String bank = repayTransBo.getBank();
        return repayTransBo.getStageNoList().size() == 1
                && !stagePlanService.settleAdvance(stagePlans, bank)
                && stagePlanService.isRepayAdvance(stagePlans.get(0), bank);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    private boolean isRefund(RepayTransBo repayTransBo) {

        if (null == repayTransBo.getDataJson()) {
            return false;
        }

        return repayTransBo.getDataJson().getJSONObject("refundTransBo") != null;

    }

    /**
     * 设置扩展参数
     *
     * @param repayTransBo
     */
    private void setRepayExtParam(RepayTransBo repayTransBo, boolean isSettleAdvance) {
        Map<String, String> repayExtParam = Maps.newHashMap();
        if (isSettleAdvance) {
            repayExtParam.put("settleFlat", "1");
        } else {
            repayExtParam.put("settleFlat", "0");
        }
        repayTransBo.setRepayExtParam(repayExtParam);
    }

    /**
     * 当前还款分期是否为最后一期
     *
     * @param repayTransBo
     * @param orderNo
     * @return
     */
    private boolean isLastStageNo(RepayTransBo repayTransBo, String orderNo) {
        int size = repayTransBo.getStageNoList().size();
        Integer currentStageNo = repayTransBo.getStageNoList().get(size - 1);
        StagePlan currentStagePlan = stagePlanService.getStagePlan(orderNo, currentStageNo);
        return currentStageNo.equals(currentStagePlan.getTotalStage());
    }


    /**
     * 拿translog的创建时间与当前时间比较 判断是否跨日
     * @param repayTransBo
     * @return
     */
    private boolean isCrossDay(RepayTransBo repayTransBo) {
        TransLog transLog = transLogService.selectRepayTransLogByBizSerial(repayTransBo.getBizSerial(), TransType.INCOME.name());
        Date createdAt = transLog.getCreatedAt();
        LocalDate localDate = DateUtils.date2LocalDate(createdAt);
        LocalDate now = LocalDate.now();
        return !localDate.isEqual(now);
    }

}