package cn.sunline.cls.base.facility.repay.trial;

import static cn.sunline.cls.param.constants.BucketConstants.CTD_INTEREST;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_LATE_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_LOAN_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_MULCT_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_PENALTY;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_PRINCIPAL;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_TERM_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_TXN_FEE;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;


@Component
public class ComperBnpAmt {
    private Logger logger = LoggerFactory.getLogger(getClass());

    public RepayTrialItem setBnpFeeAmt(ClsTerm term, RepayTrialItem trialItem, BigDecimal trialAmt, BigDecimal sumInt, BigDecimal acruPen,
                                       BigDecimal resiPenAmt,BigDecimal tdFeeAmt, List<String> listBnp,BigDecimal remainOverInt) {
        trialItem.setTrialAmt(trialAmt);
        BigDecimal  ctdServiceFee=BigDecimal.ZERO;
        BigDecimal  ctdMulctFee=remainOverInt;
        
        logger.debug("根据还款冲销顺序进行还款试算");
        for(String bnpStr:listBnp){
            switch (bnpStr) {
                case CTD_MULCT_FEE:
                    logger.debug("计算当期罚金");
                    ctdMulctFee=ctdMulctFee.add(term.getCtdMulctFee());
                    BigDecimal ctdMulctFeeFeeAmt=term.getCtdMulctFee().add(tdFeeAmt);
                    trialItem=getBnpServiceFeeAmt(term, trialItem, sumInt, resiPenAmt, ctdMulctFeeFeeAmt,trialItem.getTrialAmt(),bnpStr);
                    break;
                case CTD_LATE_FEE:
                    logger.debug("计算当期滞纳金");
                    ctdServiceFee=ctdServiceFee.add(term.getCtdLateFee());
                    BigDecimal ctdLateFeeFeeAmt=term.getCtdLateFee().add(tdFeeAmt);
                    trialItem=getBnpServiceFeeAmt(term, trialItem, sumInt, resiPenAmt, ctdLateFeeFeeAmt,trialItem.getTrialAmt(),bnpStr);
                    break;
                case CTD_TXN_FEE:
                    logger.debug("计算当期手续费");
                    ctdServiceFee=ctdServiceFee.add(term.getCtdTxnFee());
                    BigDecimal ctdTxnFeeFeeAmt=term.getCtdTxnFee().add(tdFeeAmt);
                    
                    //ZD：中电-展期手续费
                    if(term.getSchdTermFee().compareTo(BigDecimal.ZERO) > 0 && term.getCtdTxnFee().compareTo(BigDecimal.ZERO) == 0){
                    	ctdServiceFee=ctdServiceFee.add(term.getSchdTermFee());
                    	ctdTxnFeeFeeAmt=ctdTxnFeeFeeAmt.add(term.getSchdTermFee());
                    }
                    
                    trialItem=getBnpServiceFeeAmt(term, trialItem, sumInt, resiPenAmt, ctdTxnFeeFeeAmt,trialItem.getTrialAmt(),bnpStr);
                    break;
                case CTD_LOAN_SERV_FEE:
                   logger.debug("计算当期贷款服务费");
                    BigDecimal ctdLoanFeeFeeAmt=BigDecimal.ZERO;
                    if(trialItem.getIsOver().equals("Y")){
                        ctdServiceFee=ctdServiceFee.add(term.getCtdLoanServFee());
                        ctdLoanFeeFeeAmt=term.getCtdLoanServFee().add(tdFeeAmt);
                    }else{
                        ctdServiceFee=ctdServiceFee.add(term.getSchdLoanServFee());
                        ctdLoanFeeFeeAmt=term.getSchdLoanServFee().add(tdFeeAmt);
                    }

                   trialItem=getBnpServiceFeeAmt(term, trialItem, sumInt, resiPenAmt, ctdLoanFeeFeeAmt,trialItem.getTrialAmt(),bnpStr);
                    break;
                case CTD_TERM_SERV_FEE:
                    logger.debug("计算当期分期服务费");
                    BigDecimal ctdTermFeeFeeAmt=BigDecimal.ZERO;
                    if(trialItem.getIsOver().equals("Y")){
                        ctdServiceFee=ctdServiceFee.add(term.getCtdTermServFee());
                        ctdTermFeeFeeAmt=term.getCtdTermServFee().add(tdFeeAmt);
                    }else{
                        ctdServiceFee=ctdServiceFee.add(term.getSchdTermServFee());
                        ctdTermFeeFeeAmt=term.getSchdTermServFee().add(tdFeeAmt);
                    }


                    trialItem=getBnpServiceFeeAmt(term, trialItem, sumInt, resiPenAmt, ctdTermFeeFeeAmt,trialItem.getTrialAmt(),bnpStr);
                    break;
//                case CTD_FLEX_SERV_FEE:
//                    logger.debug("计算当期灵活包费");
//                    ctdServiceFee=ctdServiceFee.add(term.getSchdFlexServFee());
//                    BigDecimal ctdFlexFeeFeeAm=term.getSchdFlexServFee().add(tdFeeAmt);
//                    trialItem=getBnpServiceFeeAmt(term, trialItem, sumInt, resiPenAmt, ctdFlexFeeFeeAm,trialItem.getTrialAmt(),bnpStr);
//                    break;
                case CTD_PENALTY:
                    logger.debug("计算罚息");
                    trialItem=getBnpPenAmt(term, trialItem, sumInt, resiPenAmt, tdFeeAmt,trialItem.getTrialAmt(),bnpStr);
                    break;
                case CTD_INTEREST:
                     logger.debug("计算利息");
                     trialItem=getBnpIntPenAmt(term, trialItem, sumInt, resiPenAmt, tdFeeAmt,trialItem.getTrialAmt(),bnpStr,remainOverInt);
                    break;
                case CTD_PRINCIPAL:
                     logger.debug("计算本金");
                     trialItem=getBnpAmtPenAmt(term, trialItem, sumInt, resiPenAmt, tdFeeAmt,trialItem.getTrialAmt(),bnpStr);
                    break;
                default:
                    break;
            }
        }
        trialItem.setCtdFeeAmt(ctdServiceFee);
        trialItem.setCtdMulctFee(ctdMulctFee);
        trialItem.setMoreAmt((new BigDecimal(String.valueOf(trialItem.getTrialAmt()))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
        trialItem.setCtdSumAmt((new BigDecimal(String.valueOf(term.getSchdPrin().add(term.getSchdInt()).add(resiPenAmt!=null?resiPenAmt:BigDecimal.ZERO).add(tdFeeAmt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
        return trialItem;
    }

    private RepayTrialItem getBnpServiceFeeAmt(ClsTerm term, RepayTrialItem trialItem, BigDecimal sumInt, BigDecimal resiPenAmt,
                                               BigDecimal tdFeeAmt,BigDecimal trialAmt,String bnpStr) {
        if(trialItem.getIsOver().equals("Y")){
            logger.debug("逾期期供计算服务费");
            if(trialAmt.compareTo(tdFeeAmt)>0){
                trialItem.setCtdFeeAmt((new BigDecimal(String.valueOf(tdFeeAmt))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setTrialAmt((new BigDecimal(String.valueOf(trialAmt.subtract(tdFeeAmt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
            }else{
                trialItem.setCtdFeeAmt((new BigDecimal(String.valueOf(tdFeeAmt))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setTrialAmt(BigDecimal.ZERO);
            }

        }else{
            logger.debug("未逾期期供计算服务费");
            if(trialAmt.compareTo(tdFeeAmt)>0){
                trialItem.setCtdFeeAmt((new BigDecimal(String.valueOf(tdFeeAmt))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setTrialAmt((new BigDecimal(String.valueOf(trialAmt.subtract(tdFeeAmt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
            }else{
                trialItem.setCtdFeeAmt((new BigDecimal(String.valueOf(tdFeeAmt))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setTrialAmt(BigDecimal.ZERO);
            }
        }
        return trialItem;
    }
    private RepayTrialItem getBnpPenAmt(ClsTerm term, RepayTrialItem trialItem, BigDecimal sumInt, BigDecimal resiPenAmt, BigDecimal tdFeeAmt,
                                        BigDecimal trialAmt,String bnpStr) {
        if(trialItem.getIsOver().equals("Y")){
            logger.debug("逾期期供计算罚息");
            if(trialAmt.compareTo(resiPenAmt!=null?resiPenAmt:BigDecimal.ZERO)>=0){
                trialItem.setCtdPen((new BigDecimal(String.valueOf(resiPenAmt!=null?resiPenAmt:BigDecimal.ZERO))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setTrialAmt((new BigDecimal(String.valueOf(trialAmt.subtract(resiPenAmt!=null?resiPenAmt:BigDecimal.ZERO)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
            }else{
                trialItem.setCtdPen((new BigDecimal(String.valueOf(resiPenAmt!=null?resiPenAmt:BigDecimal.ZERO))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setTrialAmt(BigDecimal.ZERO);
            }

        }else{
            logger.debug("未逾期期供计算罚息");
            trialItem.setCtdPen(BigDecimal.ZERO);
            trialItem.setTrialAmt((new BigDecimal(String.valueOf(trialAmt))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
        }
        return trialItem;
    }
    private RepayTrialItem getBnpIntPenAmt(ClsTerm term, RepayTrialItem trialItem, BigDecimal sumInt, BigDecimal resiPenAmt, BigDecimal tdFeeAmt,
                                           BigDecimal trialAmt,String bnpStr,BigDecimal remainOverInt) {
        if(trialItem.getIsOver().equals("Y")){
            logger.debug("逾期期供计算利息");
            if(trialAmt.compareTo(term.getCtdInt().add(remainOverInt))<0) {
                trialItem.setCtdInt((new BigDecimal(String.valueOf(term.getCtdInt().add(remainOverInt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setSchdInt((new BigDecimal(String.valueOf((term.getCtdInt().add(remainOverInt)).subtract(trialAmt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setTrialAmt(BigDecimal.ZERO);
            }else{
                trialItem.setCtdInt((new BigDecimal(String.valueOf(term.getCtdInt().add(remainOverInt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setSchdInt(BigDecimal.ZERO);
                trialItem.setTrialAmt((new BigDecimal(String.valueOf(trialAmt.subtract(term.getCtdInt().add(remainOverInt))))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
            }
        }else{
            logger.debug("未逾期期供计算利息");
            logger.debug("金额为[{}]",trialAmt);
            logger.debug("利息为为[{}]",term.getSchdInt());
            //新增宽限期内添加逾期利息的逻辑，由于逾期标识为未逾期但实际已过账单日的情况只存在于宽限期，且逾期利息只有在逾期时才会产生所以不需要加判断直接加就可以了
            if(trialAmt.compareTo(term.getSchdInt())<0) {
                trialItem.setCtdInt((new BigDecimal(String.valueOf(term.getSchdInt()))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setSchdInt((new BigDecimal(String.valueOf(term.getSchdInt().add(remainOverInt== null ? BigDecimal.ZERO :remainOverInt).subtract(trialAmt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setTrialAmt(BigDecimal.ZERO);
            }else{
                trialItem.setCtdInt((new BigDecimal(String.valueOf(term.getSchdInt()))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setSchdInt(BigDecimal.ZERO);
                trialItem.setTrialAmt((new BigDecimal(String.valueOf(trialAmt.subtract(term.getSchdInt().add(remainOverInt== null ? BigDecimal.ZERO :remainOverInt))))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
            }
        }
        return trialItem;
    }
    private RepayTrialItem getBnpAmtPenAmt(ClsTerm term, RepayTrialItem trialItem, BigDecimal sumInt, BigDecimal resiPenAmt, BigDecimal tdFeeAmt,
                                           BigDecimal trialAmt,String bnpStr) {
        if(trialItem.getIsOver().equals("Y")){
            logger.debug("逾期期供计算本金");
            if(trialAmt.compareTo(term.getCtdPrin())<=0){
                trialItem.setCtdAmt((new BigDecimal(String.valueOf(term.getCtdPrin()))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setSchdAmt((new BigDecimal(String.valueOf(term.getCtdPrin().subtract(trialAmt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setTrialAmt(BigDecimal.ZERO);

            }else{
                trialItem.setCtdAmt((new BigDecimal(String.valueOf(term.getCtdPrin()))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                trialItem.setSchdAmt(BigDecimal.ZERO);
                trialItem.setTrialAmt((new BigDecimal(String.valueOf(trialAmt.subtract(term.getCtdPrin())))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));

            }

        }else{
            logger.debug("未逾期期供计算本金");
            if(trialAmt.compareTo(term.getSchdPrin())<=0){
                    trialItem.setCtdAmt((new BigDecimal(String.valueOf(term.getSchdPrin()))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                    trialItem.setSchdAmt((new BigDecimal(String.valueOf(term.getSchdPrin().subtract(trialAmt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                    trialItem.setTrialAmt(BigDecimal.ZERO);

            }else{
                    trialItem.setCtdAmt((new BigDecimal(String.valueOf(term.getSchdPrin()))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
                    trialItem.setSchdAmt(BigDecimal.ZERO);
                    trialItem.setTrialAmt((new BigDecimal(String.valueOf(trialAmt.subtract(term.getSchdPrin())))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN));
            }


        }
        return trialItem;
    }



}
