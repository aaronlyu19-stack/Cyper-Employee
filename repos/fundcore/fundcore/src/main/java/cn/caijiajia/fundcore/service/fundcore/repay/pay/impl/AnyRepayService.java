package cn.caijiajia.fundcore.service.fundcore.repay.pay.impl;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.repay.RepaymentTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static java.util.stream.Collectors.toList;

/**
 * 灵活还款处理类
 *
 * @author zengxiaojie
 */
@Slf4j
@Component
public class AnyRepayService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static final String CHANNEL = "channel";

    private static final String ANY_REPAY_BSKEY_PREFIX = ".ANY.REPAY.";

    /**
     * 随借随还（灵活还款）
     *
     * @param repayReq
     * @return
     */
    public RepayResp repay(RepayReq repayReq) {
        if (CollectionUtils.isEmpty(repayReq.getLoanIncomeStagePlanBos())) {
            return RepayResp.builder().transResult(TransResultStatus.FAILED.toString()).build();
        }
        String orderNo = repayReq.getStagePlans().get(0).getStageOrderNo();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);

        boolean singleRepayFlag = repayReq.getLoanIncomeStagePlanBos().size() == 1;

        RepaymentTypeEnum repayType;
        Boolean settle = Optional.of(repayReq.getExt()).map(map -> map.getBoolean("settle")).orElse(false);

        if (singleRepayFlag || settle) {
            RepayReq.LoanIncomeStagePlanBo loanIncomeStagePlanBo = repayReq.getLoanIncomeStagePlanBos().stream().findFirst().get();
            StagePlan stagePlan = stagePlanService.getStagePlan(loanIncomeStagePlanBo.getStageOrderNo(), loanIncomeStagePlanBo.getStage());
            // settle 只表示客账订单结清，并不代表提前结清，需要根据应还款日再判断是否提前结清
            settle = settle ? stagePlanService.isRepayAdvance(stagePlan) : false;
            // 获取还款类型
            repayType = settle ? RepaymentTypeEnum.EARLY_SETTLE : singleRepayHandler(loanIncomeStagePlanBo, stagePlan);

            // 封装业务流需要的分期数据
            if (settle) {
                List<RepayReq.StagePlanBo> stagePlanBos = new ArrayList<>();
                // 由于提前结清，上游也只会传1个分期，所以还要主动把剩下分期也封装进去
                Integer minStage = repayReq.getStagePlans().stream().min(Comparator.comparingInt(RepayReq.StagePlanBo::getStage)).get().getStage();
                for (int i = minStage; i <= stageOrder.getTotalStage(); i++) {
                    stagePlanBos.add(getStagePlanBo(stageOrder.getStageOrderNo(), i, stageOrder.getTotalStage()));
                }
                repayReq.setStagePlans(stagePlanBos);
            } else {
                RepayReq.StagePlanBo stagePlanBo = getStagePlanBo(orderNo, loanIncomeStagePlanBo.getStage(), stageOrder.getTotalStage());
                repayReq.setStagePlans(Lists.newArrayList(stagePlanBo));
            }

            // 创建translog 并开启业务流
            saveTransLogAndBizFlow(repayReq, stageOrder, loanIncomeStagePlanBo, repayType, true);
        } else {
            repayReq.getLoanIncomeStagePlanBos().sort(Comparator.comparing(RepayReq.LoanIncomeStagePlanBo::getStage));
            // 对于多期还款，循环判断每个分期，并创建业务流和translog
            for (RepayReq.LoanIncomeStagePlanBo loanIncomeStagePlanBo : repayReq.getLoanIncomeStagePlanBos()) {
                if (loanIncomeStagePlanBo.getPrincipal() < 1 && loanIncomeStagePlanBo.getFee() < 1) {
                    continue;
                }
                StagePlan stagePlan = stagePlanService.getStagePlan(loanIncomeStagePlanBo.getStageOrderNo(), loanIncomeStagePlanBo.getStage());
                // 获取还款类型
                repayType = singleRepayHandler(loanIncomeStagePlanBo, stagePlan);

                RepayReq.StagePlanBo stagePlanBo = getStagePlanBo(orderNo, loanIncomeStagePlanBo.getStage(), stageOrder.getTotalStage());
                repayReq.setStagePlans(Lists.newArrayList(stagePlanBo));

                // 创建业务流并创建translog
                saveTransLogAndBizFlow(repayReq, stageOrder, loanIncomeStagePlanBo, repayType, false);

            }
        }

        return RepayResp.builder().transResult(TransResultStatus.UNKNOWN.toString()).build();
    }

    private RepayReq.StagePlanBo getStagePlanBo(String orderNo, Integer repayStage, Integer totalStage) {
        return RepayReq.StagePlanBo.builder()
                .stageOrderNo(orderNo)
                .stage(repayStage)
                .totalStage(totalStage)
                .build();
    }

    /**
     * 单期还款处理逻辑
     */
    private RepaymentTypeEnum singleRepayHandler(RepayReq.LoanIncomeStagePlanBo loanIncomeStagePlanBo, StagePlan stagePlan) {
        int diffDate = DateUtils.compareDate(stagePlan.getRepayDate(), new Date());
        if (diffDate == 0) {
            // 到期还款
            return RepaymentTypeEnum.DUE_REPAY;
        } else if (diffDate < 0) {
            // 逾期，此时由于不确定逾期 应还金额，需要经过试算后，判断是逾期部分还款还是 逾期全额还款
            return RepaymentTypeEnum.OVERDUE_REPAY;
        } else {
            // 提前还款都是灵活还款
            return RepaymentTypeEnum.ANY_REPAY;
        }
    }

    // 添加translog 和 创建业务流
    private void saveTransLogAndBizFlow(RepayReq repayReq, StageOrder stageOrder, RepayReq.LoanIncomeStagePlanBo loanIncomeStagePlanBo, RepaymentTypeEnum repayType, boolean singleRepay) {
        TransLog transLog = buildTransLog(repayReq, stageOrder, loanIncomeStagePlanBo, repayType, singleRepay);
        transLogService.insertSelective(transLog);
        // 创建业务流
        RepayWay repayWay = repayReq.getExt() != null && repayReq.getExt().containsKey("repayWay") ? RepayWay.valueOf(repayReq.getExt().getString("repayWay")) : null;
        // 资方业务流输入项
        Map<String, Object> facts = new HashMap<>(8);
        repayReq.getStagePlans().sort(Comparator.comparing(RepayReq.StagePlanBo::getStage));
        List<Integer> stageNos = repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(toList());
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY).bizSerial(transLog.getBizSerial())
                .loanNo(stageOrder.getLoanReceiptNo())
                .settle(repayReq.getExt().getBoolean("settle"))
                .assetId(stageOrder.getAssetId())
                .uid(repayReq.getUid())
                .bank(repayReq.getBank())
                .stageNoList(stageNos)
                .repayReq(repayReq).orderNo(stageOrder.getStageOrderNo()).dataJson(new JSONObject())
                .repayWay(repayWay).repaymentType(repayType)
                .amount(ObjectUtil.defaultIfNull(loanIncomeStagePlanBo.getPrincipal(), 0) + ObjectUtil.defaultIfNull(loanIncomeStagePlanBo.getFee(), 0) + ObjectUtil.defaultIfNull(loanIncomeStagePlanBo.getInterest(), 0))
                .transType(TransType.REPAY.name())
                .build();

        String bizKey = getRepayBsKey(stageOrder.getFund(), stageOrder.getAssetId());
        if (repayReq.getBank().equals(BankEnum.FMBANK.toString())) {
            bo.setOnLineRepay(false);
            bo.setRepayWay(RepayWay.AO_OFFLINE);
            if (RepaymentTypeEnum.OVERDUE_REPAY.name().equals(repayType.name())) {
                bizKey = getRepayBsKey(String.join(".", stageOrder.getFund(), stageOrder.getAssetId(), RepaymentTypeEnum.OVERDUE_REPAY.name()), null);
            }
        }
        bizFlowFactory.runBizFlow(stageOrder.getFund(), bizKey, transLog.getBizSerial(), facts, bo);
    }

    private TransLog buildTransLog(RepayReq repayReq, StageOrder stageOrder, RepayReq.LoanIncomeStagePlanBo loanIncomeStagePlanBo, RepaymentTypeEnum repayType, boolean singleRepay) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        // 如果是多期还款，bizSerial = repayReq.getBizSerial() + 期数
        if (!singleRepay) {
            transLog.setBizSerial(repayReq.getBizSerial() + "-" + loanIncomeStagePlanBo.getStage());
            transLog.setBatchNo(repayReq.getBizSerial());
        } else {
            transLog.setBizSerial(repayReq.getBizSerial());
        }

        transLog.setUid(repayReq.getUid());
        transLog.setBeginStage(repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).min(Integer::compareTo).get());
        transLog.setEndStage(repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).max(Integer::compareTo).get());
        transLog.setStageOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
        transLog.setAmount(ObjectUtil.defaultIfNull(loanIncomeStagePlanBo.getPrincipal(), 0) + ObjectUtil.defaultIfNull(loanIncomeStagePlanBo.getFee(), 0) + ObjectUtil.defaultIfNull(loanIncomeStagePlanBo.getInterest(), 0));
        transLog.setTransType(TranType.REPAY.toString());
        transLog.setSubTransType(repayType.name());

        //新增交易流水号
        if (repayReq.getExt() != null) {
            if (repayReq.getExt().containsKey("merchSerial") && singleRepay) {
                String merchSerial = repayReq.getExt().getString("merchSerial");
                //还款流水号
                transLog.setBatchNo(merchSerial);
            }
            if (repayReq.getExt().containsKey("settle")) {
                //备用字段存放是否结清标示
                transLog.setRsv1(repayReq.getExt().getBoolean("settle") != null &&
                        repayReq.getExt().getBoolean("settle") ? "1" : "0");
            }
            if (repayReq.getExt().containsKey("repayWay")) {
                transLog.setRespCode(repayReq.getExt().getString("repayWay"));
            }
            if (repayReq.getExt().containsKey("repayTime")) {
                transLog.setMerchDate(repayReq.getExt().getDate("repayTime"));
            }
        }
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(repayReq.getBank());
        transLog.setAssetId(stageOrder.getAssetId());
        transLog.setCardNo(repayReq.getCardNo());
        transLog.setDeductChannel("DOCKING".equalsIgnoreCase(repayReq.getExt().getString(CHANNEL)) ?
                repayReq.getBank() : repayReq.getExt().getString(CHANNEL));
        return transLog;
    }

    private String getRepayBsKey(String bank, String assetId) {
        if (Strings.isNullOrEmpty(assetId)) {
            return repayConfigs.getRepayBizkey().get(bank);
        }

        if (BankEnum.FMBANK.name().equals(bank)) {
            return getRepayBsKey(bank + ANY_REPAY_BSKEY_PREFIX + assetId, null);
        }

        String bsKey = getRepayBsKey(bank + "." + assetId, null);
        if (Strings.isNullOrEmpty(bsKey)) {
            return getRepayBsKey(bank, null);
        }
        return bsKey;
    }
}
