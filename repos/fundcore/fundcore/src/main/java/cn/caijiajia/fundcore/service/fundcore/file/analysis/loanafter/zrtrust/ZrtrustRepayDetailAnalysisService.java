package cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.zrtrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.afterloan.RepayDetailFileBo;
import cn.caijiajia.fundcore.bo.afterloan.StandRepayDetailLogBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.bo.repay.TrustBuybackBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.RepayTypeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.service.standard.afterloan.FundStandRepayDetailLogService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc ：FileGenTypeEnum.REPAYDETAIL
 * @auth ：mickey
 * @date ：2023/2/13
 **/
@Slf4j
@Service
@SupportBank(BankEnum.ZRTRUST)
public class ZrtrustRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private Configs configs;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private FundStandRepayDetailLogService fundStandRepayDetailLogService;

    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<StandRepayDetailLogBo> repayDetailLogs = fundStandRepayDetailLogService.listRepayDetailByCreatedAt(executeDate);
        String bizDate = convertDate(executeDate, ZrTrustConst.DATE_STYLE);
        // 入账和回购 不能在同一天发生
        // 昨天发生入账的数据
        List<String> bizDataList = repayDetailLogs == null ? new ArrayList<>() : repayDetailLogs.stream()
                .map(s -> buildLineByIncome(s, bizDate))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bizDataList)) {
            bizDataList = new ArrayList<>();
        }

        // 获取昨天回购的还款订单
        List<TransLog> transLogs = transLogService.listByBuyBack(bank, executeDate);
        if (!CollectionUtils.isEmpty(transLogs)) {
            for (TransLog transLog : transLogs) {
                bizDataList.add(buildLineByBuyback(transLog, bizDate));
            }
        }
        if (!CollectionUtils.isEmpty(bizDataList)) {
            bizDataList = bizDataList.stream().filter(s -> StringUtils.isNotBlank(s)).collect(Collectors.toList());
        }
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(bizDataList).build();
        return Arrays.asList(JSONObject.toJSONString(singleAssembleResult));

    }

    /**
     * 构建入账行
     *
     * @param s
     * @param bizDate
     * @return
     */
    private String buildLineByIncome(StandRepayDetailLogBo s, String bizDate) {
        RepayDetailFileBo repayDetailFileBo = new RepayDetailFileBo();
        BeanUtils.copyProperties(s, repayDetailFileBo);
        repayDetailFileBo.setBizDate(bizDate);
        return convertContent(repayDetailFileBo);
    }

    /**
     * 构建 回购行
     *
     * @param transLog
     * @param bizDate
     * @return
     */
    private String buildLineByBuyback(TransLog transLog, String bizDate) {
        TrustBuybackBo trustBuybackBo = JSONObject.toJavaObject(JSONObject.parseObject(transLog.getRespInfo()), TrustBuybackBo.class);
        RepayDetailFileBo repayDetailFileBo = new RepayDetailFileBo();
        repayDetailFileBo.setBizDate(bizDate);
        repayDetailFileBo.setStageOrderNo(transLog.getStageOrderNo());
        repayDetailFileBo.setStageNo(transLog.getBeginStage());
        repayDetailFileBo.setRepayLabel(ClearingRepayLabelEnum.BUYBACK.name());
        repayDetailFileBo.setStageOrderNo(transLog.getStageOrderNo());
        repayDetailFileBo.setStageNo(transLog.getBeginStage());
        repayDetailFileBo.setDueWarrantyFee(0);
        repayDetailFileBo.setActualRepaidPrincipal(trustBuybackBo.getCurrActualPrincipal());
        repayDetailFileBo.setActualRepaidInterest(trustBuybackBo.getCurrActualInterest());
        repayDetailFileBo.setActualRepaidPenalty(trustBuybackBo.getCurrActualPenalty());
        repayDetailFileBo.setActualRepaidBreachOverdue(0);
        repayDetailFileBo.setActualRepaidBreachEarlySettle(0);
        repayDetailFileBo.setActualRepaidFee(0);
        repayDetailFileBo.setActualRepaidTotalAmount(transLog.getAmount());
        repayDetailFileBo.setFreeInterest(0);
        repayDetailFileBo.setFreePenalty(0);
        repayDetailFileBo.setFreeWarrantyFee(0);
        repayDetailFileBo.setFreePrepaymentFee(0);
        return convertContent(repayDetailFileBo);

    }

    public String convertContent(RepayDetailFileBo repayDetailFileBo) {
        String separator = ZrTrustConst.SEPARATOR;

        String orderNo = repayDetailFileBo.getStageOrderNo();
        Integer stageNo = repayDetailFileBo.getStageNo();
        String execDate = repayDetailFileBo.getBizDate();
        RepayPlanItemBo repayPlanByOrderNo = repayPlanService.getRepayPlanByOrderNo(orderNo, stageNo);
        if (repayPlanByOrderNo == null) {
            log.warn("获取不到对应的还款计划:{}", JSONObject.toJSONString(repayDetailFileBo));
            return null;
        }

        boolean buyback = ClearingRepayLabelEnum.BUYBACK.getCode().equals(repayPlanByOrderNo.getActualLabel());
        // 昨天入账的，且发生了回购的剔除
        if (buyback && !ClearingRepayLabelEnum.BUYBACK.name().equals(repayDetailFileBo.getRepayLabel())) {
            log.warn("该分期已回购:{}", JSONObject.toJSONString(repayDetailFileBo));
            return null;
        }
        String transSerial = getTransSerial(repayPlanByOrderNo);
        String defaultSerial = repayPlanByOrderNo.getLoanReceiptNo() + "_" + repayPlanByOrderNo.getStageNo();

        StringBuilder sb = new StringBuilder();
        sb.append(execDate).append(separator);
        // 扣款流水号
        sb.append(Optional.ofNullable(transSerial).orElse(defaultSerial)).append(separator);
        // 项目编号
        sb.append(getProjectNo(repayPlanByOrderNo.getAssetId())).append(separator);
        // 借据编号
        sb.append(repayPlanByOrderNo.getLoanReceiptNo()).append(separator);
        // 期数
        sb.append(repayPlanByOrderNo.getStageNo()).append(separator);
        // 还款日期
        sb.append(execDate).append(separator);
        // 应还本金
        sb.append(repayPlanByOrderNo.getDuePrincipal()).append(separator);
        // 实还本金
        sb.append(repayDetailFileBo.getActualRepaidPrincipal()).append(separator);
        // 减免本金
        sb.append(0).append(separator);
        // 应还利息
        sb.append(repayPlanByOrderNo.getDueInterest()).append(separator);
        // 实还利息
        sb.append(repayDetailFileBo.getActualRepaidInterest()).append(separator);
        // 减免利息
        sb.append(repayDetailFileBo.getFreeInterest()).append(separator);
        // 应还罚息
        sb.append(repayPlanByOrderNo.getDuePenalty()).append(separator);
        // 实还罚息
        sb.append(repayDetailFileBo.getActualRepaidPenalty()).append(separator);
        // 减免罚息
        sb.append(repayDetailFileBo.getFreePenalty()).append(separator);
        // 实还服务费
        sb.append(0).append(separator);
        // 实还分期手续费
        sb.append(0).append(separator);
        // 实还提前还款违约金
        sb.append(repayDetailFileBo.getActualRepaidBreachEarlySettle()).append(separator);
        // 还款方式
        sb.append(getRepayWay(transSerial)).append(separator);
        sb.append(getRepayType(repayPlanByOrderNo)).append(separator);
        // 网银流水号
        sb.append(Optional.ofNullable(transSerial).orElse(defaultSerial));

        return sb.toString();
    }

    @Override
    public String analysis(String bank, String evidence) {
        return evidence;

    }

    /**
     * 获取资方的配置参数
     */

    private String getProjectNo(String assetId) {
        Map<String, String> fundAssetId = configs.getFundAssetId();
        return fundAssetId.get(assetId);
    }

    /**
     * 获取还款流水号，如果线下还款，无流水号情况，则按stageOrderNo_stageNo
     *
     * @param repayPlanByOrderNo
     * @return
     */
    private String getTransSerial(RepayPlanItemBo repayPlanByOrderNo) {
        List<TransLog> transLogs = transLogService.listByOrderAndTransType(repayPlanByOrderNo.getStageOrderNo(), repayPlanByOrderNo.getFund(), TransType.REPAY.name());
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        }
        TransLog targetTrans = transLogs.stream()
                .filter(transLog -> repayPlanByOrderNo.getStageNo() >= transLog.getBeginStage() && repayPlanByOrderNo.getStageNo() <= transLog.getEndStage())
                .collect(Collectors.toList()).stream().findFirst().orElse(null);
        return targetTrans == null ? null : targetTrans.getSerialNo();
    }

    private String getRepayWay(String transSerial) {
        if (StringUtils.isNotBlank(transSerial)) {
            return "1";
        }
        return "2";
    }

    private String getRepayType(RepayPlanItemBo repayPlanByOrderNo) {

        if (ClearingRepayLabelEnum.BUYBACK.getCode().equals(repayPlanByOrderNo.getActualLabel())) {
            return "09";
        }
        long days = DateUtils.betweenDays(repayPlanByOrderNo.getHbRepaidTime(), repayPlanByOrderNo.getAgreedRepayDate());

        if (days < 0) {
            return "02";
        }
        if (days == 0) {
            return "01";
        }
        return "03";
    }
}
