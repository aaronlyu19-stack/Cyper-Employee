package cn.sunline.cls.own.batch.daily;

import cn.caijiajia.feecalculator.common.bo.config.AmountItemChangeBo;
import cn.caijiajia.feecalculator.common.constant.CouponEffectiveTypeEnum;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.own.batch.utils.IntegerUtil;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.api.pp.protocol.Coupon;
import cn.sunline.yer.dictionary.api.pp.protocol.LoanExtBo;
import cn.sunline.yer.dictionary.enums.CouponTypeEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import java.math.BigDecimal;
import java.util.*;

import static cn.sunline.cls.param.constants.BucketConstants.GUARANTEE_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.INTEREST;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/04/02 11:42
 */

@Service
public class SpecialProductProcessCommonService {

    public static final Integer FIRST_TREM= 1;

    @Autowired
    private TxnManager txnManager;

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private BatchStatusFacility batchFacility;

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;




    /**
     * 备用金处理逻辑
     * @param infos
     * @param billNos
     * @param procBillNos
     */
    public void processImprest(List<LoanInfo> infos, List<Long> billNos, List<Long> procBillNos){

        billNos = new ArrayList<>();
        procBillNos = new ArrayList<>();
        for (LoanInfo info : infos) {
            ClsLoan loan = info.getLoan();
            ClsLoanExt loanExt = info.getClsLoanExt();
            logger.debug("首期免息的特殊产品处理");
            logger.debug("billNo --------------- " + loan.getBillNo());
            billNos.add(info.getLoan().getId());
            try{
                if (info.getProductSub().repayFreeIntInd == null
                        || !info.getProductSub().repayFreeIntInd.getBooleanValue()){
                    continue;
                }

                for(ClsTerm term : info.getTermMap().values()){

                    if(!term.getTermStatus().isOverDue()){
                        continue;
                    }

                    // 没到宽限期的不处理
                    if (!batchFacility.shouldProcess(term.getGraceDate())){
                        continue;
                    }
                    //判断当前期数是否在追回分期内
                    ProductSub productSub = info.getProductSub();
                    if(jumpRetriveByTermNo(term.getTermNo(),productSub, loan.getLoanTerm())){
                        continue;
                    }
                    // 利息处理
                    procInt(info, loan, term);

                    // 担保费处理
                    procGuarFee(info, loan, term);
                }
                procBillNos.add(info.getLoan().getId());
            }catch (Exception e) {
                logger.error("首期免息作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
                throw e;
            }
        }

        if(loanCoreAppConfig.getDailyJobCfgBo().isP6056SpecProductProcLogSwitch()){
            logger.info("P6056SpecProductProc--processImprest数据处理,本次循环全部借据号为:{},处理 的loanId为:{}",
                    DataProcUtils.append(billNos), DataProcUtils.append(procBillNos));
        }

    }

    public void processFreeCoupon(List<LoanInfo> infos, List<Long> billNos, List<Long> procBillNos){
        billNos = new ArrayList<>();
        procBillNos = new ArrayList<>();
        for (LoanInfo info : infos) {
            ClsLoan loan = info.getLoan();
            ClsLoanExt loanExt = info.getClsLoanExt();
            logger.debug("首期免息的特殊产品处理");
            logger.debug("billNo --------------- " + loan.getBillNo());
            billNos.add(info.getLoan().getId());
            try{
                // 新券追回逻辑
                if (this.processFreeCouponNew(info, procBillNos)) {
                    continue;
                }
                if (ObjectUtils.isEmpty(praseLoanExtBo(loanExt))){
                    continue;
                }
                for(ClsTerm term : info.getTermMap().values()){

                    if(!SpecialProductProcessCommonService.FIRST_TREM.equals(term.getTermNo())){
                        continue;
                    }

                    if(!term.getTermStatus().isOverDue()){
                        continue;
                    }

                    // 没过宽限期的不处理
                    if (!batchFacility.shouldProcess(term.getGraceDate())){
                        continue;
                    }
                    //追回返现
                    if (existRebateConfig(loanExt)){
                        processRebateRevoke(info, term);
                    }else {
                        // 利息处理
                        procFreeCouponInt(info, loan, term);
                        // 担保费处理
                        procFreeCouponGuarFee(info, loan, term);
                    }

                    procBillNos.add(info.getLoan().getId());
                }

            }catch (Exception e) {
                logger.error("首期免息作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
                throw e;
            }
        }

        if(loanCoreAppConfig.getDailyJobCfgBo().isP6056SpecProductProcLogSwitch()){
            logger.info("P6056SpecProductProc--processFreeCoupon数据处理,本次循环全部借据号为:{},处理 的loanId为:{}",
                    DataProcUtils.append(billNos), DataProcUtils.append(procBillNos));
        }

    }

    /**
     * 使用了新券类型的订单逾期券追回,通过订单上券信息判断
     * 1. 逾期且出宽限期的分期
     * 2. 只追回券返现金额
     * @param info
     * @param procBillNos
     * @return
     */
    private boolean processFreeCouponNew(LoanInfo info, List<Long> procBillNos) {
        boolean processFreeCouponNew = false;
        ClsLoan loan = info.getLoan();
        ClsLoanExt loanExt = info.getClsLoanExt();
        Map<Integer, ClsTerm> termMap = info.getTermMap();
        String billNo = loan.getBillNo();
        String coupInfo = loan.getCoupInfo();
        if (StringUtils.isNotBlank(coupInfo)) {
            Coupon coupon = KC.json.reSerializerNoType(coupInfo, Coupon.class);
            if (CouponTypeEnum.YHQ_INTEREST.equals(coupon.getCouponTypeEnum())){
                processFreeCouponNew = true;
                try {
                    if (termMap != null && !termMap.isEmpty()) {
                        for (ClsTerm term : termMap.values()) {
                            // 非当前订单的不处理
                            if (!term.getBillNo().equals(billNo)) {
                                continue;
                            }
                            // 未逾期的不处理
                            if(!term.getTermStatus().isOverDue()){
                                continue;
                            }
                            // 没过宽限期的不处理
                            if (!batchFacility.shouldProcess(term.getGraceDate())){
                                continue;
                            }
                            // 追回当期返现金额
                            if (existRebateConfig(loanExt)) {
                                processRebateRevoke(info, term);
                            }
                            procBillNos.add(info.getLoan().getId());
                        }
                    }
                } catch (Exception e) {
                    logger.error("新优惠券逾期追回作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
                    throw e;
                }
            }
        }
        return processFreeCouponNew;
    }

    /**
     * 宽限日当天未还款，利息处理
     * @param loan
     * @param term
     */
    public void procInt(LoanInfo info, ClsLoan loan, ClsTerm term) {
        // 过了宽限期的将减免利息放入到当期利息ctd_int及sche_int中
        term.setCtdInt(term.getCtdInt().add(term.getAdjInt()));
        term.setSchdInt(term.getSchdInt().add(term.getAdjInt()));
        term.setSchdAmt(term.getSchdAmt().add(term.getSchdInt()));
        term.setSchdTotalInt(term.getSchdTotalInt().add(term.getAdjInt()));
        term.setDueBal(term.getDueBal().add(term.getAdjInt()));
        // 减值调整金额
        BigDecimal adjInt = term.getAdjInt();
        term.setAdjInt(BigDecimal.ZERO);
        term.setAdjAmt(term.getAdjAmt().subtract(adjInt));
        // 增加unpaid
        term.setUnpaidInt(term.getUnpaidInt().add(adjInt));
        term.setUnpaidAmt(term.getUnpaidAmt().add(adjInt));
        // 冗余原来tot的值
        term.setTotInt(term.getTotInt().add(adjInt));

        loan.setTotInt(term.getTotInt().add(adjInt));
        loan.setUnpaidAmt(loan.getUnpaidAmt().add(adjInt));

        ClsTxn txnInt = txnManager.saveTxn(loan, info.getOrder(), term, TxnCode.G207, adjInt, info.getProcessDate(), new Date());
        txnManager.saveTxnGl(info.getOrder(), loan, term, txnInt, INTEREST, adjInt, info.getBalSheetMap().get(term.getTermNo()),
                info.getProcessDate());
    }

    /**
     * 宽限日当天未还款，担保费处理
     * @param info
     * @param loan
     * @param term
     */
    public void procGuarFee(LoanInfo info, ClsLoan loan, ClsTerm term) {
        // 过了宽限期的将减免担保费放入到当期利息ctd及sche中
        term.setCtdGuaranteeFee(term.getCtdGuaranteeFee().add(term.getAdjGuarFee()));
        term.setSchdGuaranteeFee(term.getSchdGuaranteeFee().add(term.getAdjGuarFee()));
        term.setSchdAmt(term.getSchdAmt().add(term.getAdjGuarFee()));
        term.setSchdTotalGuarFee(term.getSchdTotalGuarFee().add(term.getAdjGuarFee()));
        term.setDueBal(term.getDueBal().add(term.getAdjGuarFee()));
        // 减值调整金额
        BigDecimal adjGuarFee = term.getAdjGuarFee();
        term.setAdjGuarFee(BigDecimal.ZERO);
        term.setAdjAmt(term.getAdjAmt().subtract(adjGuarFee));
        // 增加unpaid
        term.setUnpaidGuarFee(term.getUnpaidGuarFee().add(adjGuarFee));
        term.setUnpaidAmt(term.getUnpaidAmt().add(adjGuarFee));

        loan.setUnpaidAmt(loan.getUnpaidAmt().add(adjGuarFee));

        ClsTxn txnGuarFee = txnManager.saveTxn(loan, info.getOrder(), term, TxnCode.G547, adjGuarFee, info.getProcessDate(), new Date());
        txnManager.saveTxnGl(info.getOrder(), loan, term, txnGuarFee, GUARANTEE_FEE, adjGuarFee, info.getBalSheetMap().get(term.getTermNo()), info.getProcessDate());
    }

    public void procFreeCouponGuarFee(LoanInfo info, ClsLoan loan, ClsTerm term) {
        // 过了宽限期的将减免担保费放入到当期利息ctd及sche中
        term.setCtdGuaranteeFee(term.getCtdGuaranteeFee().add(term.getCoupGuarFee()));
        term.setSchdGuaranteeFee(term.getSchdGuaranteeFee().add(term.getCoupGuarFee()));
        term.setSchdAmt(term.getSchdAmt().add(term.getCoupGuarFee()));
        term.setSchdTotalGuarFee(term.getSchdTotalGuarFee().add(term.getCoupGuarFee()));
        term.setDueBal(term.getDueBal().add(term.getCoupGuarFee()));
        // 减值调整金额
        //BigDecimal adjGuarFee = term.getAdjGuarFee().subtract(term.getOrigSchdGuarFee());
        term.setAdjGuarFee(term.getAdjGuarFee().subtract(term.getCoupGuarFee()));

        term.setAdjAmt(term.getAdjAmt().subtract(term.getCoupGuarFee()));
        // 增加unpaid
        term.setUnpaidGuarFee(term.getUnpaidGuarFee().add(term.getCoupGuarFee()));
        term.setUnpaidAmt(term.getUnpaidAmt().add(term.getCoupGuarFee()));

        loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getCoupGuarFee()));

        ClsTxn txnGuarFee = txnManager.saveTxn(loan, info.getOrder(), term, TxnCode.G547, term.getSchdTotalGuarFee(), info.getProcessDate(), new Date());
        txnManager.saveTxnGl(info.getOrder(), loan, term, txnGuarFee, GUARANTEE_FEE, term.getSchdTotalGuarFee(), info.getBalSheetMap().get(term.getTermNo()), info.getProcessDate());
    }

    public AmountItemChangeBo praseLoanExtBo(ClsLoanExt loanExt){
        if(loanExt != null && StringUtils.isNotBlank(loanExt.getExtension())){
            LoanExtBo loanExtBo = JSONObject.parseObject(loanExt.getExtension(), LoanExtBo.class);
            if(loanExtBo.getPenaltyConfigs() != null){
                return loanExtBo.getPenaltyConfigs().getRollBackFeeBo();

            }
        }
        return null;
    }

    /**
     * 处理免息券利息回滚
     * @param info
     * @param loan
     * @param term
     */
    public void procFreeCouponInt(LoanInfo info, ClsLoan loan, ClsTerm term) {
        // 过了宽限期的将优惠利息放入到当期利息ctd_int及sche_int中
        term.setCtdInt(term.getCtdInt().add(term.getCoupInt()));
        term.setSchdInt(term.getSchdInt().add(term.getCoupInt()));
        term.setSchdAmt(term.getSchdAmt().add(term.getSchdInt()));
        term.setSchdTotalInt(term.getSchdTotalInt().add(term.getCoupInt()));
        term.setDueBal(term.getDueBal().add(term.getCoupInt()));

        // 减值调整金额
        //BigDecimal adjInt = term.getAdjInt().subtract(term.getCoupInt());
        term.setAdjInt(term.getAdjInt().subtract(term.getCoupInt()));
        term.setAdjAmt(term.getAdjAmt().subtract(term.getCoupInt()));
        // 增加unpaid
        term.setUnpaidInt(term.getUnpaidInt().add(term.getCoupInt()));
        term.setUnpaidAmt(term.getUnpaidAmt().add(term.getCoupInt()));
        // 冗余原来tot的值
        term.setTotInt(term.getTotInt().add(term.getCoupInt()));

        loan.setTotInt(term.getTotInt().add(term.getCoupInt()));
        loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getCoupInt()));

        ClsTxn txnInt = txnManager.saveTxn(loan, info.getOrder(), term, TxnCode.G207, term.getSchdTotalInt(), info.getProcessDate(), new Date());
        txnManager.saveTxnGl(info.getOrder(), loan, term, txnInt, INTEREST, term.getSchdTotalInt(), info.getBalSheetMap().get(term.getTermNo()), info.getProcessDate());
    }

    /**
     * 返现追回
     * @param info
     * @param term
     */
    public void processRebateRevoke(LoanInfo info, ClsTerm term){
        Map<String, ClsTermExt> termExtMap =  info.getTermExtMap();
        if(termExtMap == null || termExtMap.get(term.getTermId()) == null){
            return;
        }
        procRebate(termExtMap.get(term.getTermId()));
    }

    /**
     * 解析是否存在返现配置
     * @param loanExt
     * @return
     */
    public boolean existRebateConfig(ClsLoanExt loanExt){
        if(loanExt != null && StringUtils.isNotBlank(loanExt.getExtension())){
            LoanExtBo loanExtBo = JSONObject.parseObject(loanExt.getExtension(), LoanExtBo.class);
            if(loanExtBo.getSettleConfigs() != null && CouponEffectiveTypeEnum.REBATE.name().equals(loanExtBo.getSettleConfigs().getCouponEffectiveType())){
                return true;
            }
        }
        return false;
    }

    /**
     *
     * @param termExt
     */
    public void procRebate(ClsTermExt termExt) {
        termExt.setSchdTotalRebatePrin(IntegerUtil.integerDefaultWithZero(termExt.getRebatedPrin()));
        termExt.setSchdTotalRebateInt(IntegerUtil.integerDefaultWithZero(termExt.getRebatedInt()));
        termExt.setSchdTotalRebateGuarFee(IntegerUtil.integerDefaultWithZero(termExt.getRebatedGuarFee()));
        termExt.setSchdTotalRebateAmcFee(IntegerUtil.integerDefaultWithZero(termExt.getRebatedAmcFee()));
        termExt.setSchdTotalRebateAmt(termExt.getSchdTotalRebatePrin() + termExt.getSchdTotalRebateInt() + termExt.getSchdTotalRebateGuarFee() + termExt.getSchdTotalRebateAmcFee());
    }

    /**
     * 判断免息标识的产品是否追回优惠期的息费
     * @param termNo
     * @param productSub
     * @param totalStage
     * @return
     */
    public boolean jumpRetriveByTermNo(Integer termNo,ProductSub productSub, Integer totalStage){
        if(!productSub.repayFreeIntInd.getBooleanValue()){
            return true;
        }
        //兼容备用金
        Integer repFreePeriodValue = productSub.getRepFreePeriodValue() == null ? 1: productSub.getRepFreePeriodValue();
        String repFreePeriodType = StringUtils.isBlank(productSub.getRepFreePeriodType())? "ALL" :productSub.getRepFreePeriodType();
        switch (repFreePeriodType) {
            case "A":
                 return (termNo <= totalStage && termNo >= totalStage-repFreePeriodValue+1)? false:true;
            case "B":
                return (termNo >=1 && termNo <= repFreePeriodValue)? false:true;
            case "ALL":
  		        return (termNo >=1 && termNo <= totalStage)? false:true;
            default:
                return true;
        }
    }
}
