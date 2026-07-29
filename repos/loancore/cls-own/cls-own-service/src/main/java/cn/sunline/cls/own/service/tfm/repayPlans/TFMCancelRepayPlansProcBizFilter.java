package cn.sunline.cls.own.service.tfm.repayPlans;

import cn.sunline.batch.infrastructure.server.repos.RKbBatchInst;
import cn.sunline.batch.infrastructure.shared.enums.JobStatusDef;
import cn.sunline.batch.infrastructure.shared.model.KbBatchInst;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.TerminateValueHelper;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.LockTermDetails;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 还款解锁分期业务处理
 * 
 * @author tanghaitao
 */
@Transactional
public class TFMCancelRepayPlansProcBizFilter
		extends AbstractProcessFilter<ClsTxnContext<TFMCancelRepayPlansReq,TFMCancelRepayPlansResp>> {
	Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private RClsOrder rClsOrder;

	@Autowired
	private LedgerCommonUtil ledgerCommonUtil;
	@Autowired
	private JointLoanService jointLoanService;
	@Autowired
	private LoadService loadService;
	@Autowired
	private TermManager termManager;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	private QClsTerm qClsTerm = QClsTerm.clsTerm;
	private QClsTermLog qClsTermLog = QClsTermLog.clsTermLog;

	@Autowired
	private RKbBatchInst rkbBatchInst;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	@Autowired
	private TerminateValueHelper terminateValueHelper;

	@Autowired
	private ParamManager paramManager;


	private static final String CANCEL_REPAY_PATCH_PEN_SWITCH_N = "N";

	private static final String CANCEL_REPAY_PATCH_PEN_SWITCH_Y = "Y";


	@Override
	public ExecuteStatus process(ClsTxnContext<TFMCancelRepayPlansReq,TFMCancelRepayPlansResp> context) {
		logger.info("**********开始进行还款解锁分期业务处理**********");
		TFMCancelRepayPlansReq req = context.getReqInfo();
		TFMCancelRepayPlansResp resp = context.getRespInfo();
		List<ClsOrder> clsOrders = context.getOrderList();
		logger.info("还款流水号：",req.getOrigExtBizOrderId());
		for (ClsOrder clsOrder : clsOrders) {
			if (clsOrder.getOrderStatus() == OrderStatus.J ) {
				clsOrder.setOrderStatus(OrderStatus.S);
				clsOrder.setPostingFlag(PostingFlag.F00);
				rClsOrder.save(clsOrder);
			}
		}
		List<ClsOrder> stmtOrders = clsOrders.stream().filter(clsOrder -> StringUtils.isNotBlank(clsOrder.getStmtNo())).collect(Collectors.toList());
		if(CollectionUtils.isNotEmpty(stmtOrders)){
			//账单制
			for (ClsOrder clsOrder : stmtOrders) {
				String loanAcctNo = clsOrder.getLoanAcctNo();
				String stmtNo = clsOrder.getStmtNo();
				String lockTerms = clsOrder.getLockTermDetails();
				List<ClsTerm> clsTermList;
				if (StringUtils.isNotBlank(lockTerms)) {
					List<String> lockTermIds= Lists.newArrayList();
					lockTermIds.addAll(parseLockTermDetails(lockTerms));
					clsTermList = new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.termId.in(lockTermIds)).fetch();
				} else {
					clsTermList = loadService.retrieveTermByContrNoAndStmtNo(loanAcctNo, stmtNo);
				}
				termManager.changeTermPayFlag(ProductGroupType.Z,Indicator.N,clsTermList);
				interestAndLateFeeMain(clsTermList, context, clsOrder);
			}
		}else {
			//订单制
			List<ClsTerm> clsTerms = new ArrayList<>();
			List<ClsOrder> lockOrder = clsOrders.stream().filter(clsOrder -> StringUtils.isNotBlank(clsOrder.getBillNo())).collect(Collectors.toList());
			for (ClsOrder clsOrder : lockOrder) {
				String lockTermDetails = clsOrder.getLockTermDetails();
				if(StringUtils.isNotBlank(lockTermDetails)) {
					Map<String, String> listMap = JSONObject.parseObject(lockTermDetails, Map.class);
					String stringList = listMap.get("loanTermDetails");
					if (StringUtils.isNotBlank(stringList)) {
						List<String> termList = JSONObject.parseArray(stringList, String.class);
						clsTerms = new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.termId.in(termList)).fetch();
						if (Objects.isNull(clsTerms) || clsTerms.size() == 0) {
							RespCode.E_001.exception("不存在termList：" + termList.toString() + "的期供信息");
						}
					}
				}
				termManager.changeTermPayFlag( ProductGroupType.D,Indicator.N,clsTerms);
				//处理出息出费
				interestAndLateFeeMain(clsTerms, context, clsOrder);
			}
		}



		resp.setRespCode(RespCode.S_000.name());
		resp.setRespDesc(RespCode.S_000.getDesc());
		return ExecuteStatus.STOP;
	}

	private List<String> parseLockTermDetails(String lockTermDetails) {
		List<String> lockTerms = Lists.newArrayList();
		if (cn.sunline.common.StringUtils.isNotBlank(lockTermDetails)) {
			LockTermDetails details = new Gson().fromJson(lockTermDetails, LockTermDetails.class);
			String loanTermDetails = details.getLoanTermDetails();
			if (cn.sunline.common.StringUtils.isNotBlank(loanTermDetails)) {
				List<String> lockDetails = new Gson().fromJson(loanTermDetails, new TypeToken<List<String>>(){}.getType());
				lockTerms.addAll(lockDetails);
			}
		}
		return lockTerms;
	}

	/**
	 * 判断是否结转
	 * @param clsTerm
	 * @param processDate
	 * @return
	 */
	private boolean  isChange(ClsTerm clsTerm,Date processDate){
		return DateUtils.truncatedCompareTo(clsTerm.getGraceDate(), processDate, Calendar.DATE) < 0
				&& !clsTerm.getTermStatus().isEnd() && BigDecimal.ZERO.compareTo(clsTerm.getUnpaidPen()) == 0
				&& BigDecimal.ZERO.compareTo(clsTerm.getAcruPen()) == -1
				&& clsTerm.getCtdPen().add(clsTerm.getAcruPen()).compareTo(clsTerm.getUnpaidPen()) !=0;
	}

	private boolean needArcuPen(ClsOrder clsOrder, Date batchDate, ClsTerm clsTerm){
		if(!CANCEL_REPAY_PATCH_PEN_SWITCH_Y.equals(loanCoreAppConfig.getRepayCfgBo().getCancelRepayPatchPenSwitch())){
			return false;
		}
		Date origOrderDate = clsOrder.getSetupDate();
		boolean sameDay = DateUtils.truncatedCompareTo(origOrderDate, batchDate, Calendar.DATE) == 0;
		return !sameDay && clsTerm.getTermStatus().isOverDue();

	}
	/**
	 * 由于跑批，支付中，再还款入账，更新期供表中的未还罚息
	 * @param info
	 */
	public void updateTerm(LoanInfo info,ClsTerm changeClsTerm, ClsOrder clsOrder){
		ClsLoan loan = info.getLoan();
		BigDecimal origSchdAmt = BigDecimal.ZERO;
		BigDecimal schdTotalAmt = BigDecimal.ZERO;
		BigDecimal unpaidAmt = BigDecimal.ZERO;

		for (ClsTerm term : info.getTermMap().values()) {
			// 宽限期外并且未结清同时不在支付中的将累计罚息更新到未还字段中
			if ((this.isChange(term,info.getProcessDate()) || needArcuPen(clsOrder, info.getProcessDate(), changeClsTerm)) && changeClsTerm.getTermId().equals(term.getTermId())) {
				if(!changeClsTerm.getTermStatus().isOverDue()){
					return;
				}
				//判断当天是否已经出过息费
				List<String> list = queryExistCurrentInterstFee(changeClsTerm, info.getProcessDate());
				if(CollectionUtils.isNotEmpty(list)){
					logger.info("分期已经出息不再处理：{}", changeClsTerm.getTermId());
					return;
				}
				Date origOrderDate = clsOrder.getSetupDate();
				BigDecimal patchPen = calculatorPen(changeClsTerm,  origOrderDate, info);
				term.setAcruPen(term.getAcruPen().add(patchPen));
				if(DateUtils.truncatedCompareTo(changeClsTerm.getGraceDate(), info.getProcessDate(), Calendar.DATE) <0) {
					// 初始化未还罚息
					BigDecimal unpaidPen = term.getCtdPen();
					unpaidPen = unpaidPen.add(term.getAcruPen());
					term.setUnpaidPen(unpaidPen);
				}
				term.setUnpaidAmt(term.getUnpaidPrin().add(term.getUnpaidInt()).add(term.getUnpaidGuarFee())
						.add(term.getUnpaidComp()).add(term.getUnpaidPen()).add(term.getCtdLateFee())
						.add(term.getUnpaidPreFee()).add(term.getUnpaidAmcFee()));

				if (term.getTermStatus().isOverDue()) {
					// schdTotalPen等只在逾期时更新，结清term时不再更新
					BigDecimal schdTotPen = term.getPaidPen().add(term.getUnpaidPen());
					if (schdTotPen.compareTo(term.getSchdTotalPen()) > 0) {
						term.setSchdTotalPen(schdTotPen);
					}
				}
				// 原始罚息
				BigDecimal origSchdPen = term.getPaidPen().add(term.getUnpaidPen()).add(term.getAdjPen());
				if (origSchdPen.compareTo(term.getOrigSchdPen()) > 0) {
					term.setOrigSchdPen(origSchdPen);
				}
				// schdTotalAmt
				term.setSchdTotalAmt(term.getSchdTotalPrin().add(term.getSchdTotalInt()).add(term.getSchdTotalGuarFee())
						.add(term.getSchdTotalPen()).add(term.getSchdTotalComp()).add(term.getSchdTotalLateFee())
						.add(term.getSchdTotalPreFee()).add(term.getSchdTotalAmcFee()));
				// OrigSchdAmt
				term.setOrigSchdAmt(term.getOrigSchdPrin().add(term.getOrigSchdInt()).add(term.getOrigSchdGuarFee())
						.add(term.getOrigSchdPen()).add(term.getOrigSchdComp().add(term.getOrigSchdLateFee()))
						.add(term.getOrigSchdPreFee()).add(term.getOrigSchdAmcFee()));
			}

			origSchdAmt = origSchdAmt.add(term.getOrigSchdAmt());
			schdTotalAmt = schdTotalAmt.add(term.getSchdTotalAmt());
			unpaidAmt = unpaidAmt.add(term.getUnpaidAmt());
		}

		// 赋值orig_schd_amt、schd_total_amt、unpaid_amt
		loan.setOrigSchdAmt(origSchdAmt);
		loan.setSchdTotalAmt(schdTotalAmt);
		loan.setUnpaidAmt(unpaidAmt);
	}

	/**
	 * 计算罚息
	 * @param clsTerm
	 * @param origOrderDate
	 * @param info
	 * @return
	 */
	private BigDecimal calculatorPen(ClsTerm clsTerm, Date origOrderDate, LoanInfo info) {
		BigDecimal acruInt = BigDecimal.ZERO;
		// 获取罚息利率
		BigDecimal rate = BigDecimal.ZERO;
		if(info.getLoan().getPenUpDate() == null){
			rate = info.getLoan().getPenRate();
		} else {
			rate = info.getLoan().getPenUpRate();
			logger.debug("罚息已升档，按照升档罚息利率[{}]计算", rate);
		}
		// 计算日利率
		BigDecimal dailyRate = Calculator.calcDayIntRt(rate, info.getLoan().getPenRatePeriod());

		//计算撤销-还款金额
		BigDecimal baseAmt = clsTerm.getUnpaidPrin();
		int days;
		if (baseAmt.compareTo(BigDecimal.ZERO) > 0) {
			//根据不同的期供的到期还款日,计算出不同罚息天数
			Date pmtDueDate = clsTerm.getPmtDueDate();
			int effectiveTerminateValue = terminateValueHelper.getEffectiveTerminateValue(
					info.getLoan(), info.getProduct().terminateValue);
			Date expireDate = KC.date.addDays(pmtDueDate, effectiveTerminateValue);
			Date beginPenDate = cn.sunline.cls.base.facility.util.DateUtils.compareDate(origOrderDate, pmtDueDate) ? origOrderDate:pmtDueDate;
			Date endDay = info.getProcessDate().before(expireDate) ? info.getProcessDate() : expireDate;
			days = KC.date.daysBetween(beginPenDate, endDay);
			//1. 解锁时间是在当天日切之前的，当天罚息不出
			KbBatchInst inst = rkbBatchInst.findById(Long.valueOf("1"))
					.orElseThrow(new ProcessException("批量实例不存在"));
			if (!JobStatusDef.COMPLETED.equals(inst.getJobStatus())){
				days = days-1;
			}
			//计算罚息补记
			if (days > 0) {
				logger.info("补计罚息天数为{},termId{},version{}", days, clsTerm.getTermId(), clsTerm.getJpaVersion());
				// 计算累计金额 8位小数
				 acruInt = Calculator.calcAcruAmt(baseAmt, dailyRate, days);
			}

		}
		return acruInt;
	}

	private List<String> queryExistCurrentInterstFee(ClsTerm changeClsTerm, Date processDate){
		return new JPAQuery<ClsTermLog>(em).select(qClsTermLog.adjustId).from(qClsTermLog)
				.where(qClsTermLog.billNo.eq(changeClsTerm.getBillNo()), qClsTermLog.termNo.eq(changeClsTerm.getTermNo())
						, qClsTermLog.adjustType.eq(AdjustType.INTEREST_AND_LATE_FEE)
						, qClsTermLog.updatedAt.goe(processDate)).fetch();
	}

	/**
	 * 还款撤销处理出息出费问题
	 * @param clsTerms
	 * @param context
	 * @param clsOrder
	 */
	private void interestAndLateFeeMain(List<ClsTerm> clsTerms, ClsTxnContext<TFMCancelRepayPlansReq,TFMCancelRepayPlansResp> context, ClsOrder clsOrder){


		clsTerms.forEach(clsTerm -> {
			if(this.isChange(clsTerm,context.getLoanInfo().getProcessDate()) || needArcuPen(clsOrder, context.getLoanInfo().getProcessDate(), clsTerm)){

				ClsLoan clsLoan = loadService.retrieveByBillNo(clsTerm.getBillNo());
				if(CollectionUtils.isNotEmpty(loanCoreAppConfig.getDailyJobCfgBo().getNotSupportArcuPenBank())
						&& loanCoreAppConfig.getDailyJobCfgBo().getNotSupportArcuPenBank().contains(clsLoan.getBank())){
					logger.info("termid{}，bank:{},分润资方不结转出息出费",clsTerm.getTermId(),clsLoan.getBank());
					return;

				}
				logger.info("termid{},解锁接口结转出息出费",clsTerm.getTermId());
				ClsLoan preLoan = new ClsLoan();
				preLoan.fillValueFromBO(clsLoan.toBO());
				ClsTerm preTerm = new ClsTerm();
				preTerm.fillValueFromBO(clsTerm.toBO());
				context.getLoanInfo().setLoan(clsLoan);
				loadService.retrieveTermByBillNoNotTermId(context,clsTerm.getBillNo());
				paramManager.loadProduct(clsLoan.getProductCd(), context.getLoanInfo());
				this.updateTerm(context.getLoanInfo(),clsTerm, clsOrder);
				ClsTerm postTerm = context.getLoanInfo().getTermMap().get(clsTerm.getTermNo());
				int compareTo = preTerm.getSchdTotalPen().compareTo(postTerm.getSchdTotalPen());
				if(compareTo != 0){
					String loanAdjustId= UUID.randomUUID().toString();

					ledgerCommonUtil.generateLoanLog(preLoan, clsLoan, null, AdjustType.INTEREST_AND_LATE_FEE,
							loanAdjustId, null, loanAdjustId,null,Lists.newArrayList(postTerm.getTermNo()));
					ledgerCommonUtil.generateTermLog(preTerm, postTerm, AdjustType.INTEREST_AND_LATE_FEE, loanAdjustId,null,loanAdjustId);
					// 联合贷拆分子借据
					jointLoanService.generateJointLoanSubLoan(loanAdjustId, clsLoan);
				}

			}
		});

	}
}
