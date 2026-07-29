package cn.sunline.cls.own.batch.ddbx.s3000.noClaim;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.message.CutMessageItem;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayPlanDdbx;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayPlanDdbx;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 正常还款计划更新loan表
 * 
 * @author gaomeiling
 *
 */
public class PNoClaimLoan implements ItemProcessor<LineItem<NoClaimItem>, ClsLoan> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsLoan rClsLoan;
	@Autowired
	private RClsTerm rClsTerm;
	@Autowired
	private RClsRepayPlanDdbx rClsRepayPlanDdbx;
	@Autowired
	private LedgerCommonUtil standingBookCom;
	@Autowired
	private JointLoanService jointLoanService;
	@Autowired
	private MessageCommonUtil messageCommonUtil;
	@Autowired
	private BatchStatusFacility  batchStatusFacility;

	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	@Override
	public ClsLoan process(LineItem<NoClaimItem> item) throws Exception {
		try {
			String loanAdjustId=UUID.randomUUID().toString();
			List<Integer> termNos = Lists.newArrayList();
			boolean ledgerFlag=false;
			Date batchDate = batchStatusFacility.getSystemStatus().getBatchDate();
			NoClaimItem noClaimItem = item.getLineObject();
			if(null!=noClaimItem){
				ClsLoan clsLoan = noClaimItem.getClsLoan();
				List<ClsTerm> termList = noClaimItem.getClsTermList();
				Map<Integer, ClsTerm> preTermMap=noClaimItem.getPreTermMap();
				Map<Integer, ClsTerm> termMap=noClaimItem.getTermMap();
				List<ClsRepayPlanDdbx> clsRepayPlanDdbxList =noClaimItem.getClsRepayPlanDdbxList();
				logger.info("---------非理赔还款计划执行---------批量日期为:{},借据号为:{}", batchDate,clsLoan.getBillNo());
				
				List<ClsRepayPlanDdbx> newRepayPlanDdbxList = new ArrayList<ClsRepayPlanDdbx>();
				HashSet<String> set = new HashSet<String>();
				//更新clsterm
				for(ClsRepayPlanDdbx planDdbx:clsRepayPlanDdbxList){
					
					//只需要非理赔的数据
					if(planDdbx.getIsClaim().contentEquals("1")) {
						continue;
					}
					if("PAY_OFF".equals(planDdbx.getStatus())) {
						continue;
					}
					
					//billno和termno作为key 每次只需要最新的一条数据，老数据把RetryFlag置为空，第二天删除
					if(!set.add(planDdbx.getOrderId()+planDdbx.getStage())) {
						planDdbx.setRetryFlag("");
						newRepayPlanDdbxList.add(planDdbx);
						continue;
					}
					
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
						planDdbx.setRetryFlag("");
						planDdbx.setUpdatedBy("paid_inconsistent_skip");
						newRepayPlanDdbxList.add(planDdbx);
						continue;
					}
					
					clsTerm=this.updateTerm(planDdbx, clsTerm);
					rClsTerm.save(clsTerm);
					planDdbx.setRetryFlag("");
					newRepayPlanDdbxList.add(planDdbx);
					//如果逾期了就要调台账出息出费
					if(clsTerm.getTermStatus().isOverDue()){
						
						//先判断是否出息出费
						if(preTermMap.get(planDdbx.getStage()).getSchdTotalInt().compareTo(clsTerm.getSchdTotalInt())!=0
								||(preTermMap.get(planDdbx.getStage()).getSchdTotalPen().compareTo(clsTerm.getSchdTotalPen())!=0)){
							ledgerFlag=true;
							// 20201105 修改出息出费事件为调账事件
							standingBookCom.generateTermLog(preTermMap.get(planDdbx.getStage()), clsTerm, AdjustType.ADJUST, loanAdjustId,null,loanAdjustId);
							termNos.add(clsTerm.getTermNo());

							//发送loan.exchange.stagePlanCutDay消息  只有出息出费才发送
							CutMessageItem messageItem = new CutMessageItem();
							messageItem.setUid(clsLoan.getUid());
							messageItem.setBank(clsLoan.getBank());
							messageItem.setStageOrderNo(clsLoan.getBillNo());
							messageItem.setStagePlanNo(clsTerm.getTermId());
							messageCommonUtil.generateMessageRec(clsLoan.getUid(),JSONObject.toJSONString(messageItem), MessageExcnangeConstant.LOAN_EXCHANGE_STAGEPLANCUTDAY, null);
						}
						
						
						//发送dataanalysis.exchange.planExceed消息  宽限日内也发送
						CutMessageItem cutMessageItem = new CutMessageItem();
						//用户UID
						cutMessageItem.setUid(clsLoan.getUid());
						//订单号
						cutMessageItem.setOrderNo(clsLoan.getBillNo());
						//资方
						cutMessageItem.setBank(clsLoan.getBank());
						//资方资产编号
						cutMessageItem.setAssetId(clsLoan.getAssetId());
						String calculationMethod="";
						if(RepayMethod.AI.equals(clsLoan.getRepayMethod())){
							calculationMethod="EQUAL_PRINCIPAL_AND_FEE";
						}
						if(RepayMethod.OT.equals(clsLoan.getRepayMethod())){
							calculationMethod="EQUAL_PRINCIPAL_AND_FEE_BY_DAY";
						}
						//TODO 算息方式
						cutMessageItem.setCalculationMethod(calculationMethod);
						// TODO 年化费率
						cutMessageItem.setAnnualFeeRate(clsLoan.getIntRate().multiply(new BigDecimal(100)));
						//分期
						cutMessageItem.setStage(String.valueOf(clsTerm.getTermNo()));
						//分期编号
						cutMessageItem.setStagePlanNo(clsTerm.getTermId());
						//应还款日
						cutMessageItem.setRepaymentDate(clsTerm.getPmtDueDate());
						//本金
						cutMessageItem.setPrincipal(clsTerm.getSchdTotalPrin());
						//利息
						cutMessageItem.setFee(clsTerm.getSchdTotalInt());
						// 逾期天数
						cutMessageItem.setExceedDays(KC.date.daysBetween(clsTerm.getPmtDueDate(), batchStatusFacility.getSystemStatus().getBizDate()));
						//逾期本金
						cutMessageItem.setExceedPrincipal(clsTerm.getUnpaidPrin());
						//逾期利息
						cutMessageItem.setExceedFee(clsTerm.getUnpaidInt());
						//滞纳金
						cutMessageItem.setLateFee(clsTerm.getUnpaidLateFee());
						//罚息
						cutMessageItem.setInterest(clsTerm.getUnpaidPen());
						//剩余本金
						cutMessageItem.setLeftPrincipal(clsTerm.getUnpaidPrin());
						//剩余利息
						cutMessageItem.setLeftFee(clsTerm.getUnpaidInt());
						//账户类型
						cutMessageItem.setBusinessType(clsLoan.getBusinessType());
						messageCommonUtil.generateMessageRec(clsLoan.getUid(),JSONObject.toJSONString(cutMessageItem), "dataanalysis.exchange.planExceed", null);
						
						
						
					}
				}
				rClsRepayPlanDdbx.saveAll(newRepayPlanDdbxList);
				//更新loan
				List<TermStatus> statusList = new ArrayList<TermStatus>();
				for (ClsTerm clsTerm : termList) {
					statusList.add(clsTerm.getTermStatus());
				}
				List<TermStatus> termStatus = statusList.stream().distinct().collect(Collectors.toList());
				if (termStatus.contains(TermStatus.O)) {
					clsLoan.setLoanStatus(LoanStatus.O);
				} else if (termStatus.size()==1 && termStatus.contains(TermStatus.S)) {
					clsLoan.setLoanStatus(LoanStatus.S);
				} else {
					clsLoan.setLoanStatus(LoanStatus.N);
				}
				clsLoan=this.updateLoan(termList, clsLoan);
				rClsLoan.save(clsLoan);
				
				if(ledgerFlag){
					// 20201105 修改出息出费事件为调账事件
					standingBookCom.generateLoanLog(noClaimItem.getPreClsLoan(), clsLoan,
							null, AdjustType.ADJUST, loanAdjustId,null,loanAdjustId,null,termNos);
					// 联合贷拆分子借据
					jointLoanService.generateJointLoanSubLoan(loanAdjustId, clsLoan);
				}
				
				rClsLoan.save(clsLoan);
			}
			
		} catch (Exception e) {
			logger.error("正常还款计划异常", e);
			RespCode.E_999.exception("---------正常还款计划异常---------");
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
			logger.info("PNoClaimLoan term {} paid inconsistent skip by paidAmt {} and paidAmtFromDd {}", clsTerm.getTermId(), paidAmt, paidAmtFromDd);
		}
		return isConsistent;
	}
	
		//根据大地保险还款计划文件更新clsterm
		private ClsTerm updateTerm(ClsRepayPlanDdbx repayPlanDdbx,ClsTerm clsTerm){
			
			// 还款日
			if (null != repayPlanDdbx.getRepayDate()) {
				clsTerm.setPmtDueDate(repayPlanDdbx.getRepayDate());
			}
//			// 实际还款日
//			if (null != repayPlanDdbx.getRealRrepayDate()) {
//				clsTerm.setPaidOutDate(repayPlanDdbx.getRealRrepayDate());
//			}
			// 应还本金
			if (null != repayPlanDdbx.getSchdPrincipal()) {
				clsTerm.setSchdTotalPrin(repayPlanDdbx.getSchdPrincipal());
				clsTerm.setAdjPrin(clsTerm.getAdjPrin().subtract(repayPlanDdbx.getSchdPrincipal().subtract(clsTerm.getSchdTotalPrin())));
			}
			// 应还利息
			if (null != repayPlanDdbx.getSchdFee()) {
				clsTerm.setSchdTotalInt(repayPlanDdbx.getSchdFee());
				clsTerm.setAdjInt(clsTerm.getAdjInt().subtract(repayPlanDdbx.getSchdFee().subtract(clsTerm.getSchdTotalInt())));
			}
			// 应还罚息
			if (null != repayPlanDdbx.getSchdInterest()) {
				clsTerm.setSchdTotalPen(repayPlanDdbx.getSchdInterest());
				clsTerm.setAdjPen(clsTerm.getAdjPen().subtract(repayPlanDdbx.getSchdInterest().subtract(clsTerm.getSchdTotalPen())));
			}
			// 应还复利
			if (null != repayPlanDdbx.getSchdCompoundInterest()) {
				clsTerm.setSchdTotalComp(repayPlanDdbx.getSchdCompoundInterest());
				clsTerm.setAdjComp(clsTerm.getAdjComp().subtract(repayPlanDdbx.getSchdCompoundInterest().subtract(clsTerm.getSchdTotalComp())));
			}
			// 应还担保费
			if (null != repayPlanDdbx.getSchdWarrantyFee()) {
				clsTerm.setSchdTotalGuarFee(repayPlanDdbx.getSchdWarrantyFee());
				clsTerm.setAdjGuarFee(clsTerm.getAdjGuarFee().subtract(repayPlanDdbx.getSchdWarrantyFee().subtract(clsTerm.getSchdTotalGuarFee())));
			}
			// 应还滞纳金
			if (null != repayPlanDdbx.getSchdLateFee()) {
				clsTerm.setSchdTotalLateFee(repayPlanDdbx.getSchdLateFee());
				clsTerm.setAdjLateFee(clsTerm.getAdjLateFee().subtract(repayPlanDdbx.getSchdLateFee().subtract(clsTerm.getSchdTotalLateFee())));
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

			//汇总所有的应还
			clsTerm.setSchdTotalAmt(clsTerm.getSchdTotalPrin().add(clsTerm.getSchdTotalInt()).add(clsTerm.getSchdTotalPen()).add(clsTerm.getSchdTotalComp()).add(clsTerm.getSchdTotalGuarFee()).add(clsTerm.getSchdTotalLateFee()));
			//汇总所有的未还
			clsTerm.setUnpaidAmt(clsTerm.getUnpaidPrin().add(clsTerm.getUnpaidInt()).add(clsTerm.getUnpaidPen()).add(clsTerm.getUnpaidComp()).add(clsTerm.getUnpaidGuarFee()).add(clsTerm.getUnpaidLateFee()));
			//汇总所有的已还
			clsTerm.setPaidAmt(clsTerm.getPaidPrin().add(clsTerm.getPaidInt()).add(clsTerm.getPaidPen()).add(clsTerm.getPaidComp()).add(clsTerm.getPaidGuaranteeFee()).add(clsTerm.getPaidLateFee()));
		
			
			// 如果理赔并且期供状态为已还款，更改状态为已代偿
//			if ("1".equals(repayPlanDdbx.getIsClaim())) {
//				// 已代偿
//				clsTerm.setTermStatus(TermStatus.C);
//			} else {
				// 分期状态
				if (StringUtils.isNotBlank(repayPlanDdbx.getStatus())) {
					
					if ("PAY_OFF".equals(repayPlanDdbx.getStatus())) {
						// 已还款
						clsTerm.setTermStatus(TermStatus.S);
					}
					if ("OVERDUE".equals(repayPlanDdbx.getStatus())) {
						// 已逾期
						clsTerm.setTermStatus(TermStatus.O);
					}
					//大地保险传过来的未结清  我们需要特殊处理下  更新成正确的期供状态
					if ("LENDING".equals(repayPlanDdbx.getStatus())) {
						
						//由于大地保险产品有宽限期  宽限内对方送过来的期供状态为LENDING，但是我们系统是认为逾期
						if(clsTerm.getTermStatus()==TermStatus.O &&
								(!batchStatusFacility.getSystemStatus().getBizDate().after(clsTerm.getGraceDate()))){
							clsTerm.setTermStatus(TermStatus.O);
						}else{
							// 未到期
							clsTerm.setTermStatus(TermStatus.U);
						}
					}
				}
//			}
			
			//term的余额等于所有未还成分的汇总
			if(clsTerm.getTermStatus()==TermStatus.O){
				clsTerm.setCtdPrin(clsTerm.getUnpaidPrin());
		    	clsTerm.setCtdInt(clsTerm.getUnpaidInt());
		    	clsTerm.setCtdPen(clsTerm.getUnpaidPen());
		    	clsTerm.setCompAmt(clsTerm.getUnpaidComp());
		    	clsTerm.setCtdLateFee(clsTerm.getUnpaidLateFee());
		    	clsTerm.setCtdGuaranteeFee(clsTerm.getUnpaidGuarFee());
		    	clsTerm.setDueBal(clsTerm.getUnpaidPrin().add(clsTerm.getUnpaidInt()).add(clsTerm.getUnpaidPen())
		    			.add(clsTerm.getUnpaidComp()).add(clsTerm.getUnpaidLateFee()).add(clsTerm.getUnpaidGuarFee()));
				
			}
			
			// 应还本金
			if (null != repayPlanDdbx.getSchdPrincipal()) {
				clsTerm.setSchdPrin(repayPlanDdbx.getSchdPrincipal());
			}
			// 应还利息
			if (null != repayPlanDdbx.getSchdFee()) {
				clsTerm.setSchdInt(repayPlanDdbx.getSchdFee());
			}
			// 应还担保费
			if (null != repayPlanDdbx.getSchdWarrantyFee()) {
				clsTerm.setSchdGuaranteeFee(repayPlanDdbx.getSchdWarrantyFee());
			}
			
			clsTerm.setSchdAmt(clsTerm.getSchdGuaranteeFee().add(clsTerm.getSchdInt()).add(clsTerm.getSchdPrin()));

			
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
