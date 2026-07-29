package cn.sunline.cls.own.facility.compen;

import static cn.sunline.cls.param.enums.CompenReason.R;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import cn.sunline.cls.base.facility.attach.SettleItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.trial.LoanSettleTrial;
import cn.sunline.cls.base.facility.trial.LoanSettleTrialItem;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.server.repos.RClsFundCompenOrder;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.QClsFundCompenOrder;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.CompenOrderStatus;
import cn.sunline.cls.param.enums.CompenReason;
import cn.sunline.cls.param.enums.CompenTriggerType;
import cn.sunline.cls.param.enums.CompenType;
import cn.sunline.cls.param.enums.DepositPostMethod;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * CompenManager
 *
 * @author mengfs
 * @date 2017/7/13
 */
@Service
public class CompenManager {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RClsFundCompenOrder rClsFundCompenOrder;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private TxnManager txnManager;
	//	@Autowired
//	private LoanActionHandler actionHandler;
	@Autowired
	private ActionHandler actionHandler;
	@Autowired
	private TermManager termManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private ParamManager paramManager;
	@Autowired
	private ContrInquirer contrInquirer;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LoanSettleTrial loanSettleTrial;
	@Autowired
	private RClsLoan rClsLoan;
	@Autowired
	private RClsTerm rClsTerm;

	/**
	 * 创建并保存代偿订单
	 *
	 * @param product
	 * @param loan
	 * @param compenType
	 * @param termNo
	 * @param trial
	 * @param bizDate
	 * @param exBizOrderId
	 * @param reason
	 * @return
	 */
	public ClsFundCompenOrder newClsFundCompenOrder(Product product, ClsLoan loan, CompenType compenType, Integer termNo, LoanSettleTrialItem trial, Date bizDate, String exBizOrderId, CompenReason reason) {

		ClsFundCompenOrder compenOrder = new ClsFundCompenOrder();

		compenOrder.setLoanAcctNo(loan.getLoanAcctNo());
		compenOrder.setBillNo(loan.getBillNo());
		compenOrder.setCompenType(compenType);
		compenOrder.setCompenTermNo(termNo);
		compenOrder.setCompenAmt(trial.getTotSettAmt());
		compenOrder.setCompenPrin(trial.getPastPrin().add(trial.getUnStmtPrin()));
		compenOrder.setCompenInt(trial.getPastInt().add(trial.getCurrTermInt()));
		compenOrder.setCompenOrderStatus(CompenOrderStatus.U);
		compenOrder.setSetupDate(bizDate);
		compenOrder.setPostingFlag(PostingFlag.FFF);
		compenOrder.setPostDate(null);
		compenOrder.setClearStatus(ClearStatus.U);
		compenOrder.setClearDate(null);
		compenOrder.setClearMemo(null);
		compenOrder.setPartnerCd(getCompenCd(loan));
		compenOrder.setPartnerType(loan.getCompenPartnerType());
		compenOrder.setIsNeedAudit(product.isNeedAuditCompen);
		compenOrder.setCompenReason(reason); // 必输项

		if (reason != null && reason == R) compenOrder.setCompenType(CompenType.LR);

		compenOrder.setAttachInfo(KC.json.serializerNoNull(new SettleItem(trial)));

		// 保存
		em.persist(compenOrder);

		// 更新外部订单号
		compenOrder.setExFundCompenId(exBizOrderId == null ? compenOrder.getFundCompenId().toString() : exBizOrderId);

		return compenOrder;
	}

	/**
	 * 判断借据是否需要代偿
	 *
	 * @param product
	 * @param loanCompenOverDueDays
	 * @param loanCompenAgeCode
	 * @param loanCompenCnt
	 * @return
	 */
	public CompenTriggerType isLoanCompen(Product product, String loanCompenOverDueDays, String loanCompenAgeCode, String loanCompenCnt) {
		// 获取借据代偿触发器
		if (product.compenTigger == null) return null;

		List<CompenTriggerType> defList = CompenTriggerType.getloanCompen(product.compenTigger.keySet());

		for (CompenTriggerType def : defList) {
			boolean b = defValueCompareTo(def, product.compenTigger.get(def), loanCompenOverDueDays, loanCompenAgeCode, loanCompenCnt, null, null);
			logger.debug("代偿触发条件：条件[{}],原因[{}],参数[{}],逾期天数[{}],账龄[{}],代偿次数[{}]", def.name(), def.getReason(), product.compenTigger.get(def), loanCompenOverDueDays, loanCompenAgeCode, loanCompenCnt);
			if (b) return def;
		}
		return null;
	}

	/**
	 * 判断期供是否需要代偿
	 *
	 * @param product
	 * @param termCompenOverDueDays
	 * @param termCompenAgeCode
	 * @return
	 */
	public CompenTriggerType isTermCompen(Product product, List<CompenTriggerType> compenTriggerTypeList, String termCompenOverDueDays, String termCompenAgeCode) {
		// 获取期供代偿触发器
		for (CompenTriggerType def : compenTriggerTypeList) {
			boolean b = defValueCompareTo(def, product.compenTigger.get(def), null, null, null, termCompenOverDueDays, termCompenAgeCode);
			if (b) return def;
		}
		return null;
	}

	protected boolean defValueCompareTo(CompenTriggerType def, String compenValue, String loanCompenOverDueDays, String loanCompenAgeCode, String loanCompenCnt, String termCompenOverDueDays, String termCompenAgeCode) {
		switch (def) {
			case LC:
				return loanCompenCnt.compareTo(compenValue) >= 0;
			case LA:
				return loanCompenAgeCode.compareTo(compenValue) >= 0;
			case LD:
				return loanCompenOverDueDays.compareTo(compenValue) >= 0;
			case TA:
				return termCompenAgeCode.compareTo(compenValue) >= 0;
			case TD:
				return termCompenOverDueDays.compareTo(compenValue) >= 0;
			default:
				RespCode.E_000.exception("参数类型错误");
				return false;
		}
	}

	/**
	 * 根据代偿类型获取编号
	 *
	 * @param loan
	 * @return
	 */
	public String getCompenCd(ClsLoan loan) {
		switch (loan.getCompenPartnerType()) {
			case G:
				return loan.getGuarPartnerCd();
			case A:
				return loan.getAgentPartnerCd();
			case R:
				return ""; //TODO
			default:
				RespCode.E_000.exception("参数类型错误" + loan.getCompenPartnerType());
		}
		return null;
	}

	/**
	 * 生成代偿订单、reg、保存试算结果
	 *
	 * @param loan
	 * @param bizDate
	 * @param reason
	 */
	public ClsFundCompenOrder preLoanCompen(ClsLoan loan, Date bizDate, String exBizOrderId, CompenReason reason) {
		LoanInfo info = new LoanInfo();
		info.setProcessDate(bizDate);
		info.setBatch(true);

		ClsLoanAcct contr = contrInquirer.findContrByContrNo(loan.getLoanAcctNo());
		List<ClsTerm> allTerms = loanInquirer.findTermByBillNo(loan.getBillNo());
		List<ClsLoanFeeDef> loanFeeDefList = loanInquirer.findLoanFeeDefList(loan.getBillNo());
		Map<String, ClsTermFee> termFeeMap = loanInquirer.findTermFeeByBillNo(loan.getBillNo());
		Product product = paramManager.loadProduct(loan.getProductCd());
		paramManager.loadProductSub(loan.getProductSubCd(), info);
		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		Map<Integer, BalSheet> balSheetMap = Maps.newHashMap();
		List<ClsTerm> termList = Lists.newArrayList();
		List<ClsTerm> paidOutTermList = new ArrayList<ClsTerm>();
		int currTerm = loan.getTermNo();

		for (ClsTerm term : allTerms) {
			balSheetMap.put(term.getTermNo(), acctingManager.getBalSheet(term, info.getProcessDate(), info.isBatch()));

			termMap.put(term.getTermNo(), term);
			if (term.getTermNo() < currTerm) {
				termList.add(term);
			}

			if (term.getTermType().isXfrOut()) {
				info.setXfrOutTerm(term);
				continue;
			}

			if (term.getTermStatus().isEnd()) {
				paidOutTermList.add(term);
			}
		}

		termList.remove(info.getXfrOutTerm());
		termList.removeAll(paidOutTermList);

		// 生成loanReg------没有赋值exBizOrderId和txnFeeAmt，需要在订单和试算后补充
		ClsLoanReg loanReg = loanManager.newLoanReg(contr, loan.getBillNo(), loan.getLoanPrin(), exBizOrderId, loan.getRepayMethod(), LoanAction.P, null, null, null, null,
				product.isNeedAuditCompen, null, info);

		/*
		 * ProcessDate
		 * Loan
		 * LoanReg
		 * TermList
		 * LoanFeeDefList
		 * TermFeeMap
		 * ProductSub
		 * Product
		 */
		info.setLoan(loan);
		info.setLoanReg(loanReg);
		info.setTermMap(termMap);
		info.setTermList(termList);
		info.setLoanFeeDefList(loanFeeDefList);
		info.setTermFeeMap(termFeeMap);
		info.setProduct(product);
		info.setCurrTerm(termMap.get(currTerm));

		// 1.试算全额代偿金额
		LoanSettleTrialItem trial = loanSettleTrial.trialCompen(info);

		if (trial != null && trial.getTotSettAmt().compareTo(BigDecimal.ZERO) > 0) {
			// 新建代偿
			ClsFundCompenOrder compenOrder = this.newClsFundCompenOrder(product, loan, CompenType.LC, info.getCurrTerm().getTermNo(), trial, bizDate, exBizOrderId, reason);
			// 更新reg代偿订单号和手续费
			loanReg.setExBizOrderId(compenOrder.getExFundCompenId());
			loanReg.setTxnFeeAmt(trial.getCurrTxnFee());
			loanReg.setOrderId(compenOrder.getFundCompenId());
			loanReg.setAttachInfo(compenOrder.getAttachInfo());
			em.persist(loanReg);
			return compenOrder;
		} else {
			logger.debug("借据{}代偿金额试算等于零{}", loan.getBillNo(), trial.getTotSettAmt());
		}
		return null;
	}

	/**
	 * 计算期供代偿金额
	 *
	 * @param term
	 * @param bizDate
	 * @return
	 */
	public LoanSettleTrialItem calcTermCompenAmt(ClsTerm term, Date bizDate) {
		BigDecimal compenAmt = term.getTermStatus().isOverDue() ? termManager.getTermBalWithAcru(term, bizDate) : term.getSchdAmt();

		LoanSettleTrialItem item = new LoanSettleTrialItem();
		item.init();
		item.setTotSettAmt(compenAmt);
		item.setPastInt(termManager.getTotalInt(term));
		if (term.getPmtDueDate().compareTo(bizDate) >= 0) {
			item.setPastPrin(term.getSchdPrin());
		} else {
			item.setPastPrin(term.getPastPrin().add(term.getCtdPrin()));
		}
		return item;
	}

	/**
	 * 计算最后一期逾期后的代偿金额
	 *
	 * @param loan
	 * @param currTerm
	 */
	public LoanSettleTrialItem calcOverDueLoanCompenAmt(ClsLoan loan, ClsTerm currTerm) {
		LoanSettleTrialItem item = new LoanSettleTrialItem();
		BigDecimal compenAmt = loan.getOverDueAmt().subtract(loan.getDepositBal());
		item.init();
		item.setTotSettAmt(compenAmt);
		item.setPastInt(loan.getOverDueInt());
		item.setPastPrin(loan.getOverDuePrin());
		item.setCurrTxnFee(BigDecimal.ZERO);//手续费=0
		return item;
	}

	/**
	 * 借据代偿
	 *
	 * @param loan
	 * @param product
	 * @param bizDate
	 * @return
	 */
	public CompenTriggerType checkLoanCompenTrigger(ClsLoan loan, Product product, Date bizDate) {
		// loan条件1：
		Integer loanOverDueDays = DateUtils.getOverDueDays(loan.getOverDueDate(), bizDate, false);
		// loan条件2：
		loan.getAgeCd();
		// loan条件3：
		long compenOrderCount = this.findCompenByBillNo(loan.getBillNo());

		// 判断借据是否全额代偿
		return this.isLoanCompen(product, loanOverDueDays + "", loan.getAgeCd(), compenOrderCount + "");
	}

	/**
	 * 根据billNo查询代偿订单
	 *
	 * @param billNo
	 * @return
	 */
	public long findCompenByBillNo(String billNo) {
		return rClsFundCompenOrder.count(QClsFundCompenOrder.clsFundCompenOrder.billNo.eq(billNo));
	}

	public void compenPosting(ClsFundCompenOrder compenOrder, Date bizDate) {
		if (compenOrder != null) {
			if (KC.Enum.in(compenOrder.getCompenType(), CompenType.LR, CompenType.LC)) {
				compenLoanPosting(compenOrder, bizDate);
			}
			if (KC.Enum.in(compenOrder.getCompenType(), CompenType.TC)) {
				compenTermPosting(compenOrder, bizDate);
			}
		}
	}

	protected void compenLoanPosting(ClsFundCompenOrder compenOrder, Date bizDate) {
		/* ProcessDate<br>
		 * Loan<br>
		 * LoanReg<br>
		 * TermList<br>
		 * LoanFeeDefList<br>
		 * TermFeeMap<br>
		 * ProductSub<br>
		 * Product<br>
		 */
		LoanInfo info = new LoanInfo();

		ClsLoan loan = loanInquirer.findLoanByBillNo(compenOrder.getBillNo());
		ClsLoanAcct contr = contrInquirer.findContrByContrNo(loan.getLoanAcctNo());
		ClsLoanReg loanReg = loanInquirer.findLoanRegByOrderId(compenOrder.getFundCompenId());
		List<ClsTerm> termList = loanInquirer.findTermByBillNo(compenOrder.getBillNo());
		List<ClsLoanFeeDef> loanFeeDefList = loanInquirer.findLoanFeeDefList(compenOrder.getBillNo());
		Map<String, ClsTermFee> termFeeMap = loanInquirer.findTermFeeByBillNo(compenOrder.getBillNo());
		Product product = paramManager.loadProduct(loan.getProductCd());
		paramManager.loadProductSub(loan.getProductSubCd(), info);

		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		for (ClsTerm term : termList) termMap.put(term.getTermNo(), term);

		info.setProcessDate(bizDate);
		info.setContr(contr);
		info.setLoan(loan);
		info.setLoanReg(loanReg);
		info.setTermList(termList);
		info.setTermMap(termMap);
		info.setCurrTerm(termMap.get(loan.getTermNo()));
		info.setLoanFeeDefList(loanFeeDefList);
		info.setTermFeeMap(termFeeMap);
		info.setProduct(product);
		info.setCompenOrder(compenOrder);
		info.setBatch(false);// 代偿入账使用联机日期
		SettleItem attachInfo = KC.json.reSerializerNoNull(loanReg.getAttachInfo(), SettleItem.class);
		info.setAttachInfo(attachInfo);
		LoanSettleTrialItem trial = attachInfo.getItem();

		/**
		 * 执行借据代偿逻辑
		 */
		//if(loanReg.getLoanRegStatus()!= LoanRegStatus.P){
		//	throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"无效贷款注册信息,loanRegId["+loanReg.getLoanRegId()+"]");
		//}

		// 1.代偿入账
		if (trial.getPreCompen() && KC.date.truncatedDateCompareTo(info.getProcessDate(), loan.getExpireDate()) < 1) {
			logger.debug("全额代偿，开始结清");
			actionHandler.excute(info);
		} else {
			logger.debug("跨账单日回盘，入溢缴款");
			info.setPostMethod(DepositPostMethod.D);
			info.getLoanReg().setLoanRegStatus(LoanRegStatus.S);
			info.getLoanReg().setActionDate(bizDate);
			txnManager.postingTxn(info, compenOrder, null);
			//txnManager.postingTxn(info, TxnCode.T821, compenOrder.getCompenAmt(), null);
		}
		// 更新loan
		loanManager.statLoan(info);
		// 还清后更新借据状态=已代偿
		if (info.getLoan().getLoanStatus() == LoanStatus.S) {
			logger.debug("借据已还清，更新借据状态=已代偿，");
			info.getLoan().setLoanStatus(LoanStatus.C);
			compenOrder.setPostingFlag(compenOrder.getPostingFlag() == PostingFlag.FFF ? PostingFlag.F00 : compenOrder.getPostingFlag());
			compenOrder = rClsFundCompenOrder.save(compenOrder);
			loan = rClsLoan.save(info.getLoan());
			info.setLoan(loan);
			logger.debug("按借据代偿订单入账结果：借据{},订单号{},订单状态{},入账码{}", compenOrder.getBillNo(), compenOrder.getFundCompenId(), compenOrder.getCompenOrderStatus(), compenOrder.getPostingFlag());
		}
	}

	protected void compenTermPosting(ClsFundCompenOrder compenOrder, Date bizDate) {
		LoanInfo info = new LoanInfo();

		ClsLoan loan = loanInquirer.findLoanByBillNo(compenOrder.getBillNo());
		ClsLoanAcct contr = contrInquirer.findContrByContrNo(loan.getLoanAcctNo());
		ClsLoanReg loanReg = loanInquirer.findLoanRegByExBizOrderId(compenOrder.getFundCompenId().toString());
		List<ClsTerm> termList = loanInquirer.findTermByBillNo(compenOrder.getBillNo());
		List<ClsLoanFeeDef> loanFeeDefList = loanInquirer.findLoanFeeDefList(compenOrder.getBillNo());
		Map<String, ClsTermFee> termFeeMap = loanInquirer.findTermFeeByBillNo(compenOrder.getBillNo());
		Product product = paramManager.loadProduct(loan.getProductCd());
		paramManager.loadProductSub(loan.getProductSubCd(), info);
		ClsTerm currTerm = null;

		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();

		for (ClsTerm term : termList) {
			termMap.put(term.getTermNo(), term);
			if (term.getTermNo() == compenOrder.getCompenTermNo()) currTerm = term;
		}

		info.setProcessDate(bizDate);
		info.setContr(contr);
		info.setLoan(loan);
		info.setLoanReg(loanReg);
		info.setTermList(termList);
		info.setTermMap(termMap);
		info.setCurrTerm(currTerm);
		info.setLoanFeeDefList(loanFeeDefList);
		info.setTermFeeMap(termFeeMap);
		info.setProduct(product);
		info.setCompenOrder(compenOrder);
		info.setBatch(false);// 代偿入账使用联机日期

		info.setPostMethod(DepositPostMethod.C);
		txnManager.postingTxn(info, compenOrder, null);
		//txnManager.postingTxn(info, TxnCode.T822, compenOrder.getCompenAmt(), null);

		// 更新loan
		loanManager.statLoan(info);
		// 还清后更新借据状态=已代偿
		compenOrder = rClsFundCompenOrder.save(info.getCompenOrder());

		currTerm = info.getTermMap().get(compenOrder.getCompenTermNo());
		if (currTerm != null) {
			// 当期还款成功后更新[已代偿]状态
			currTerm.setTermStatus(currTerm.getTermStatus().isEnd() ? TermStatus.C : currTerm.getTermStatus());
			rClsTerm.save(currTerm);
		}

		logger.debug("按期代偿订单入账结果：借据{},订单号{},订单状态{},入账码{}", compenOrder.getBillNo(), compenOrder.getFundCompenId(), compenOrder.getCompenOrderStatus(), compenOrder.getPostingFlag());
	}
}