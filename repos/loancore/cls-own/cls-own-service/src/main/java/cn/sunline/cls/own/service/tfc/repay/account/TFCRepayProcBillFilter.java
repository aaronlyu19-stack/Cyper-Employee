package cn.sunline.cls.own.service.tfc.repay.account;

import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.sunline.cls.base.facility.constants.FlowNodeConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.migrate.TermLogSpecFiled;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.facility.util.BeanConverterUtils;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.*;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.StmtStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;

/**
 * @Author: Qin Ling
 * @Description: 账单制还款入账业务逻辑处理
 * @Date:Create：in 2020/4/26 11:30
 */
public class TFCRepayProcBillFilter extends AbstractProcessFilter<ClsTxnContext<RepayIncomeReq, RepayIncomeResp>> {
	@Autowired
	private TxnManager txnManager;

	@Autowired
	private LoadService loadService;

	@Autowired
	private ParamManager paramService;

	@Autowired
	private RClsOrder rclsOrder;

	@Autowired
	private RClsLoan rClsLoan;

	@Autowired
	private LedgerCommonUtil ledgerCommonUtil;
	@Autowired
	private JointLoanService jointLoanService;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsTerm qClsTerm = QClsTerm.clsTerm;
	@Autowired
	private TermExtManager termExtManager;

	@Override
	@FlowNode(nodeId = FlowNodeConstants.EXECUTE_INCOME,contextSourceType= ContextSourceType.MANUAL_SET)
	public ExecuteStatus process(ClsTxnContext<RepayIncomeReq, RepayIncomeResp> context) {
		RepayIncomeReq reqInfo = context.getReqInfo();
		FlowTraceContextThreadLocal.addNo(reqInfo.getOrigExtBizOrderId());
		FlowTraceContextThreadLocal.addUid(reqInfo.getUid());
		Map<String, ClsOrder> orderMap = new HashMap<>();
		String stmtNo = reqInfo.getStmtNo();
		Coupon coupon = reqInfo.getCoupon();
		List<String> billNoList = reqInfo.getBillNoList();
		if (!isStmt(billNoList, stmtNo)) {
			return ExecuteStatus.CONTINUE;
		}
		LoanInfo info = context.getLoanInfo();
//		billNoList = info.getBillNos();
		orderMap = info.getOrderMap();
		// 账单信息
		ClsStmt clsStmt = context.getLoanInfo().getClsStmt();
		List<IncomeBo> repayIncomeBos = reqInfo.getRepayIncomeBos();
		// 按number排序
		Collections.sort(repayIncomeBos, new Comparator<IncomeBo>() {
			@Override
			public int compare(IncomeBo o1, IncomeBo o2) {
				return o1.getIncomeNo().compareTo(o2.getIncomeNo());
			}
		});

		Map<String, Map<String, ClsTerm>> mapInfo = context.getMapInfo();// 获取分期
		//保存本次实际入账的借据号集合
		Set<String> stringSet = new HashSet<>();
		//保存本次入账已处理的提前结清减免金额，兼容处理同一借据号，有多个提前结清减免金额，导致重复入账
		Set<String> earlySettleBillNoSet = new HashSet<>();
		for (IncomeBo incomeBo : repayIncomeBos) {
			/*-------------------------------------------台账----------------------------------------------------*/
			String loanAdjustId = incomeBo.getExtBizOrderId();//还款入账流水号

			/*-------------------------------------------台账----------------------------------------------------*/
			String extBizOrderId = incomeBo.getExtBizOrderId();
			// 处理的借据
			List<IncomeOrderTrial> incomeOrderTrialList = incomeBo.getIncomeOrderTrialList();
			for (IncomeOrderTrial incomeOrderTrial : incomeOrderTrialList) {
				String billNo = incomeOrderTrial.getBillNo();
				stringSet.add(billNo);
				/*-------------------------------------------台账----------------------------------------------------*/
				ClsLoan clsLoan = context.getLoanMap().get(billNo);
				ClsLoan preLoan = new ClsLoan();
				preLoan.fillValueFromBO(clsLoan.toBO());
				String logUnionId = UUID.randomUUID().toString();
				List<Integer> termNos = Lists.newArrayList();
				List<IncomePlanTrial> incomePlanTrialList = incomeOrderTrial.getIncomePlanTrialList();
				for (IncomePlanTrial planTrial : incomePlanTrialList) {
					ClsTerm preTerm = new ClsTerm();
					ClsTerm clsTerm = info.getTermIdMap().get(planTrial.getTermId());
					preTerm.fillValueFromBO(clsTerm.toBO());
					mapInfo.get(billNo).put(planTrial.getTermId(), preTerm);
				}

				/*-------------------------------------------台账----------------------------------------------------*/
				ClsOrder clsOrder = orderMap.get(billNo);
				if (Objects.isNull(clsOrder)) {
					RespCode.E_001.exception("借据号" + billNo + "数据在本账期内不存在或已还清");
				}
				ClsOrder newClsOrder = new ClsOrder();
				BeanConverterUtils.orderToNewOrder(clsOrder, newClsOrder);
				newClsOrder.setExtBizOrderId(extBizOrderId);
				newClsOrder.setCoupInfo(KC.json.serializerNoNull(coupon));
				newClsOrder.setRepayInfo(KC.json.serializerNoNull(incomeOrderTrial));
				newClsOrder.setPayChannel(incomeBo.getChannel());
				newClsOrder.setDealAmt(incomeOrderTrial.getRepayAmount());
				String repayInfo = KC.json.serializerNoNull(incomeOrderTrial.getIncomePlanTrialList());
//				ClsLoan clsLoan = loadService.loadLoan(context, billNo);
				BigDecimal earlySettleAmount = incomeOrderTrial.getEarlySettleAmount();
				if(!earlySettleBillNoSet.contains(billNo)){
					if (earlySettleAmount != null && earlySettleAmount.compareTo(BigDecimal.ZERO) > 0) {
						earlySettleBillNoSet.add(billNo);
						BigDecimal settWavAmt = clsLoan.getSettWavAmt();
						if (settWavAmt == null) {
							clsLoan.setSettWavAmt(earlySettleAmount);
						} else {
							clsLoan.setSettWavAmt(clsLoan.getSettWavAmt().add(earlySettleAmount));
						}
					}
				}
				context.getLoanInfo().setLoan(clsLoan);

				//2020-10-19;解决宽限期内跨日入账不计罚息的问题
				context.getLoanInfo().setLockOrderDate(clsOrder.getSetupDate());

				loadService.loadContr(context.getLoanInfo(), clsLoan.getLoanAcctNo());
				paramService.loadProduct(clsLoan.getProductCd(), context.getLoanInfo());
				loadService.retrieveTermByBillNoNotTermId(context, billNo);
//				context.getLoanInfo().setTermMap(info.getTermsMap().get(billNo));
				// 生成交易入账
				context.getLoanInfo().setOrder(newClsOrder);
				txnManager.postingTxnSH(context.getLoanInfo(), newClsOrder, repayInfo);
				context.getLoanMap().put(clsLoan.getBillNo(), clsLoan);
				newClsOrder.setOrderStatus(OrderStatus.S);
				newClsOrder.setSendTime(context.getLoanInfo().getProcessDate());
				newClsOrder.setRespTime(context.getLoanInfo().getProcessDate());
				newClsOrder.setPostDate(context.getLoanInfo().getProcessDate());
				newClsOrder.setDealTime(context.getLoanInfo().getProcessDate());
				newClsOrder.setSetupDate(context.getLoanInfo().getProcessDate());
				newClsOrder.setPostDate(context.getLoanInfo().getProcessDate());
				rclsOrder.save(newClsOrder);
				/*-------------------------------------------台账----------------------------------------------------*/
				ClsLoan postLoan = info.getLoan();
				LoanLogSpecFiled logSpecFiled = new LoanLogSpecFiled();
				logSpecFiled.setDockingIncomeDate(Optional.ofNullable(incomeBo.getDockingIncomeDate()).orElse(new Date()));

				for (IncomePlanTrial planTrial : incomePlanTrialList) {
					ClsTerm preTerm = mapInfo.get(billNo).get(planTrial.getTermId());
					ClsTerm postTerm = info.getTermIdMap().get(planTrial.getTermId());
					TermLogSpecFiled filed = new TermLogSpecFiled();
					filed.setAmount(planTrial.getRepayAmount());
					filed.setPayChannel(incomeBo.getChannel());
					// 处理分期扩展信息
					ClsTermExt termExt = termExtManager.findTermExt(planTrial.getTermId());
					if (termExt != null) {
						ClsTermExt preClsTermExt = new ClsTermExt();
						preClsTermExt.fillValueFromBO(termExt.toBO());
						ClsTermExt postTermExt = termExtManager.handleTermExtAdjust(termExt, planTrial.getAdjustAmountInfoMap());
						ledgerCommonUtil.generateTermLog(preTerm, postTerm, AdjustType.REPAY, loanAdjustId,
								filed,logUnionId,preClsTermExt,postTermExt);
						termNos.add(preTerm.getTermNo());
					} else {
						ledgerCommonUtil.generateTermLog(preTerm, postTerm, AdjustType.REPAY, loanAdjustId,
								filed,logUnionId);
						termNos.add(preTerm.getTermNo());
					}

				}
				ledgerCommonUtil.generateLoanLog(preLoan, postLoan, newClsOrder, AdjustType.REPAY,
						loanAdjustId, logSpecFiled, logUnionId,null,termNos);
				// 联合贷拆分子借据
				jointLoanService.generateJointLoanSubLoan(logUnionId, postLoan);
				/*-------------------------------------------台账----------------------------------------------------*/
			}
		}
		//保存更新后的借据信息
		context.getLoanMap().values().forEach(clsLoan->{
			if(stringSet.contains(clsLoan.getBillNo())){
				rClsLoan.saveAndFlush(clsLoan);
			}
		});
		// 更新账单状态
		// 期供信息
		List<ClsTerm> termList = context.getLoanInfo().getTermList();
		Boolean isStatus = true;
		for (ClsTerm clsTerm : termList) {
			TermStatus termStatus = clsTerm.getTermStatus();
			if (termStatus == TermStatus.O) {
				if (clsStmt.getStmtStatus() != StmtStatus.D) {
					clsStmt.setStmtStatus(StmtStatus.D);
					loadService.saveClsStmt(clsStmt);
				}
				isStatus = false;
				break;
			}
			if (!termStatus.isEnd()) {
				isStatus = false;
				break;
			}
		}
		if (isStatus) {
			clsStmt.setRepayStatus(RepayStatus.S.name());
			loadService.saveClsStmt(clsStmt);
		}
		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 判断是否为账单制；
	 * 
	 * @param billNoList
	 * @param stmtNo
	 * @return 账单制返回true，订单制返回false
	 */
	private boolean isStmt(List<String> billNoList, String stmtNo) {
		if ((Objects.isNull(billNoList) || billNoList.isEmpty()) && !Objects.isNull(stmtNo)) {
			return true;
		}
		return false;
	}
}
