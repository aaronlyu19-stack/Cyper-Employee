package cn.sunline.cls.own.batch.dataRecon.common;
import java.math.BigDecimal;

import cn.caijiajia.accountbalance.common.constant.OrderStatusEnum;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.batch.common.DataReconTypeEnum;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayPlanRecon;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayPlanRecon;
import cn.sunline.cls.own.batch.dataRecon.kafka.bo.FilegwItemBo;
import cn.sunline.cls.own.batch.dataRecon.kafka.bo.FundRepayPlanLogBO;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.constant.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2022-05-18 20:14
 **/
@Service
public class RepayPlanReconService {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private BatchStatusFacility batchStatusFacility;
    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private RClsRepayPlanRecon rClsRepayPlanRecon;
    @Autowired
    private LoanInquirer loanInquirer;

    @Autowired
    private LoanCoreAppConfig configs;

    public boolean save(FilegwItemBo item){
        KC.threadLocal.setUserId(Constants.USER_ID);
        KC.threadLocal.setCurrentOrg(Constants.ORG);

        try {
            Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
            ClsRepayPlanRecon  clsRepayPlanRecon = new ClsRepayPlanRecon();
            // 业务时间
            clsRepayPlanRecon.setBizDate(bizDate);
            // 机构号
            clsRepayPlanRecon.setOrg(KC.threadLocal.getCurrentOrg());
            clsRepayPlanRecon.setOptFlag(DataReconTypeEnum.P.name());
            // 订单编号
            if (StringUtils.isNotBlank(item.getOrderId())) {
                clsRepayPlanRecon.setOrderId(item.getOrderId());
                ClsLoan clsLoan = loanInquirer.findLoanByBillNo(item.getOrderId());
                if (clsLoan != null) {
                    clsRepayPlanRecon.setUid(clsLoan.getUid());
                }
            }
            //灰度里的uid 暂时不去处理
            if(judgeFundUidGray(item.getBank(), clsRepayPlanRecon.getUid())){
                clsRepayPlanRecon.setOptFlag(DataReconTypeEnum.I.name());
            }

            clsRepayPlanRecon.setBank(item.getBank());
            clsRepayPlanRecon.setReconSource(item.getBank());
            clsRepayPlanRecon.setAssetId(item.getAssetId());
            // 分期
            if (item.getStageNo() !=null) {
                clsRepayPlanRecon.setStage(item.getStageNo());
            }
            // 分期状态
            if (StringUtils.isNotBlank(item.getTermStatus())) {
                clsRepayPlanRecon.setTermStatus(item.getTermStatus());
            }
            // 还款日
            if (null != item.getRepayDate()) {
                clsRepayPlanRecon.setRepayDate(item.getRepayDate());
            }
            // 实际还款日
            if (null != item.getPaidOutDate()) {
                clsRepayPlanRecon.setRealRepayDate(item.getPaidOutDate());
            }
            // 应还金额
            if (null != item.getSchdTotAmout()) {
                clsRepayPlanRecon.setSchdTotAmt(item.getSchdTotAmout());
            }

            // 应还本金
            if (null != item.getSchdPrin()) {
                clsRepayPlanRecon.setSchdPrin(item.getSchdPrin());
            }
            // 应还利息
            if (null != item.getSchdInt()) {
                clsRepayPlanRecon.setSchdInt(item.getSchdInt());
            }
            // 应还罚息
            if (null != item.getSchdPen()) {
                clsRepayPlanRecon.setSchdPen(item.getSchdPen());
            }
            //应还提前结清手续费
            if (null != item.getSchdPreFeeAmt()) {
                clsRepayPlanRecon.setSchdPreFee(item.getSchdPreFeeAmt());
            }
            // 已还本金
            if (null != item.getPaidPrin()) {
                clsRepayPlanRecon.setPaidPrin(item.getPaidPrin());
            }
            // 已还利息
            if (null != item.getPaidInt()) {
                clsRepayPlanRecon.setPaidInt(item.getPaidInt());
            }

            // 已还罚息
            if (null != item.getPaidPen()) {
                clsRepayPlanRecon.setPaidPen(item.getPaidPen());
            }
            //
            if (null != item.getPaidPreFeeAmt()) {
                clsRepayPlanRecon.setPaidPreFee(item.getPaidPreFeeAmt());
            }

            rClsRepayPlanRecon.save(clsRepayPlanRecon);
            return true;
        } catch (Exception e) {
            logger.error("日终文件入库失败,借据号：{},{}", item.getOrderId(), item);
            throw e;
        }

    }

    public FilegwItemBo convertFilegwItemBo(FundRepayPlanLogBO fundRepayPlanLogBO){
        FilegwItemBo itemBo = new FilegwItemBo();
        itemBo.setOrderId(fundRepayPlanLogBO.getStageOrderNo());
        itemBo.setStageNo(fundRepayPlanLogBO.getStageNo());
        itemBo.setLoanStatus("");
        itemBo.setTermStatus(getFundStatusName(fundRepayPlanLogBO.getFundStatus()));
        itemBo.setRepayDate(fundRepayPlanLogBO.getAgreedRepayDate());
        itemBo.setPaidOutDate(fundRepayPlanLogBO.getFundRepaidTime());
        itemBo.setSchdTotAmout(convertBigDecimal(fundRepayPlanLogBO.getDueTotalAmount()));
        itemBo.setSchdPrin(convertBigDecimal(fundRepayPlanLogBO.getDuePrincipal()));
        itemBo.setSchdInt(convertBigDecimal(fundRepayPlanLogBO.getDueInterest()));
        itemBo.setSchdPen(convertBigDecimal(fundRepayPlanLogBO.getDuePenalty()));
       // itemBo.setSchdFee(convertBigDecimal());
        itemBo.setSchdFeeAmt2(convertBigDecimal(fundRepayPlanLogBO.getDueBreachOverdue()));
        itemBo.setSchdPreFeeAmt(convertBigDecimal(fundRepayPlanLogBO.getDueBreachEarlySettle()));
        itemBo.setPaidPrin(convertBigDecimal(fundRepayPlanLogBO.getActualRepaidPrincipal()));
        itemBo.setPaidInt(convertBigDecimal(fundRepayPlanLogBO.getActualRepaidInterest()));
        itemBo.setPaidPen(convertBigDecimal(fundRepayPlanLogBO.getActualRepaidPenalty()));
        //itemBo.setPaidFee(convertBigDecimal());
        itemBo.setPaidFeeAmt2(convertBigDecimal(fundRepayPlanLogBO.getActualRepaidBreachOverdue()));
        itemBo.setPaidPreFeeAmt(convertBigDecimal(fundRepayPlanLogBO.getActualRepaidBreachEarlySettle()));
        itemBo.setBank(fundRepayPlanLogBO.getFund());
        itemBo.setAssetId(fundRepayPlanLogBO.getAssetId());
        return itemBo;
    }

    private BigDecimal convertBigDecimal(Integer amount){
        if(amount == null){
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(amount);
    }

    private String getFundStatusName(Integer fundStatus) {
        switch(fundStatus) {
            case 1:
            case 2:
                return OrderStatusEnum.LENDING.name();
            case 3:
                return OrderStatusEnum.PAY_OFF.name();
            default:
                break;
        }
        return null;
    }

    private boolean judgeFundUidGray(String bank, String uid){
        Map<String, List<String>> map =  configs.getKafkaFundWallCfg().getNewFlowBankList();
        List<String> graysUid = map.get(bank);
        if(CollectionUtils.isEmpty(graysUid) || org.apache.commons.lang3.StringUtils.isBlank(uid)){
            return false;
        }
        return graysUid.stream().anyMatch(item -> uid.startsWith(item));

    }
}
