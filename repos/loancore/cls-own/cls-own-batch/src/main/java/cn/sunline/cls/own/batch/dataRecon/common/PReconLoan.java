package cn.sunline.cls.own.batch.dataRecon.common;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.batch.common.DataReconTypeEnum;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.message.CutMessageItem;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayPlanRecon;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayPlanRecon;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.batch.utils.DecimalUtil;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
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
 *
 */
public class PReconLoan implements ItemProcessor<LineItem<ReconLoanInfoItem>, ClsLoan> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsLoan rClsLoan;
	@Autowired
	private RClsTerm rClsTerm;
	@Autowired
	private RClsRepayPlanRecon rClsRepayPlanRecon;
	@Autowired
	private LedgerCommonUtil standingBookCom;
	@Autowired
	private JointLoanService jointLoanService;
	@Autowired
	private MessageCommonUtil messageCommonUtil;
	@Autowired
	private BatchStatusFacility  batchStatusFacility;
	@Override
	public ClsLoan process(LineItem<ReconLoanInfoItem> item) throws Exception {
		try {
			String loanAdjustId=UUID.randomUUID().toString();
			List<Integer> termNos = Lists.newArrayList();
			boolean ledgerFlag=false;
			Date batchDate = batchStatusFacility.getSystemStatus().getBatchDate();
			ReconLoanInfoItem reconLoanInfoItem = item.getLineObject();
			if(reconLoanInfoItem == null){
				return null;
			}
			ClsLoan clsLoan = reconLoanInfoItem.getClsLoan();
			List<ClsTerm> termList = reconLoanInfoItem.getClsTermList();
			Map<Integer, ClsTerm> preTermMap=reconLoanInfoItem.getPreTermMap();
			Map<Integer, ClsTerm> termMap=reconLoanInfoItem.getTermMap();
			List<ClsRepayPlanRecon> clsRepayPlanReconList =reconLoanInfoItem.getClsRepayPlanReconList();
			if(CollectionUtils.isEmpty(clsRepayPlanReconList)){
				return null;
			}
			logger.info("---------款计划执行---------批量日期为:{},借据号为:{}", batchDate,clsLoan.getBillNo());
			HashSet<String> set = new HashSet<String>();
				//更新clsterm
			for(ClsRepayPlanRecon repayPlan:clsRepayPlanReconList){
				ClsTerm clsTerm = termMap.get(repayPlan.getStage());
				repayPlan.setOptFlag(DataReconTypeEnum.S.name());
				if("PAY_OFF".equals(repayPlan.getTermStatus())) {
					if(!clsTerm.getTermStatus().isEnd()){
						repayPlan.setOptFlag(DataReconTypeEnum.F.name());
						repayPlan.setOptMsg("资方分期结清,数禾未结清");
						continue;
					}
					repayPlan.setOptFlag(DataReconTypeEnum.S.name());
					continue;
				}

				//billno和termno作为key 每次只需要最新的一条数据，老数据把RetryFlag置为空，第二天删除
				if(!set.add(repayPlan.getOrderId()+repayPlan.getStage())) {
					repayPlan.setOptFlag(DataReconTypeEnum.S.name());
					repayPlan.setOptMsg("数据重复");
					continue;
				}
				if(clsTerm.getTermStatus().equals(TermStatus.A)||clsTerm.getTermStatus().equals(TermStatus.S)){
					repayPlan.setOptFlag(DataReconTypeEnum.F.name());
					repayPlan.setOptMsg("资方分期未结清,数禾结清");
					continue;
				}
				if("Y".equals(clsTerm.getPayFlag())){
					repayPlan.setOptFlag(DataReconTypeEnum.F.name());
					repayPlan.setOptMsg("数禾分期支付中");
					continue;
				}
				// 系统和已还金额不一致,则把不处理,RetryFlag置为空，第二天删除
				if (!comparePaidAmt(repayPlan, clsTerm, false)) {
					continue;
				}

				clsTerm=this.updateTerm(repayPlan, clsTerm);
				rClsTerm.save(clsTerm);
				//先判断是否调账
				if(preTermMap.get(repayPlan.getStage()).getSchdTotalPrin().compareTo(clsTerm.getSchdTotalPrin())!=0
						|| (preTermMap.get(repayPlan.getStage()).getSchdTotalInt().compareTo(clsTerm.getSchdTotalInt())!=0)
						||(preTermMap.get(repayPlan.getStage()).getSchdTotalPen().compareTo(clsTerm.getSchdTotalPen())!=0)
				        ||(preTermMap.get(repayPlan.getStage()).getSchdTotalPreFee().compareTo(clsTerm.getSchdTotalPreFee())!=0)){
					ledgerFlag=true;
					//调账事件
					standingBookCom.generateTermLog(preTermMap.get(repayPlan.getStage()), clsTerm, AdjustType.ADJUST, loanAdjustId,null,loanAdjustId);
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
				sendDataAnalysisPlanExceedMsg(clsLoan, clsTerm);
				}
			   rClsRepayPlanRecon.saveAll(clsRepayPlanReconList);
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
				
				if(ledgerFlag){
					// 20201105 修改出息出费事件为调账事件
					standingBookCom.generateLoanLog(reconLoanInfoItem.getPreClsLoan(), clsLoan,
							null, AdjustType.ADJUST, loanAdjustId,null,loanAdjustId,null,termNos);
					// 联合贷拆分子借据
					jointLoanService.generateJointLoanSubLoan(loanAdjustId, clsLoan);
				}
				
				rClsLoan.save(clsLoan);
			
		} catch (Exception e) {
			logger.error("正常还款计划对账异常",e);
			throw e;
		}
		return null;
	}

	//发送dataanalysis.exchange.planExceed消息
	protected void sendDataAnalysisPlanExceedMsg(ClsLoan clsLoan, ClsTerm clsTerm){
		if(clsTerm.getTermStatus().isOverDue()){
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
			messageCommonUtil.generateMessageRec(clsLoan.getUid(),JSONObject.toJSONString(cutMessageItem), MessageExcnangeConstant.DATAANALYSIS_EXCHANGE_PLANEXCEED, null);

		}

	}

	public String getReconParter(){
		return null;
	}

	/**
	 * 比较资方已还金额和系统已还金额是否一致
	 *
	 * @param repayPlanRecon
	 * @param clsTerm
	 * @return
	 */
	protected boolean comparePaidAmt(ClsRepayPlanRecon repayPlanRecon, ClsTerm clsTerm, boolean binlog) {
		StringBuffer sb = new StringBuffer();
		boolean isConsistent = true;
		if(DecimalUtil.compareDefaultWithZero(clsTerm.getPaidPrin(), repayPlanRecon.getPaidPrin()) !=0){
			sb.append("已还本金:").append(clsTerm.getPaidPrin()).append("/").append(repayPlanRecon.getPaidPrin());
			isConsistent = false;
		}
		if(DecimalUtil.compareDefaultWithZero(clsTerm.getPaidInt(), repayPlanRecon.getPaidInt())!= 0){
			sb.append("已还利息").append(clsTerm.getPaidInt()).append("/").append(repayPlanRecon.getPaidInt());
			isConsistent = false;
		}
		if(DecimalUtil.compareDefaultWithZero(clsTerm.getPaidPen(), repayPlanRecon.getPaidPen())!= 0){
			sb.append("已还罚息").append(clsTerm.getPaidPen()).append("/").append(repayPlanRecon.getPaidPen());
			isConsistent = false;
		}
		if(DecimalUtil.compareDefaultWithZero(clsTerm.getPaidPreFee(), repayPlanRecon.getPaidPreFee()) != 0){
			sb.append("已还提前结清手续费").append(clsTerm.getPaidPreFee()).append("/").append(repayPlanRecon.getPaidPreFee());
			isConsistent = false;
		}
		if(!isConsistent){
			repayPlanRecon.setOptFlag(binlog ? "E":"F");
			repayPlanRecon.setOptMsg(sb.toString());
		}
		return isConsistent;
	}
	
		//根据还款计划文件更新clsterm
		protected ClsTerm updateTerm(ClsRepayPlanRecon repayPlanRecon,ClsTerm clsTerm){
			
			//还款日暂时不比对
			/*if (null != repayPlanRecon.getRepayDate()) {
				clsTerm.setPmtDueDate(repayPlanRecon.getRepayDate());
			}*/
//			// 实际还款日
//			if (null != repayPlanDdbx.getRealRrepayDate()) {
//				clsTerm.setPaidOutDate(repayPlanDdbx.getRealRrepayDate());
//			}
			// 应还本金
			if (null != repayPlanRecon.getSchdPrin() && repayPlanRecon.getSchdPrin().compareTo(clsTerm.getSchdTotalPrin()) != 0) {

				clsTerm.setAdjPrin(clsTerm.getAdjPrin().subtract(repayPlanRecon.getSchdPrin().subtract(clsTerm.getSchdTotalPrin())));
				clsTerm.setSchdTotalPrin(repayPlanRecon.getSchdPrin());
				clsTerm.setUnpaidPrin(repayPlanRecon.getSchdPrin().subtract(repayPlanRecon.getPaidPrin()));
			}
			// 应还利息
			if (null != repayPlanRecon.getSchdInt() && repayPlanRecon.getSchdInt().compareTo(clsTerm.getSchdTotalInt()) != 0) {

				clsTerm.setAdjInt(clsTerm.getAdjInt().subtract(repayPlanRecon.getSchdInt().subtract(clsTerm.getSchdTotalInt())));
				clsTerm.setSchdTotalInt(repayPlanRecon.getSchdInt());
				clsTerm.setUnpaidInt(repayPlanRecon.getSchdInt().subtract(repayPlanRecon.getPaidInt()));
			}
			// 应还罚息
			if (null != repayPlanRecon.getSchdPen() && repayPlanRecon.getSchdPen().compareTo(clsTerm.getSchdTotalPen()) !=0) {

				clsTerm.setAdjPen(clsTerm.getAdjPen().subtract(repayPlanRecon.getSchdPen().subtract(clsTerm.getSchdTotalPen())));
				clsTerm.setSchdTotalPen(repayPlanRecon.getSchdPen());
				clsTerm.setUnpaidPen(repayPlanRecon.getSchdPen().subtract(repayPlanRecon.getPaidPen()));
			}
			// 应还提前结清手续费
			if (null != repayPlanRecon.getSchdPreFee() && repayPlanRecon.getSchdPreFee().compareTo(clsTerm.getSchdTotalPreFee()) !=0) {

				clsTerm.setAdjPreFee(clsTerm.getAdjPreFee().subtract(repayPlanRecon.getSchdPreFee().subtract(clsTerm.getSchdTotalPreFee())));
				clsTerm.setSchdTotalPreFee(repayPlanRecon.getSchdPreFee());
				clsTerm.setUnpaidPreFee(repayPlanRecon.getSchdPreFee().subtract(repayPlanRecon.getPaidPreFee()));
			}
			//汇总所有的应还
			clsTerm.setSchdTotalAmt(clsTerm.getSchdTotalPrin().add(clsTerm.getSchdTotalInt())
					.add(clsTerm.getSchdTotalPen()).add(clsTerm.getSchdTotalComp()).add(clsTerm.getSchdTotalGuarFee())
					.add(clsTerm.getSchdTotalLateFee()).add(clsTerm.getSchdTotalPreFee()));
			//汇总所有的未还
			clsTerm.setUnpaidAmt(clsTerm.getUnpaidPrin().add(clsTerm.getUnpaidInt())
					.add(clsTerm.getUnpaidPen()).add(clsTerm.getUnpaidComp()).add(clsTerm.getUnpaidGuarFee())
					.add(clsTerm.getUnpaidLateFee()).add(clsTerm.getUnpaidPreFee()));
			//汇总所有的已还
			clsTerm.setPaidAmt(clsTerm.getPaidPrin().add(clsTerm.getPaidInt())
					.add(clsTerm.getPaidPen()).add(clsTerm.getPaidComp()).add(clsTerm.getPaidGuaranteeFee())
					.add(clsTerm.getPaidLateFee()).add(clsTerm.getPaidPreFee()));

			//分期状态日切已处理，不再单独处理
			/*if (StringUtils.isNotBlank(repayPlanRecon.getTermStatus())) {

				if ("PAY_OFF".equals(repayPlanRecon.getTermStatus())) {
					// 已还款
					clsTerm.setTermStatus(TermStatus.S);
				}
				if ("OVERDUE".equals(repayPlanRecon.getTermStatus())) {
					// 已逾期
					clsTerm.setTermStatus(TermStatus.O);
				}
				//传过来的未结清  我们需要特殊处理下  更新成正确的期供状态
				if ("LENDING".equals(repayPlanRecon.getTermStatus())) {
					// 未到期
					clsTerm.setTermStatus(TermStatus.U);
				}
			}*/
			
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
			if (null != repayPlanRecon.getSchdPrin()) {
				clsTerm.setSchdPrin(repayPlanRecon.getSchdPrin());
			}
			// 应还利息
			if (null != repayPlanRecon.getSchdInt()) {
				clsTerm.setSchdInt(repayPlanRecon.getSchdInt());
			}
			// 应还担保费
			if (null != repayPlanRecon.getSchdWarrFee()) {
				clsTerm.setSchdGuaranteeFee(repayPlanRecon.getSchdWarrFee());
			}
			
			clsTerm.setSchdAmt(clsTerm.getSchdGuaranteeFee().add(clsTerm.getSchdInt()).add(clsTerm.getSchdPrin()));
			return clsTerm;
		}
		
		protected ClsLoan updateLoan(List<ClsTerm> termList,ClsLoan loan){
			BigDecimal schdTotalAmt=BigDecimal.ZERO;
			BigDecimal schdTotalComp=BigDecimal.ZERO;
			BigDecimal schdTotalGuaranteeFee=BigDecimal.ZERO;
			BigDecimal schdTotalInt=BigDecimal.ZERO;
			BigDecimal schdTotalLateFee=BigDecimal.ZERO;
			BigDecimal schdTotalPen=BigDecimal.ZERO;
			BigDecimal schdTotalPrin=BigDecimal.ZERO;
			BigDecimal schdTotalPreFee= BigDecimal.ZERO;
			
			
			BigDecimal paidAmt=BigDecimal.ZERO;
			BigDecimal paidComp=BigDecimal.ZERO;
			BigDecimal paidGuaranteeFee=BigDecimal.ZERO;
			BigDecimal paidInt=BigDecimal.ZERO;
			BigDecimal paidLateFee=BigDecimal.ZERO;
			BigDecimal paidPen=BigDecimal.ZERO;
			BigDecimal paidPrin=BigDecimal.ZERO;
			BigDecimal paidPreFee=BigDecimal.ZERO;
			
			BigDecimal unPaidAmt=BigDecimal.ZERO;
			BigDecimal unPaidComp=BigDecimal.ZERO;
			BigDecimal unPaidGuaranteeFee=BigDecimal.ZERO;
			BigDecimal unPaidInt=BigDecimal.ZERO;
			BigDecimal unPaidLateFee=BigDecimal.ZERO;
			BigDecimal unPaidPen=BigDecimal.ZERO;
			BigDecimal unPaidPrin=BigDecimal.ZERO;
			BigDecimal unPaidPreFee=BigDecimal.ZERO;
			
			BigDecimal overDueAmt=BigDecimal.ZERO;
			BigDecimal overDuePrin=BigDecimal.ZERO;
			BigDecimal overDueInt=BigDecimal.ZERO;
			BigDecimal overDuePen=BigDecimal.ZERO;
			BigDecimal overDueComp=BigDecimal.ZERO;
			BigDecimal overDueLateFee=BigDecimal.ZERO;
			BigDecimal overDueGuaranteeFee=BigDecimal.ZERO;
			BigDecimal overDuePreFee=BigDecimal.ZERO;
			
			
			
			for(ClsTerm term:termList){
				schdTotalPrin=schdTotalPrin.add(term.getSchdTotalPrin());
				schdTotalInt=schdTotalInt.add(term.getSchdTotalInt());
				schdTotalGuaranteeFee=schdTotalGuaranteeFee.add(term.getSchdTotalGuarFee());
				schdTotalPen=schdTotalPen.add(term.getSchdTotalPen());
				schdTotalLateFee=schdTotalLateFee.add(term.getSchdTotalLateFee());
				schdTotalComp=schdTotalComp.add(term.getSchdTotalComp());
				schdTotalPreFee= schdTotalPreFee.add(term.getSchdTotalPreFee());
				
				unPaidPrin=unPaidPrin.add(term.getUnpaidPrin());
				unPaidInt=unPaidInt.add(term.getUnpaidInt());
				unPaidGuaranteeFee=unPaidGuaranteeFee.add(term.getUnpaidGuarFee());
				unPaidPen=unPaidPen.add(term.getUnpaidPen());
				unPaidLateFee=unPaidLateFee.add(term.getUnpaidLateFee());
				unPaidComp=unPaidComp.add(term.getUnpaidComp());
				unPaidPreFee= unPaidPreFee.add(term.getUnpaidPreFee());

				
				if(term.getTermStatus().isOverDue()){
					overDuePrin=overDuePrin.add(term.getUnpaidPrin());
					overDueInt=overDueInt.add(term.getUnpaidInt());
					overDuePen=overDuePen.add(term.getUnpaidPen());
					overDueComp=overDueComp.add(term.getUnpaidComp());
					overDueLateFee=overDueLateFee.add(term.getUnpaidLateFee());
					overDueGuaranteeFee=overDueGuaranteeFee.add(term.getUnpaidGuarFee());
					overDuePreFee = overDuePreFee.add(term.getUnpaidPreFee());
				}
				
				paidPrin=paidPrin.add(term.getPaidPrin());
				paidInt=paidInt.add(term.getPaidInt());
				paidGuaranteeFee=paidGuaranteeFee.add(term.getPaidGuaranteeFee());
				paidPen=paidPen.add(term.getPaidPen());
				paidLateFee=paidLateFee.add(term.getPaidLateFee());
				paidComp=paidComp.add(term.getPaidComp());
				paidPreFee= paidPreFee.add(term.getPaidPreFee());
			}
			schdTotalAmt=schdTotalPrin.add(schdTotalInt).add(schdTotalGuaranteeFee).add(schdTotalPen)
					.add(schdTotalLateFee).add(schdTotalComp).add(schdTotalPreFee);
			paidAmt=paidPrin.add(paidInt).add(paidGuaranteeFee)
					.add(paidPen).add(paidLateFee).add(paidComp).add(paidPreFee);
			unPaidAmt=unPaidPrin.add(unPaidInt).add(unPaidGuaranteeFee)
					.add(unPaidPen).add(unPaidLateFee).add(unPaidComp).add(unPaidPreFee);
			overDueAmt=overDuePrin.add(overDueInt).add(overDuePen)
					.add(overDueComp).add(overDueLateFee).add(overDueGuaranteeFee).add(overDuePreFee);
			loan.setPaidAmt(paidAmt);
			loan.setPaidComp(paidComp);
			loan.setPaidGuaranteeFee(paidGuaranteeFee);
			loan.setPaidInt(paidInt);
			loan.setPaidLateFee(paidLateFee);
			loan.setPaidPen(paidPen);
			loan.setPaidPrin(paidPrin);
			loan.setPaidPreFee(paidPreFee);
			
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
