package cn.sunline.cls.base.facility.repay.trial;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.AcruTransitManager;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.backdate.BackdateManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.def.HierarchyTable;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.sun.org.apache.bcel.internal.generic.RETURN;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.*;

@Component
public class RepayTrial {

    private Logger logger = LoggerFactory.getLogger(getClass());


    @Autowired
    private AcruTransitManager  acruTransitManager;

    @Autowired
    private TermManager termManager;

    @Autowired
    private LoanInquirer loanInquirer;

    @Autowired
    private ComperBnpAmt comperBnpAmt;


    @Autowired
    private BnpManager bnpManager;

    @Autowired
    private BackdateManager backdateManager;

    @Autowired
    private OrderInquirer orderInquirer;


    public static final String ACRU_LOG_PATTERN = "借据［{}］第［{}］期［{}］成分息费累计，基数金额[{}]，日利率[{}]，天数［{}］，累计金额［{}］";


    public RepayTrialItem trialSumRepay(ClsLoan loan, LoanInfo info, List<ClsTerm> terms,
                                        BigDecimal trialAmt, Date bizDate, RepayTrialItem trialItem, HierarchyTable hierTable){
        //计算总利息
        int count=0;
        BigDecimal ctdAmt=BigDecimal.ZERO;
        BigDecimal schdAmt=BigDecimal.ZERO;
        BigDecimal ctdInt=BigDecimal.ZERO;
        BigDecimal schdInt=BigDecimal.ZERO;
        BigDecimal ctdPen=BigDecimal.ZERO;
        BigDecimal ctdFeeAmt=BigDecimal.ZERO;
        BigDecimal ctdMulctFee=BigDecimal.ZERO;
//        BigDecimal moreAmt=BigDecimal.ZERO;
//        BigDecimal ctdSumAmt=BigDecimal.ZERO;
        //判断冲销顺序
        logger.debug("判断冲销顺序");
        List<String> listBnp=hierTable.hierarchyList;
        BigDecimal sumInt=countSumInt(terms);

        logger.debug("判断还款日期是否跨多个账单日");
//        Map<Integer, ClsTerm>  map=countOverDate(terms,bizDate);
        for (ClsTerm term:terms) {
            ClsTermFee clsTermFee=this.getTermFee(loan.getBillNo(),term.getTermNo());
            if(term.getTermStatus() == TermStatus.S){
                // term 未到期
//                logger.debug("判断还款日期是否在宽限日之前");
//                if(compareDate(term.getGraceDate(),bizDate)>=0){
////                    RespCode.E_001.exception("本期已经结清,还款日期为["+term.getPmtDueDate()+"]");
//                    RespCode.E_001.exception("本期已经结清,请在宽限日["+term.getGraceDate()+"]"+"后还款");
//                }
                continue;
            } else if (term.getTermStatus() == TermStatus.U && compareDate(term.getPmtDueDate(),bizDate)>=0){
                if(compareDate(term.getPmtDueDate(),bizDate)==0 && count>0 && loan.getLoanStatus().equals(LoanStatus.O)){
                    logger.debug("已有逾期数据，日期没有跨账单日进行试算");
                    trialItem = this.getTermBalWithAcru(loan,info,term,clsTermFee,bizDate,trialItem,info.getProcessDate(),trialAmt,sumInt,listBnp);
                    ctdAmt=ctdAmt.add(trialItem.getCtdAmt());
                    ctdFeeAmt=ctdFeeAmt.add(trialItem.getCtdFeeAmt());
                    ctdInt=ctdInt.add(trialItem.getCtdInt());
                    schdAmt=schdAmt.add(trialItem.getSchdAmt());
                    schdInt=schdInt.add(trialItem.getSchdInt());
                    ctdMulctFee = ctdMulctFee.add(trialItem.getCtdMulctFee()!=null?trialItem.getCtdMulctFee():BigDecimal.ZERO);
                    trialAmt=trialItem.getTrialAmt();
                }else if(!loan.getLoanStatus().equals(LoanStatus.O)){
                    logger.debug("未还款期供，日期没有跨账单日进行试算");
                    trialItem = this.getTermBalWithAcru(loan,info,term,clsTermFee,bizDate,trialItem,info.getProcessDate(),trialAmt,sumInt,listBnp);
                    ctdAmt=ctdAmt.add(trialItem.getCtdAmt());
                    ctdFeeAmt=ctdFeeAmt.add(trialItem.getCtdFeeAmt());
                    ctdInt=ctdInt.add(trialItem.getCtdInt());
                    schdAmt=schdAmt.add(trialItem.getSchdAmt());
                    schdInt=schdInt.add(trialItem.getSchdInt());
                    ctdMulctFee = ctdMulctFee.add(trialItem.getCtdMulctFee()!=null?trialItem.getCtdMulctFee():BigDecimal.ZERO);
                    trialAmt=trialItem.getTrialAmt();
                    break;
                }

            } else if(term.getTermStatus() == TermStatus.O){
                logger.debug("逾期期供进行试算");
                trialItem = this.getTermBalWithAcru(loan,info,term,clsTermFee,bizDate,trialItem,info.getProcessDate(),trialAmt,sumInt,listBnp);
                ctdPen=ctdPen.add(trialItem.getCtdPen()!=null ? trialItem.getCtdPen():BigDecimal.ZERO);
                ctdAmt=ctdAmt.add(trialItem.getCtdAmt()!=null ? trialItem.getCtdAmt():BigDecimal.ZERO);
                ctdFeeAmt=ctdFeeAmt.add(trialItem.getCtdFeeAmt()!=null ? trialItem.getCtdFeeAmt():BigDecimal.ZERO);
                ctdInt=ctdInt.add(trialItem.getCtdInt()!=null ? trialItem.getCtdInt():BigDecimal.ZERO);
                schdAmt=schdAmt.add(trialItem.getSchdAmt()!=null ? trialItem.getSchdAmt():BigDecimal.ZERO);
                schdInt=schdInt.add(trialItem.getSchdInt()!=null ? trialItem.getSchdInt():BigDecimal.ZERO);
                ctdMulctFee = ctdMulctFee.add(trialItem.getCtdMulctFee()!=null?trialItem.getCtdMulctFee():BigDecimal.ZERO);
                trialAmt=trialItem.getTrialAmt();
                count+=1;

            }


        }
        trialItem.setCtdPen(ctdPen);
        trialItem.setCtdAmt(ctdAmt);
        trialItem.setCtdFeeAmt(ctdFeeAmt);
        trialItem.setCtdInt(ctdInt);
        trialItem.setSchdAmt(schdAmt);
        trialItem.setSchdInt(schdInt);
        trialItem.setCtdMulctFee(ctdMulctFee);
        if(trialItem.getSchdInt()==null){
            RespCode.E_001.exception("无可试算的期供");
        }
        return trialItem;
    }


    /**
     * 计算总利息
     */
    private  BigDecimal  countSumInt(List<ClsTerm> terms){
        BigDecimal  sumInt=BigDecimal.ZERO;
        for(ClsTerm term:terms){
            if(term.getTermStatus() == TermStatus.S){
                continue;
            }else{
                sumInt=sumInt.add(term.getSchdInt());
            }
        }
        return sumInt;
    }

    /**
     * 计算逾期日期 已多期逾期请按当期还款日进行试算
     */

    private  Map<Integer, ClsTerm> countOverDate(List<ClsTerm> terms,Date bizDate) {

        Map<Integer, ClsTerm> map = new TreeMap<>();
        for (ClsTerm term : terms) {
            if (term.getTermStatus() == TermStatus.O) {
                map.put(term.getTermNo(), term);
            }
        }
        if (map.size() >=1) {
            Set<Integer> set = map.keySet();
            List<Integer> list = new ArrayList<>(set);
            for (int i = 0; i < set.size(); i++) {
                if (i == set.size() - 1) {
                    ClsTerm clsTerms = map.get(list.get(i));
                    if (compareDate(bizDate, clsTerms.getPmtDueDate()) <0) {
                        RespCode.E_001.exception("已多期逾期请先按未逾期进行还款试算,"+"或先还["+list.size()+"]期,"+
                                "金额为["+clsTerms.getCtdPrin().add(clsTerms.getSchdInt()).add(clsTerms.getAcruPen()).add(clsTerms.getSchdLoanServFee())+"]");
                    }

                }
            }

        }
        return map;
    }


    /**
     * 根据借据号加载还款计划
     * @param billNo
     * @return
     */
    public ClsTermFee getTermFee(String billNo,Integer termNo){
        ClsTermFee clsTermFee = loanInquirer.findTermFeeByBillNoAndTermNo(billNo,termNo);
        return clsTermFee;
    }


    /**
     * 获取term余额(判断宽限日)
     *
     * @param term
     * @param processDate
     * @return
     */
    public RepayTrialItem getTermBalWithAcru(ClsLoan loan,LoanInfo info,ClsTerm term,ClsTermFee clsTermFee,
                                             Date bizDate,RepayTrialItem trialItem,Date processDate, BigDecimal trialAmt,
                                             BigDecimal sumInt,List<String> listBnp) {
        BigDecimal tdFeeAmt=BigDecimal.ZERO;
//        BigDecimal tdFeeAmt=term.getSchdLoanServFee();
        BigDecimal  remainOverInt=term.getAcruIntDelay();
//        BigDecimal fee=doSetDueBnpBal(term,listBnp);
        if(clsTermFee!=null){
//            tdFeeAmt=clsTermFee.getCtdFeeAmt().add(fee);
            tdFeeAmt=clsTermFee.getCtdFeeAmt();
        }
//        else{
//            tdFeeAmt=fee;
//        }
        if(!term.getTermStatus().equals(TermStatus.O) && compareDate(bizDate,term.getPmtDueDate())>=0 && compareDate(term.getGraceDate(),bizDate)>=0){
            logger.debug("期供超出还款日小于宽限日,试算金额");
            trialItem.setIsOver("N");

            trialItem=createAmt(term, trialItem,sumInt,tdFeeAmt,trialAmt,info,listBnp,null,remainOverInt);
        }else if(compareDate(bizDate,term.getPmtDueDate())<=0){
            logger.debug("期供没到还款日,试算金额");
            trialItem.setIsOver("N");
            remainOverInt = BigDecimal.ZERO;
            trialItem=createAmt(term, trialItem,sumInt,tdFeeAmt,trialAmt,info,listBnp,null,remainOverInt);
//        } else if(term.getTermStatus().equals(TermStatus.O)||  compareDate(term.getGraceDate(),bizDate)<0){
        } else if(term.getTermStatus().equals(TermStatus.O)&&compareDate(term.getGraceDate(),bizDate)<0){
            trialItem.setIsOver("Y");
            Date  bizDates=this.countDate(bizDate);
            Date  processDates=this.countDate(processDate);
            logger.debug("根据还款日和业务日期,判断是否罚息回溯");
//            if(compareDate(bizDate,processDate)!=0){
                //回溯本金，利息，罚息
                logger.debug("回溯罚息");
                Date betweenDate =KcDateUtils.trunMaxDate(bizDates, term.getPmtDueDate());
                int days=KC.date.daysBetween(betweenDate, processDates);
                logger.debug("回溯天数为[{}]",days);
                //罚息
                BigDecimal acruPen=this.acruTransitPen(info,days,term);
                BigDecimal resiPenAmt=term.getAcruPen().subtract(acruPen!=null ? acruPen:BigDecimal.ZERO);
                logger.debug("回溯后罚息为[{}]",resiPenAmt);


//                logger.debug("回溯累计逾期利息");
                //宽限日外不收罚息
//                BigDecimal  acruInt=this.acruSingleTerm(info, term, ACRU_INT_DELAY, RadixUtils.getRadixAmt(BucketRadix.UNPAID_PRIN, info.getLoan(), term), info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days);
//                BigDecimal  acruInt = BigDecimal.ZERO;
//                logger.debug("回溯的剩余逾期利息为{}",acruInt);
//                remainOverInt=term.getAcruIntDelay().subtract(acruInt);
                remainOverInt = BigDecimal.ZERO;
                logger.debug("回溯后的剩余逾期利息为{}",remainOverInt);

                trialItem=comperRepayToAmt(info, term, trialItem, trialAmt, sumInt, days, acruPen, resiPenAmt, tdFeeAmt,listBnp,remainOverInt);


//            }else{
//                logger.debug("无需回溯罚息");
//                BigDecimal resiPenAmt=term.getAcruPen();
//                trialItem=createAmt(term, trialItem,sumInt,tdFeeAmt,trialAmt,info,listBnp,resiPenAmt,remainOverInt);
//
//            }

        }else if(compareDate(term.getGraceDate(),bizDate)>=0) {  //宽限日内
        	 trialItem.setIsOver("Y");
            //罚息
//            BigDecimal acruPen=this.acruTransitPen(info,days,term);
//            BigDecimal resiPenAmt=term.getAcruPen().subtract(acruPen!=null ? acruPen:BigDecimal.ZERO);
        	BigDecimal resiPenAmt=BigDecimal.ZERO;
            logger.debug("回溯后罚息为[{}]",resiPenAmt);


            logger.debug("回溯累计逾期利息");
            Date betweenDate =KcDateUtils.trunMaxDate(bizDate, term.getPmtDueDate());
            int days=KC.date.daysBetween(betweenDate, processDate);
            logger.debug("回溯天数为[{}]",days);
            BigDecimal  acruInt=this.acruSingleTerm(info, term, ACRU_INT_DELAY, RadixUtils.getRadixAmt(BucketRadix.CTD_PRIN, info.getLoan(), term), info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days);
//            BigDecimal  acruInt=BigDecimal.ZERO;
            logger.debug("回溯的剩余逾期利息为{}",acruInt);
            remainOverInt=term.getAcruIntDelay().subtract(acruInt);
            logger.debug("回溯后的剩余逾期利息为{}",remainOverInt);
            //2020年2月21日新增字段逾期利息
            trialItem.setCtdMulctFee(remainOverInt);
//            trialItem=comperRepayToAmt(info, term, trialItem, trialAmt, sumInt, days, acruPen, resiPenAmt, tdFeeAmt,listBnp,remainOverInt);
            trialItem=createAmt(term, trialItem,sumInt,tdFeeAmt,trialAmt,info,listBnp,resiPenAmt,remainOverInt);
        }

        return trialItem;
    }


    private RepayTrialItem createAmt(ClsTerm term, RepayTrialItem trialItem,BigDecimal sumInt,BigDecimal tdFeeAmt,
                                     BigDecimal trialAmt,LoanInfo info,List<String> listBnp,BigDecimal resiPenAmt,BigDecimal remainOverInt) {
        trialItem=comperRepayToAmt(info, term, trialItem, trialAmt, sumInt, 0, null,resiPenAmt, tdFeeAmt,listBnp,remainOverInt);
        return trialItem;
    }


    private RepayTrialItem comperRepayToAmt(LoanInfo info, ClsTerm term, RepayTrialItem trialItem, BigDecimal trialAmt, BigDecimal sumInt, int days, BigDecimal acruPen, BigDecimal resiPenAmt, BigDecimal tdFeeAmt,List<String> listBnp,BigDecimal remainOverInt) {

        //计算总还款额于还款金额大小
        int  flag;
        if(StringUtils.isNotBlank(trialItem.getIsOver())&& trialItem.getIsOver().equals("Y")){
            flag=compareAmt(term.getCtdPrin(),term.getCtdInt(),resiPenAmt,term.getSchdLoanServFee(),trialAmt,remainOverInt,term.getCtdTermFee());
        }else{
            flag=compareAmt(term.getSchdPrin(),term.getSchdInt(),resiPenAmt,term.getSchdLoanServFee(),trialAmt,remainOverInt,term.getSchdTermFee());
        }


        logger.debug("计算总还款额于还款金额大小");
         if(flag>0){
            logger.debug("总还款金额大于还款金额,开始进行金额计算");
            trialItem = comperBnpAmt.setBnpFeeAmt(term, trialItem, trialAmt, sumInt, acruPen, resiPenAmt, tdFeeAmt,listBnp,remainOverInt);
        }else if(flag<0){
            logger.debug("总还款金额小于还款金额,开始进行金额计算");
            trialItem = comperBnpAmt.setBnpFeeAmt(term, trialItem, trialAmt, sumInt, acruPen, resiPenAmt, tdFeeAmt,listBnp,remainOverInt);
        }else if(flag==0){
            logger.debug("总还款金额等于于还款金额,开始进行金额计算");
            trialItem.setCtdAmt(term.getSchdPrin());
            trialItem.setSchdAmt(BigDecimal.ZERO);
            trialItem.setCtdInt(term.getSchdInt());
            trialItem.setSchdInt(BigDecimal.ZERO);
            trialItem.setCtdPen(resiPenAmt!=null?resiPenAmt:BigDecimal.ZERO);
//            trialItem.setCtdFeeAmt(tdFeeAmt);
            trialItem.setCtdFeeAmt(term.getSchdLoanServFee());
            
//            BigDecimal  countSumAmt=trialAmt.subtract(term.getSchdPrin()).subtract(term.getSchdInt()).subtract(resiPenAmt!=null?resiPenAmt:BigDecimal.ZERO).subtract(tdFeeAmt);
            trialItem.setMoreAmt(BigDecimal.ZERO);
            trialItem.setCtdSumAmt(term.getSchdPrin().add(term.getSchdInt()).add(resiPenAmt!=null?resiPenAmt:BigDecimal.ZERO).add(tdFeeAmt));
        }
        return trialItem;
    }



    private BigDecimal getOverStepAmt( BigDecimal baseAmt, BigDecimal rate, RatePeriod ratePeriod, int days) {

        // 计算日利率
        BigDecimal dailyRate = Calculator.calcDayIntRt(rate, ratePeriod);
        // 计算累计金额 8位小数
        BigDecimal acruInt = Calculator.calcAcruAmt(baseAmt, dailyRate, days);
        return acruInt;
    }

    private int compareDate(Date bizDate,Date processDate){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String ds1 = sdf.format(bizDate);
        String ds2 = sdf.format(processDate);
        if (ds1.equals(ds2)) {
            return 0;
        }
        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        c1.setTime(bizDate);
        c2.setTime(processDate);
        int result = c1.compareTo(c2);
        if (result > 0) {
            return 1;
        }
        return -1;


    }

    /**
     * 比较金额
     * @return
     */

    private int  compareAmt(BigDecimal ctdAmt,BigDecimal ctdInt ,BigDecimal ctdPen,BigDecimal ctdFeeAmt,BigDecimal sumAmt,BigDecimal remainOverInt,BigDecimal ctdTermFee){
        BigDecimal countSumAmt=ctdAmt.add(ctdInt).add(ctdPen!=null?ctdPen:BigDecimal.ZERO).add(ctdFeeAmt!=null?ctdFeeAmt:BigDecimal.ZERO).add(remainOverInt).add(ctdTermFee!=null?ctdTermFee:BigDecimal.ZERO);
        if(sumAmt.compareTo(countSumAmt)>0){
            return 1;
        }else if(sumAmt.compareTo(countSumAmt)==0){
            return 0;
        }else{
            return -1;
        }


    }

    private Date countDate(Date processDate) {
        Date endDate = null;
        try {
            SimpleDateFormat dft = new SimpleDateFormat("yyyy-MM-dd");

            Calendar date = Calendar.getInstance();
            date.setTime(processDate);
            date.set(Calendar.DATE, date.get(Calendar.DATE) - 1);
            endDate = dft.parse(dft.format(date.getTime()));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return endDate;

    }

    /**
     * 获取term余额(忽略宽限日)
     *
     * @param term
     * @return
     */
    public BigDecimal getTermBalWithAcru(ClsTerm term){
        return term.getDueBal()
                .add(term.getAcruInt().setScale(RESULT_SCALE, ROUNDING_MODE))
                .add(term.getAcruIntDelay().setScale(RESULT_SCALE, ROUNDING_MODE))
                .add(term.getAcruPen().setScale(RESULT_SCALE, ROUNDING_MODE))
                .add(term.getAcruPenPurpose().setScale(RESULT_SCALE, ROUNDING_MODE))
                .add(term.getAcruComp().setScale(RESULT_SCALE, ROUNDING_MODE));
    }

    /**
     * 累计在途罚息
     *  @param info
     * @param days
     */
    private BigDecimal acruTransitPen(LoanInfo info, int days,ClsTerm term) {
        // 获取罚息利率
        BigDecimal rate;
        BigDecimal acruInt = null;
//        if (info.getLoan().getPenUpDate() == null) {
        rate = info.getLoan().getPenRate();
//        } else {
//            rate = info.getLoan().getPenUpRate();
//            logger.debug("罚息已升档，按照升档罚息利率[{}]计算", rate);
//        }
        if (info.getLoan().getRepayMethod() == RepayMethod.AT && info.getLoan().getPenRadix() != BucketRadix.UNPAID_PRIN) {
            RespCode.E_002.exception("随借随还产品只能使用未还本金作为罚息基数");
        }
        switch (info.getLoan().getPenRadix()) {
            case UNPAID_PRIN:
                ClsTerm termO = termManager.findLastTermO(info);
                if (termO == null) {
                    logger.warn("借据[{}]找不到罚息入账对应期[{}]，无法罚息入账", info.getLoan().getBillNo(), KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE) > 0 ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1);
                    break;
                }
                this.getOverStepAmt(RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), null), rate, info.getLoan().getPenRatePeriod(),days);
                break;
            case SCHD_PRIN:
            case SCHD_PRIN_INT:
            case CTD_PRIN:
            case CTD_PRIN_INT:
//                for (ClsTerm term : info.getTermList()) {
                acruInt=this.getOverStepAmt(RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), term), rate, info.getLoan().getPenRatePeriod(), days);
//                }

                break;
            case ZERO:
                break;
            default:
                throw new ProcessException(RespCode.E_002.name(), "累计罚息失败，不支持的罚息计息基数" + info.getLoan().getPenRadix());
        }
        return acruInt;
    }

//    /**
//     * 获取余额成分基数对应金额
//     *
//     * @param bucketRadix
//     * @param loan
//     * @param currTerm
//     * @return
//     */
//    public static BigDecimal getRadixAmt(BucketRadix bucketRadix, ClsLoan loan, ClsTerm currTerm){
//        try {
//            switch (bucketRadix) {
//                case WITHDRAW_AMT:
//                    return loan.getWithdrawAmt();
//                case LENDING_AMT:
//                    return loan.getLendingAmt();
//                case INIT_PRIN:
//                    return loan.getLoanPrin().subtract(loan.getReturnAmt()).subtract(loan.getAdvRepayPrin());
//                case REMAIN_PRIN:
//                    if(currTerm == null) {
//                        return loan.getXfrOutPrin();
//                    }
//                    return currTerm.getLoanRemainPrin().add(currTerm.getSchdPrin());
//                case OVER_DUE_PRIN:
//                    return loan.getOverDuePrin();
//                case UNPAID_PRIN:
//                    return loan.getXfrOutPrin().add(loan.getOverDuePrin());
//                case SCHD_PRIN:
//                    return currTerm.getSchdPrin();
//                case SCHD_PRIN_INT:
//                    return currTerm.getSchdPrin().add(currTerm.getSchdInt());
//                case CTD_PRIN:
//                    return currTerm.getCtdPrin();
//                case CTD_PRIN_INT:
//                    return currTerm.getCtdPrin().add(currTerm.getCtdInt());
//                case ZERO:
//                    return BigDecimal.ZERO;
//                default:
//                    throw new ProcessException("余额成份基数异常: " +bucketRadix);
//            }
//        } catch (NullPointerException ne) {
////            logger.error("余额成份基数异常: " +bucketRadix, ne);
//            throw new ProcessException(RespCode.E_998.name(), "获取费用计算基数金额");
//        }
//    }

    public  int differentDays(Date date1,Date date2){
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);
        int day1= cal1.get(Calendar.DAY_OF_YEAR);
        int day2 = cal2.get(Calendar.DAY_OF_YEAR);

        int year1 = cal1.get(Calendar.YEAR);
        int year2 = cal2.get(Calendar.YEAR);
        if(year1 != year2)   //同一年
        {
            int timeDistance = 0 ;
            for(int i = year1 ; i < year2 ; i ++)
            {
                if(i%4==0 && i%100!=0 || i%400==0)    //闰年
                {
                    timeDistance += 366;
                }
                else    //不是闰年
                {
                    timeDistance += 365;
                }
            }

            return timeDistance + (day2-day1) ;
        }
        else    //不同年
        {
            System.out.println("判断day2 - day1 : " + (day2-day1));
            return day2-day1;
        }
    }



    /**
     * 内部方法 设定bnp值，同时记录发生额
     * @param loan
     * @param term
     * @param termFeeMap
     * @param bnp
     * @param postAmt 发生额 带正负
     * @param bnpBal 余额
     */
    private BigDecimal doSetDueBnpBal(ClsTerm term, List<String> bnps){
        BigDecimal fee=BigDecimal.ZERO;
        for(String bnp:bnps){
            switch (bnp) {
                case CTD_MULCT_FEE:			fee=fee.add(term.getCtdMulctFee());	    break;
                case CTD_LATE_FEE:			fee=fee.add(term.getCtdLateFee());		break;
                case CTD_TXN_FEE:			fee=fee.add(term.getCtdTxnFee());		break;
                case CTD_LOAN_SERV_FEE:		fee=fee.add(term.getSchdLoanServFee());	break;
                case CTD_TERM_SERV_FEE:		fee=fee.add(term.getSchdTermServFee());	break;
//                case CTD_FLEX_SERV_FEE:		fee=fee.add(term.getSchdFlexServFee());	break;
                default:
                    break;
            }

        }

        return fee;
    }

    /**
     * 指定term、bnp累计利息
     * @param term
     * @param bnp
     * @param baseAmt
     * @param rate
     * @param ratePeriod
     * @param days
     */
    public BigDecimal acruSingleTerm(LoanInfo info, ClsTerm term, String bnp, BigDecimal baseAmt, BigDecimal rate, RatePeriod ratePeriod, int days){
//        if(baseAmt.compareTo(BigDecimal.ZERO) <= 0 || rate.compareTo(BigDecimal.ZERO) <= 0 ) return;

        // 计算日利率
        BigDecimal dailyRate = Calculator.calcDayIntRt(rate, ratePeriod);

        // 累计利息
        BigDecimal  bnpBal=this.acruBnpBal(info, term, bnp, baseAmt, dailyRate, days);
        return  bnpBal;
    }

    /**
     * 指定term、bnp累计利息等
     * @param term
     * @param bnp
     * @param baseAmt
     * @param dailyRate
     * @param days
     */
    private BigDecimal acruBnpBal(LoanInfo info, ClsTerm term, String bnp, BigDecimal baseAmt, BigDecimal dailyRate, int days){
//        if(baseAmt.compareTo(BigDecimal.ZERO) <= 0 || dailyRate.compareTo(BigDecimal.ZERO) <= 0 ) return;

        // 计算累计金额 8位小数
        BigDecimal acruInt = Calculator.calcAcruAmt(baseAmt, dailyRate, days);

//        if(info.isBackdateAcru()){
//            // 记录回溯补偿日志 8位
//            backdateManager.saveBackdateLog(info, info.getBackdateTxn(), term, BackdateDirection.A, bnp, acruInt);
//        } else {
//            // 在途累计
//            transitAcru(info.getLoan(), bnp, term, acruInt);
//        }
//
//        // 8位小数
//        BigDecimal bnpBal= bnpManager.getAcruBnpBal(term, bnp);

//        if(isDailyAccting.getBooleanValue()){
//            // 罚息应收会计
//            BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), info.isBatch());
//
//            // 2位小数
//            BigDecimal acctingAmt = bnpBal.setScale(RESULT_SCALE, ROUNDING_MODE).subtract(bnpManager.getAcruBnpBal(term, bnp).setScale(RESULT_SCALE, ROUNDING_MODE));
//
//            logger.debug("借据[{}]第[{}]期[{}]应收流水，原bnp金额[{}]，新bnp金额[{}]，应收流水金额[{}]", info.getLoan().getBillNo(), term.getTermNo(), bnp, bnpManager.getAcruBnpBal(term, bnp), bnpBal, acctingAmt);
//            // 记录罚息应收流水
//            txnManager.saveTxnGl(info.getLoan(), term, bnpManager.getBnpType(bnp), acctingAmt, acctingManager.getAcctingTxnCode(bnp), balSheet, info.getProcessDate());
//        }

        // acru赋值
//        bnpManager.setAcruBnpBal(term, bnp, bnpBal);
        logger.debug(ACRU_LOG_PATTERN, info.getLoan().getBillNo(), term.getTermNo(), bnp, baseAmt, dailyRate, days, acruInt);
        return  acruInt;
    }


    /**
     * 如果存在在途订单，累计在途bnp
     * @param info
     * @param bnp
     * @param term
     * @param acruInt
     */
    private void transitAcru(ClsLoan loan, String bnp, ClsTerm term, BigDecimal acruInt) {
        // 非还款在途, 不累计transitBnp
        ClsOrder order = orderInquirer.findJourneyOrder(loan.getBillNo());
        // 还款在途或者 代偿／回购在途
        if(order!=null && order.getOrderType().isRepay() || orderInquirer.countJourneyCompenOrder(loan.getBillNo()) > 0){
            String transitBnp = transitMap.get(bnp);
            // 存在在途订单 累计在途利息
            bnpManager.setTransitBnpBal(term, transitBnp, bnpManager.getTransitBnpBal(term, transitBnp).add(acruInt));
        }
    }






}
