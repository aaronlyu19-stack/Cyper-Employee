package cn.sunline.cls.own.service.tnq.term;


import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.base.facility.constants.Constants.TERM_FEE_SPLIT;
import static cn.sunline.cls.param.constants.BucketConstants.bnpNameMap;
import static cn.sunline.cls.param.constants.BucketConstants.bnpShuheTypes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.query.arch.ClsTermQueryService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Maps;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanDetailItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.TermItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQTermReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQTermResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTermTag;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.dbs.KD;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;


/**
 * 分期明细查询接口
 * @author admin
 *
 */
public class TNQTermProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNQTermReq, TNQTermResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private TermManager termManager;

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	private QClsTerm qClsTerm = QClsTerm.clsTerm;
	
	private QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
	
	private QClsLoan qClsLoan = QClsLoan.clsLoan;
	
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;
	
	@Autowired
	private LoanInquirer loanInquirer;
	
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private ClsTermQueryService clsTermQueryService;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQTermReq, TNQTermResp> context) {
		logger.info("分期明细查询接口开始");
		TNQTermReq req = context.getReqInfo();
		TNQTermResp resp = context.getRespInfo();
		Date processDate = context.getProcessDate();
		
		Map<String, ClsTermTag> termTagMap  = findClsTermTagByTermIds(req.getTermIds());
		//根据termIds获取所有billNo并去重
		List<ClsTerm> clsTermList = clsTermQueryService.queryTermsByTermIds(req.getTermIds());
		List<String> billNos = clsTermList.stream().map(ClsTerm::getBillNo).distinct().collect(Collectors.toList());
		//根据billNo查询借据信息表ClsLoan
		List<ClsLoan> clsLoanList = KD.jpaQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.in(billNos)).fetch();
		//获取所有产品信息
		Map<String,Product> productAll =unifiedParameterFacility.retrieveParameterObject(Product.class);
		//根据billNos查询借据资产打标表cls_loan_tag
		Map<String, ClsLoanTag> loanTagMap= loanInquirer.findClsLoanTagByBillNos(billNos);
		////根据billNos查询ClsTerm
//		Map<String, List<ClsTerm>> findXfrinTermMapByBillNos = loanInquirer.findXfrinTermMapByBillNos(billNos);
		Map<String, List<ClsTermFee>> termFeeMap = loanInquirer.findTermFeeMapByBillNos(billNos);
		Map<String, List<ClsLoanFeeDef>> loanFeeDefMap = loanInquirer.findLoanFeeDefByBillNos(billNos);
		
		List<LoanDetailItem> loanItermList =new ArrayList<LoanDetailItem>();
		for (ClsLoan clsLoan : clsLoanList) {
			LoanDetailItem loanDetailItemRes = new LoanDetailItem();
			Product product = productAll.get(clsLoan.getProductCd());
			ClsLoanTag loanTag = loanTagMap.get(clsLoan.getBillNo());
			//借据级数据赋值
			loanDetailItemRes = this.setLoanInfo(loanDetailItemRes, clsLoan,processDate,product,loanTag);
			List<TermItem> termList = new ArrayList<TermItem>();
			for(ClsTerm clsTerm :clsTermList){
				if(clsTerm.getBillNo().equals(clsLoan.getBillNo())){
					TermItem termRes = new TermItem();
					ClsTermTag clsTermTag = termTagMap.get(clsTerm.getTermId().toString());
					//期供级数据赋值
					termRes = this.setTermInfo(termRes, clsTerm, clsTermTag,processDate);
					termRes = this.setBnpList(clsTerm.getBillNo(), termRes, clsTerm, termFeeMap, loanFeeDefMap, processDate);
					termList.add(termRes);
				}
			}
			loanDetailItemRes.setTermList(termList);
			loanItermList.add(loanDetailItemRes);
		}
		
		resp.setLoanList(loanItermList);
		context.setRespInfo(resp);
		return ExecuteStatus.CONTINUE;
	}
	/**
	 * 根据termIds查询所有ClsTermTag并转成Map - key = termId;
	 *
	 * @return
	 */
	public Map<String, ClsTermTag> findClsTermTagByTermIds(List<String> termIds)  {
		List<ClsTermTag> clsTermTagList = new JPAQueryFactory(em).selectFrom(qClsTermTag).where(qClsTermTag.termId.in(termIds)).fetch();
		Map<String, ClsTermTag> resp = new HashMap<String, ClsTermTag>();
		for (ClsTermTag termTag : clsTermTagList) {
			String key = termTag.getTermId().toString();
			resp.put(key, termTag);
		}
		return resp;
	}
	
	//借据级数据赋值
	private LoanDetailItem setLoanInfo(LoanDetailItem loanItem, ClsLoan loan, Date processDate,Product product,ClsLoanTag loanTag) {
		loanItem.setBillNo(loan.getBillNo());
		loanItem.setCusOrderNo(loan.getCusOrderNo());
		loanItem.setExBizOrderId(loan.getExBizOrderId());
		loanItem.setProductCd(loan.getProductCd());
		if(product!=null) {
			loanItem.setProductName(product.productName);
		}
		
		if(StringUtils.isNotBlank(loan.getProductSubCd()) && loan.getProductSubCd().contains("|")){
			loanItem.setProductSubCd(loan.getProductSubCd().substring(loan.getProductSubCd().indexOf("|") + 1));
    	}
		loanItem.setBank(loan.getBank());
		loanItem.setLendFundCode(loan.getLendFundId());
		loanItem.setAssetId(loan.getAssetId());
		loanItem.setBusinessType(loan.getBusinessType());
		loanItem.setBankCardId(loan.getBankCardId());
		loanItem.setLoanTerm(loan.getLoanTerm());
		loanItem.setLoanPrin(loan.getLoanPrin());
		loanItem.setXfrOutPrin(loan.getXfrOutPrin());
		loanItem.setRepayMethod(loan.getRepayMethod());
		loanItem.setWithdrawAmt(loan.getWithdrawAmt());
		loanItem.setWithdrawDate(loan.getWithdrawDate());
		loanItem.setTermNo(loan.getTermNo());
		loanItem.setLoanStatus(loan.getLoanStatus());
		loanItem.setExceedStatus(loan.getOverDueStage());  					
		loanItem.setCurrBal(loan.getXfrOutPrin().add(loan.getOverDueAmt()));
		loanItem.setDepositBal(loan.getDepositBal());
		loanItem.setSettleReduceAmount(loan.getSettWavAmt());
		loanItem.setNextCycleDate(loan.getNextCycleDate());
		loanItem.setLastPaidDate(loan.getLastRepayDate());
		loanItem.setPaidOutDate(loan.getPaidOutDate());
		loanItem.setCutOverDueStage(loan.getCutOverDueStage());// 日终逾期阶段 20200611新增返回字段
		loanItem.setOverDueDate(loan.getOverDueDate());
		loanItem.setOverDueTerm(loan.getOverDueTerm());
		loanItem.setOverDueDays(loan.getOverdueDays());
		loanItem.setOverDuePrin(loan.getOverDuePrin());
		loanItem.setOverDueInt(loan.getOverDueInt());
		loanItem.setOverDueGuranteeFee(loan.getOverDueGuaranteeFee());
		loanItem.setOverDuePen(loan.getOverDuePen());
		loanItem.setOverDueMulctFee(loan.getOverDueMulctFee());
		loanItem.setOverDueLateFee(loan.getOverDueLateFee());
		loanItem.setOverDueTxnFee(loan.getOverDueTxnFee());
		loanItem.setOverDueServFee(loan.getOverDueLoanServFee().add(loan.getOverDueTermServFee()).add(loan.getOverDueFee()));
		loanItem.setOverDueAmt(loan.getOverDueAmt());
		loanItem.setGuaranteeFee(loan.getGuaranteeFee());
		loanItem.setUpaidGuarnteeFee(loan.getGuaranteeFee().subtract(loan.getPaidGuaranteeFee()));
		loanItem.setExpireDate(loan.getExpireDate());
		loanItem.setReturnAmt(loan.getReturnAmt());
		loanItem.setReturnCnt(loan.getReturnCnt());
		loanItem.setSchRefundAmt(loan.getSchRefundAmt());
		loanItem.setTotRefundAmt(loan.getTotRefundAmt());
		// 20200616新增累计补偿退款金额
		loanItem.setTotCompensateRefund(loan.getTotCompensateRefund());
		if(loan.getTotRefundAmt()!=null&&loan.getTotRefundAmt().compareTo(BigDecimal.ZERO)==1) {
			loanItem.setRefund(true);
		}else {
			loanItem.setRefund(false);
		}
		loanItem.setCouponId(loan.getCoupInfo());  
		loanItem.setInterestRate(loan.getIntRate());
		loanItem.setInterestRatePeriod(loan.getIntRatePeriod());
		loanItem.setFundDepIntRate(loan.getFundDepIntRate());
		loanItem.setPenRate(loan.getPenRate());  
		loanItem.setRiskIntRate(loan.getRiskIntRate());
		loanItem.setFundCostIntRate(loan.getFundCostIntRate());  
		loanItem.setLoanType(loan.getLoanType());
		loanItem.setCalculationMethod(loan.getCalculationMethod());
		loanItem.setExtOrderType(loan.getExtOrderType());
		if(null != loanTag){
			loanItem.setProcessTagType(loanTag.getProcessTagType());
			loanItem.setProcessTagTime(loanTag.getProcessTagTime());
			loanItem.setProcessTagContent(loanTag.getProcessTagContent());
			loanItem.setHandleTagType(loanTag.getHandleTagType());
			loanItem.setHandleTagTime(loanTag.getHandleTagTime());
			loanItem.setHandleTagContent(loanTag.getHandleTagContent());	
		}
		loanItem.setPaidOutDate(loan.getPaidOutDate());
		loanItem.setFullRefundInd(loan.getFullRefundInd());
		loanItem.setCreatedAt(loan.getCreatedAt());
		loanItem.setUpdatedAt(loan.getUpdatedAt());
		loanItem.setChannel(loan.getChannel());
		
		// 未还金额
//		Map<Integer,ClsTerm> termMap = new HashMap<Integer, ClsTerm>();
//		for(ClsTerm term : termList){
//		if(termList!=null&&termList.size()>0) {
//				termMap.put(term.getTermNo(), term);
//			}
//		}
//		
//		loanItem.setUnpaidAmt(loanManager.unpaidAmt(loan, termMap));
		loanItem.setUnpaidAmt(loan.getUnpaidAmt());

		return loanItem;
	}
	//期供级数据赋值
	private TermItem setTermInfo(TermItem termRes, ClsTerm clsTerm, ClsTermTag termTag,Date processDate) {
		termRes.setTermId(clsTerm.getTermId());
		termRes.setTermNo(clsTerm.getTermNo().toString());
		termRes.setStmtNo(clsTerm.getStmtNo());
		termRes.setPmtDueDate(clsTerm.getPmtDueDate());
		termRes.setDeductType(clsTerm.getDeductType());
		if(TermStatus.S.equals(clsTerm.getTermStatus())) {  //已还款时  应还金额取 已还金额
			termRes.setSchdAmt(clsTerm.getPaidAmt());
		}
		else if(KC.date.truncatedDateCompareTo(processDate, clsTerm.getGraceDate()) > 0){   //宽限日外
			termRes.setSchdAmt(clsTerm.getSchdAmt().add(clsTerm.getAcruInt().setScale(RESULT_SCALE, ROUNDING_MODE))
					.add(clsTerm.getAcruPen().setScale(RESULT_SCALE, ROUNDING_MODE))
					.add(clsTerm.getAcruPenPurpose().setScale(RESULT_SCALE, ROUNDING_MODE))
					.add(clsTerm.getAcruComp().setScale(RESULT_SCALE, ROUNDING_MODE)));
		}else {
			termRes.setSchdAmt(clsTerm.getSchdAmt().add(clsTerm.getAcruIntDelay().setScale(RESULT_SCALE, ROUNDING_MODE)));
		}
		
		termRes.setPaidAmt(clsTerm.getPaidAmt());
		termRes.setReturnDepositBal(clsTerm.getReturnDepositBal());
		termRes.setOverDueAmt(termManager.getTermBalWithAcru(clsTerm, processDate));
		termRes.setWavAmt(clsTerm.getWavAmt());
		termRes.setCoupInt(clsTerm.getCoupInt());
		termRes.setCoupGuarFee(clsTerm.getCoupGuarFee());
		termRes.setAgeCd(clsTerm.getAgeCd());
		
		if(null != termTag){
			termRes.setProcessTagType(termTag.getProcessTagType());
			termRes.setProcessTagTime(termTag.getProcessTagTime());
//				termRes.setProcessSoldTo();
			termRes.setProcessTagContent(termTag.getProcessTagContent());
			termRes.setHandleTagType(termTag.getHandleTagType());
			termRes.setHandleTagTime(termTag.getHandleTagTime());
//				termRes.setHandleSoldTo(handleSoldTo);
			termRes.setHandleTagContent(termTag.getHandleTagContent());
		}
		
		termRes.setPaidOutDate(clsTerm.getPaidOutDate());
		termRes.setTermStatus(clsTerm.getTermStatus());
		termRes.setExceedStatus(clsTerm.getHstMaxOverdueStage()); // 20200617 ExceedStatus修改为历史最大逾期阶段返回
		termRes.setPayFlag(clsTerm.getPayFlag());// 20200709新增支付标识返回

		termRes.setCreatedAt(clsTerm.getCreatedAt());
		termRes.setUpdatedAt(clsTerm.getUpdatedAt());
		return termRes;
	}
	
	//BNP级数据赋值
	private TermItem setBnpList(String billNo, TermItem termItem, ClsTerm term, Map<String, List<ClsTermFee>> termFeeMap, Map<String, List<ClsLoanFeeDef>> loanFeeDefMap, Date bizDate) {
		List<ClsTermFee> termFeeList = termFeeMap.get(billNo + termItem.getTermNo().toString());
		Map<String, ClsTermFee> _termFeeMap = Maps.newLinkedHashMap();
		StringBuilder sb = new StringBuilder(20);
		if(termFeeList != null && termFeeList.size() > 0){// by mengpeng 加载termFee为空
			for (ClsTermFee termFee : termFeeList) {
				sb.setLength(0);
				_termFeeMap.put(sb.append(termFee.getTermNo()).append(TERM_FEE_SPLIT).append(termFee.getLoanFeeCd()).toString(), termFee);
			}
		}
		
		List<ClsLoanFeeDef> loanFeeDefList = loanFeeDefMap.get(billNo);

		List<LoanBnpItem> bnpList = new ArrayList<>();
		for (String bnpCode : bnpShuheTypes) {
			LoanBnpItem loanBnpItem = new LoanBnpItem();
			loanBnpItem.setBnpType(bnpCode);
			loanBnpItem.setBnpName(bnpNameMap.get(bnpCode));
			loanBnpItem.setOverDueAmt(bnpManager.getDueBnpTypeBalWithAcru(term, _termFeeMap, bnpCode, false, bizDate));
			loanBnpItem.setSchdAmt(bnpManager.getTermSchdAmt(term, bnpCode));
			
			// 20200601新增schdTotAmt、unpaidAmt、refundAmt、adjAmt
			loanBnpItem.setSchdTotAmt(bnpManager.getTermSchdTotAmt(term, bnpCode));
			loanBnpItem.setRefundAmt(bnpManager.getTermRefundAmt(term, bnpCode));
			loanBnpItem.setUnpaidAmt(bnpManager.getTermUnpaidAmt(term, bnpCode));
			loanBnpItem.setAdjAmt(bnpManager.getTermAdjAmt(term, bnpCode));
			
			loanBnpItem.setPaidAmt(bnpManager.getPaidBnpBal(term, _termFeeMap, bnpCode));
			loanBnpItem.setWavAmt(bnpManager.getWaiveBnpBal(term, _termFeeMap, bnpCode));
			bnpList.add(loanBnpItem);
		}
		
		if(loanFeeDefList != null && loanFeeDefList.size() > 0){// by mengpeng 加载loanFeeDef为空
			for (ClsLoanFeeDef loanFeeDef : loanFeeDefList) {
				ClsTermFee termFee = _termFeeMap.get(termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd()));
				if(null!=termFee) {
					LoanBnpItem loanBnpItem = new LoanBnpItem();
					loanBnpItem.setBnpType(termFee.getLoanFeeCd());
					loanBnpItem.setBnpName(termFee.getLoanFeeName());
					loanBnpItem.setOverDueAmt(termFee.getCtdFeeAmt());
					loanBnpItem.setSchdAmt(termFee.getSchdFeeAmt());
					loanBnpItem.setPaidAmt(termFee.getPaidFeeAmt());
					loanBnpItem.setCouponAmt(termFee.getCoupFeeAmt());
					loanBnpItem.setWavAmt(termFee.getWavFeeAmt());
					bnpList.add(loanBnpItem);
				}
			}
		}
		
		termItem.setBnpList(bnpList);
		return termItem;
	}
		
}