package cn.sunline.cls.base.facility.repay.trial;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_INT_DELAY;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_PEN;
import static cn.sunline.cls.param.constants.BucketConstants.transitMap;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.querydsl.sql.WithinGroup.OrderBy;

import cn.sunline.cls.base.facility.attach.RepayItem;
import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.interest.IntAcruManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.facility.query.TxnInquirer;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.infrastructure.server.repos.RClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanEvent;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayReg;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.enums.RepayRegStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.enums.TxnGroup;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;


@Component
public class RevokeTrial {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    @Autowired
    private TermManager termManager;

    @Autowired
    private TxnInquirer txnInquirer;

    @Autowired
    private RClsTxnGl rClsTxnGl;

    @Autowired
    private BnpManager bnpManager;

    @Autowired
    private DateEvaluator dateEvaluator;
    
    @Autowired
	private IntAcruManager intAcruManager;

    @Autowired
    private OrderInquirer orderInquirer;

    public static final String ACRU_LOG_PATTERN = "借据［{}］第［{}］期［{}］成分息费累计，基数金额[{}]，日利率[{}]，天数［{}］，累计金额［{}］";

    private static final int LOAN_STATUS_HST_LENGTH = 36;

    public void revokeBnpService(ClsLoan clsLoan,ClsTxn clsTxn, List<ClsTxnGl> clsTxnGls,
                                 RepayItem repayItem, LoanInfo info, ClsRepayReg reg){
        ClsTerm clsTerm=termManager.findClsTermByBillNoAndTermNo(clsTxn.getBillNo(),clsTxnGls.get(0).getTermNo());
        BigDecimal bnpPrin=BigDecimal.ZERO;
        BigDecimal bnpInt=BigDecimal.ZERO;
        BigDecimal bnpFee=BigDecimal.ZERO;
        BigDecimal intDeLay=BigDecimal.ZERO;
        BigDecimal revokePen=BigDecimal.ZERO;
        BigDecimal bnpTxnFee=BigDecimal.ZERO;
        ClsTxnGl txnPrins=txnInquirer.findTxnGlByBillNoAndBnpType(clsTxn.getTxnSeq(),"PRINCIPAL");//交易总账流水
        ClsTxnGl txnInts=txnInquirer.findTxnGlByBillNoAndBnpType(clsTxn.getTxnSeq(),"INTEREST");//利息
        ClsTxnGl txnFees=txnInquirer.findTxnGlByBillNoAndBnpType(clsTxn.getTxnSeq(),"LOAN_SERV_FEE");//借据服务费
        
        ClsTxnGl txnPens=txnInquirer.findTxnGlByBillNoAndBnpType(clsTxn.getTxnSeq(),"PENALTY");//罚金
        ClsTxnGl txnIntDeLays=txnInquirer.findTxnGlByBillNoAndBnpType(clsTxn.getTxnSeq(),"INTEREST_DELAY");
        ClsTxnGl txnFee=txnInquirer.findTxnGlByBillNoAndBnpType(clsTxn.getTxnSeq(),"TXN_FEE");
        
        //自定义还款计划，增加还款日期还原
//        if(info.getLoan().getRepayMethod() == RepayMethod.CU){
        	QClsRepayReg qRepayReg = QClsRepayReg.clsRepayReg;
            ClsRepayReg lstReg = new JPAQueryFactory(em).selectFrom(qRepayReg).where(qRepayReg.billNo.eq(clsLoan.getBillNo()).and(qRepayReg.repayRegStatus.eq(RepayRegStatus.S))
            		.and(qRepayReg.txnDate.lt(reg.getTxnDate()))).orderBy(qRepayReg.txnDate.desc()).fetchFirst(); 
            Date lastRepDate = null;
            if(lstReg != null){
            	lastRepDate = lstReg.getTxnDate();
            	clsLoan.setLastRepayDate(lastRepDate);
            }else{
            	clsLoan.setLastRepayDate(null);
            }
//        }
        		
        if(txnPrins!=null){
            bnpPrin=txnPrins.getBnpAmt();
        }
        if(txnFees!=null){
            bnpFee=txnFees.getBnpAmt();
        }
        if(txnInts!=null){
            bnpInt=txnInts.getBnpAmt();
        }
        if(txnIntDeLays!=null){
            intDeLay=txnIntDeLays.getBnpAmt();
        }
        if(txnPens!=null){
            revokePen=txnPens.getBnpAmt();
        }
        if(txnFee!=null){
        	bnpTxnFee=txnFee.getBnpAmt();
        }
        
        //判断还款时期供的状态
        boolean isOverdueTerm = false;
        if(compareDate(clsTerm.getPmtDueDate(),reg.getApplyTime()) < 0){
        	isOverdueTerm = true; 
        }
        
        //借据结清期数更新
        if(clsTerm.getTermStatus() == TermStatus.S){
        	clsLoan.setPaidOutTermNo(clsLoan.getPaidOutTermNo()-1);
        }
        
        //还款之前期供状态为逾期
        if(isOverdueTerm){
        	clsTerm.setTermStatus(TermStatus.O);
        	clsLoan.setLoanStatus(LoanStatus.O);
            logger.debug("逾期状态,判断是否需要回溯"); 
            if(compareDate(info.getProcessDate(),reg.getApplyTime())>0){
	               logger.debug("逾期状态，需要回溯罚息");
	               int days = 0;
	               //宽限日内还款，宽限日内红冲,相差日取值
	               if(compareDate(info.getProcessDate(),clsTerm.getGraceDate()) <= 0 
	            		   || compareDate(clsTxn.getTxnDate(),clsTerm.getGraceDate()) <= 0){
	            	   days = KC.date.daysBetween(clsTerm.getPmtDueDate(), info.getProcessDate());
	               }else if(compareDate(clsTxn.getTxnDate(),clsTerm.getGraceDate()) > 0){
	            	   days= KC.date.daysBetween(clsTxn.getTxnDate(), info.getProcessDate());
	               }
	               logger.debug("计算罚息日期相差值days："+days);
	               
	               //还原还款当日的罚息和更新期供信息
	               clsTerm=updateBnpAmt(clsTxn, clsTxnGls, info, clsTerm, days,bnpPrin,bnpFee,bnpInt,intDeLay,revokePen,bnpTxnFee);
	                
	               //流水交易日期到业务日期的罚息累计，场景：宽限日外还款，隔日红冲
	               if(compareDate(clsTxn.getTxnDate(),clsTerm.getGraceDate()) > 0){
	            	   BigDecimal pen = BigDecimal.ZERO;
	            	   
	            	   pen = this.getOverStepAmt(bnpPrin, info.getLoan().getPenRate(), info.getLoan().getPenRatePeriod(), days);
		            	
		               //更新累计罚息
		               clsTerm.setAcruPen(clsTerm.getAcruPen().add(pen));    
	               }
	               
	               
	           }else if(compareDate(info.getProcessDate(),reg.getApplyTime())==0){
	               logger.debug("逾期状态，当天还款，当天撤销，无需回溯罚息");
	               
	               //逾期在宽限日内还款，红冲时需要重算累计罚息
	               int days = KC.date.daysBetween(clsTerm.getPmtDueDate(), info.getProcessDate());
//	               intAcruManager.acruSingleTerm(info, clsTerm, ACRU_PEN, bnpPrin
//	            		   , info.getLoan().getPenRate(), info.getLoan().getPenRatePeriod(), days);
	               
	               BigDecimal pen = BigDecimal.ZERO;
	               if(clsLoan.getPenRadix() == BucketRadix.UNPAID_PRIN){
	            	   //逾期本金累加回去
	            	   clsLoan.setOverDuePrin(clsLoan.getOverDuePrin().add(bnpPrin));
	            	   pen = acruTransitPen(info, days, clsTerm,bnpPrin); // FIXME 不知道该方法是干嘛的
	            	   
	            	   //后面步骤会有逾期累计计算，把逾期本金再减回去,避免重复累加
	            	   clsLoan.setOverDuePrin(clsLoan.getOverDuePrin().subtract(bnpPrin));
	               }else{
	            	    pen =  acruTransitPen(info, days, clsTerm,bnpPrin);
	               }
	               
	               BigDecimal acruIntDelay = BigDecimal.ZERO; //逾期利息
	               // 计算日利率
	               BigDecimal dailyRate = Calculator.calcDayIntRt(clsLoan.getIntRate(), clsLoan.getIntRatePeriod());
	               
	               acruIntDelay  = Calculator.calcAcruAmt(clsTerm.getSchdPrin(), dailyRate, days);
	             
	               //clsTerm.setDueBal(bnpPrin.add(bnpFee).add(bnpInt).add(clsTerm.getDueBal()));
	               
	               
	               clsTerm.setDueBal(bnpPrin.add(bnpFee).add(bnpInt).add(clsTerm.getDueBal().add(bnpTxnFee)));
	               clsTerm.setCtdPrin(bnpPrin.add(clsTerm.getCtdPrin()));
	
	               clsTerm.setPaidPrin(clsTerm.getPaidPrin().subtract(bnpPrin));
	               clsTerm.setPaidInt(clsTerm.getPaidInt().subtract(bnpInt).subtract(intDeLay));
	               clsTerm.setCtdInt(bnpInt.add(clsTerm.getCtdInt()));
	               clsTerm.setCtdTxnFee(bnpTxnFee.add(clsTerm.getCtdTxnFee()));
	               
	               clsTerm.setTotInt(clsTerm.getTotInt().subtract(intDeLay));
	               clsTerm.setTotPen(clsTerm.getTotPen().subtract(revokePen));
	               
	               clsTerm.setTotTxnFee(clsTerm.getTotTxnFee().subtract(bnpTxnFee));
	               
	               clsTerm.setAcruPen(pen);
	               clsTerm.setAcruIntDelay(acruIntDelay);
	               clsTerm.setPaidPen(clsTerm.getPaidPen().subtract(revokePen));
	               clsTerm.setCtdLoanServFee(bnpFee.add(clsTerm.getCtdLoanServFee()));
	               clsTerm.setPaidLoanServFee(clsTerm.getPaidLoanServFee().subtract(bnpFee));
	               //clsTerm.setCtdTxnFee(bnpTxnFee.add(clsTerm.getCtdTxnFee()));
	               clsTerm.setPaidTxnFee(clsTerm.getPaidTxnFee().subtract(bnpTxnFee));
//	               clsTerm.setAcruIntDelay(intDeLay);
	               clsTerm.setPaidAmt(clsTerm.getPaidAmt().subtract(bnpPrin.add(bnpInt)
	                       .add(bnpFee).add(intDeLay).add(revokePen).add(bnpTxnFee)));
	
	           }else{
	               RespCode.E_001.exception("撤销日期小于还款日期，无法撤销");
	           }   
        }else{
        	//1当天还款当天撤销,不需要回溯 FIXME 需要处理计提
        	if(compareDate(info.getProcessDate(),reg.getApplyTime())==0){
        		clsTerm.setTermStatus(TermStatus.U);
        		clsLoan.setLoanStatus(LoanStatus.N);
        		logger.debug("期供状态正常，当天还款，当天撤销，无需回溯罚息");
                clsTerm.setDueBal(BigDecimal.ZERO);
                clsTerm.setCtdPrin(BigDecimal.ZERO);

                clsTerm.setPaidPrin(clsTerm.getPaidPrin().subtract(bnpPrin));
                clsTerm.setPaidInt(clsTerm.getPaidInt().subtract(bnpInt).subtract(intDeLay));
                clsTerm.setCtdInt(BigDecimal.ZERO);
                clsTerm.setTotInt(clsTerm.getTotInt().subtract(bnpInt));
                clsTerm.setTotPen(clsTerm.getTotPen().subtract(revokePen));
                
                clsTerm.setTotTxnFee(clsTerm.getTotTxnFee().subtract(bnpTxnFee));
                
                clsTerm.setAcruPen(revokePen.add(clsTerm.getAcruPen()));
                clsTerm.setPaidPen(clsTerm.getPaidPen().subtract(revokePen));
                clsTerm.setCtdLoanServFee(bnpFee.add(clsTerm.getCtdLoanServFee()));
                clsTerm.setPaidLoanServFee(clsTerm.getPaidLoanServFee().subtract(bnpFee));
                //clsTerm.setCtdTxnFee(bnpTxnFee.add(clsTerm.getCtdTxnFee()));
	            clsTerm.setPaidTxnFee(clsTerm.getPaidTxnFee().subtract(bnpTxnFee));
                clsTerm.setAcruIntDelay(intDeLay);
                clsTerm.setPaidAmt(clsTerm.getPaidAmt().subtract(bnpPrin.add(bnpInt)
                        .add(bnpFee).add(intDeLay).add(revokePen).add(bnpTxnFee)));
                
                clsLoan.setDdDate(clsTerm.getPmtDueDate());
                clsLoan.setPmtDueDate(clsTerm.getPmtDueDate());
                clsLoan.setGraceDate(clsTerm.getGraceDate());
                clsLoan.setXfrOutPrin(bnpPrin.add(clsLoan.getXfrOutPrin()));
                clsLoan.setCtdPaidAmt(clsLoan.getCtdPaidAmt().subtract(bnpPrin)
                		.subtract(bnpInt).subtract(revokePen).subtract(intDeLay).subtract(bnpFee).subtract(bnpTxnFee));
                clsLoan.setPaidPrin(clsLoan.getPaidPrin().subtract(bnpPrin));
                clsLoan.setPaidInt(clsLoan.getPaidInt().subtract(bnpInt).subtract(intDeLay));
                clsLoan.setPaidAmt(clsLoan.getPaidAmt().subtract(bnpPrin)
                		.subtract(bnpInt).subtract(revokePen).subtract(intDeLay).subtract(bnpFee).subtract(bnpTxnFee));
                clsLoan.setTotInt(clsLoan.getTotInt().subtract(bnpInt));
                clsLoan.setPaidPen(clsLoan.getPaidPen().subtract(revokePen));
                clsLoan.setPaidTxnFee(clsLoan.getPaidTxnFee().subtract(bnpTxnFee));
                clsLoan.setTotTxnFee(clsLoan.getTotTxnFee().subtract(bnpTxnFee));
                
        	}
        	else if(compareDate(info.getProcessDate(),reg.getApplyTime())>0 ){//2还款之后撤销
        		//2.1撤销还款日期大于期供的到期还款日,需要回溯计算利息和罚息
        		if(compareDate(info.getProcessDate(), clsTerm.getPmtDueDate()) > 0){
                    logger.debug("期供状态正常转逾期撤销");
                    clsTerm.setTermStatus(TermStatus.O);
                    clsLoan.setLoanStatus(LoanStatus.O);
                    int days1 = KC.date.daysBetween(clsTxn.getTxnDate(), clsTerm.getPmtDueDate());
                    int days2 = KC.date.daysBetween(clsTerm.getPmtDueDate(),info.getProcessDate());
                  
                    //利息补计
                    clsTerm = updateBnpIntAmt(info,clsLoan, clsTerm,days1);
                    
                    //回溯罚息
 	                clsTerm=updateBnpAmt(clsTxn, clsTxnGls, info, clsTerm, days2,bnpPrin,bnpFee,bnpInt,intDeLay,revokePen,bnpTxnFee);
 	                
 	                //clsLoan.setXfrOutPrin(clsLoan.getXfrOutPrin().add(bnpPrin));
                    
        		}else if(compareDate(info.getProcessDate(),clsTerm.getPmtDueDate()) <= 0){
        			//2.2撤销还款日期等于期供的到期还款日，需要回溯利息
                    logger.debug("期供状态为正常撤销");
                    clsTerm.setTermStatus(TermStatus.U);
                    clsLoan.setLoanStatus(LoanStatus.N);
                    
                    int days = KC.date.daysBetween(reg.getApplyTime(),info.getProcessDate());
                    //利息补计
                    clsTerm = updateBnpIntAmt(info,clsLoan, clsTerm,days);
                    
                    clsTerm.setPaidPrin(clsTerm.getPaidPrin().subtract(bnpPrin));
                    clsTerm.setPaidInt(clsTerm.getPaidInt().subtract(bnpInt));
                    clsTerm.setTotInt(clsTerm.getTotInt().subtract(bnpInt));
                    clsTerm.setTotPen(clsTerm.getTotPen().subtract(revokePen));
                    
                    clsTerm.setTotTxnFee(clsTerm.getTotTxnFee().subtract(bnpTxnFee));
                    
                    clsTerm.setAcruPen(revokePen.add(clsTerm.getAcruPen()));
                    clsTerm.setPaidPen(clsTerm.getPaidPen().subtract(revokePen));
                    clsTerm.setPaidLoanServFee(clsTerm.getPaidLoanServFee().subtract(bnpFee));
                    
                    //clsTerm.setCtdTxnFee(bnpTxnFee.add(clsTerm.getCtdTxnFee()));
    	            clsTerm.setPaidTxnFee(clsTerm.getPaidTxnFee().subtract(bnpTxnFee));
    	            
                    clsTerm.setAcruIntDelay(intDeLay);
                    clsTerm.setPaidAmt(clsTerm.getPaidAmt().subtract(bnpPrin.add(bnpInt)
                            .add(bnpFee).add(intDeLay).add(revokePen).add(bnpTxnFee)));      
                    
                    clsLoan.setDdDate(clsTerm.getPmtDueDate());
                    clsLoan.setPmtDueDate(clsTerm.getPmtDueDate());
                    clsLoan.setGraceDate(clsTerm.getGraceDate());
                    clsLoan.setXfrOutPrin(bnpPrin.add(clsLoan.getXfrOutPrin()));
                    clsLoan.setCtdPaidAmt(clsLoan.getCtdPaidAmt().subtract(bnpPrin)
                    		.subtract(bnpInt).subtract(revokePen).subtract(intDeLay).subtract(bnpFee).subtract(bnpTxnFee));
                    clsLoan.setPaidPrin(clsLoan.getPaidPrin().subtract(bnpPrin));
                    clsLoan.setPaidInt(clsLoan.getPaidInt().subtract(bnpInt).subtract(intDeLay));
                    clsLoan.setPaidAmt(clsLoan.getPaidAmt().subtract(bnpPrin)
                    		.subtract(bnpInt).subtract(revokePen).subtract(intDeLay).subtract(bnpFee).subtract(bnpTxnFee));
                    clsLoan.setTotInt(clsLoan.getTotInt().subtract(bnpInt));
                    clsLoan.setPaidPen(clsLoan.getPaidPen().subtract(revokePen));
                    clsLoan.setPaidTxnFee(clsLoan.getPaidTxnFee().subtract(bnpTxnFee));
                    clsLoan.setTotTxnFee(clsLoan.getTotTxnFee().subtract(bnpTxnFee));
        		}    		
        	}else{
        		RespCode.E_001.exception("撤销日期小于还款日期，无法撤销");
        	}
        }
        
        
        
//        if(clsTerm.getTermStatus().equals(TermStatus.O)){
//            logger.debug("逾期状态,判断是否需要回溯");
//           if(compareDate(info.getProcessDate(),reg.getApplyTime())>0){
//               logger.debug("需要回溯罚息");
//               int days= KC.date.daysBetween(clsTxn.getTxnDate(), info.getProcessDate());
//               clsTerm=updateBnpAmt(clsTxn, clsTxnGls, info, clsTerm, days,bnpPrin,bnpFee,bnpInt,intDeLay,revokePen);
//           }else if(compareDate(info.getProcessDate(),reg.getApplyTime())==0){
//               logger.debug("当天还款，当天撤销，无需回溯罚息");
//               clsTerm.setDueBal(bnpPrin.add(bnpFee).add(bnpInt).add(clsTerm.getDueBal()));
//               clsTerm.setCtdPrin(bnpPrin.add(clsTerm.getCtdPrin()));
//
//               clsTerm.setPaidPrin(clsTerm.getPaidPrin().subtract(bnpPrin));
//               clsTerm.setPaidInt(clsTerm.getPaidInt().subtract(bnpInt).subtract(intDeLay));
//               clsTerm.setCtdInt(bnpInt.add(clsTerm.getCtdInt()));
//               clsTerm.setTotInt(clsTerm.getTotInt().subtract(intDeLay));
//               clsTerm.setTotPen(clsTerm.getTotPen().subtract(revokePen));
//               clsTerm.setAcruPen(revokePen.add(clsTerm.getAcruPen()));
//               clsTerm.setPaidPen(clsTerm.getPaidPen().subtract(revokePen));
//               clsTerm.setCtdLoanServFee(bnpFee.add(clsTerm.getCtdLoanServFee()));
//               clsTerm.setPaidLoanServFee(clsTerm.getPaidLoanServFee().subtract(bnpFee));
//               clsTerm.setAcruIntDelay(intDeLay);
//               clsTerm.setPaidAmt(clsTerm.getPaidAmt().subtract(bnpPrin.add(bnpInt)
//                       .add(bnpFee).add(intDeLay).add(revokePen)));
//
//           }else{
//               RespCode.E_001.exception("撤销日期小于还款日期，无法撤销");
//           }
//       }else if(clsTerm.getTermStatus().equals(TermStatus.S)){
//            logger.debug("判断是否是还款日当天撤销");
//           if(compareDate(info.getProcessDate(),clsTerm.getPmtDueDate())>0){
//               logger.debug("不是还款日撤销");
//               clsTerm.setTermStatus(TermStatus.O);
//               clsLoan.setLoanStatus(LoanStatus.O);
//               clsTerm.setDueBal(bnpPrin.add(bnpFee).add(bnpInt).add(clsTerm.getDueBal()));
//               clsTerm.setCtdPrin(bnpPrin.add(clsTerm.getCtdPrin()));
//
//
//
//               clsTerm.setPaidPrin(clsTerm.getPaidPrin().subtract(bnpPrin));
//               clsTerm.setPaidInt(clsTerm.getPaidInt().subtract(bnpInt).subtract(intDeLay));
//               clsTerm.setCtdInt(bnpInt.add(clsTerm.getCtdInt()));
//               clsTerm.setTotInt(clsTerm.getTotInt().subtract(intDeLay));
//               clsTerm.setTotPen(clsTerm.getTotPen().subtract(revokePen));
//               clsTerm.setAcruPen(revokePen.add(clsTerm.getAcruPen()));
//               clsTerm.setPaidPen(clsTerm.getPaidPen().subtract(revokePen));
//               clsTerm.setCtdLoanServFee(bnpFee.add(clsTerm.getCtdLoanServFee()));
//               clsTerm.setPaidLoanServFee(clsTerm.getPaidLoanServFee().subtract(bnpFee));
//               clsTerm.setAcruIntDelay(intDeLay);
//               clsTerm.setPaidAmt(clsTerm.getPaidAmt().subtract(bnpPrin.add(bnpInt)
//                       .add(bnpFee).add(intDeLay).add(revokePen)));
//           }else{
//               logger.debug("是还款日撤销");
//               clsTerm.setTermStatus(TermStatus.U);
//               clsLoan.setLoanStatus(LoanStatus.N);
//               //            clsTerm.setCtdPrin(bnpPrin.add(clsTerm.getCtdPrin()));
//               clsTerm.setPaidPrin(clsTerm.getPaidPrin().subtract(bnpPrin));
//               clsTerm.setPaidInt(clsTerm.getPaidInt().subtract(bnpInt));
////               clsTerm.setDueBal(bnpPrin.add(clsTerm.getPaidPrin()));
////            clsTerm.setCtdInt(bnpInt.add(clsTerm.getCtdInt()));
//               clsTerm.setTotInt(clsTerm.getTotInt().subtract(bnpInt));
//               clsTerm.setTotPen(clsTerm.getTotPen().subtract(revokePen));
//               clsTerm.setAcruPen(revokePen.add(clsTerm.getAcruPen()));
//               clsTerm.setPaidPen(clsTerm.getPaidPen().subtract(revokePen));
////            clsTerm.setCtdLoanServFee(bnpFee.add(clsTerm.getCtdLoanServFee()));
//               clsTerm.setPaidLoanServFee(clsTerm.getPaidLoanServFee().subtract(bnpFee));
//               clsTerm.setAcruIntDelay(intDeLay);
//               clsTerm.setPaidAmt(clsTerm.getPaidAmt().subtract(bnpPrin.add(bnpInt)
//                       .add(bnpFee).add(intDeLay).add(revokePen)));
//           }
//       }
        clsTerm.setPaidOutDate(null);
        clsTerm.setPaidOutTime(null);
        reg.setRepayRegStatus(RepayRegStatus.V);
        
        if(clsTerm.getTermStatus() == TermStatus.O){
        	clsLoan=this.statLoan(clsTerm,clsLoan,info,repayItem,bnpPrin,bnpFee,bnpInt,intDeLay,revokePen,bnpTxnFee);
        }

       //新增txn
        ClsTxn txn=createClsTxn(clsTxn,info);

        //新增txngl
        List<ClsTxnGl> voidTxnGls = new ArrayList<>();
        for(ClsTxnGl  txnGl:clsTxnGls){
            ClsTxnGl gl=createClsTxnGl(txnGl,info);
            voidTxnGls.add(gl);
        }
        rClsTxnGl.saveAll(voidTxnGls);

        //更新还款计划
        em.merge(reg);
        em.merge(clsLoan);
        em.merge(clsTerm);
    }

    /**
     * 
     * @param clsTxn
     * @param clsTxnGls
     * @param info
     * @param clsTerm
     * @param days
     * @param bnpPrin
     * @param bnpFee
     * @param bnpInt
     * @param intDeLay
     * @param revokePen
     * @return
     */
    private ClsTerm updateBnpIntAmt(LoanInfo info,ClsLoan clsLoan, ClsTerm clsTerm,int days) {
    	
		BigDecimal acctingBal = clsTerm.getSchdInt();
    	if(info.getLoan().getRepayMethod() == RepayMethod.AT || clsTerm.getTermStatus() != TermStatus.U){
    		logger.debug("随借随还或非当期不计提");
    		return clsTerm;
    	}
    		
		if (days <= 0) return clsTerm;
		BigDecimal dayIntRt = Calculator.calcDayIntRt(clsLoan.getIntRate(), clsLoan.getIntRatePeriod());

		// 放款当天需要计提计息
		acctingBal = clsLoan.getXfrOutPrin().multiply(dayIntRt).multiply(BigDecimal.valueOf(days)).setScale(RESULT_SCALE, ROUNDING_MODE);
			
		
		clsTerm.setAcctingInt(acctingBal);
		
    	return clsTerm;
    }
    
    private ClsTerm updateBnpAmt(ClsTxn clsTxn, List<ClsTxnGl> clsTxnGls, LoanInfo info, ClsTerm clsTerm, int days, BigDecimal bnpPrin,
                                 BigDecimal bnpFee, BigDecimal bnpInt, BigDecimal intDeLay, BigDecimal revokePen) {
        BigDecimal newRevokePen=BigDecimal.ZERO;
        BigDecimal acruPen=(new BigDecimal(String.valueOf(this.acruTransitPen(info,days,clsTerm,bnpPrin)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN);
        logger.debug("回溯后罚息为[{}]",acruPen);
        logger.debug("回溯累计逾期利息");
        BigDecimal  baseAmt=RadixUtils.getRadixAmt(BucketRadix.SCHD_PRIN, info.getLoan(), clsTerm);
        BigDecimal  bnpBal=this.acruSingleTerm(info, clsTerm, ACRU_INT_DELAY,baseAmt, info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days);
        logger.debug("回溯的剩余逾期利息为{}",bnpBal);
        BigDecimal  remainOverInt=bnpBal.subtract(clsTerm.getAcruIntDelay());
        logger.debug("回溯后的剩余逾期利息为{}",remainOverInt);
        logger.debug("撤销罚息");
        BigDecimal resiPenAmt=(new BigDecimal(String.valueOf(clsTerm.getAcruPen().subtract(acruPen)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN);
        logger.debug("回溯后剩余罚息为[{}]",resiPenAmt);
        ClsTxnGl txnPen=txnInquirer.findTxnGlByBillNoAndBnpType(clsTxn.getTxnSeq(),"PENALTY");
        ClsTxnGl txnAmt=txnInquirer.findTxnGlByBillNoAndBnpType(clsTxn.getTxnSeq(),"PRINCIPAL");
        BigDecimal penSumAmt = BigDecimal.ZERO;
        if(txnPen!= null){
        	penSumAmt=(new BigDecimal(String.valueOf(txnPen.getBnpAmt().add(resiPenAmt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN);
            logger.debug("到撤销日期的罚息为[{}]",resiPenAmt);
        }
        
        BigDecimal prinSumAmt=(new BigDecimal(String.valueOf(txnAmt.getBnpAmt().add(clsTerm.getCtdPrin())))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN);
        logger.debug("到撤销日期的本金为[{}]",prinSumAmt);
        BigDecimal acruPens=(new BigDecimal(String.valueOf(this.acruTransitPen(info,days,clsTerm,bnpPrin)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN);
        logger.debug("按照撤销的本金算出的罚息为[{}]",acruPens);
        newRevokePen=penSumAmt.add(acruPens);
        logger.debug("撤销成功后算出的总罚息为[{}]",newRevokePen);
        BigDecimal baseAmtInt=RadixUtils.getRadixAmt(BucketRadix.UNPAID_PRIN, info.getLoan(), clsTerm);
        BigDecimal sumBaseAmt=baseAmtInt.add(bnpPrin);
        BigDecimal  bnpBalNewAmt=this.acruSingleTerm(info, clsTerm, ACRU_INT_DELAY,sumBaseAmt,info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days);
        logger.debug("回溯到当天本金算出的剩余逾期利息为{}",bnpBalNewAmt);
        BigDecimal  findOverInt=bnpBalNewAmt.add(remainOverInt).add(intDeLay);
        logger.debug("当天本金算出的逾期利息与剩余逾期利息之和为{}",findOverInt);

        clsTerm.setDueBal(bnpPrin.add(bnpFee).add(bnpInt).add(clsTerm.getDueBal()));
        clsTerm.setPaidPrin(clsTerm.getPaidPrin().subtract(bnpPrin));

        clsTerm.setCtdPrin(bnpPrin.add(clsTerm.getCtdPrin()));

        clsTerm.setPaidInt(clsTerm.getPaidInt().subtract(bnpInt).subtract(intDeLay));
        clsTerm.setCtdInt(bnpInt.add(clsTerm.getCtdInt()));
        clsTerm.setTotPen(clsTerm.getTotPen().subtract(revokePen));
        clsTerm.setAcruPen(newRevokePen);
        clsTerm.setPaidPen(clsTerm.getPaidPen().subtract(revokePen));
        clsTerm.setCtdLoanServFee(bnpFee.add(clsTerm.getCtdLoanServFee()));
        clsTerm.setPaidLoanServFee(clsTerm.getPaidLoanServFee().subtract(bnpFee));
        clsTerm.setAcruIntDelay(findOverInt);
        clsTerm.setPaidAmt(clsTerm.getPaidAmt().subtract(bnpPrin.add(bnpInt)
                .add(bnpFee).add(revokePen).add(intDeLay)));
        return  clsTerm;
    }

    public ClsTxnGl createClsTxnGl(ClsTxnGl clsTxnGls,LoanInfo info){
        ClsTxnGl gl=new ClsTxnGl();
        gl.setOrg("15601");
//        gl.setTxnGlId(null);
        gl.setLoanAcctNo(clsTxnGls.getLoanAcctNo());
        gl.setBillNo(clsTxnGls.getBillNo());
        gl.setProductCd(clsTxnGls.getProductCd());
        gl.setProductSubCd(clsTxnGls.getProductSubCd());
        gl.setBnpType(clsTxnGls.getBnpType());
        gl.setBnpAmt(clsTxnGls.getBnpAmt());
        gl.setPostGlInd(clsTxnGls.getPostGlInd());
        gl.setOwningBranch(clsTxnGls.getOwningBranch());
        gl.setCustId(clsTxnGls.getCustId());
        gl.setBalSheet(clsTxnGls.getBalSheet());  //FIXME BALSHEET 不能使用原gl的BALSHEET
        gl.setOrderId(clsTxnGls.getOrderId());  // FIXME ORDERID 不弄用原交易的
        gl.setOrderType(clsTxnGls.getOrderType());
        gl.setOrderAmt(clsTxnGls.getOrderAmt());
        gl.setPayChannel(clsTxnGls.getPayChannel());
//        gl.setTermId(clsTxnGls.getTermId());
        gl.setTermType(clsTxnGls.getTermType());
        gl.setTermNo(clsTxnGls.getTermNo());
        gl.setTxnSeq(clsTxnGls.getTxnSeq());  // FIXME 冲正的gl不能使用原交易的seq
        gl.setTxnCode(TxnCode.V806);
        gl.setTxnGroup(TxnGroup.WRITE_OFF);
        gl.setTxnDesc(TxnCode.V806.getDesc());
        gl.setDbCrInd(clsTxnGls.getDbCrInd()); //FIXME 冲正交易DBCR标志不能用原交易的
        gl.setPostAmt(clsTxnGls.getPostAmt());
        gl.setPostDate(info.getProcessDate());
        gl.setTxnAmt(clsTxnGls.getTxnAmt());
        gl.setTxnDate(info.getProcessDate());
        gl.setPostGlInd(clsTxnGls.getPostGlInd());
//        em.persist(gl);
        return gl;

    }
//    @Transactional
    public ClsTxn createClsTxn(ClsTxn clsTxn,LoanInfo info){
        ClsTxn txn = new ClsTxn();

        txn.setOrg("15601");
        txn.setTxnSeq(null);
        txn.setLoanAcctNo(clsTxn.getLoanAcctNo());
        txn.setBillNo(clsTxn.getBillNo());
        txn.setOrderId(clsTxn.getOrderId());
        txn.setTxnAdjId(clsTxn.getTxnAdjId());
        txn.setProductCd(clsTxn.getProductCd());
//        txn.setTermNo(clsTxn.getTermNo());
        txn.setTxnCode(TxnCode.V806);
        txn.setTxnDesc(TxnCode.V806.getDesc());
        txn.setTxnStmtDesc(TxnCode.V806.getDescOnStmt());
        txn.setTxnGroup(clsTxn.getTxnGroup()); //FIXME 冲正交易交易组不能用原交易的
        txn.setDbCrInd(clsTxn.getDbCrInd()); //FIXME 冲正交易DBCR标志不能用原交易的
        txn.setPostAmt(clsTxn.getPostAmt());
        txn.setPostDate(info.getProcessDate());
        txn.setTxnAmt(clsTxn.getTxnAmt());
        txn.setTxnDate(info.getProcessDate());
        txn.setTxnTime(info.getProcessTime());
        txn.setBlockCode(clsTxn.getBlockCode());
        txn.setCustId(clsTxn.getCustId());
        em.merge(txn);
        return txn;

    }

    private int compareDate(Date bizDate, Date processDate){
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
     * 累计在途罚息
     *  @param info
     * @param days
     */
    private BigDecimal acruTransitPen(LoanInfo info, int days,ClsTerm term,BigDecimal bnpPrin) {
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
                acruInt=this.getOverStepAmt(RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), null), rate, info.getLoan().getPenRatePeriod(),days);
                break;
            case SCHD_PRIN:
            	return term.getSchdPrin();
            case SCHD_PRIN_INT:
            	return term.getSchdPrin().add(term.getSchdInt());
            case CTD_PRIN:
            	//罚息基数=当期应还-已还+红冲本金
            	acruInt=this.getOverStepAmt(term.getSchdPrin().subtract(term.getPaidPrin()).add(bnpPrin), rate, info.getLoan().getPenRatePeriod(), days);
            	break;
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

    private BigDecimal getOverStepAmt(BigDecimal baseAmt, BigDecimal rate, RatePeriod ratePeriod, int days) {

        // 计算日利率
        BigDecimal dailyRate = Calculator.calcDayIntRt(rate, ratePeriod);
        // 计算累计金额 8位小数
        BigDecimal acruInt = Calculator.calcAcruAmt(baseAmt, dailyRate, days);
        return acruInt;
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

        // 8位小数
//        BigDecimal bnpBal= bnpManager.getAcruBnpBal(term, bnp).add(acruInt);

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
//        logger.debug(ACRU_LOG_PATTERN, info.getLoan().getBillNo(), term.getTermNo(), bnp, baseAmt, dailyRate, days, acruInt);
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

    /**
     * 逾期统计
     *
     * @param info
     * @param prin
     * @param bnpPrin
     * @param bnpFee
     * @param bnpInt
     * @param txnIntDeLay
     * @return
     */
    public ClsLoan statLoan(ClsTerm term, ClsLoan loan, LoanInfo info, RepayItem repayItem,
                            BigDecimal bnpPrin, BigDecimal bnpFee, BigDecimal bnpInt, BigDecimal txnIntDeLay, BigDecimal revokePen) {

        // 重置统计信息
        loan.setOverDueDate(null);
//        loan.setDpdDate(null);
        loan.setOverDueTerm(0);
        loan.setOverDuePrin(BigDecimal.ZERO);
        loan.setOverDueInt(BigDecimal.ZERO);
        loan.setOverDuePen(BigDecimal.ZERO);
        loan.setOverDueComp(BigDecimal.ZERO);
        loan.setOverDueMulctFee(BigDecimal.ZERO);
        loan.setOverDueLateFee(BigDecimal.ZERO);
        loan.setOverDueTxnFee(BigDecimal.ZERO);
        loan.setOverDueLoanServFee(BigDecimal.ZERO);
        loan.setOverDueTermServFee(BigDecimal.ZERO);
//        loan.setOverDueFlexServFee(BigDecimal.ZERO);
        loan.setOverDueFee(BigDecimal.ZERO);
        loan.setOverDueAmt(BigDecimal.ZERO);

//        if (loan.getCpdDate() == null) {
//            loan.setCpdDate(term.getPmtDueDate());
//        }
        
        loan.setOverDueDate(term.getPmtDueDate());
//        if (loan.getOverDueDate() == null) {
//            loan.setDpdDate(term.getPmtDueDate());
//        }

        loan.setOverDuePrin(loan.getOverDuePrin().add(term.getCtdPrin()).add(term.getPastPrin()));
        loan.setOverDueInt(loan.getOverDueInt().add(term.getCtdInt())
                .add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
                        term.getCtdIntDelay(), term.getAcruIntDelay())));
        loan.setOverDuePen(loan.getOverDuePen()
                .add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
                        term.getCtdPen(), term.getAcruPen()))
                .add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
                        term.getCtdPenPurpose(), term.getAcruPenPurpose())));
        loan.setOverDueComp(loan.getOverDueComp().add(Calculator.calcGraceAmt(info.isBatch(),
                term.getGraceDate(), info.getProcessDate(), term.getCtdComp(), term.getAcruComp())));
        loan.setOverDueMulctFee(loan.getOverDueMulctFee().add(term.getCtdMulctFee()));
        loan.setOverDueLateFee(loan.getOverDueLateFee().add(term.getCtdLateFee()));
        loan.setOverDueTxnFee(loan.getOverDueTxnFee().add(term.getCtdTxnFee()));
        loan.setOverDueLoanServFee(loan.getOverDueLoanServFee().add(term.getCtdLoanServFee()));
        loan.setOverDueTermServFee(loan.getOverDueTermServFee().add(term.getCtdTermServFee()));
//        loan.setOverDueFlexServFee(loan.getOverDueFlexServFee().add(term.getCtdFlexServFee()));
        loan.setOverDueFee(loan.getOverDueFee().add(term.getCtdTermFee()));


        loan.setCtdPaidAmt(loan.getCtdPaidAmt().subtract(bnpPrin.add(bnpFee).add(bnpInt).add(txnIntDeLay).add(revokePen).add(repayItem.getRemainAmt())));
        loan.setPaidPrin(loan.getPaidPrin().subtract(bnpPrin));
        loan.setPaidInt(loan.getPaidInt().subtract(bnpInt).subtract(txnIntDeLay));
        loan.setPaidPen(loan.getPaidPen().subtract(revokePen));
        BigDecimal sumAmt=bnpPrin.add(bnpInt).add(revokePen).add(bnpFee).add(txnIntDeLay);
        loan.setPaidAmt(loan.getPaidAmt().subtract(sumAmt));
        loan.setTotPen(loan.getTotPen().subtract(revokePen));
        loan.setTotInt(loan.getTotInt().subtract(bnpInt.add(txnIntDeLay)));
        
        //注掉 --待结转本金不变
        //loan.setXfrOutPrin(loan.getLoanPrin().subtract(term.getCtdPrin()));

        // 逾期时
        if (loan.getOverDueDate() != null) {
            Integer overDueDays = DateUtils.getOverDueDays(loan.getOverDueDate(), info.getProcessDate(), info.isBatch());
//            Integer cpdDays = KC.date.daysBetween(loan.getCpdDate(), info.getProcessDate());
//            Integer dpdDays = KC.date.daysBetween(loan.getDpdDate(), info.getProcessDate());
//            if (info.isBatch()) {
//                cpdDays = cpdDays + 1;
//                dpdDays = dpdDays + 1;
//            }
//            if (loan.getCpdMaxDays() < cpdDays) {
//                loan.setCpdMaxDays(cpdDays);
//            }
//            if (loan.getDpdMaxDays() < dpdDays) {
//                loan.setDpdMaxDays(dpdDays);
//            }

            // 罚息利率升档
            switch (info.getProduct().penaltyUpType) {
                case N:
                    break;
                case O:
                    updatePenUpDate(loan, overDueDays, info.getProduct().penaltyUpVal, info.getProcessDate());
                    break;
                case C:
//                    updatePenUpDate(loan, cpdDays, info.getProduct().penaltyUpVal, info.getProcessDate());
                    break;
                case D:
//                    updatePenUpDate(loan, dpdDays, info.getProduct().penaltyUpVal, info.getProcessDate());
                    break;
                default:
                    RespCode.E_003.exception("罚息利率升档类型异常[" + info.getProduct().penaltyUpType + "]");
            }
            
            //逾期期数加1
            loan.setOverDueTerm(loan.getOverDueTerm()+1);
            loan.setOverDueAmt(loan.getOverDuePrin().add(loan.getOverDueInt()).add(loan.getOverDuePen())
                    .add(loan.getOverDueComp()).add(loan.getOverDueMulctFee()).add(loan.getOverDueLateFee())
                    .add(loan.getOverDueTxnFee()).add(loan.getOverDueLoanServFee()).add(loan.getOverDueTermServFee())
//                    .add(loan.getOverDueFlexServFee())
                    .add(loan.getOverDueFee()));

            // 更新约扣日
            loan.setDdDate(dateEvaluator.getDdDate(loan.getPmtDueDate(), info.getProduct()));
            // 更新宽限日
            loan.setGraceDate(dateEvaluator.getGraceDate(loan.getOverDueDate(), info.getProduct()));
        }
        // 还清时
        else {
            // 重置cpdDate
//            loan.setCpdDate(null);
            loan.setPenUpDate(null);

            // 更新约扣日
            loan.setLastDdDate(loan.getDdDate());
            loan.setDdDate(dateEvaluator.getDdDate(loan.getPmtDueDate(), info.getProduct()));
            // 更新宽限日
            loan.setGraceDate(dateEvaluator.getGraceDate(loan.getPmtDueDate(), info.getProduct()));

        }
        return loan;
    }

    /**
     * 更新升档罚息日期
     *
     * @param loan
     * @param days
     * @param penaltyUpValue
     * @param processDate
     */
    private void updatePenUpDate(ClsLoan loan, Integer days, Integer penaltyUpValue, Date processDate) {

        if (days > penaltyUpValue) {
            if (loan.getPenUpDate() == null) {
                loan.setPenUpDate(processDate);
            }
        } else {
            loan.setPenUpDate(null);
        }
    }

    /**
     * 保存贷款事件
     *
     * @param loan
     * @param loanEventType
     * @param setupTime
     * @param memo
     * @return
     */
    public void saveLoanEvent(ClsLoan loan, String loanEventType, Date setupTime, String memo) {
        ClsLoanEvent loanEvent = new ClsLoanEvent();
        loanEvent.setCustId(loan.getCustId());
        loanEvent.setLoanAcctNo(loan.getLoanAcctNo());
        loanEvent.setBillNo(loan.getBillNo());
        loanEvent.setTermNo(loan.getTermNo());
        loanEvent.setLoanEventType(loanEventType);
        loanEvent.setMemo(memo);
        loanEvent.setSetupTime(setupTime);
        loanEvent.setOptUserName(KC.threadLocal.getUserName());
        loanEvent.setOrg(KC.threadLocal.getCurrentOrg());
        em.persist(loanEvent);
    }

    /**
     * 更新借据状态历史
     *
     * @param loan
     */
    public void updateLoanStatusHst(ClsLoan loan) {
        String origHst = StringUtils.defaultString(loan.getLoanStatusHst());
        if (origHst.length() < LOAN_STATUS_HST_LENGTH) {
            loan.setLoanStatusHst(loan.getLoanStatus() + origHst);
        } else {
            loan.setLoanStatusHst(loan.getLoanStatus() + origHst.substring(0, LOAN_STATUS_HST_LENGTH - 1));
        }
    }
    
    
    private ClsTerm updateBnpAmt(ClsTxn clsTxn, List<ClsTxnGl> clsTxnGls, LoanInfo info, ClsTerm clsTerm, int days, BigDecimal bnpPrin,
            BigDecimal bnpFee, BigDecimal bnpInt, BigDecimal intDeLay, BigDecimal revokePen,BigDecimal bnpTxnFee) {
		BigDecimal newRevokePen=BigDecimal.ZERO;
		BigDecimal acruPen=(new BigDecimal(String.valueOf(this.acruTransitPen(info,days,clsTerm,bnpPrin)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN);
		logger.debug("回溯后罚息为[{}]",acruPen);
		logger.debug("回溯累计逾期利息");
		BigDecimal  baseAmt=RadixUtils.getRadixAmt(BucketRadix.SCHD_PRIN, info.getLoan(), clsTerm);
		BigDecimal  bnpBal=this.acruSingleTerm(info, clsTerm, ACRU_INT_DELAY,baseAmt, info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days);
		logger.debug("回溯的剩余逾期利息为{}",bnpBal);
		BigDecimal  remainOverInt=bnpBal.subtract(clsTerm.getAcruIntDelay());
		logger.debug("回溯后的剩余逾期利息为{}",remainOverInt);
		logger.debug("撤销罚息");
		BigDecimal resiPenAmt=(new BigDecimal(String.valueOf(clsTerm.getAcruPen().subtract(acruPen)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN);
		logger.debug("回溯后剩余罚息为[{}]",resiPenAmt);
		ClsTxnGl txnPen=txnInquirer.findTxnGlByBillNoAndBnpType(clsTxn.getTxnSeq(),"PENALTY");
		ClsTxnGl txnAmt=txnInquirer.findTxnGlByBillNoAndBnpType(clsTxn.getTxnSeq(),"PRINCIPAL");
		BigDecimal penSumAmt = BigDecimal.ZERO;
		if(txnPen!= null){
		penSumAmt=(new BigDecimal(String.valueOf(txnPen.getBnpAmt().add(resiPenAmt)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN);
		logger.debug("到撤销日期的罚息为[{}]",penSumAmt);
		}
		
		BigDecimal prinSumAmt=(new BigDecimal(String.valueOf(txnAmt.getBnpAmt().add(clsTerm.getCtdPrin())))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN);
		logger.debug("到撤销日期的本金为[{}]",prinSumAmt);
		BigDecimal acruPens=(new BigDecimal(String.valueOf(this.acruTransitPen(info,days,clsTerm,bnpPrin)))).setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_DOWN);
		logger.debug("按照撤销的本金算出的罚息为[{}]",acruPens);
		newRevokePen=penSumAmt.add(acruPens);
		logger.debug("撤销成功后算出的总罚息为[{}]",newRevokePen);
		BigDecimal baseAmtInt=RadixUtils.getRadixAmt(BucketRadix.UNPAID_PRIN, info.getLoan(), clsTerm);
		BigDecimal sumBaseAmt=baseAmtInt.add(bnpPrin);
		BigDecimal  bnpBalNewAmt=this.acruSingleTerm(info, clsTerm, ACRU_INT_DELAY,sumBaseAmt,info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days);
		logger.debug("回溯到当天本金算出的剩余逾期利息为{}",bnpBalNewAmt);
		BigDecimal  findOverInt=bnpBalNewAmt.add(remainOverInt).add(intDeLay);
		logger.debug("当天本金算出的逾期利息与剩余逾期利息之和为{}",findOverInt);
		
		clsTerm.setDueBal(bnpPrin.add(bnpFee).add(bnpInt).add(clsTerm.getDueBal()).add(bnpTxnFee));
		clsTerm.setPaidPrin(clsTerm.getPaidPrin().subtract(bnpPrin));
		
		clsTerm.setCtdPrin(bnpPrin.add(clsTerm.getCtdPrin()));
		
		clsTerm.setPaidInt(clsTerm.getPaidInt().subtract(bnpInt).subtract(intDeLay));
		clsTerm.setCtdInt(bnpInt.add(clsTerm.getCtdInt()));
		clsTerm.setTotPen(clsTerm.getTotPen().subtract(revokePen));
		clsTerm.setAcruPen(newRevokePen);
		clsTerm.setPaidPen(clsTerm.getPaidPen().subtract(revokePen));
		clsTerm.setCtdLoanServFee(bnpFee.add(clsTerm.getCtdLoanServFee()));
		clsTerm.setCtdTxnFee(bnpTxnFee.add(clsTerm.getCtdTxnFee()));
		clsTerm.setPaidLoanServFee(clsTerm.getPaidLoanServFee().subtract(bnpFee));
		clsTerm.setPaidTxnFee(clsTerm.getPaidTxnFee().subtract(bnpTxnFee));
		
		//判断是否计逾期利息
		if(info.getProduct().isAcruDelayInt == Indicator.Y){
			clsTerm.setAcruIntDelay(bnpBalNewAmt);
		}
		 
		clsTerm.setPaidAmt(clsTerm.getPaidAmt().subtract(bnpPrin.add(bnpInt)
		.add(bnpFee).add(revokePen).add(intDeLay).add(bnpTxnFee)));
		return  clsTerm;
		}
    
    /**
     * 逾期统计
     *
     * @param info
     * @param prin
     * @param bnpPrin
     * @param bnpFee
     * @param bnpInt
     * @param txnIntDeLay
     * @return
     */
    public ClsLoan statLoan(ClsTerm term, ClsLoan loan, LoanInfo info, RepayItem repayItem,
                            BigDecimal bnpPrin, BigDecimal bnpFee, BigDecimal bnpInt, BigDecimal txnIntDeLay, BigDecimal revokePen,BigDecimal bnpTxnFee) {

        // 重置统计信息
        loan.setOverDueDate(null);
//        loan.setDpdDate(null);
        loan.setOverDueTerm(0);
        loan.setOverDuePrin(BigDecimal.ZERO);
        loan.setOverDueInt(BigDecimal.ZERO);
        loan.setOverDuePen(BigDecimal.ZERO);
        loan.setOverDueComp(BigDecimal.ZERO);
        loan.setOverDueMulctFee(BigDecimal.ZERO);
        loan.setOverDueLateFee(BigDecimal.ZERO);
        loan.setOverDueTxnFee(BigDecimal.ZERO);
        loan.setOverDueLoanServFee(BigDecimal.ZERO);
        loan.setOverDueTermServFee(BigDecimal.ZERO);
//        loan.setOverDueFlexServFee(BigDecimal.ZERO);
        loan.setOverDueFee(BigDecimal.ZERO);
        loan.setOverDueAmt(BigDecimal.ZERO);

//        if (loan.getCpdDate() == null) {
//            loan.setCpdDate(term.getPmtDueDate());
//        }
        
        loan.setOverDueDate(term.getPmtDueDate());
//        if (loan.getOverDueDate() == null) {
//            loan.setDpdDate(term.getPmtDueDate());
//        }

        loan.setOverDuePrin(loan.getOverDuePrin().add(term.getCtdPrin()).add(term.getPastPrin()));
        loan.setOverDueInt(loan.getOverDueInt().add(term.getCtdInt())
                .add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
                        term.getCtdIntDelay(), term.getAcruIntDelay())));
        loan.setOverDuePen(loan.getOverDuePen()
                .add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
                        term.getCtdPen(), term.getAcruPen()))
                .add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
                        term.getCtdPenPurpose(), term.getAcruPenPurpose())));
        loan.setOverDueComp(loan.getOverDueComp().add(Calculator.calcGraceAmt(info.isBatch(),
                term.getGraceDate(), info.getProcessDate(), term.getCtdComp(), term.getAcruComp())));
        loan.setOverDueMulctFee(loan.getOverDueMulctFee().add(term.getCtdMulctFee()));
        loan.setOverDueLateFee(loan.getOverDueLateFee().add(term.getCtdLateFee()));
        loan.setOverDueTxnFee(loan.getOverDueTxnFee().add(term.getCtdTxnFee()));
        loan.setOverDueLoanServFee(loan.getOverDueLoanServFee().add(term.getCtdLoanServFee()));
        loan.setOverDueTermServFee(loan.getOverDueTermServFee().add(term.getCtdTermServFee()));
//        loan.setOverDueFlexServFee(loan.getOverDueFlexServFee().add(term.getCtdFlexServFee()));
        loan.setOverDueFee(loan.getOverDueFee().add(term.getCtdTermFee()));


        loan.setCtdPaidAmt(loan.getCtdPaidAmt().subtract(bnpPrin.add(bnpFee).add(bnpInt).add(txnIntDeLay).add(revokePen).add(repayItem.getRemainAmt()).add(bnpTxnFee)));
        loan.setPaidPrin(loan.getPaidPrin().subtract(bnpPrin));
        loan.setPaidInt(loan.getPaidInt().subtract(bnpInt).subtract(txnIntDeLay));
        loan.setPaidPen(loan.getPaidPen().subtract(revokePen));
        BigDecimal sumAmt=bnpPrin.add(bnpInt).add(revokePen).add(bnpFee).add(txnIntDeLay).add(bnpTxnFee);
        loan.setPaidAmt(loan.getPaidAmt().subtract(sumAmt));
        loan.setTotPen(loan.getTotPen().subtract(revokePen));
        loan.setTotInt(loan.getTotInt().subtract(bnpInt.add(txnIntDeLay)));
        
        loan.setPaidTxnFee(loan.getPaidTxnFee().subtract(bnpTxnFee));
        loan.setTotTxnFee(loan.getTotTxnFee().subtract(bnpTxnFee));
        
        //结清日期清空
        loan.setPaidOutDate(null);
        
        //注掉 --待结转本金不变
        //loan.setXfrOutPrin(loan.getLoanPrin().subtract(term.getCtdPrin()));

        // 逾期时
        if (loan.getOverDueDate() != null) {
            Integer overDueDays = DateUtils.getOverDueDays(loan.getOverDueDate(), info.getProcessDate(), info.isBatch());
//            Integer cpdDays = KC.date.daysBetween(loan.getCpdDate(), info.getProcessDate());
//            Integer dpdDays = KC.date.daysBetween(loan.getDpdDate(), info.getProcessDate());
//            if (info.isBatch()) {
//                cpdDays = cpdDays + 1;
//                dpdDays = dpdDays + 1;
//            }
//            if (loan.getCpdMaxDays() < cpdDays) {
//                loan.setCpdMaxDays(cpdDays);
//            }
//            if (loan.getDpdMaxDays() < dpdDays) {
//                loan.setDpdMaxDays(dpdDays);
//            }

            // 罚息利率升档
            switch (info.getProduct().penaltyUpType) {
                case N:
                    break;
                case O:
                    updatePenUpDate(loan, overDueDays, info.getProduct().penaltyUpVal, info.getProcessDate());
                    break;
                case C:
//                    updatePenUpDate(loan, cpdDays, info.getProduct().penaltyUpVal, info.getProcessDate());
                    break;
                case D:
//                    updatePenUpDate(loan, dpdDays, info.getProduct().penaltyUpVal, info.getProcessDate());
                    break;
                default:
                    RespCode.E_003.exception("罚息利率升档类型异常[" + info.getProduct().penaltyUpType + "]");
            }
            
            //逾期期数加1
            loan.setOverDueTerm(loan.getOverDueTerm()+1);
            loan.setOverDueAmt(loan.getOverDuePrin().add(loan.getOverDueInt()).add(loan.getOverDuePen())
                    .add(loan.getOverDueComp()).add(loan.getOverDueMulctFee()).add(loan.getOverDueLateFee())
                    .add(loan.getOverDueTxnFee()).add(loan.getOverDueLoanServFee()).add(loan.getOverDueTermServFee())
//                    .add(loan.getOverDueFlexServFee())
                    .add(loan.getOverDueFee()));

            // 更新约扣日
            loan.setDdDate(dateEvaluator.getDdDate(loan.getPmtDueDate(), info.getProduct()));
            // 更新宽限日
            loan.setGraceDate(dateEvaluator.getGraceDate(loan.getOverDueDate(), info.getProduct()));
        }
        // 还清时
        else {
            // 重置cpdDate
//            loan.setCpdDate(null);
            loan.setPenUpDate(null);

            // 更新约扣日
            loan.setLastDdDate(loan.getDdDate());
            loan.setDdDate(dateEvaluator.getDdDate(loan.getPmtDueDate(), info.getProduct()));
            // 更新宽限日
            loan.setGraceDate(dateEvaluator.getGraceDate(loan.getPmtDueDate(), info.getProduct()));

        }
        return loan;
    }
}
