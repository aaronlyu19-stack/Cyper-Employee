package cn.sunline.cls.base.facility.loan.action;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.sunline.cls.base.facility.attach.LoanDefItem;
import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo;
import cn.sunline.cls.base.facility.loan.action.term.BuilderHelper;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.base.facility.manager.LoanSnapshotManager;
import cn.sunline.cls.base.facility.manager.StmtManager;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.util.*;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsStmt;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.base.Joiner;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;

import static cn.sunline.cls.base.facility.manager.LoanSnapshotManager.TermSnapshot;
import static cn.sunline.cls.param.constants.BucketConstants.PRINCIPAL;

/**
 * 固定期限开户
 *
 * @author liruilin
 */
@Service("termQActionAdd")
public class TermQActionAdd extends BaseAction {

	@Autowired
	private BuilderHelper buildHelper;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private ReflectUtils reflectUtils;
	@Autowired
	private DateEvaluator dateEvaluator;
	@Autowired
	private StmtManager stmtManager;
	@Autowired
	private LedgerCommonUtil standingBookCom;
	@Autowired
	private JointLoanService jointLoanService;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RClsLoan rClsLoan;
	@Autowired
	private RClsTerm rClsTerm;
	@Autowired
	private RClsStmt rClsStmt;
	@Autowired
	private TermExtManager termExtManager;
	@Autowired
	private LoanSnapshotManager loanSnapshotManager;
	@Autowired
	private FundProxyUtils fundProxyUtils;
	@Autowired
	private LoanCutMsgManager loanCutMsgManager;

	@Override
	public void process(LoanInfo info, ITermBuilder builder, boolean isTrial) {
		Product product = info.getProduct();
		ProductGroup productGroup = info.getProductGroup();
		Date bizDate = info.getProcessDate();
		// 放款订单
		ClsOrder order = info.getOrder();
		// 超放补建标识
		boolean overRebuildInd = false;

		Boolean adjustFlag=false;
		ClsTerm adjustPreClsTerm=new ClsTerm();
		ClsTerm adjustPostClsTerm=new ClsTerm();
		// 建借据
		ClsLoan loan = loanManager.newLoan(info);
		info.setLoan(loan);

		LoanDefItem item = KC.json.reSerializerNoNull(info.getLoanDef().getAttachInfo(), LoanDefItem.class);

		if (!isTrial) {
			rClsLoan.save(loan);
//			em.persist(loan);

			// 借款交易 不调用入账，直接save交易和会计
			if (order != null) {
				ClsTxn txn = txnManager.saveTxn(order, info);
				txnManager.saveTxnGl(order, info.getLoan(), null, txn, PRINCIPAL, txn.getPostAmt(),
						BalSheet.N, info.getProcessDate());
				// 赋值超放补建标识
				if (ShuHeCommonConstans.OVER_REBUILD.equals(order.getExtOrderType())){
					overRebuildInd = true;
				}
			} else {
				ClsTxn txn = txnManager.saveTxn(info.getLoan(), info.getOrder(), TxnCode.T101, loan.getWithdrawAmt(),
						info.getProcessDate(), info.getProcessTime());
				txnManager.saveTxnGl(info.getOrder(), info.getLoan(), null, txn, PRINCIPAL, txn.getPostAmt(),
						BalSheet.N, info.getProcessDate());
			}

			// 信息更新
			this.updateInfo(info);
		}
		// TODO 调台账逻辑处理
		/**
		 * 生成放款入账clsloanlog表
		 * 参数preClsLoan、postClsLoan
		 * clsorder
		 * 交易类型CREATION、变动流水号uuid、
		 * 订单编号info.getOrder().getOrderid、借据号billNo、
		 */
		//先生成关联流水号id
		String logUnionId=UUID.randomUUID().toString();
		//放款交易的外部流水号
		String loanAdjustId=loan.getExBizOrderId();
		List<Integer> termNos = Lists.newArrayList();
		// 协议化还款计划
		if (info.isRechargeInd()) {
			List<TermSnapshot> termSnapshots = Lists.newArrayList();
			for (ScheduleReq req : info.getScheduleList()) {
				TermSnapshot termSnapshot = new TermSnapshot();
				// 当期期供
				ClsTerm term = termManager.newTerm(loan, TermType.Q, req.getPmtDueDate(), req.getTermNo(),req.getSchdPrin(),
						BigDecimal.ZERO, req.getSchdInt(), bizDate, product);
				try {
					reflectUtils.copyPropsNotNull(req, term);
				} catch (Exception e) {
					RespCode.E_001.exception("字段映射错误");
				}
				// 非账单制的，将账期清空
				if (productGroup.productGroupType != ProductGroupType.Z) {
					term.setStmtNo(null);
				}
				term.setOrigLoanAmt(term.getOrigSchdAmt());
				term.setSchdTotalAmt(term.getSchdAmt());
				// 担保费和资产管理咨询费可能为空,增加非空处理
				term.setUnpaidAmt(term.getUnpaidPrin().add(term.getUnpaidInt())
						.add(Optional.ofNullable(term.getUnpaidGuarFee()).orElse(BigDecimal.ZERO))
						.add(Optional.ofNullable(term.getUnpaidAmcFee()).orElse(BigDecimal.ZERO)));
				loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getUnpaidAmt()));
				loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(term.getSchdAmt()));
				loan.setOrigSchdAmt(loan.getOrigSchdAmt().add(term.getOrigSchdAmt()));
				info.getTermMap().put(term.getTermNo(), term);

				logger.debug("第[{}]期，本金[{}]，利息[{}], 担保费[{}], 资产管理咨询费[{}], 到期还款日[{}]",term.getTermNo(), term.getSchdPrin(), term.getSchdInt(),
						term.getSchdGuaranteeFee(), term.getSchdAmcFee(), KC.date.format(term.getPmtDueDate(),KC.datetimePattern.DATE));

				// 更新借据表日期信息
				this.mergeClsLoan(product, loan, req.getTermNo(), req.getPmtDueDate(), req.getSchdGuaranteeFee(), req.getSchdAmcFee(), info);
				// 超放补建处理
				this.overRebuildProc(bizDate, overRebuildInd, loan, term, info);
				rClsTerm.save(term);
				termSnapshot.setClsTerm(term);

				// 保存/更新账单数据
				if (productGroup.productGroupType == ProductGroupType.Z) {
					ClsStmt clsStmt = stmtManager.mergeClsStmt(loan.getOrg(), loan.getCustId(), loan.getUid(),
							loan.getLoanAcctNo(), req.getPmtDueDate(), info.getContr().getStmtDay(), bizDate, overRebuildInd);
					rClsStmt.save(clsStmt);
				}

				// 处理分期返现金额
				ClsTermExt clsTermExt = null;
				if (this.checkClsTermExtAmt(req, loan.getBank(), loan.getAssetId())) {
					clsTermExt = termExtManager.newClsTermExt(term, req);
					termSnapshot.setClsTermExt(clsTermExt);
				}
				termSnapshots.add(termSnapshot);

				// 生成clstermlog信息
				/**
				 * preClsTerm、postClsTerm
				 * 交易类型CREATION、变动流水号uuid
				 * 针对首期产品免息和首期减N天的产品，需特殊处理
				 */
				if(term.getTermNo()==1){
					//判断是否进行了减免利息或者减免了担保费或减免了资产管理咨询费
					if (MathUtil.anyNotEqualsZero(term.getAdjInt(), term.getAdjGuarFee(), term.getAdjAmcFee())) {
						adjustFlag=true;

						//修改数据
						adjustPostClsTerm.updateFromMap(term.convertToMap());
						adjustPreClsTerm.updateFromMap(term.convertToMap());
						adjustPreClsTerm.setSchdTotalInt(MathUtil.subtract(term.getOrigSchdInt(), term.getCoupInt()));
						adjustPreClsTerm.setUnpaidInt(MathUtil.subtract(term.getOrigSchdInt(), term.getCoupInt()));
						adjustPreClsTerm.setSchdTotalGuarFee(MathUtil.subtract(term.getOrigSchdGuarFee(), term.getCoupGuarFee()));
						adjustPreClsTerm.setUnpaidGuarFee(MathUtil.subtract(term.getOrigSchdGuarFee(), term.getCoupGuarFee()));
						adjustPreClsTerm.setSchdTotalAmcFee(MathUtil.subtract(term.getOrigSchdAmcFee(), term.getCoupAmcFee()));
						adjustPreClsTerm.setUnpaidAmcFee(MathUtil.subtract(term.getOrigSchdAmcFee(), term.getCoupAmcFee()));
						adjustPreClsTerm.setAdjInt(BigDecimal.ZERO);
						adjustPreClsTerm.setAdjGuarFee(BigDecimal.ZERO);
						adjustPreClsTerm.setAdjAmcFee(BigDecimal.ZERO);
						standingBookCom.generateTermLog(null, adjustPreClsTerm, AdjustType.CREATION, loanAdjustId,null,logUnionId, null, clsTermExt);
						termNos.add(term.getTermNo());
					}else{
						termNos.add(term.getTermNo());
						standingBookCom.generateTermLog(null, term, AdjustType.CREATION, loanAdjustId,null,logUnionId, null, clsTermExt);
					}

				}else{
					termNos.add(term.getTermNo());
					standingBookCom.generateTermLog(null, term ,AdjustType.CREATION, loanAdjustId,null,logUnionId, null, clsTermExt);
				}

				// 更新台账返现信息

			}
			// 设置存在子成分的成分类型
			info.getLoan().setSubComponentType(this.fetchSubComponentType(loan.getBank(), loan.getAssetId()));
			// 冗余担保费字段
			info.getOrder().setGuaranteeFee(loan.getGuaranteeFee());
			// 保存分期快照
			loanSnapshotManager.saveLoanSnapshot(loan, termSnapshots, SnapshotType.WITHDRAW);
		}else {
			// 趸交期处理 包括借款交易和会计
			buildHelper.buildSingleTerm(info, TermType.P, isTrial);
			ClsLoanAcct contract = info.getContr();

			if (product.stmtDayType == null || product.stmtDayType == StmtDayType.N) {
				// 不合并账单日
				builder.build(info,
						BuildInfo.buildInfo(loan.getLoanPrin(), loan.getIntRate(), loan.getIntRatePeriod(),
								info.getProcessDate(), DateUtils.getFirstCycleDate(bizDate, info.getProduct(),
										loan.getRepayMethod(), loan.getCycleInterval()),
								loan.getLoanTerm(), 1, item),
						isTrial);
			} else {
				Date firstCycleDate = KC.date.setDays(bizDate, contract.getStmtDay());
				// 判断借款日期与当月还款日
				int daysBetween = KC.date.truncatedDateCompareTo(bizDate, firstCycleDate);
				if (daysBetween > 0) {
					firstCycleDate = KC.date.addMonths(firstCycleDate, 1);
					builder.build(info,
							BuildInfo.buildInfo(loan.getLoanPrin(), loan.getIntRate(), loan.getIntRatePeriod(),
									info.getProcessDate(),
									getFistCycleDate(bizDate, firstCycleDate,
											info.getProduct().cycleDayChangeTermMinDays),
									loan.getLoanTerm(), 1, item),
							isTrial);
				} else {
					builder.build(info,
							BuildInfo.buildInfo(loan.getLoanPrin(), loan.getIntRate(), loan.getIntRatePeriod(),
									info.getProcessDate(),
									getFistCycleDate(bizDate, firstCycleDate,
											info.getProduct().cycleDayChangeTermMinDays),
									loan.getLoanTerm(), 1, item),
							isTrial);
				}
			}
		}

		// 添加事件
		if (!isTrial) {
			loanManager.saveLoanEvent(loan, LoanEventConstants.WITHDRAW, info.getProcessTime(),
					"放款成功, 放款金额[" + loan.getLendingAmt() + "]");
		}

		//放款调台账生成clsloanlog
		//调台账放款入账交易
		LoanLogSpecFiled filed = new LoanLogSpecFiled();
		filed.setInstantDiscountUse(info.getInstantDiscountUse());
		filed.setReverseGuaranteeEntity(info.getReverseGuaranteeEntity());
		filed.setUnionMasterReverseGuaranteeEntity(info.getUnionMasterReverseGuaranteeEntity());
		filed.setUnionUnionReverseGuaranteeEntity(info.getUnionUnionReverseGuaranteeEntity());
		Optional.ofNullable(info.getLoan().getSubComponentType()).filter(s -> s.contains(BucketConstants.GUARANTEE_FEE)).ifPresent(s -> filed.setUseDoubleGuarantee(true));
		standingBookCom.generateLoanLog(null, info.getLoan(), info.getOrder(), AdjustType.CREATION, loanAdjustId,filed,logUnionId,null,termNos);
		// 联合贷拆分子借据
		jointLoanService.generateJointLoanSubLoan(logUnionId, info.getLoan(),info.getSubLoanList());

		// ~ 重建订单发送借据变更消息
		if (OrderTypeEnum.OVER_REBUILD.name().equals(loan.getExtOrderType())) {
			loanCutMsgManager.sendLoanChangeRebuild(loan, loanAdjustId, info.getRebuildBillNo());
		}

		//针对特殊产品，放款同时调用调账交易
		if(adjustFlag){
			//先生成流水号
			String loanAdjustId2=UUID.randomUUID().toString();
			//调台账放款入账交易
			List<Integer> termNoList = Lists.newArrayList();
			termNoList.add(adjustPostClsTerm.getTermNo());
			standingBookCom.generateLoanLog(info.getLoan(), info.getLoan(), null, AdjustType.ADJUST, loanAdjustId2,null,loanAdjustId2,null,termNoList);
			standingBookCom.generateTermLog(adjustPreClsTerm, adjustPostClsTerm, AdjustType.ADJUST, loanAdjustId2,null,loanAdjustId2);
			// 联合贷拆分子借据
			jointLoanService.generateJointLoanSubLoan(loanAdjustId2, info.getLoan());
		}

	}

	private void overRebuildProc(Date bizDate, boolean overRebuildInd,
								 ClsLoan loan, ClsTerm term, LoanInfo info) {
		if (overRebuildInd) {
			// 业务日期大于还款日时，说明已经逾期
			if (bizDate.compareTo(term.getPmtDueDate()) > 0) {
				term.setTermStatus(TermStatus.O);
				term.setCtdPrin(term.getSchdPrin());
				term.setCtdInt(term.getSchdInt());
				term.setCtdGuaranteeFee(term.getSchdGuaranteeFee());
				term.setCtdAmcFee(term.getSchdAmcFee());
				term.setDueBal(term.getDueBal().add(term.getCtdPrin())
						.add(term.getCtdInt())
						.add(Optional.ofNullable(term.getCtdGuaranteeFee()).orElse(BigDecimal.ZERO))
						.add(Optional.ofNullable(term.getCtdAmcFee()).orElse(BigDecimal.ZERO)));
				loan.setLoanStatus(LoanStatus.O);
				loan.setXfrOutPrin(loan.getXfrOutPrin().subtract(term.getSchdPrin()));
				// 期数翻转
				if (loan.getInitTerm() > term.getTermNo()) {
					loan.setTermNo(term.getTermNo()+1);
				}
				// 赋值逾期日期
				if (loan.getOverDueDate() == null) {
					loan.setOverDueDate(term.getPmtDueDate());
				}
			}
			// 下个结息日期
			if (loan.getTermNo().equals(term.getTermNo())) {
				loan.setNextCycleDate(term.getPmtDueDate());
			}
			if(KC.date.truncatedDateCompareTo(term.getPmtDueDate(), loan.getPmtDueDate()) > 0){
				// 设置到期还款日
				loan.setPmtDueDate(dateEvaluator.getPmtDueDate(loan.getNextCycleDate(), info.getProduct()));
			}
		}
	}

	/**
	 * 更新Cls_loan表中的担保费、日期信息
	 * @param product 产品
	 * @param loan 借据
	 * @param termNo 期数
	 * @param pmtDueDate 还款日
	 * @param guarFee 担保费
	 * @param amcFee 资产管理咨询费
	 * @param info 借款信息
	 */
	private void mergeClsLoan(Product product, ClsLoan loan, Integer termNo, Date pmtDueDate, BigDecimal guarFee, BigDecimal amcFee,LoanInfo info) {
		// 累加担保费
		if (KcNumberUtils.gtZero(guarFee)) {
			loan.setGuaranteeFee(loan.getGuaranteeFee().add(guarFee));
		}
		// 累加资产管理咨询费
		if (KcNumberUtils.gtZero(Optional.ofNullable(amcFee).orElse(BigDecimal.ZERO))) {
			loan.setAmcFee(MathUtil.add(loan.getAmcFee(), amcFee));
		}
		if (1 == termNo) {
			// 更新loan上账单日、下个结息日期
			loan.setNextCycleDate(pmtDueDate);
			loan.setCycleDay(dateEvaluator.getCycleDay(pmtDueDate, loan.getRepayMethod(), product));
			loan.setPmtDueDate(dateEvaluator.getPmtDueDate(loan.getNextCycleDate(), product));
			loan.setDdDate(dateEvaluator.getDdDate(loan.getPmtDueDate(), product));
			loan.setGraceDate(dateEvaluator.getGraceDate(loan.getPmtDueDate(), product));
			loan.setNextAgingDate(dateEvaluator.getNextAgingDate(loan, product.agingType));
			loan.setExpireDate(dateEvaluator.getExpiredDateNew(info));
			loan.setInitExpireDate(loan.getExpireDate());
		}
	}

	private void updateInfo(LoanInfo info) {
		WithdrawItem loanRegAttach = (WithdrawItem)info.getAttachInfo();
		ClsLoan loan = info.getLoan();

		// 更新合同数据
		ClsLoanAcct contr = info.getContr();
		if (StringUtils.isNotBlank(loanRegAttach.getChannel()) && StringUtils.isBlank(contr.getChannel())) {
			contr.setChannel(loanRegAttach.getChannel());
		}

		// 更新借据注册表
		info.getLoanReg().setBillNo(loan.getBillNo());
		info.getLoanReg().setBank(loan.getBank());
		info.getLoanReg().setAssetId(loan.getAssetId());
		info.getLoanReg().setLendFundId(loan.getLendFundId());
		if (StringUtils.isNotBlank(loanRegAttach.getBankCardId())) {
			info.getLoanReg().setBankCardId(loanRegAttach.getBankCardId());
		}
		info.getLoanReg().setChannel(contr.getChannel());
		// 更新clsLoanDef费率等
		info.getLoanDef().setBillNo(loan.getBillNo());
		if(loanRegAttach.getInterestRate()!=null){
			info.getLoanDef().setIntRate(loanRegAttach.getInterestRate());
		}
		info.getLoanDef().setRiskIntRate(loanRegAttach.getRiskIntRate());
		info.getLoanDef().setFundCostIntRate(loanRegAttach.getFundCostIntRate());
		info.getLoanDef().setFundDepIntRate(loanRegAttach.getFundDepIntRate());

		// 更新ClsLoan费率
		if(loanRegAttach.getInterestRate()!=null){
			loan.setIntRate(loanRegAttach.getInterestRate());
		}
		loan.setRiskIntRate(loanRegAttach.getRiskIntRate());
		loan.setFundCostIntRate(loanRegAttach.getFundCostIntRate());
		loan.setFundDepIntRate(loanRegAttach.getFundDepIntRate());
		if (info.getOrder() != null) {
			loan.setExtOrderType(info.getOrder().getExtOrderType());
		}
		if (StringUtils.isNotBlank(loanRegAttach.getBankCardId())) {
			loan.setBankCardId(loanRegAttach.getBankCardId());
		}
		loan.setChannel(contr.getChannel());

		for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()) {
			loanFeeDef.setBillNo(info.getBillNo());
		}
		if (info.getOrder() != null) {
			info.getOrder().setBillNo(info.getBillNo());
			info.getOrder().setPostingFlag(PostingFlag.F00);
			info.getOrder().setCoupInfo(loanRegAttach.getCouponInfo());
		}

	}

	// 获取第一个结息日
	private Date getFistCycleDate(Date bizDate, Date firstCycleDate, int cycleDayChangeTermMinDays) {
		int minDays = KC.date.daysBetween(bizDate, firstCycleDate);
		if (minDays >= cycleDayChangeTermMinDays) {

		} else if (minDays < cycleDayChangeTermMinDays) {
			firstCycleDate = KC.date.addMonths(firstCycleDate, 1);
		}
		return firstCycleDate;
	}

	/**
	 * 检查还款计划中是否存在clsTermExt表相关金额是否存在
	 * 1. 存在返现相关成分
	 * 2. 双保费
	 *
	 * @param req
	 * @return
	 */
	private boolean checkClsTermExtAmt(ScheduleReq req, String bank, String assetId) {
		boolean existRebateAmt = MathUtil.anyGreaterThanZero(req.getRebatePrin(), req.getRebateInt(), req.getRebateGuaranteeFee()
				, req.getRebatePreFee(), req.getRebateAmcFee());
		return existRebateAmt || this.checkGuarSubAmt(bank, assetId);
	}

	/**
	 * 获取存在子成分的成分类型,多个子成分则逗号隔开
	 * 1. WARRANTY_FEE 担保费
	 *
	 * @param bank    银行
	 * @param assetId 资方
	 * @return
	 */
	private String fetchSubComponentType(String bank, String assetId) {
		List<String> componentType = Lists.newArrayList();
		if (this.checkGuarSubAmt(bank, assetId)) {
			componentType.add(BucketConstants.GUARANTEE_FEE);
		}
		return CollectionUtils.isNotEmpty(componentType) ? String.join(",", componentType) : null;
	}

	/**
	 * 通过资金配置判断是否支持双担保
	 *
	 * @param bank    银行
	 * @param assetId 资方
	 * @return
	 */
	private boolean checkGuarSubAmt(String bank, String assetId) {
		Map<String, LendRule> fundsLendRule = fundProxyUtils.getFundsLendRule();
		String key = Joiner.on("-").join(bank, assetId);
		Optional<LendRule> lendRuleOptional = MapUtil.getOptional(key, fundsLendRule);
		return lendRuleOptional.isPresent() && Boolean.TRUE.equals(lendRuleOptional.get().getUseDoubleGuarantee());
	}

}
