package cn.sunline.cls.own.batch.ddbx.s3000.claim;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayPlanDdbx;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayPlanDdbx;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import cn.sunline.cls.param.enums.OverDueStage;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;

/**
 * 理赔还款计划
 * 
 * @author huyc
 *
 */
public class PClaimLoan implements ItemProcessor<LineItem<ClaimItem>, ClsLoan> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private BatchStatusFacility batchStatusFacility;
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsLoan rClsLoan;
	@Autowired
	private RClsTerm rClsTerm;
	@Autowired
	private LedgerCommonUtil standingBookCom;
	@Autowired
	private JointLoanService jointLoanService;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private RClsRepayPlanDdbx rClsRepayPlanDdbx;
	@Autowired
	private SystemStatusService systemStatusService;

	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	@Override
	public ClsLoan process(LineItem<ClaimItem> item) throws Exception {
		try {
			
			//先生成流水号
			String loanAdjustId=UUID.randomUUID().toString();
			List<Integer> termNos = Lists.newArrayList();
			Date batchDate = batchStatusFacility.getSystemStatus().getBatchDate();
			ClaimItem claimItem = item.getLineObject();
			if(null!=claimItem){
				ClsLoan clsLoan = claimItem.getClsLoan();
				Boolean isUpdate = false;//判断是否去更新loan标识
				List<ClsRepayPlanDdbx> clsRepayPlanDdbxList =claimItem.getClsRepayPlanDdbxList();
				List<ClsTerm> termList=claimItem.getTermList();
				List<ClsTerm> terms = new ArrayList<>();
				Map<Integer, ClsTerm> preTermMap=claimItem.getPreTermMap();
				Map<Integer, ClsTerm> termMap=claimItem.getTermMap();
				logger.info("---------理赔还款计划执行---------批量日期为:{},借据号为:{}", batchDate,clsLoan.getBillNo());
				int maxClaimNo=0;//定义大地保险送过来的最大理赔文还款计划期数
				//获取理赔日期
				Date claimDate = null;
				List<ClsRepayPlanDdbx> newRepayPlanDdbxList = new ArrayList<ClsRepayPlanDdbx>();
				HashSet<String> set = new HashSet<String>();
				//更新term
				for(ClsRepayPlanDdbx planDdbx:clsRepayPlanDdbxList){
					
					//只需要理赔的数据
					if(!planDdbx.getIsClaim().contentEquals("1")) {
						continue;
					}
					
					//billno和termno作为key 每次只需要最新的一条数据，老数据把RetryFlag置为空，第二天删除
					if(!set.add(planDdbx.getOrderId()+planDdbx.getStage())) {
						planDdbx.setRetryFlag("");
						newRepayPlanDdbxList.add(planDdbx);
						continue;
					}
					
					if(maxClaimNo<planDdbx.getStage()) {
						maxClaimNo=planDdbx.getStage();
					}
					if(null!=planDdbx.getClaimDate()){
						if(claimDate==null){
							claimDate=planDdbx.getClaimDate();
						}else if(claimDate.compareTo(planDdbx.getClaimDate())<0){
							claimDate=planDdbx.getClaimDate();
						}
					}
					
					//查询clsterm
					ClsTerm clsTerm = termMap.get(planDdbx.getStage());
					if(clsTerm.getTermStatus().equals(TermStatus.A)||clsTerm.getTermStatus().equals(TermStatus.S)){
						continue;
					} 
					
					if("Y".equals(clsTerm.getPayFlag())){
						planDdbx.setRetryFlag("Y");
						newRepayPlanDdbxList.add(planDdbx);
						continue;
					}

					// 系统和已还金额不一致,则把不处理,RetryFlag置为空，第二天删除
					if (comparePaidAmt(planDdbx, clsTerm)) {
						planDdbx.setUpdatedBy("paid_inconsistent");
					}

					clsTerm=this.updateTerm(planDdbx, clsTerm);
					rClsTerm.save(clsTerm);
					planDdbx.setRetryFlag("");
					newRepayPlanDdbxList.add(planDdbx);
					terms.add(clsTerm);
					//调台账处理
					standingBookCom.generateTermLog(preTermMap.get(planDdbx.getStage()), clsTerm, AdjustType.ADJUST, loanAdjustId, null,loanAdjustId);
					termNos.add(clsTerm.getTermNo());
					
					isUpdate = true;
				}
				rClsRepayPlanDdbx.saveAll(newRepayPlanDdbxList);
				if(isUpdate) {
				//获取term表总期次
				int allTerms = termList.size();
				//获取文件传过来的总期数
				if(allTerms>maxClaimNo) {
					int cz = allTerms - maxClaimNo;
					for(int i=0;i<cz;i++) {
						int termNo = maxClaimNo+i+1;
						//查询clsterm
						ClsTerm clsTerm = termMap.get(termNo);
						clsTerm = this.updateTermZore(clsTerm);
						rClsTerm.save(clsTerm);
						terms.add(clsTerm);
						//调台账处理
						standingBookCom.generateTermLog(preTermMap.get(termNo), clsTerm, AdjustType.ADJUST, loanAdjustId, null,loanAdjustId);
						termNos.add(clsTerm.getTermNo());
						
					}
				}
				
					//更新借据状态为理赔
					loanManager.updateLoanStatusHst(clsLoan);
//				clsLoan.setLoanStatus(LoanStatus.S);
					clsLoan.setClaimDate(claimDate);
					//更新loan上的金额
					clsLoan=this.updateLoan(terms, clsLoan);
					rClsLoan.save(clsLoan);
					
					//因为发生了理赔需要调台账 调账交易
					standingBookCom.generateLoanLog(claimItem.getPreClsLoan(), clsLoan, null, AdjustType.ADJUST, loanAdjustId,null,loanAdjustId,null,termNos);
					// 联合贷拆分子借据
					jointLoanService.generateJointLoanSubLoan(loanAdjustId, clsLoan);
				}
				
			}
			
		} catch (Exception e) {
			logger.error("理赔还款计划处理异常", e);
			RespCode.E_999.exception("---------理赔还款计划处理异常---------");
		}
		p6000EntityUtil.reconFileFlushEntity();
		return null;
	}

	/**
	 * 比较资方已还金额和系统已还金额是否一致
	 *
	 * @param repayPlanDdbx
	 * @param clsTerm
	 * @return
	 */
	private boolean comparePaidAmt(ClsRepayPlanDdbx repayPlanDdbx, ClsTerm clsTerm) {
		BigDecimal paidAmt = clsTerm.getPaidPrin().add(clsTerm.getPaidInt()).add(clsTerm.getPaidPen()).add(clsTerm.getPaidComp()).add(clsTerm.getPaidGuaranteeFee()).add(clsTerm.getPaidLateFee());
		BigDecimal paidAmtFromDd = repayPlanDdbx.getSchdPrincipal().add(repayPlanDdbx.getSchdInterest()).add(repayPlanDdbx.getSchdFee()).add(repayPlanDdbx.getSchdCompoundInterest()).add(repayPlanDdbx.getSchdWarrantyFee()).add(repayPlanDdbx.getSchdLateFee())
				.subtract(repayPlanDdbx.getUnpaidPrincipal()).subtract(repayPlanDdbx.getUnpaidFee()).subtract(repayPlanDdbx.getUnpaidInterest()).subtract(repayPlanDdbx.getUnpaidCompoundInterest()).subtract(repayPlanDdbx.getUnpaidWarrantyFee()).subtract(repayPlanDdbx.getUnpaidLateFee());
		boolean isConsistent = paidAmt.compareTo(paidAmtFromDd) != 0;
		if (isConsistent) {
			logger.info("PClaimLoan term {} paid inconsistent skip by paidAmt {} and paidAmtFromDd {}", clsTerm.getTermId(), paidAmt, paidAmtFromDd);
		}
		return isConsistent;
	}
	
	//term表缩期
	private ClsTerm updateTermZore(ClsTerm  clsTerm) {
		clsTerm.setTermStatus(TermStatus.S);
		clsTerm.setAdjAmt(clsTerm.getSchdTotalAmt());
		clsTerm.setAdjPrin(clsTerm.getSchdTotalPrin());
		clsTerm.setAdjInt(clsTerm.getSchdTotalInt());
		clsTerm.setAdjLateFee(clsTerm.getSchdTotalLateFee());
		clsTerm.setAdjGuarFee(clsTerm.getSchdTotalGuarFee());
		clsTerm.setAdjComp(clsTerm.getSchdTotalComp());
		clsTerm.setAdjPen(clsTerm.getSchdTotalPen());
		clsTerm.setAdjPreFee(clsTerm.getSchdTotalPreFee());
		clsTerm.setSchdTotalPrin(BigDecimal.ZERO);
		clsTerm.setSchdTotalInt(BigDecimal.ZERO);
		clsTerm.setSchdTotalPen(BigDecimal.ZERO);
		clsTerm.setSchdTotalComp(BigDecimal.ZERO);
		clsTerm.setSchdTotalGuarFee(BigDecimal.ZERO);
		clsTerm.setSchdTotalLateFee(BigDecimal.ZERO);
		clsTerm.setSchdTotalAmt(BigDecimal.ZERO);
		clsTerm.setUnpaidPrin(BigDecimal.ZERO);
		clsTerm.setUnpaidInt(BigDecimal.ZERO);
		clsTerm.setUnpaidPen(BigDecimal.ZERO);
		clsTerm.setUnpaidComp(BigDecimal.ZERO);
		clsTerm.setUnpaidGuarFee(BigDecimal.ZERO);
		clsTerm.setUnpaidLateFee(BigDecimal.ZERO);
		clsTerm.setUnpaidAmt(BigDecimal.ZERO);
		clsTerm.setDueBal(BigDecimal.ZERO);
		clsTerm.setPaidPrin(BigDecimal.ZERO);
		clsTerm.setPaidInt(BigDecimal.ZERO);
		clsTerm.setPaidPen(BigDecimal.ZERO);
		clsTerm.setPaidComp(BigDecimal.ZERO);
		clsTerm.setPaidGuaranteeFee(BigDecimal.ZERO);
		clsTerm.setPaidLateFee(BigDecimal.ZERO);
		clsTerm.setPaidAmt(BigDecimal.ZERO);
		clsTerm.setSchdAmt(BigDecimal.ZERO);
		clsTerm.setSchdGuaranteeFee(BigDecimal.ZERO);
		clsTerm.setSchdInt(BigDecimal.ZERO);
		clsTerm.setSchdPrin(BigDecimal.ZERO);
		clsTerm.setCtdPrin(BigDecimal.ZERO);
		clsTerm.setPastPrin(BigDecimal.ZERO);
		clsTerm.setCtdInt(BigDecimal.ZERO);
		clsTerm.setAcruInt(BigDecimal.ZERO);
		clsTerm.setCtdIntDelay(BigDecimal.ZERO);
		clsTerm.setAcruIntDelay(BigDecimal.ZERO);
		clsTerm.setCtdPen(BigDecimal.ZERO);
		clsTerm.setAcruPen(BigDecimal.ZERO);
		clsTerm.setCtdPenPurpose(BigDecimal.ZERO);
		clsTerm.setAcruPenPurpose(BigDecimal.ZERO);
		clsTerm.setCtdComp(BigDecimal.ZERO);
		clsTerm.setAcruComp(BigDecimal.ZERO);
		clsTerm.setCtdMulctFee(BigDecimal.ZERO);
		clsTerm.setCtdLoanServFee(BigDecimal.ZERO);
		clsTerm.setCtdTermServFee(BigDecimal.ZERO);
		clsTerm.setCtdGuaranteeFee(BigDecimal.ZERO);
		clsTerm.setCtdTxnFee(BigDecimal.ZERO);
		clsTerm.setCtdLateFee(BigDecimal.ZERO);
		clsTerm.setCtdTermFee(BigDecimal.ZERO);
		clsTerm.setAcctingInt(BigDecimal.ZERO);
		clsTerm.setAcctingPen(BigDecimal.ZERO);// 20191008新增计提罚息字段	

		clsTerm.setPaidOutDate(systemStatusService.getSystemStatus().getBizDate());
		clsTerm.setPaidOutTime(systemStatusService.getSystemStatus().getBizDateTime());
		// 设置当前逾期阶段为M0
		clsTerm.setOverDueStage(OverDueStage.M0.name());
		return clsTerm;
	}
	
	//根据大地保险还款计划文件更新clsterm
	private ClsTerm updateTerm(ClsRepayPlanDdbx repayPlanDdbx,ClsTerm clsTerm){
		// 如果理赔并且期供状态为已还款，更改状态为已代偿
//		if ("1".equals(repayPlanDdbx.getIsClaim())) {
//			// 已代偿
//			clsTerm.setTermStatus(TermStatus.C);
//		} else {
			// 分期状态
//			if (StringUtils.isNotBlank(repayPlanDdbx.getStatus())) {
//				if ("LENDING".equals(repayPlanDdbx.getStatus())) {
//					// 未到期
//					clsTerm.setTermStatus(TermStatus.U);
//				}
//				if ("PAY_OFF".equals(repayPlanDdbx.getStatus())) {
//					// 已还款
//					clsTerm.setTermStatus(TermStatus.S);
//				}
//				if ("OVERDUE".equals(repayPlanDdbx.getStatus())) {
//					// 已逾期
//					clsTerm.setTermStatus(TermStatus.O);
//				}
//			}
//		}
		// 还款日
		if (null != repayPlanDdbx.getRepayDate()) {
			clsTerm.setPmtDueDate(repayPlanDdbx.getRepayDate());
		}
//		// 实际还款日
//		if (null != repayPlanDdbx.getRealRrepayDate()) {
//			clsTerm.setPaidOutDate(repayPlanDdbx.getRealRrepayDate());
//		}
		// 应还本金
		if (null != repayPlanDdbx.getSchdPrincipal()) {
			clsTerm.setAdjPrin(clsTerm.getAdjPrin().subtract(repayPlanDdbx.getSchdPrincipal().subtract(clsTerm.getSchdTotalPrin())));
			clsTerm.setAdjAmt(clsTerm.getAdjAmt().subtract(repayPlanDdbx.getSchdPrincipal().subtract(clsTerm.getSchdTotalPrin())));
			clsTerm.setSchdTotalPrin(repayPlanDdbx.getSchdPrincipal());
			clsTerm.setSchdPrin(repayPlanDdbx.getSchdPrincipal());
		}
		// 应还利息
		if (null != repayPlanDdbx.getSchdFee()) {
			clsTerm.setAdjInt(clsTerm.getAdjInt().subtract(repayPlanDdbx.getSchdFee().subtract(clsTerm.getSchdTotalInt())));
			clsTerm.setAdjAmt(clsTerm.getAdjAmt().subtract(repayPlanDdbx.getSchdFee().subtract(clsTerm.getSchdTotalInt())));
			clsTerm.setSchdTotalInt(repayPlanDdbx.getSchdFee());
			clsTerm.setSchdInt(repayPlanDdbx.getSchdFee());
		}
		// 应还罚息
		if (null != repayPlanDdbx.getSchdInterest()) {
			clsTerm.setAdjPen(clsTerm.getAdjPen().subtract(repayPlanDdbx.getSchdInterest().subtract(clsTerm.getSchdTotalPen())));
			clsTerm.setAdjAmt(clsTerm.getAdjAmt().subtract(repayPlanDdbx.getSchdInterest().subtract(clsTerm.getSchdTotalPen())));
			clsTerm.setSchdTotalPen(repayPlanDdbx.getSchdInterest());
		}
		// 应还复利
		if (null != repayPlanDdbx.getSchdCompoundInterest()) {
			clsTerm.setAdjComp(clsTerm.getAdjComp().subtract(repayPlanDdbx.getSchdCompoundInterest().subtract(clsTerm.getSchdTotalComp())));
			clsTerm.setAdjAmt(clsTerm.getAdjAmt().subtract(repayPlanDdbx.getSchdCompoundInterest().subtract(clsTerm.getSchdTotalComp())));
			clsTerm.setSchdTotalComp(repayPlanDdbx.getSchdCompoundInterest());
		}
		// 应还担保费
		if (null != repayPlanDdbx.getSchdWarrantyFee()) {
			clsTerm.setAdjGuarFee(clsTerm.getAdjGuarFee().subtract(repayPlanDdbx.getSchdWarrantyFee().subtract(clsTerm.getSchdTotalGuarFee())));
			clsTerm.setAdjAmt(clsTerm.getAdjAmt().subtract(repayPlanDdbx.getSchdWarrantyFee().subtract(clsTerm.getSchdTotalGuarFee())));
			clsTerm.setSchdTotalGuarFee(repayPlanDdbx.getSchdWarrantyFee());
			clsTerm.setSchdGuaranteeFee(repayPlanDdbx.getSchdWarrantyFee());
		}
		// 应还滞纳金
		if (null != repayPlanDdbx.getSchdLateFee()) {
			clsTerm.setAdjLateFee(clsTerm.getAdjLateFee().subtract(repayPlanDdbx.getSchdLateFee().subtract(clsTerm.getSchdTotalLateFee())));
			clsTerm.setAdjAmt(clsTerm.getAdjAmt().subtract(repayPlanDdbx.getSchdLateFee().subtract(clsTerm.getSchdTotalLateFee())));
			clsTerm.setSchdTotalLateFee(repayPlanDdbx.getSchdLateFee());
		}
		// 未还本金
		if (null != repayPlanDdbx.getUnpaidPrincipal()) {
			clsTerm.setUnpaidPrin(repayPlanDdbx.getUnpaidPrincipal());
		}
		// 未还利息
		if (null != repayPlanDdbx.getUnpaidFee()) {
			clsTerm.setUnpaidInt(repayPlanDdbx.getUnpaidFee());
		}
		// 未还罚息
		if (null != repayPlanDdbx.getUnpaidInterest()) {
			clsTerm.setUnpaidPen(repayPlanDdbx.getUnpaidInterest());
		}
		// 未还复利
		if (null != repayPlanDdbx.getUnpaidCompoundInterest()) {
			clsTerm.setUnpaidComp(repayPlanDdbx.getUnpaidCompoundInterest());
		}
		// 未还担保费
		if (null != repayPlanDdbx.getUnpaidWarrantyFee()) {
			clsTerm.setUnpaidGuarFee(repayPlanDdbx.getUnpaidWarrantyFee());
		}
		// 未还滞纳金
		if (null != repayPlanDdbx.getUnpaidLateFee()) {
			clsTerm.setUnpaidLateFee(repayPlanDdbx.getUnpaidLateFee());
		}
		
		// 已还本金
		clsTerm.setPaidPrin(clsTerm.getSchdTotalPrin().subtract(clsTerm.getUnpaidPrin()));
		// 已还利息
		clsTerm.setPaidInt(clsTerm.getSchdTotalInt().subtract(clsTerm.getUnpaidInt()));
		// 已还罚息
		clsTerm.setPaidPen(clsTerm.getSchdTotalPen().subtract(clsTerm.getUnpaidPen()));
		// 已还复利
		clsTerm.setPaidComp(clsTerm.getSchdTotalComp().subtract(clsTerm.getUnpaidComp()));
		// 已还担保费
		clsTerm.setPaidGuaranteeFee(clsTerm.getSchdTotalGuarFee().subtract(clsTerm.getUnpaidGuarFee()));
		// 已还滞纳金
		clsTerm.setPaidLateFee(clsTerm.getSchdTotalLateFee().subtract(clsTerm.getUnpaidLateFee()));
		if(clsTerm.getTermStatus()!=TermStatus.O){
			clsTerm.setSchdAmt(clsTerm.getSchdGuaranteeFee().add(clsTerm.getSchdInt()).add(clsTerm.getSchdPrin()));
		}
		//汇总所有的应还
		clsTerm.setSchdTotalAmt(clsTerm.getSchdTotalPrin().add(clsTerm.getSchdTotalInt()).add(clsTerm.getSchdTotalPen()).add(clsTerm.getSchdTotalComp()).add(clsTerm.getSchdTotalGuarFee()).add(clsTerm.getSchdTotalLateFee()));
		//汇总所有的未还
		clsTerm.setUnpaidAmt(clsTerm.getUnpaidPrin().add(clsTerm.getUnpaidInt()).add(clsTerm.getUnpaidPen()).add(clsTerm.getUnpaidComp()).add(clsTerm.getUnpaidGuarFee()).add(clsTerm.getUnpaidLateFee()));
		//汇总所有的已还
		clsTerm.setPaidAmt(clsTerm.getPaidPrin().add(clsTerm.getPaidInt()).add(clsTerm.getPaidPen()).add(clsTerm.getPaidComp()).add(clsTerm.getPaidGuaranteeFee()).add(clsTerm.getPaidLateFee()));
		//term的余额等于所有未还成分的汇总
		clsTerm.setCtdPrin(clsTerm.getUnpaidPrin());
    	clsTerm.setCtdInt(clsTerm.getUnpaidInt());
    	clsTerm.setCtdPen(clsTerm.getUnpaidPen());
    	clsTerm.setCompAmt(clsTerm.getUnpaidComp());
    	clsTerm.setCtdLateFee(clsTerm.getUnpaidLateFee());
    	clsTerm.setCtdGuaranteeFee(clsTerm.getUnpaidGuarFee());
    	clsTerm.setDueBal(clsTerm.getUnpaidPrin().add(clsTerm.getUnpaidInt()).add(clsTerm.getUnpaidPen())
    			.add(clsTerm.getUnpaidComp()).add(clsTerm.getUnpaidLateFee()).add(clsTerm.getUnpaidGuarFee()));
		clsTerm.setAcruPen(BigDecimal.ZERO);
		return clsTerm;
		
	}
	
	private ClsLoan updateLoan(List<ClsTerm> termList,ClsLoan loan){
		BigDecimal schdTotalAmt=BigDecimal.ZERO;
		BigDecimal schdTotalComp=BigDecimal.ZERO;
		BigDecimal schdTotalGuaranteeFee=BigDecimal.ZERO;
		BigDecimal schdTotalInt=BigDecimal.ZERO;
		BigDecimal schdTotalLateFee=BigDecimal.ZERO;
		BigDecimal schdTotalPen=BigDecimal.ZERO;
		BigDecimal schdTotalPrin=BigDecimal.ZERO;
		
		
		BigDecimal paidAmt=BigDecimal.ZERO;
		BigDecimal paidComp=BigDecimal.ZERO;
		BigDecimal paidGuaranteeFee=BigDecimal.ZERO;
		BigDecimal paidInt=BigDecimal.ZERO;
		BigDecimal paidLateFee=BigDecimal.ZERO;
		BigDecimal paidPen=BigDecimal.ZERO;
		BigDecimal paidPrin=BigDecimal.ZERO;
		
		BigDecimal unPaidAmt=BigDecimal.ZERO;
		BigDecimal unPaidComp=BigDecimal.ZERO;
		BigDecimal unPaidGuaranteeFee=BigDecimal.ZERO;
		BigDecimal unPaidInt=BigDecimal.ZERO;
		BigDecimal unPaidLateFee=BigDecimal.ZERO;
		BigDecimal unPaidPen=BigDecimal.ZERO;
		BigDecimal unPaidPrin=BigDecimal.ZERO;
		
		BigDecimal overDueAmt=BigDecimal.ZERO;
		BigDecimal overDuePrin=BigDecimal.ZERO;
		BigDecimal overDueInt=BigDecimal.ZERO;
		BigDecimal overDuePen=BigDecimal.ZERO;
		BigDecimal overDueComp=BigDecimal.ZERO;
		BigDecimal overDueLateFee=BigDecimal.ZERO;
		BigDecimal overDueGuaranteeFee=BigDecimal.ZERO;
		
		
		
		for(ClsTerm term:termList){
			schdTotalPrin=schdTotalPrin.add(term.getSchdTotalPrin());
			schdTotalInt=schdTotalInt.add(term.getSchdTotalInt());
			schdTotalGuaranteeFee=schdTotalGuaranteeFee.add(term.getSchdTotalGuarFee());
			schdTotalPen=schdTotalPen.add(term.getSchdTotalPen());
			schdTotalLateFee=schdTotalLateFee.add(term.getSchdTotalLateFee());
			schdTotalComp=schdTotalComp.add(term.getSchdTotalComp());
			
			unPaidPrin=unPaidPrin.add(term.getUnpaidPrin());
			unPaidInt=unPaidInt.add(term.getUnpaidInt());
			unPaidGuaranteeFee=unPaidGuaranteeFee.add(term.getUnpaidGuarFee());
			unPaidPen=unPaidPen.add(term.getUnpaidPen());
			unPaidLateFee=unPaidLateFee.add(term.getUnpaidLateFee());
			unPaidComp=unPaidComp.add(term.getUnpaidComp());
			
			if(term.getTermStatus().isOverDue()){
				overDuePrin=overDuePrin.add(term.getUnpaidPrin());
				overDueInt=overDueInt.add(term.getUnpaidInt());
				overDuePen=overDuePen.add(term.getUnpaidPen());
				overDueComp=overDueComp.add(term.getUnpaidComp());
				overDueLateFee=overDueLateFee.add(term.getUnpaidLateFee());
				overDueGuaranteeFee=overDueGuaranteeFee.add(term.getUnpaidGuarFee());
			}
			paidPrin=paidPrin.add(term.getPaidPrin());
			paidInt=paidInt.add(term.getPaidInt());
			paidGuaranteeFee=paidGuaranteeFee.add(term.getPaidGuaranteeFee());
			paidPen=paidPen.add(term.getPaidPen());
			paidLateFee=paidLateFee.add(term.getPaidLateFee());
			paidComp=paidComp.add(term.getPaidComp());
		}
		schdTotalAmt=schdTotalPrin.add(schdTotalInt).add(schdTotalGuaranteeFee).add(schdTotalPen).add(schdTotalLateFee).add(schdTotalComp);
		paidAmt=paidPrin.add(paidInt).add(paidGuaranteeFee).add(paidPen).add(paidLateFee).add(paidComp);
		unPaidAmt=unPaidPrin.add(unPaidInt).add(unPaidGuaranteeFee).add(unPaidPen).add(unPaidLateFee).add(unPaidComp);
		overDueAmt=overDuePrin.add(overDueInt).add(overDuePen).add(overDueComp).add(overDueLateFee).add(overDueGuaranteeFee);
		loan.setPaidAmt(paidAmt);
		loan.setPaidComp(paidComp);
		loan.setPaidGuaranteeFee(paidGuaranteeFee);
		loan.setPaidInt(paidInt);
		loan.setPaidLateFee(paidLateFee);
		loan.setPaidPen(paidPen);
		loan.setPaidPrin(paidPrin);
		
		loan.setOverDuePrin(overDuePrin);
		loan.setOverDueInt(overDueInt);
		loan.setOverDuePen(overDuePen);
		loan.setOverDueComp(overDueComp);
		loan.setOverDueLateFee(overDueLateFee);
		loan.setOverDueGuaranteeFee(overDueGuaranteeFee);
		loan.setOverDueAmt(overDueAmt);
		
		loan.setSchdTotalAmt(schdTotalAmt);
		loan.setUnpaidAmt(unPaidAmt);
		
		return loan;
		
	}
}
