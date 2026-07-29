package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.domain.ReconciliationDifLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 还款结果对账
 * <p>
 * 针对汇总式文件，计划实扣金额未明确
 *
 * @Author wangjingyuan
 * @Date 2019-09-02 16:43
 * @Version 1.0
 **/
@Slf4j
@Service
@Primary
public class RepayResultReconService extends CommonReconService {

    /**
     * 对账资方还款入账结果
     *
     * @param map
     * @param reconCounts
     * @return
     */
    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        RepayReconInfo repayReconInfo = getRepayReconInfo(map);
        int repayAmt = repayReconInfo.getTotalAmount().intValue();
        // 查询还款计划
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(repayReconInfo.getTransId());
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrder.getStageOrderNo(),
                Integer.parseInt(repayReconInfo.getStage()));
        // 还款计划不存在或还呗还款状态非结清
        if (stagePlan == null) {
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.HB_SINGLE_OUT);
            reconCounts.getBankLoanCount().getAndIncrement();
            reconCounts.getBankLoanAmt().getAndAdd(repayAmt);
            reconCounts.getHbLoanSingleOutCount().getAndIncrement();
            return true;
        }
        // 存储还款计划数据
        map.put(ReconConstants.STAGE_PLAN, stagePlan);
        reconCounts.getBankLoanCount().getAndIncrement();
        reconCounts.getBankLoanAmt().getAndAdd(repayAmt);
        reconCounts.getHbLoanCount().getAndIncrement();
        reconCounts.getHbLoanAmt().getAndAdd(stagePlan.getTotalAmount());

        // 更新还款计划状态
        StagePlan updStagePlan = new StagePlan();
        updStagePlan.setId(stagePlan.getId());
        updStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        updStagePlan.setFundRepaidTime(DateUtils.stringToDate(repayReconInfo.getTransDate(), DateStyle.YYYYMMDD));
        updStagePlan.setActualAmount(repayAmt);
        stagePlanService.updateByPrimaryKeySelective(updStagePlan);

        //更新订单状态
        if (stageOrder.getTotalStage().equals(Integer.parseInt(repayReconInfo.getStage()))) {
            StageOrder order = new StageOrder();
            order.setId(stageOrder.getId());
            order.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            order.setFundRepayTime(DateUtils.stringToDate(repayReconInfo.getTransDate(), DateStyle.YYYYMMDD));
            stageOrderService.updateByPrimaryKeySelective(order);
        }
        return false;
    }

    /**
     * 添加diff元素
     *
     * @param map
     */
    @Override
    protected void encapsulateDiffRecord(Map<String, Object> map, ReconciliationDifLog record) {
        // 记录对账文件信息
        if (map.get(ReconConstants.BANK_DATA) != null) {
            RepayReconInfo repayReconInfo = getRepayReconInfo(map);
            record.setInboundId(repayReconInfo.getTransId());
            record.setBankOriginalData(repayReconInfo.getOriginData());
        }

        // 记录还款交易信息
        if (map.get(ReconConstants.STAGE_PLAN) != null) {
            StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);
            record.setHbOriginalData(JSONObject.toJSONString(stagePlan));
            record.setHbStageOrderNo(stagePlan.getStageOrderNo());
            record.setHbStagePlanNo(stagePlan.getStagePlanNo());
        }

        // 记录差异数据
        if (map.get(ReconConstants.DIF_DATA) != null) {
            record.setDifferentData(map.get(ReconConstants.DIF_DATA).toString());
        }
    }

    /**
     * 比较对账状态、金额等是否一致
     *
     * @param map
     * @param reconCounts
     * @return
     */
    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        RepayReconInfo repayReconInfo = getRepayReconInfo(map);
        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);

        // 如果对账状态不一致，记录状态差异
        boolean reconResult = repayReconInfo.getTransStatus().equals(convertRepayHbStatus(stagePlan))
                || (TransResultStatus.UNKNOWN.equals(convertRepayHbStatus(stagePlan)));
        if (!reconResult) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.STATUS_DIF);
            JSONObject json = new JSONObject();
            json.put("hbStatus", stagePlan.getHbStatus());
            json.put("bankStatus", repayReconInfo.getTransStatus());
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getLoanDifCount().getAndIncrement();
            return false;
        }

        // 如果对账金额不一致，记录金额差异，因为福琪不需要记录差值暂未开启
//        int bankRepayAmt = repayReconInfo.getTotalAmount().intValue();
//        reconResult = stagePlan.getTotalAmount().equals(bankRepayAmt);
//        if (!reconResult) {
//            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
//            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.AMOUNT_DIF);
//            JSONObject json = new JSONObject();
//            json.put("hbAmount", stagePlan.getTotalAmount());
//            json.put("bankAmount", bankRepayAmt);
//            map.put(ReconConstants.DIF_DATA, json.toJSONString());
//            reconCounts.getLoanDifCount().getAndIncrement();
//            return false;
//        }

        // 对账状态及金额一致则成功
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.toString());
        reconCounts.getLoanSuccessCount().getAndIncrement();
        return true;
    }

    /**
     * 转换订单的支付状态
     *
     * @param stagePlan
     * @return
     */
    protected TransResultStatus convertRepayHbStatus(StagePlan stagePlan) {
        String hbStatus = stagePlan.getHbStatus();

        if (StringUtils.isEmpty(hbStatus)) {
            return TransResultStatus.UNKNOWN;
        }

        TransResultStatus transResultStatus = TransResultStatus.UNKNOWN;
        switch (StagePlanStatusEnum.valueOf(hbStatus)) {
            case PAY_OFF:
                transResultStatus = TransResultStatus.SUCCESS;
                break;
            case FAIL:
                transResultStatus = TransResultStatus.FAILED;
                break;
            default:
        }

        return transResultStatus;
    }

    /**
     * 更新还款计划为结清并更新transLog的对账状态
     *
     * @param map
     */
    @Override
    public void updateReconStatus(Map<String, Object> map) {
        // 如果订单不存在则不更新
        if (map.get(ReconConstants.STAGE_PLAN) == null) {
            return;
        }

        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);

        // 更新还款记录对账状态为成功
        StagePlan updTransLog = new StagePlan();
        updTransLog.setId(stagePlan.getId());
        updTransLog.setReconState(map.get(ReconConstants.RECON_STATUS).toString());
        stagePlanService.updateByPrimaryKeySelective(updTransLog);
    }

    /**
     * 检查资方掉单
     *
     * @param reconCounts
     * @param orderDate
     */
    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        StagePlanExample stagePlanExample = getBankCheckExample(reconCounts, orderDate);

        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        for (StagePlan stagePlan : stagePlans) {
            reconCounts.getHbLoanCount().getAndIncrement();
            reconCounts.getHbLoanAmt().getAndAdd(stagePlan.getTotalAmount());
            reconCounts.getBankLoanSingleOutCount().getAndIncrement();
            Map<String, Object> map = Maps.newHashMap();
            map.put(ReconConstants.STAGE_PLAN, stagePlan);
            map.put(ReconConstants.RECON_TYPE, getReconType().name());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.BANK_SINGLE_OUT);
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL);
            saveDif2DB(map, orderDate);
        }
    }

    /**
     * @param reconCounts
     * @param orderDate
     * @return
     */
    protected StagePlanExample getBankCheckExample(ReconCounts reconCounts, Date orderDate) {
        Date startDt = new DateTime(orderDate).minusDays(1).withTimeAtStartOfDay().toDate();
        Date endDt = new DateTime(orderDate).withTimeAtStartOfDay().toDate();

        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andReconStateEqualTo(ReconResultStatus.UNRECON.toString())
                // 发起日期早于两天之前-福琪特性
                .andHbRepaidTimeBetween(startDt, endDt)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    /**
     * 解析还款详情
     *
     * @param map
     * @return
     */
    private RepayReconInfo getRepayReconInfo(Map<String, Object> map) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        RepayReconInfo repayResultReconInfo = JSONObject.toJavaObject(object, RepayReconInfo.class);
        return repayResultReconInfo;
    }


    @Override
    protected void droppedAfter(Map<String, Object> map, ReconCounts reconCounts) {
        try {
            if(!ifClearing()) {
                return;
            }
            JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
            object.put(ClearingReconConstant.ACTUAL_LABEL, Optional.ofNullable(object.get(ClearingReconConstant.ACTUAL_LABEL)).orElse(map.get(ClearingReconConstant.ACTUAL_LABEL)));
            clearingRepayReconAgentAdapter.handle(object, ClearingRepayReconOperationContext.builder().ifAccum(ifAccum()).build());
        } catch (Exception e) {
            log.warn("二清对账处理异常：", e);
        }

    }
    /**
     * 对账类型
     *
     * @return
     */
    @Override
    protected ReconType getReconType() {
        return ReconType.REPAY;
    }
}
