package cn.caijiajia.fundcore.service.standard.afterloan;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.afterloan.StandRepayDetailLogBo;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc ：资金标准化  统一入账成分服务类
 * @auth ：mickey
 * @date ：2023/2/3
 **/

@Slf4j
@Service
public class FundStandRepayDetailLogService {

    @Autowired
    private RepayDetailLogService repayDetailLogService;

    public List<StandRepayDetailLogBo> listRepayDetailByCreatedAt(Date bizDate) {
        List<RepayDetailLogWithBLOBs> repayDetailLogs = repayDetailLogService.queryBlobByCreatedAt(bizDate);
        if (CollectionUtils.isEmpty(repayDetailLogs)) {
            return new ArrayList<>();
        }
        Map<String, List<RepayDetailLogWithBLOBs>> repayLogMap =
                repayDetailLogs.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageOrderNo));

        List<StandRepayDetailLogBo> result = new ArrayList<>();
        for (String stageOrderNo : repayLogMap.keySet()) {
            List<RepayDetailLogWithBLOBs> detailLogWithBLOBs = repayLogMap.get(stageOrderNo);
            Map<Integer, List<RepayDetailLogWithBLOBs>> stageNoMap =
                    detailLogWithBLOBs.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageNo));
            for (Integer stageNo : stageNoMap.keySet()) {
                result.add(buildStandRepayDetailLogBo(stageNo, stageNoMap.get(stageNo)));
            }
        }
        return result;
    }

    public StandRepayDetailLogBo getStandRepayDetailLog(String orderNo, Integer stageNo) {
        Map<Integer, StandRepayDetailLogBo> standRepayDetailLogBoMap = repayDetailLogBoList(orderNo, Arrays.asList(stageNo));

        if (MapUtils.isEmpty(standRepayDetailLogBoMap)) {
            return null;
        }
        return standRepayDetailLogBoMap.get(stageNo);
    }

    public Map<Integer, StandRepayDetailLogBo> repayDetailLogBoList(String orderNo, List<Integer> stageNoList) {
        List<RepayDetailLogWithBLOBs> originDataList = repayDetailLogService.queryRepayDetailsWithBLOBS(orderNo, stageNoList);
        if (CollectionUtils.isEmpty(originDataList)) {
            return new HashMap<>();
        }
        Map<Integer, List<RepayDetailLogWithBLOBs>> repayLogMap =
                originDataList.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageNo));

        Map<Integer, StandRepayDetailLogBo> result = new HashMap<>();
        for (Integer stageNo : repayLogMap.keySet()) {
            List<RepayDetailLogWithBLOBs> repayDetailLogs = repayLogMap.get(stageNo);
            result.put(stageNo, buildStandRepayDetailLogBo(stageNo, repayDetailLogs));
        }
        return result;
    }

    public Map<Integer, StandRepayDetailLogBo> listRepayLogByBizSerial(String bizSerial) {
        List<RepayDetailLogWithBLOBs> originDataList = repayDetailLogService.listByIncomeSerial(bizSerial);
        if (CollectionUtils.isEmpty(originDataList)) {
            return new HashMap<>();
        }
        Map<Integer, List<RepayDetailLogWithBLOBs>> repayLogMap =
                originDataList.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageNo));

        Map<Integer, StandRepayDetailLogBo> result = new HashMap<>();
        for (Integer stageNo : repayLogMap.keySet()) {
            List<RepayDetailLogWithBLOBs> repayDetailLogs = repayLogMap.get(stageNo);
            result.put(stageNo, buildStandRepayDetailLogBo(stageNo, repayDetailLogs));
        }
        return result;

    }

    private StandRepayDetailLogBo buildStandRepayDetailLogBo(Integer stageNo, List<RepayDetailLogWithBLOBs> repayDetailLogs) {
        StandRepayDetailLogBo standRepayDetailLogBo = new StandRepayDetailLogBo();
        standRepayDetailLogBo.setLastIncomeSerial(repayDetailLogs.stream().sorted(Comparator.comparing(RepayDetailLogWithBLOBs::getId).reversed()).findFirst().get().getIncomeSerial());
        standRepayDetailLogBo.setStageOrderNo(repayDetailLogs.get(0).getStageOrderNo());
        standRepayDetailLogBo.setStageNo(stageNo);
        standRepayDetailLogBo.setDueWarrantyFee(getWarrantyFee(repayDetailLogs));
        standRepayDetailLogBo.setActualRepaidPrincipal(getPrinciple(repayDetailLogs));
        standRepayDetailLogBo.setActualRepaidInterest(getInterest(repayDetailLogs));
        standRepayDetailLogBo.setActualRepaidPenalty(getFee(repayDetailLogs));
        standRepayDetailLogBo.setActualRepaidBreachOverdue(0);
        standRepayDetailLogBo.setActualRepaidBreachEarlySettle(getPrepaymentFee(repayDetailLogs));
        standRepayDetailLogBo.setActualRepaidFee(getMerchantFee(repayDetailLogs));
        standRepayDetailLogBo.setActualRepaidTotalAmount(getAmount(repayDetailLogs));
        RepayDetailLogWithBLOBs first = repayDetailLogs.stream().sorted(Comparator.comparingLong(RepayDetailLog::getId).reversed()).findFirst().get();
        IncomeNotify.NotifyPlan notifyPlan = getNotifyPlan(first);
        standRepayDetailLogBo.setFreeInterest(Optional.ofNullable(notifyPlan.getFeeFree()).orElse(0));
        standRepayDetailLogBo.setFreePenalty(Optional.ofNullable(notifyPlan.getInterestFree()).orElse(0));
        standRepayDetailLogBo.setFreeWarrantyFee(Optional.ofNullable(notifyPlan.getWarrantyFeeFree()).orElse(0));
        standRepayDetailLogBo.setFreePrepaymentFee(Optional.ofNullable(notifyPlan.getPrepaymentFeeFree()).orElse(0));
        standRepayDetailLogBo.setFreePrepaymentFee(Optional.ofNullable(notifyPlan.getRealRepayAmount()).orElse(0));
        standRepayDetailLogBo.setNotifyPlan(notifyPlan);
        return standRepayDetailLogBo;
    }

    private IncomeNotify.NotifyPlan getNotifyPlan(RepayDetailLogWithBLOBs repayDetailLogWithBLOBs) {
        String rsvTxt1 = repayDetailLogWithBLOBs.getRsvTxt1();
        IncomeNotify.NotifyPlan notifyPlan = JSONObject.toJavaObject(JSONObject.parseObject(rsvTxt1), IncomeNotify.NotifyPlan.class);
        return notifyPlan;
    }

    /**
     * 实还罚息
     *
     * @param repayDetailLogList
     * @return
     */
    private Integer getFee(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getFee()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    /**
     * 提前还款违约金
     *
     * @param repayDetailLogList
     * @return
     */
    private Integer getPrepaymentFee(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getPrepaymentFee()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    /**
     * 手续费
     *
     * @param repayDetailLogList
     * @return
     */
    private Integer getMerchantFee(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getMerchantFee()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    /**
     * 应还保费
     *
     * @param repayDetailLogList
     * @return
     */
    private Integer getWarrantyFee(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getWarrantyFee()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    /**
     * 实还利息
     *
     * @param repayDetailLogList
     * @return
     */
    private Integer getInterest(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getInterest()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    /**
     * 实还本金
     *
     * @param repayDetailLogList
     * @return
     */
    private Integer getPrinciple(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getPrinciple()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    /**
     * 实还总额
     *
     * @param repayDetailLogList
     * @return
     */
    private Integer getAmount(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getRepayAmount()).orElse(0)).reduce(Integer::sum).orElse(0);
    }


}
