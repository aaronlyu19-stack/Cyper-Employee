package cn.sunline.cls.base.facility.manager;

import cn.sunline.cls.base.facility.constants.ReadMe;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.infrastructure.server.repos.RClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.sunline.cls.base.facility.constants.Constants.*;

/**
 * 期供管理员
 *
 * @see {@link ReadMe}
 * @author yuyang
 */
@Component
public class TermManager{
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private DateEvaluator dateEvaluator;
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsTermTag rClsTermTag;

	QClsTerm qClsTerm=QClsTerm.clsTerm;
	QClsTxnGl qClsTxnGl=QClsTxnGl.clsTxnGl;
	QClsTermTag qClsTermTag=QClsTermTag.clsTermTag;
	QClsLoanTag qClsLoanTag=QClsLoanTag.clsLoanTag;

	/**
	 * 创建期供
	 *
	 * @param loan
	 * @param termType
	 * @param pmtDueDate
	 * @param termNo
	 * @param principal
	 * @param loanRemainPrincipal
	 * @param interest
	 * @param processDate
	 * @param product
	 * @return
	 */
	public ClsTerm newTerm(ClsLoan loan, TermType termType, Date pmtDueDate, Integer termNo,
			BigDecimal principal, BigDecimal loanRemainPrincipal, BigDecimal interest, Date processDate, Product product) {
		ClsTerm term = new ClsTerm();

		term.setOrg(loan.getOrg());
		term.setLoanRegId(loan.getLoanRegId());
		term.setCustId(loan.getCustId());
		term.setLoanAcctNo(loan.getLoanAcctNo());
		term.setBillNo(loan.getBillNo());
		term.setTermType(termType);
		term.setProductCd(loan.getProductCd());
		term.setProductSubCd(loan.getProductSubCd());
		term.setTermNo(termNo);
		term.setOverDueStage(OverDueStage.M0.name());
		term.setHstMaxOverdueStage(OverDueStage.M0.name());

		switch (termType){
		case J:
			term.setIntRate(loan.getIntRate());
			term.setPenRate(BigDecimal.ZERO);
			term.setPenUpRate(BigDecimal.ZERO);
			term.setPenPurposeRate(BigDecimal.ZERO);
			term.setCompRate(BigDecimal.ZERO);

			term.setPaidOutDate(null);
			term.setTermStatus(TermStatus.U);
			break;
		case P:
			term.setIntRate(BigDecimal.ZERO);
			term.setPenRate(BigDecimal.ZERO);
			term.setPenUpRate(BigDecimal.ZERO);
			term.setPenPurposeRate(BigDecimal.ZERO);
			term.setCompRate(BigDecimal.ZERO);

			term.setPaidOutDate(processDate);
			term.setTermStatus(TermStatus.S);
			break;
		case L:
		case Q:
			term.setIntRate(loan.getIntRate());
			term.setPenRate(loan.getPenRate());
			term.setPenUpRate(loan.getPenUpRate());
			term.setPenPurposeRate(loan.getPenPurposeRate());
			term.setCompRate(loan.getCompRate());

			term.setPaidOutDate(null);
			term.setTermStatus(TermStatus.U);
			break;
		default:
			throw new IllegalArgumentException("期供类型异常: " +termType);
		}


		term.setPmtDueDate(pmtDueDate);
		term.setGraceDate(dateEvaluator.getGraceDate(pmtDueDate, product));
		term.setStmtNo(DateUtils.format(term.getPmtDueDate(), DateUtils.YYYYMM));
		term.setSchdPrin(principal);
		term.setSchdInt(interest);
		term.setSchdLoanServFee(BigDecimal.ZERO);
		term.setSchdTermServFee(BigDecimal.ZERO);
		term.setSchdGuaranteeFee(BigDecimal.ZERO);
		term.setSchdTermFee(BigDecimal.ZERO);
		term.setSchdAmt(principal.add(interest));

		term.setCtdPrin(BigDecimal.ZERO);
		term.setPastPrin(BigDecimal.ZERO);
		term.setCtdInt(BigDecimal.ZERO);
		term.setAcruInt(BigDecimal.ZERO);
		term.setCtdIntDelay(BigDecimal.ZERO);
		term.setAcruIntDelay(BigDecimal.ZERO);
		term.setCtdPen(BigDecimal.ZERO);
		term.setAcruPen(BigDecimal.ZERO);
		term.setCtdPenPurpose(BigDecimal.ZERO);
		term.setAcruPenPurpose(BigDecimal.ZERO);
		term.setCtdComp(BigDecimal.ZERO);
		term.setAcruComp(BigDecimal.ZERO);
		term.setCtdMulctFee(BigDecimal.ZERO);
		term.setCtdLoanServFee(BigDecimal.ZERO);
		term.setCtdTermServFee(BigDecimal.ZERO);
		term.setCtdGuaranteeFee(BigDecimal.ZERO);
		term.setCtdTxnFee(BigDecimal.ZERO);
		term.setCtdLateFee(BigDecimal.ZERO);
		term.setCtdTermFee(BigDecimal.ZERO);
		term.setDueBal(BigDecimal.ZERO);

		term.setAgeCd("0");

		term.setPaidPrin(BigDecimal.ZERO);
		term.setPaidInt(BigDecimal.ZERO);
		term.setPaidPen(BigDecimal.ZERO);
		term.setPaidComp(BigDecimal.ZERO);
		term.setPaidMulctFee(BigDecimal.ZERO);
		term.setPaidLoanServFee(BigDecimal.ZERO);
		term.setPaidTermServFee(BigDecimal.ZERO);
		term.setPaidGuaranteeFee(BigDecimal.ZERO);
		term.setPaidTxnFee(BigDecimal.ZERO);
		term.setPaidLateFee(BigDecimal.ZERO);
		term.setPaidTermFee(BigDecimal.ZERO);
		term.setPaidPreFee(BigDecimal.ZERO);
		term.setPaidAmt(BigDecimal.ZERO);

		term.setWavPrin(BigDecimal.ZERO);
		term.setWavInt(BigDecimal.ZERO);
		term.setWavPen(BigDecimal.ZERO);
		term.setWavComp(BigDecimal.ZERO);
		term.setWavMulctFee(BigDecimal.ZERO);
		term.setWavLateFee(BigDecimal.ZERO);
		term.setWavTxnFee(BigDecimal.ZERO);
		term.setWavLoanServFee(BigDecimal.ZERO);
		term.setWavTermServFee(BigDecimal.ZERO);
		term.setWavGuaranteeFee(BigDecimal.ZERO);
		term.setWavTermFee(BigDecimal.ZERO);
		term.setWavAmt(BigDecimal.ZERO);

		term.setTotInt(BigDecimal.ZERO);
		term.setTotPen(BigDecimal.ZERO);
		term.setTotComp(BigDecimal.ZERO);
		term.setTotMulctFee(BigDecimal.ZERO);
		term.setTotLateFee(BigDecimal.ZERO);
		term.setTotTxnFee(BigDecimal.ZERO);

		term.setAdjInt(BigDecimal.ZERO);
		term.setAdjGuarFee(BigDecimal.ZERO);
		term.setAdjPrin(BigDecimal.ZERO);
		term.setAdjPen(BigDecimal.ZERO);
		term.setAdjComp(BigDecimal.ZERO);
		term.setAdjPreFee(BigDecimal.ZERO);
		term.setAdjLateFee(BigDecimal.ZERO);
		term.setAdjAmt(BigDecimal.ZERO);

		term.setRefundPrin(BigDecimal.ZERO);
		term.setRefundInt(BigDecimal.ZERO);
		term.setRefundGuarFee(BigDecimal.ZERO);
		term.setReturnDepositBal(BigDecimal.ZERO);

		term.setUnpaidPrin(BigDecimal.ZERO);
		term.setUnpaidInt(BigDecimal.ZERO);
		term.setUnpaidGuarFee(BigDecimal.ZERO);
		term.setUnpaidPen(BigDecimal.ZERO);
		term.setUnpaidComp(BigDecimal.ZERO);
		term.setUnpaidLateFee(BigDecimal.ZERO);
		term.setUnpaidPreFee(BigDecimal.ZERO);
		term.setUnpaidAmt(BigDecimal.ZERO);

		term.setTransitInt(BigDecimal.ZERO);
		term.setTransitIntDelay(BigDecimal.ZERO);
		term.setTransitPen(BigDecimal.ZERO);
		term.setTransitPenPurpose(BigDecimal.ZERO);
		term.setTransitComp(BigDecimal.ZERO);
		term.setTransitMulctFee(BigDecimal.ZERO);
		term.setTransitLateFee(BigDecimal.ZERO);

		term.setSchdTotalPrin(BigDecimal.ZERO);
		term.setSchdTotalInt(BigDecimal.ZERO);
		term.setSchdTotalGuarFee(BigDecimal.ZERO);
		term.setSchdTotalPen(BigDecimal.ZERO);
		term.setSchdTotalComp(BigDecimal.ZERO);
		term.setSchdTotalLateFee(BigDecimal.ZERO);
		term.setSchdTotalPreFee(BigDecimal.ZERO);
		term.setSchdTotalAmt(BigDecimal.ZERO);

		term.setCoupPrin(BigDecimal.ZERO);
		term.setCoupInt(BigDecimal.ZERO);
		term.setCoupGuarFee(BigDecimal.ZERO);
		term.setCoupAmt(BigDecimal.ZERO);

		term.setAcctingInt(BigDecimal.ZERO);
		term.setAcctingPen(BigDecimal.ZERO);// 20191008新增计提罚息字段

		term.setOrigSchdAmt(BigDecimal.ZERO);
		term.setOrigSchdComp(BigDecimal.ZERO);
		term.setOrigSchdGuarFee(BigDecimal.ZERO);
		term.setOrigSchdInt(BigDecimal.ZERO);
		term.setOrigSchdLateFee(BigDecimal.ZERO);
		term.setOrigSchdPen(BigDecimal.ZERO);
		term.setOrigSchdPreFee(BigDecimal.ZERO);
		term.setOrigSchdPrin(BigDecimal.ZERO);
		term.setOrigLoanAmt(BigDecimal.ZERO);

		term.setSetupDate(processDate);
		term.setUid(loan.getUid());

		return term;
	}
	/**
	 * 更新期供表中的逾期阶段、最大逾期阶段
	 * 按逾期天数计算逾期阶段
	 * @param info
	 */
	public void updateTerm(LoanInfo info){
		ClsLoan loan = info.getLoan();

		BigDecimal origSchdAmt = BigDecimal.ZERO;
		BigDecimal schdTotalAmt = BigDecimal.ZERO;
		BigDecimal unpaidAmt = BigDecimal.ZERO;
		for (ClsTerm term : info.getTermMap().values()) {
			// 初始化未还罚息、复利、违约金
			BigDecimal unpaidPen = term.getCtdPen();
			BigDecimal unpaidComp = term.getCtdComp();

			// 宽限期外并且未结清同时不在支付中的将累计罚息、复利更新到未还字段中
			if (DateUtils.truncatedCompareTo(term.getGraceDate(), info.getProcessDate(), Calendar.DATE) <= 0
					&& Indicator.N.name().equals(term.getPayFlag()) && !term.getTermStatus().isEnd()
					&& !TermDealType.S.equals(term.getTermDealType())) {
				unpaidPen = unpaidPen.add(term.getAcruPen());
				unpaidComp = unpaidComp.add(term.getAcruComp());
				term.setUnpaidPen(unpaidPen);
				term.setUnpaidComp(unpaidComp);
			}
			term.setUnpaidLateFee(term.getCtdLateFee());
			term.setUnpaidAmt(term.getUnpaidPrin().add(term.getUnpaidInt()).add(term.getUnpaidGuarFee())
					.add(term.getUnpaidComp()).add(term.getUnpaidPen()).add(term.getCtdLateFee())
					.add(term.getUnpaidPreFee()).add(term.getUnpaidAmcFee()));

			if (term.getTermStatus().isOverDue()) {
				Integer termOverDueDays = cn.sunline.cls.base.facility.util.DateUtils.getOverDueDays(term.getPmtDueDate(), info.getProcessDate(), info.isBatch());
				String overDueStage = this.calOverDueStage(termOverDueDays);
				term.setOverDueStage(overDueStage);
				term.setOverdueDays(termOverDueDays);

				// schdTotalPen等只在逾期时更新，结清term时不再更新
				BigDecimal schdTotPen = term.getPaidPen().add(term.getUnpaidPen());
				if (schdTotPen.compareTo(term.getSchdTotalPen()) > 0) {
					term.setSchdTotalPen(schdTotPen);
				}
				BigDecimal schdTotComp = term.getPaidComp().add(term.getUnpaidComp());
				if (schdTotComp.compareTo(term.getSchdTotalComp()) > 0) {
					term.setSchdTotalComp(schdTotComp);
				}
				BigDecimal schdTotLateFee = term.getPaidLateFee().add(term.getUnpaidLateFee());
				if (schdTotLateFee.compareTo(term.getSchdTotalLateFee()) > 0) {
					term.setSchdTotalLateFee(schdTotLateFee);
				}
				// 结清后更新逾期天数为0，逾期阶段为M0
			}else if(term.getTermStatus().isEnd()){
				term.setOverDueStage(OverDueStage.M0.name());
			}
			// 原始罚息、复利等
			BigDecimal origSchdPen = term.getPaidPen().add(term.getUnpaidPen()).add(term.getAdjPen());
			if (origSchdPen.compareTo(term.getOrigSchdPen()) > 0) {
				term.setOrigSchdPen(origSchdPen);
			}
			BigDecimal origSchdComp = term.getPaidComp().add(term.getUnpaidComp()).add(term.getAdjComp());
			if (origSchdComp.compareTo(term.getOrigSchdComp()) > 0) {
				term.setOrigSchdComp(origSchdComp);
			}
			// 原始违约金
			term.setOrigSchdLateFee(term.getPaidLateFee().add(term.getUnpaidLateFee()).add(term.getAdjLateFee()));
			// schdTotalAmt
			term.setSchdTotalAmt(term.getSchdTotalPrin().add(term.getSchdTotalInt()).add(term.getSchdTotalGuarFee())
					.add(term.getSchdTotalPen()).add(term.getSchdTotalComp()).add(term.getSchdTotalLateFee())
					.add(term.getSchdTotalPreFee()).add(term.getSchdTotalAmcFee()));
			// OrigSchdAmt
			term.setOrigSchdAmt(term.getOrigSchdPrin().add(term.getOrigSchdInt()).add(term.getOrigSchdGuarFee())
					.add(term.getOrigSchdPen()).add(term.getOrigSchdComp().add(term.getOrigSchdLateFee()))
					.add(term.getOrigSchdPreFee()).add(term.getOrigSchdAmcFee()));

			// 更新最大逾期阶段
			boolean isGtOrig = OverDueStage.isGtOrigOverdueStage(term.getHstMaxOverdueStage(), term.getOverDueStage());
			if (isGtOrig) term.setHstMaxOverdueStage(term.getOverDueStage());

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
	 * 通过逾期天数计算逾期阶段
	 * @param overDueDays 逾期天数
	 * @return
	 */
	public String calOverDueStage(Integer overDueDays) {
		String overDueStage = OverDueStage.M0.name();
		if (0 < overDueDays && overDueDays <= 30) {
			overDueStage = OverDueStage.M1.name();
		} else if (30 < overDueDays && overDueDays <= 60) {
			overDueStage = OverDueStage.M2.name();
		}else if (60 < overDueDays && overDueDays <= 90) {
			overDueStage = OverDueStage.M3.name();
		}else if (90 < overDueDays && overDueDays <= 120) {
			overDueStage = OverDueStage.M4.name();
		}else if (120 < overDueDays && overDueDays <= 150) {
			overDueStage = OverDueStage.M5.name();
		}else if (150 < overDueDays && overDueDays <= 180) {
			overDueStage = OverDueStage.M6.name();
		}else if (180 < overDueDays) {
			overDueStage = OverDueStage.M7.name();
		}
		return overDueStage;
	}

	/**
	 * 创建期供费用
	 *
	 * @param term
	 * @param loanFeeCd
	 * @param loanFeeDesc
	 * @param loanFeeAmt
	 * @return
	 */
	public ClsTermFee newTermFee(ClsTerm term, String loanFeeCd, String loanFeeDesc, BigDecimal loanFeeAmt) {
		ClsTermFee termFee = new ClsTermFee();

		termFee.setOrg(term.getOrg());
		termFee.setLoanRegId(term.getLoanRegId());
		termFee.setCustId(term.getCustId());
		termFee.setLoanAcctNo(term.getLoanAcctNo());
		termFee.setBillNo(term.getBillNo());
		termFee.setTermNo(term.getTermNo());
		termFee.setLoanFeeCd(loanFeeCd);
		termFee.setLoanFeeName(loanFeeDesc);
		termFee.setSchdFeeAmt(loanFeeAmt);
		termFee.setCtdFeeAmt(BigDecimal.ZERO);
		termFee.setPaidFeeAmt(BigDecimal.ZERO);
		termFee.setWavFeeAmt(BigDecimal.ZERO);

		return termFee;
	}

	/**
	 * 找到最新逾期term
	 * @param info
	 * @return
	 */
	public ClsTerm findLastTermO(LoanInfo info){
		int flag = KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE);
		int lastTermNo = flag > 0  ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1;
		if(info.isBatch() && flag == 0){
			// 是批量 且是expireDate
			lastTermNo++;
		}
		if(lastTermNo == 0){
			return null;
		}

		ClsTerm lastTerm = info.getTermMap().get(lastTermNo);
		if(lastTerm.getTermStatus().isOverDue()){
			return lastTerm;
		}else{
			return null;
		}
	}

	/**
	 * 找到指定期数的term
	 * @param info
	 * @param termNo
	 * @return
	 */
	public ClsTerm findTermByTermNo(LoanInfo info, int termNo){
		return info.getTermMap().get(termNo);
	}


	/**
	 * 创建并保存期供
	 * @param loan
	 * @param termType
	 * @param pmtDueDate
	 * @param termNo
	 * @param principal
	 * @param remainPrincipal
	 * @param interest
	 * @param processDate
	 * @param product
	 * @return
	 */
	public ClsTerm saveTerm(ClsLoan loan, TermType termType, Date pmtDueDate, Integer termNo,
			BigDecimal principal, BigDecimal remainPrincipal, BigDecimal interest, Date processDate, Product product){
		ClsTerm term = newTerm(loan,termType,pmtDueDate,termNo,principal,remainPrincipal, interest,processDate,product);
		em.persist(term);
		return term;
	}

	/**
	 * 创建并保存期供费用
	 * @param term
	 * @param loanFeeCd
	 * @param loanFeeDesc
	 * @param termFeeAmt
	 * @return
	 */
	public ClsTermFee saveTermFee(ClsTerm term, String loanFeeCd, String loanFeeDesc, BigDecimal termFeeAmt) {
		ClsTermFee termFee = newTermFee(term,loanFeeCd,loanFeeDesc,termFeeAmt);
		em.persist(termFee);
		return termFee;
	}

	/**
	 * 获取termFeeKey
	 * @param termNo
	 * @param bucketObject
	 * @return termNo + | + bucketObject
	 */
	public String getTermFeeKey(int termNo, String bucketObject){
		return new StringBuilder(20).append(termNo).append(TERM_FEE_SPLIT).append(bucketObject).toString();
	}

	/**
	 * 获取term余额(判断宽限日)
	 *
	 * @param term
	 * @param processDate
	 * @return
	 */
	public BigDecimal getTermBalWithAcru(ClsTerm term, Date processDate) {
		if (KC.date.truncatedDateCompareTo(processDate, term.getGraceDate()) > 0) {
			BigDecimal termBalWithAcru = getTermBalWithAcru(term);
			BigDecimal termUnpaidAmt = getTermUnpaidAmt(term);
			if (termBalWithAcru.compareTo(termUnpaidAmt) > 0) {
				logger.info("term {} termBalWithAcru is {} termUnpaidAmt is {}", term.getTermId(), termBalWithAcru.intValue(), termUnpaidAmt.intValue());
				return termUnpaidAmt;
			}
			return termBalWithAcru;
		} else {
			return term.getDueBal();
		}
	}

	/**
	 * 获取term余额(忽略宽限日)
	 *
	 * @param term
	 * @return
	 */
	public BigDecimal getTermUnpaidAmt(ClsTerm term){
		return Optional.ofNullable(term.getUnpaidPrin()
				.add(term.getUnpaidComp().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				.add(term.getUnpaidGuarFee().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				.add(term.getUnpaidInt().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				.add(term.getUnpaidLateFee().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				.add(term.getUnpaidPen().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				.add(term.getUnpaidPreFee().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
                                .add(term.getUnpaidAmcFee() == null ? BigDecimal.ZERO : term.getUnpaidAmcFee().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				)
				.orElse(BigDecimal.ZERO);
	}

	/**
	 * 获取term余额(忽略宽限日)
	 *
	 * @param term
	 * @return
	 */
	public BigDecimal getTermBalWithAcru(ClsTerm term){
		return Optional.ofNullable(term.getDueBal()
				.add(term.getAcruInt().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				.add(term.getAcruIntDelay().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				.add(term.getAcruPen().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				.add(term.getAcruPenPurpose().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				.add(term.getAcruComp().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
				.add((term.getUnpaidPreFee()==null?BigDecimal.ZERO:term.getUnpaidPreFee()).setScale(RESULT_SCALE_ZERO,ROUNDING_MODE)
                ).add(term.getUnpaidAmcFee() == null ? BigDecimal.ZERO : term.getUnpaidAmcFee().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE))
        ).orElse(BigDecimal.ZERO);
	}

	/**
	 * 计算期供利息（当期利息+累计利息+逾期利息）
	 * @param term
	 * @return
	 */
	public BigDecimal getTotalInt(ClsTerm term){
		return term.getSchdInt()
				.add(term.getAcruInt().setScale(RESULT_SCALE, ROUNDING_MODE))
				.add(term.getAcruIntDelay().setScale(RESULT_SCALE, ROUNDING_MODE));
	}

	public ClsTermHst saveTermHst(ClsTerm term) {
		ClsTermHst termHst = new ClsTermHst();
		termHst.updateFromMap(term.convertToMap());
		termHst.setId(null);
		em.persist(termHst);
		return termHst;
	}

	public ClsTermFeeHst saveTermFeeHst(ClsTermFee termFee) {
		ClsTermFeeHst termFeeHst = new ClsTermFeeHst();
		termFeeHst.updateFromMap(termFee.convertToMap());
		termFeeHst.setId(null);
		em.persist(termFeeHst);
		return termFeeHst;
	}

	/**
	 * 根据期数和借据号查找clsTerm
	 * @param termNo
	 * @param BillNo
	 * @return
	 */

	public ClsTerm findClsTermByBillNoAndTermNo(String BillNo,Integer termNo) {
		ClsTerm clsTerm=new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.billNo.eq(BillNo),qClsTerm.termNo.eq(termNo)).fetchFirst();
		return clsTerm;
	}

	/**
	 * 根据ID和借据号查找clsTerm
	 * @param termId
	 * @param BillNo
	 * @return
	 */

	public ClsTerm findClsTermByBillNoAndTermId(String BillNo,String termId) {
		ClsTerm clsTerm=new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.billNo.eq(BillNo),qClsTerm.termId.eq(termId)).fetchFirst();
		return clsTerm;
	}
	/**
	 * 根据ID和借据号查找clsTerm
	 * @param termId
	 * @param BillNo
	 * @return
	 */

	public ClsTermTag findClsTermTagByBillNoAndTermId(String BillNo,String termId) {
		ClsTermTag clsTermTag=new JPAQueryFactory(em).selectFrom(qClsTermTag).where(qClsTermTag.billNo.eq(BillNo),qClsTermTag.termId.eq(termId)).fetchFirst();
		return clsTermTag;
	}

	/**
	 * 根据ID和借据号查找clsTerm
	 *
	 * @param termId
	 * @param billNo
	 * @return
	 */

	public ClsTermTag findClsTermTagByBillNoAndTermId(String billNo, String termId, String processTagType, String handlerTagType) {
		BooleanExpression expression = qClsTermTag.billNo.eq(billNo).and(qClsTermTag.termId.eq(termId));
		if (StringUtils.isNotBlank(processTagType)) {
			expression = expression.and(qClsTermTag.processTagType.eq(processTagType));
		}
		if (StringUtils.isNotBlank(handlerTagType)) {
			expression = expression.and(qClsTermTag.handleTagType.eq(handlerTagType));
		}
		List<ClsTermTag> clsTermTags = new JPAQueryFactory(em).selectFrom(qClsTermTag).where(expression).fetch();
		return CollectionUtils.isNotEmpty(clsTermTags) ? clsTermTags.get(0) : null;
	}

	/**
	 * 根据分期和标签查找clsTermTag
	 *
	 * @param billNo  订单号
	 * @param termId  分期号
	 * @param tagType 标签
	 * @return
	 */

	public ClsTermTag findClsTermTag(String billNo, String termId, TagType tagType) {
		BooleanExpression expression = qClsTermTag.billNo.eq(billNo).and(qClsTermTag.termId.eq(termId));
		if (TagKind.P.equals(tagType.getTagKind())) {
			expression = expression.and(qClsTermTag.processTagType.eq(tagType.name()));
		} else if (TagKind.H.equals(tagType.getTagKind())) {
			expression = expression.and(qClsTermTag.handleTagType.eq(tagType.name()));
		} else {
			return null;
		}
		List<ClsTermTag> clsTermTags = new JPAQueryFactory(em).selectFrom(qClsTermTag).where(expression).fetch();
		return CollectionUtils.isNotEmpty(clsTermTags) ? clsTermTags.get(0) : null;
	}

	/**
	 * 根据分期和标签查找clsTermTag
	 *
	 * @param billNo  订单号
	 * @param termId  分期号
	 * @param tagTypes 标签列表
	 * @return
	 */

	public ClsTermTag findClsTermTag(String billNo, String termId, List<TagType> tagTypes) {
		if (CollectionUtils.isEmpty(tagTypes)) {
			return null;
		}
		BooleanExpression expression = qClsTermTag.billNo.eq(billNo).and(qClsTermTag.termId.eq(termId));
		final Map<TagKind, List<TagType>> tagKindMap = tagTypes.stream().collect(Collectors.groupingBy(TagType::getTagKind));
		for (Map.Entry<TagKind, List<TagType>> entry : tagKindMap.entrySet()) {
			if (TagKind.P.equals(entry.getKey())) {
				expression = expression.and(qClsTermTag.processTagType.in(entry.getValue().stream().map(Enum::name).collect(Collectors.toList())));
			}
			if (TagKind.H.equals(entry.getKey())) {
				expression = expression.and(qClsTermTag.handleTagType.in(entry.getValue().stream().map(Enum::name).collect(Collectors.toList())));
			}
		}
		List<ClsTermTag> clsTermTags = new JPAQueryFactory(em).selectFrom(qClsTermTag).where(expression).fetch();
		return CollectionUtils.isNotEmpty(clsTermTags) ? clsTermTags.get(0) : null;
	}

	/**
	 * 资产打标更新借据期供标签表
	 * @param clsTerm
	 * @return
	 */
	public ClsTermTag updateAssetTaggingTerm(ClsTermTag clsTermTag) {
		return	rClsTermTag.save(clsTermTag);
	}
	/**
	 * 根据借据号查找ClsLoanTag
	 *
	 * @param BillNo
	 * @return
	 */
	public ClsLoanTag findClsLoanTagByBillNo(String billNo) {
		return new JPAQueryFactory(em).selectFrom(qClsLoanTag).where(qClsLoanTag.billNo.eq(billNo)).fetchFirst();
	}

	/**
	 * 修改期供信息支付标识（Y:还款中，N:未还款）
	 * @param indicator
	 */
	public void changeTermPayFlag( ProductGroupType productGroupType, Indicator indicator,List<ClsTerm> clsTermList){
		if(productGroupType == ProductGroupType.D){
			if(CollectionUtils.isNotEmpty(clsTermList)){
				clsTermList.forEach(clsTerm -> updateTermPayFlag(clsTerm,indicator));
			}
		}else {
			if(CollectionUtils.isNotEmpty(clsTermList)){
				clsTermList.forEach(clsTerm ->{
					if(Indicator.Y == indicator){
						if(!clsTerm.getTermStatus().isEnd()){
							updateTermPayFlag(clsTerm,indicator);
						}
					}else {
						if(!Indicator.N.name().equals(clsTerm.getPayFlag())){
							updateTermPayFlag(clsTerm,indicator);
						}
					}
				});
			}
		}

	}

	/**
	 * 锁单时要求分期锁定状态必须为N,不能重复锁定
	 *
	 * @param clsTerm
	 * @param indicator
	 */
	private void updateTermPayFlag(ClsTerm clsTerm, Indicator indicator) {
		String payFlag = indicator.name();
		if(Indicator.Y == indicator){
			long execute = new JPAQueryFactory(em)
					.update(qClsTerm)
					.set(qClsTerm.payFlag, payFlag)
					.where(qClsTerm.id.eq(clsTerm.getId()).and(qClsTerm.payFlag.eq(Indicator.N.name())))
					.execute();
			if (execute <= 0) {
				logger.error("update clsTerm payFlag error by termId {}", clsTerm.getTermId());
				RespCode.E_999.exception("更新分期还款状态失败");
			}
		} else {
			clsTerm.setPayFlag(payFlag);
			em.persist(clsTerm);
		}
	}

	/**
	 * 查询订单中支付中的分期信息
	 *
	 * @param billNo
	 * @return
	 */
	public List<ClsTerm> findThirdPayTerms(String billNo) {
		return new JPAQueryFactory(em)
				.selectFrom(qClsTerm)
				.where(qClsTerm.billNo.eq(billNo), qClsTerm.payFlag.eq("Y"))
				.fetch();
	}

	/**
	 * 查询订单中支付中的分期信息
	 *
	 * @param billNo
	 * @return
	 */
	public List<ClsTerm> findAllTerms(String billNo) {
		return new JPAQueryFactory(em)
				.selectFrom(qClsTerm)
				.where(qClsTerm.billNo.eq(billNo))
				.fetch();
	}

	/**
	 *
	 * @param idList
	 * @param termDealType
	 */
	public void updateTermDealType(List<Long> idList, TermDealType termDealType){
		new JPAQueryFactory(em)
				.update(qClsTerm)
				.set(qClsTerm.termDealType, termDealType)
				.where(qClsTerm.id.in(idList))
				.execute();
	}

	/**
	 * 对订单进行停息停费
	 * 1.订单下非终态\非还款中分期停止出息出费
	 *
	 * @param billNo 订单号
	 */
	public void suspensionFee(String billNo) {
		final List<ClsTerm> allTerms = this.findAllTerms(billNo);
		if (CollectionUtils.isNotEmpty(allTerms)) {
			final List<Long> ids = allTerms.stream()
					.filter(term -> !term.getTermStatus().isEnd())
					.filter(term -> !Indicator.Y.name().equals(term.getPayFlag()))
					.map(ClsTerm::getId)
					.distinct().collect(Collectors.toList());
			if (CollectionUtils.isNotEmpty(ids)) {
				new JPAQueryFactory(em)
						.update(qClsTerm)
						.set(qClsTerm.termDealType, TermDealType.S)
						.where(qClsTerm.id.in(ids))
						.execute();
			}
		}
	}

	/**
	 * 恢复订单出息出费
	 * 1.订单下停息停费的分期出息出费
	 *
	 * @param billNo 订单号
	 */
	public void suspensionFeeRevoke(String billNo) {
		final List<ClsTerm> allTerms = this.findAllTerms(billNo);
		if (CollectionUtils.isNotEmpty(allTerms)) {
			final List<Long> ids = allTerms.stream()
					.filter(term -> TermDealType.S.equals(term.getTermDealType()))
					.map(ClsTerm::getId)
					.distinct().collect(Collectors.toList());
			if (CollectionUtils.isNotEmpty(ids)) {
				new JPAQueryFactory(em)
						.update(qClsTerm)
						.setNull(qClsTerm.termDealType)
						.where(qClsTerm.id.in(ids))
						.execute();
			}
		}
	}
}

