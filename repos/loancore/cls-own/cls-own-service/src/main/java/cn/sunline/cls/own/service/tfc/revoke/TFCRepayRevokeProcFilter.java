package cn.sunline.cls.own.service.tfc.revoke;

import cn.sunline.cls.base.facility.common.RepayCommonService;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.manager.NegotiateManager;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.migrate.TermLogSpecFiled;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.trial.IncomeOrderRevokeTrial;
import cn.sunline.cls.base.facility.trial.IncomePlanRevokeTrial;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.facility.util.StreamUtil;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.comm.respcode.RepayRespCode;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.revoke.proto.TFCRepayRevokeReq;
import cn.sunline.cls.own.service.api.tfc.revoke.proto.TFCRepayRevokeResp;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class TFCRepayRevokeProcFilter extends AbstractProcessFilter<ClsTxnContext<TFCRepayRevokeReq, TFCRepayRevokeResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInquirer loanInquirer;

    @Autowired
    private ParamManager paramManager;

    @Autowired
    private LoadService loadService;
    
    @Autowired
    private TxnManager txnManager;
    
    @Autowired
	private TermManager termManager;
    
    @Autowired
    private RClsOrder rclsOrder;

	@Autowired
	private SystemStatusService globalManagementService;
    
    @Autowired
	private LedgerCommonUtil ledgerCommonUtil;
	@Autowired
	private JointLoanService jointLoanService;

    @Autowired
	private LoanCutMsgManager loanCutMsgManager;

	@Autowired
	private RepayCommonService repayCommonService;

	@Autowired
	private TermExtManager termExtManager;

	@Autowired
	private AccountService accountService;

	@Autowired
	private NegotiateManager negotiateManager;


	@Override
    @Transactional
    public ExecuteStatus process(ClsTxnContext<TFCRepayRevokeReq, TFCRepayRevokeResp> context) {
        TFCRepayRevokeReq req = context.getReqInfo();
        String loanAdjustId = req.getRevokeBizOrderId();

        logger.debug("还款撤销开始：撤销流水号：["+loanAdjustId+"]");
        TFCRepayRevokeResp resp = context.getRespInfo();

		// 获取原入账试算数据并按订单分组
		Map<String, IncomeOrderTrial> incomeOrderTrialMap = context.getClsOrderList().stream()
				.map(ClsOrder::getRepayInfo)
				.map(repayInfo -> JSONObject.parseObject(repayInfo, IncomeOrderTrial.class))
				.filter(StreamUtil.distinctByKey(IncomeOrderTrial::getBillNo))
				.collect(Collectors.toMap(IncomeOrderTrial::getBillNo, incomeOrderTrial -> incomeOrderTrial));

		List<String> billNoList = new ArrayList<>();
		context.getLoanInfo().setProcessDate(globalManagementService.getSystemStatus().getBizDateTime());
		List<IncomeOrderRevokeTrial> incomeOrderRevokeTrialList = req.getIncomeOrderRevokeTrial();
		Map<String, HashSet<String>> messageMap = new HashMap<>();
		for (IncomeOrderRevokeTrial incomeOrderRevokeTrial:incomeOrderRevokeTrialList) {
			String billNo = incomeOrderRevokeTrial.getBillNo();
			ClsOrder clsOrder = new ClsOrder();
			clsOrder.setExtBizOrderId(req.getRevokeBizOrderId());
			clsOrder.setOrigOrderId(req.getExtBizOrderId());
			clsOrder.setRepayInfo(KC.json.serializerNoNull(incomeOrderRevokeTrial));
			clsOrder.setPayChannel(context.getClsOrderList().get(0).getPayChannel());
			clsOrder.setOrg(KC.threadLocal.getCurrentOrg());
			clsOrder.setOrderType(OrderType.REPAY_REVOKE);
			clsOrder.setDealTime(context.getLoanInfo().getProcessDate());
			clsOrder.setSetupDate(context.getLoanInfo().getProcessDate());
			clsOrder.setDealAmt(incomeOrderRevokeTrial.getRepayAmount());
			clsOrder.setOrderId(SimpleUUIDUtils.generator());
			clsOrder.setWorkOrderType(context.getClsOrderList().get(0).getWorkOrderType());
			//添加对应还款入账时的优惠券信息
			clsOrder.setCoupInfo(context.getClsOrderList().get(0).getCoupInfo());
			String repayInfo = KC.json.serializerNoNull(incomeOrderRevokeTrial.getIncomePlanRevokeTrial());
			ClsLoan clsLoan = loadService.loadLoan(context, billNo);
			if(messageMap.containsKey(clsLoan.getUid())){
				HashSet<String> bizType=messageMap.get(clsLoan.getUid());
				bizType.add(clsLoan.getBusinessType());
				messageMap.put(clsLoan.getUid(), bizType);
			}else{
				HashSet<String> bizType=new HashSet<>();
				bizType.add(clsLoan.getBusinessType());
				messageMap.put(clsLoan.getUid(), bizType);
			}
			
			//调台账数据处理   获取前值
			String logUnionId = UUID.randomUUID().toString();
			List<Integer> termNos = Lists.newArrayList();
			ClsLoan preClsLoan = new ClsLoan();
			preClsLoan.fillValueFromBO(clsLoan.toBO());
			context.getLoanInfo().setLoan(clsLoan);
			Map<String,ClsTerm> preTermList = new HashMap<>();
			Map<Integer,ClsTerm> preTermMap = new HashMap<>();
			Map<String,Map<String,BigDecimal>> amtMap = new HashMap<>();
			//加载分期扩展数据并生成快照
			Map<String, ClsTermExt> clsTermExtMap = this.loadTermExtInfo(context, incomeOrderRevokeTrial, billNo, clsLoan);
			Map<String, ClsTermExt> preClsTermExts = this.getPreClsTermExts(clsTermExtMap, incomeOrderRevokeTrial);
			
			for(IncomePlanRevokeTrial trial: incomeOrderRevokeTrial.getIncomePlanRevokeTrial()){
				ClsTerm clsTerm = termManager.findClsTermByBillNoAndTermId(billNo,trial.getTermId());
				ClsTerm preTerm = new ClsTerm();
				preTerm.fillValueFromBO(clsTerm.toBO());
				preTermList.put(trial.getTermId(), preTerm);
				preTermMap.put(preTerm.getTermNo(), preTerm);
				BigDecimal adjustCouponFeeReverse=BigDecimal.ZERO;
				BigDecimal adjustCouponWarrantyFeeReverse=BigDecimal.ZERO;
				BigDecimal prepaymentFee=BigDecimal.ZERO;
				if(null!=trial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.FEE)){
					//优惠券抵用手续费冲销
					adjustCouponFeeReverse=trial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.FEE).getRepayCouponDownValue();
				}
				if(null!=trial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.WARRANTY_FEE)){
					//优惠券抵用担保费冲销
					adjustCouponWarrantyFeeReverse=trial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.WARRANTY_FEE).getRepayCouponDownValue();
				}
				if(null!=trial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.EARLY_SETTLE_FEE)){
					//提前结清手续费需要冲销金额
					prepaymentFee=trial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.EARLY_SETTLE_FEE).getRepayValue();
				}
				Map<String,BigDecimal> changeMap = new HashMap<>();
				changeMap.put("adjustCouponFeeReverse", adjustCouponFeeReverse);
				changeMap.put("adjustCouponWarrantyFeeReverse", adjustCouponWarrantyFeeReverse);
				changeMap.put("prepaymentFee", prepaymentFee);
				amtMap.put(trial.getTermId(), changeMap);
			}
			loadService.loadContr(context.getLoanInfo(),clsLoan.getLoanAcctNo());
			paramManager.loadProduct(clsLoan.getProductCd(),context.getLoanInfo());
			loadService.retrieveTermByBillNo(context,billNo);
			//生成交易入账
			context.getLoanInfo().setOrder(clsOrder);
			context.getLoanInfo().setTermExtMap(clsTermExtMap);
			logger.debug( "撤销金额："+clsOrder.getDealAmt());
			txnManager.postingTxnSHRevoke(context.getLoanInfo(), clsOrder, repayInfo);
			// 结息日期，结息后还款金额等字段回滚
			this.rollbackSettleInfo(context.getLoanInfo(), incomeOrderTrialMap);

			// 协商还款分期计划冲销
			negotiateManager.handleRepayRevoke(incomeOrderRevokeTrial.getBillNo(), incomeOrderRevokeTrial.getIncomeNegotiatePlanRevokeTrial());

			clsOrder.setOrderStatus(OrderStatus.C);
			clsOrder.setClearStatus(ClearStatus.U);
			clsOrder.setUid(clsLoan.getUid());
			clsOrder.setCustId(clsLoan.getUid());
			clsOrder.setPostingFlag(PostingFlag.F00);
			clsOrder.setSendTime(context.getLoanInfo().getProcessDate());
			clsOrder.setRespTime(context.getLoanInfo().getProcessDate());
			clsOrder.setPostDate(context.getLoanInfo().getProcessDate());
			clsOrder.setIsOnline(Indicator.Y);
			clsOrder.setProductCd(clsLoan.getProductCd());
			clsOrder.setBillNo(billNo);
			clsOrder.setLoanAcctNo(clsLoan.getLoanAcctNo());
			rclsOrder.save(clsOrder);
			billNoList.add(billNo);
			//调台账数据处理   获取后值
			ClsLoan postClsLoan = loadService.loadLoan(context, billNo);
			LoanLogSpecFiled filed = new LoanLogSpecFiled();
			filed.setIncomeSerial(req.getExtBizOrderId());
			Optional.ofNullable(postClsLoan.getSubComponentType()).filter(s -> s.contains(BucketConstants.GUARANTEE_FEE)).ifPresent(s -> filed.setUseDoubleGuarantee(true));
			for(Entry<String, ClsTerm> entry : preTermList.entrySet()){
	            String termId=entry.getKey();
	            ClsTerm preTerm=entry.getValue();
	            ClsTerm term = termManager.findClsTermByBillNoAndTermId(billNo,termId);
	            ClsTerm postTerm = new ClsTerm();
	            postTerm.fillValueFromBO(term.toBO());
	            BigDecimal adjustCouponFeeReverse=amtMap.get(termId).get("adjustCouponFeeReverse");
	            BigDecimal adjustCouponWarrantyFeeReverse=amtMap.get(termId).get("adjustCouponWarrantyFeeReverse");
	            BigDecimal prepaymentFee=amtMap.get(termId).get("prepaymentFee");
	            TermLogSpecFiled termFiled = new TermLogSpecFiled();
	            termFiled.setAdjustCouponFeeReverse(adjustCouponFeeReverse);
	            termFiled.setAdjustCouponWarrantyFeeReverse(adjustCouponWarrantyFeeReverse);
	            termFiled.setPrepaymentFee(prepaymentFee);
				// 处理分期扩展信息
				Optional<ClsTermExt> termExtOptional = MapUtil.getOptional(termId, preClsTermExts);
				if (termExtOptional.isPresent()) {
					ClsTermExt preClsTermExt = termExtOptional.get();
					ClsTermExt postTermExt = clsTermExtMap.get(termId);
					ledgerCommonUtil.generateTermLog(preTerm, postTerm, AdjustType.REPAY_REVERSE,
							loanAdjustId, termFiled,logUnionId, preClsTermExt, postTermExt);
					termNos.add(term.getTermNo());
				} else {
					ledgerCommonUtil.generateTermLog(preTerm, postTerm, AdjustType.REPAY_REVERSE,
							loanAdjustId, termFiled,logUnionId);
					termNos.add(term.getTermNo());
				}
	        }
			ledgerCommonUtil.generateLoanLog(preClsLoan, postClsLoan, clsOrder, AdjustType.REPAY_REVERSE,
					loanAdjustId, filed,logUnionId,null,termNos);
			// 联合贷拆分子借据
			jointLoanService.generateJointLoanSubLoan(logUnionId, postClsLoan);
			List<ClsTerm> clsTerms = termManager.findAllTerms(billNo);

			Map<Integer, ClsTerm> termMap = clsTerms.stream().collect(Collectors.toMap(ClsTerm::getTermNo, clsTerm -> clsTerm));
			String logUnionShiftId = UUID.randomUUID().toString();
			if (repayCommonService.hasTermOverDueStageChange(termMap, preTermMap)) {
				// 调台账之前更新loan表的日切逾期状态
				postClsLoan.setCutOverDueStage(postClsLoan.getOverDueStage());
				List<Integer> termNoList = Lists.newArrayList();
				LoanLogSpecFiled logSpecFiled = new LoanLogSpecFiled();
				Optional.ofNullable(postClsLoan.getSubComponentType()).filter(s -> s.contains(BucketConstants.GUARANTEE_FEE)).ifPresent(s -> logSpecFiled.setUseDoubleGuarantee(true));
				// 在判断哪些分期的逾期阶段发生了变化，需一起传给台账系统
				for (Entry<String, ClsTerm> entry : preTermList.entrySet()) {
					//传给台账系统
					ClsTerm preTerm=entry.getValue();
					ClsTerm term = termMap.get(preTerm.getTermNo());
					if (!term.getTermStatus().isEnd()) {
						ledgerCommonUtil.generateTermLog(preTerm, term, AdjustType.SHIFT_EXCEED_STATUS, loanAdjustId,
								null, logUnionShiftId);
						termNoList.add(term.getTermNo());
					}
				}
				ledgerCommonUtil.generateLoanLog(preClsLoan, postClsLoan, null, AdjustType.SHIFT_EXCEED_STATUS,
						loanAdjustId, logSpecFiled, logUnionShiftId,null,termNoList);
				// 联合贷拆分子借据
				jointLoanService.generateJointLoanSubLoan(logUnionShiftId, postClsLoan);
			}
		}
		resp.setBillNoList(billNoList);
		resp.setSuccessInd("S");
		// 发送核心消息操作
		for(String uid:messageMap.keySet()){
			List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
			loanCutMsgManager.sendCutMsg(uid, new ArrayList<>(messageMap.get(uid)), clsLoans);
			//资产接入消息
			loanCutMsgManager.sendApiAssetMsg(uid,clsLoans);
			// ~ 更新账户逾期状态，并发送消息
			accountService.updateAccountOverDueStatusAndSendMessage(uid,Lists.newArrayList(messageMap.get(uid)),clsLoans);
			accountService.updateApiAccountOverDueStatusAndSendMessage(uid, clsLoans);
		}
        return ExecuteStatus.CONTINUE;
    }

	/**
	 * 根据入账试算的对象回滚结息日期，结息后还款金额等字段
	 *
	 * @param loanInfo 订单相关数据
	 * @param incomeOrderTrialMap 还款入账试算数据
	 */
	private void rollbackSettleInfo(LoanInfo loanInfo, Map<String, IncomeOrderTrial> incomeOrderTrialMap) {
		ClsLoan loan = loanInfo.getLoan();
		// 所有还款冲销都需要回滚结息日期字段，灵活还款还需要回滚结清后还款金额字段
		// 还款冲销不允许跳
		MapUtil.getOptional(loan.getBillNo(), incomeOrderTrialMap)
				.ifPresent(orderTrial -> loan.setLastSettleDate(orderTrial.getLastSettleDate()));
		Product product = loanInfo.getProduct();
		if (!Indicator.Y.name().equals(product.getSupportAnyRepayInd())) {
			return;
		}
		MapUtil.getOptional(loan.getBillNo(), incomeOrderTrialMap)
				.ifPresent(incomeOrderTrial -> {
//					loan.setLastSettleDate(incomeOrderTrial.getLastSettleDate());
					loan.setLastSettlePaidInt(incomeOrderTrial.getLastSettlePaidInt());
					loan.setLastSettlePaidGuarFee(incomeOrderTrial.getLastSettlePaidGuarFee());
				});
	}

	/**
	 * 加载分期扩展数据
	 * @param context
	 * @param incomeOrderRevokeTrial
	 * @param billNo
	 * @param clsLoan
	 */
	private Map<String, ClsTermExt> loadTermExtInfo(ClsTxnContext<TFCRepayRevokeReq, TFCRepayRevokeResp> context, IncomeOrderRevokeTrial incomeOrderRevokeTrial, String billNo, ClsLoan clsLoan) {
		List<String> termIds = incomeOrderRevokeTrial.getIncomePlanRevokeTrial().stream().map(IncomePlanRevokeTrial::getTermId).distinct().collect(Collectors.toList());
		List<ClsTermExt> termExts = termExtManager.findTermExts(clsLoan.getUid(), Lists.newArrayList(billNo), termIds);
		if (CollectionUtils.isNotEmpty(termExts)) {
			Map<String, ClsTermExt> clsTermExtMap = termExts.stream().collect(Collectors.toMap(ClsTermExt::getTermId, clsTermExt -> clsTermExt));
			context.getLoanInfo().setTermExtMap(clsTermExtMap);
			// 保存分期扩展对象快照数据
			return clsTermExtMap;
		}
		return Maps.newHashMap();
	}

	/**
	 * 映射出试算对象需要的cls_term_ext对象并备份,如果不存在抛异常
	 * 入账试算返回子成分对象时
	 *
	 * @param termExtMap
	 * @param incomeOrderTrial
	 * @return
	 */
	private Map<String, ClsTermExt> getPreClsTermExts(Map<String, ClsTermExt> termExtMap, IncomeOrderRevokeTrial incomeOrderTrial) {
		Map<String, ClsTermExt> preClsTermExts = Maps.newHashMap();
		List<IncomePlanRevokeTrial> incomePlanTrialList = incomeOrderTrial.getIncomePlanRevokeTrial();
		for (IncomePlanRevokeTrial planTrial : incomePlanTrialList) {
			if (planTrial.getSubAdjustAmountInfoMap() == null || planTrial.getSubAdjustAmountInfoMap().isEmpty()) {
				continue;
			}
			ClsTermExt clsTermExt = MapUtil.getOptional(planTrial.getTermId(), termExtMap).orElseThrow(RepayRespCode.REIC_002::getProcessException);
			ClsTermExt preTerm = new ClsTermExt();
			preTerm.fillValueFromBO(clsTermExt.toBO());
			preClsTermExts.put(planTrial.getTermId(), preTerm);
		}
		return preClsTermExts;
	}
}
