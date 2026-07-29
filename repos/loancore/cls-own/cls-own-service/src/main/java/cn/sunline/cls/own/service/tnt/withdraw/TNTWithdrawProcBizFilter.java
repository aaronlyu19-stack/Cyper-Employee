package cn.sunline.cls.own.service.tnt.withdraw;

import static cn.sunline.cls.own.service.tnt.withdraw.TNTWithdrawConstants.RANG_B;
import static cn.sunline.cls.own.service.tnt.withdraw.TNTWithdrawConstants.RANG_T;
import static cn.sunline.cls.param.constants.BucketConstants.GUARANTEE_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.INTEREST;
import static cn.sunline.cls.param.constants.BucketConstants.LOAN_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.PRINCIPAL;
import static cn.sunline.cls.param.constants.BucketConstants.TERM_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.bnpNameMap;
import static cn.sunline.cls.param.constants.BucketConstants.schdBnpList;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.loan.action.term.BuildBeanNameHolder;
import cn.sunline.cls.base.facility.loan.action.term.BuildHandler;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.service.api.comm.loan.proto.AgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.comm.SetupService;
import cn.sunline.cls.base.service.comm.WithdrawService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.own.service.api.tnt.proto.TNTWithdrawReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTWithdrawResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 开户放款业务处理
 *
 * @author yuyang
 */
public class TNTWithdrawProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNTWithdrawReq, TNTWithdrawResp>> {
//	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BuildBeanNameHolder buildBeanNameHolder;
	@Autowired
	private WithdrawService withdrawService;
	@Autowired
	private ActionHandler actionHandler;
	@Autowired
	private BuildHandler buildHandler;
	@Autowired
	private SetupService setupService;
	@Autowired
	private TermManager termManager;

	@PersistenceContext(unitName = "default")
	private EntityManager em;


	@Override
	public ExecuteStatus process(ClsTxnContext<TNTWithdrawReq, TNTWithdrawResp> context) {
		TNTWithdrawReq req = context.getReqInfo();
		WithdrawReq wd = req.getWithdrawReq();
		AgreementRateReq ag = req.getAgreementReq();
		LoanInfo info = context.getLoanInfo();

		// 虚拟合同
		TFDSetupWithdrawReq WithdrawReq = new TFDSetupWithdrawReq();
		WithdrawReq.setWithdrawReq(wd);
		setupService.saveContr(WithdrawReq, info, true);

		// 借据定价
		withdrawService.newLoanDef(wd, ag, info);

		// 提款手续费
		BigDecimal withdrawTxnFee = withdrawService.genWithdrawFee(wd, ag, info);

		// 放款信息
		ClsLoanReg loanReg = withdrawService.newLoanReg(wd, ag, null, withdrawTxnFee, info);

		// 获取特殊builderBeanName
		String builderBeanName = buildBeanNameHolder.getBeanNameByActualDaysInt(loanReg.getRepayMethod(), context.getLoanInfo().getProduct());
		// 放款试算
		actionHandler.trial(info, buildHandler.getTermBuilder(loanReg.getRepayMethod(), loanReg.getLoanAction(), builderBeanName));

		// 响应
		TNTWithdrawResp resp = context.getRespInfo();

		// 借据
		ClsLoan loan = info.getLoan();
		LoanItem loanItem = new LoanItem();
		loanItem.setProductCd(loan.getProductCd());
		loanItem.setProductSubCd(loan.getProductSubCd());
		loanItem.setLoanTerm(loan.getLoanTerm());
		loanItem.setLoanPrin(loan.getLoanPrin());
		loanItem.setRepayMethod(loan.getRepayMethod());
		loanItem.setWithdrawAmt(loan.getWithdrawAmt());
		loanItem.setExpireDate(loan.getExpireDate());
		// loanItem.setUnpaidAmt(loanManager.unpaidAmt(loan, info.getTermMap()));
		loanItem.setLendingAmt(loan.getLendingAmt());
		resp.setLoanItem(loanItem);

		if (RANG_T.equals(req.getRange()) || RANG_B.equals(req.getRange())) {
			// 期供合计
			LoanTermItem totTermItem = new LoanTermItem();
			totTermItem.setTermNo("总计");
			totTermItem.setPmtDueDate(null);
			totTermItem.setSchdAmt(BigDecimal.ZERO);

			// bnp合计
			Map<String, LoanBnpItem> totBnpItemMap = new LinkedHashMap<String, LoanBnpItem>();
			if (RANG_B.equals(req.getRange())) {
				for (String bnp : schdBnpList) {
					LoanBnpItem totBnpItem = new LoanBnpItem();
					totBnpItem.setBnpType(bnp);
					totBnpItem.setBnpName(bnpNameMap.get(bnp));
					totBnpItem.setSchdAmt(BigDecimal.ZERO);

					totBnpItemMap.put(bnp, totBnpItem);
				}
				if (info.getProduct().serviceFeeDeclare != null) {
					for (Entry<String, String> servFee : info.getProduct().serviceFeeDeclare.entrySet()) {
						LoanBnpItem totBnpItem = new LoanBnpItem();
						totBnpItem.setBnpType(servFee.getKey());
						totBnpItem.setBnpName(servFee.getValue());
						totBnpItem.setSchdAmt(BigDecimal.ZERO);

						totBnpItemMap.put(servFee.getKey(), totBnpItem);
					}
				}
			}

			// 期供
			for (ClsTerm term : info.getTermMap().values()) {
				if (term.getTermNo() <= 0) {
					continue;
				}

				LoanTermItem termItem = new LoanTermItem();
				termItem.setTermNo(term.getTermNo().toString());
				termItem.setPmtDueDate(term.getPmtDueDate());
				termItem.setSchdAmt(term.getSchdAmt());
				loanItem.getTermList().add(termItem);

				totTermItem.setSchdAmt(totTermItem.getSchdAmt().add(term.getSchdAmt()));

				// 余额成分
				if (RANG_B.equals(req.getRange())) {
					for (String bnp : schdBnpList) {
						LoanBnpItem loanBnpItem = new LoanBnpItem();
						loanBnpItem.setBnpType(bnp);
						loanBnpItem.setBnpName(bnpNameMap.get(bnp));
						BigDecimal schdAmt = getTermSchdAmt(term, bnp);
						loanBnpItem.setSchdAmt(schdAmt);
						termItem.getBnpList().add(loanBnpItem);

						totBnpItemMap.get(bnp).setSchdAmt(totBnpItemMap.get(bnp).getSchdAmt().add(schdAmt));
					}
					if (info.getProduct().serviceFeeDeclare != null) {
						for (String servFeeCd : info.getProduct().serviceFeeDeclare.keySet()) {
							ClsTermFee termFee = info.getTermFeeMap().get(termManager.getTermFeeKey(term.getTermNo(), servFeeCd));

							LoanBnpItem loanBnpItem = new LoanBnpItem();
							loanBnpItem.setBnpType(servFeeCd);
							loanBnpItem.setBnpName(termFee.getLoanFeeName());
							loanBnpItem.setSchdAmt(termFee.getSchdFeeAmt());
							termItem.getBnpList().add(loanBnpItem);

							totBnpItemMap.get(servFeeCd).setSchdAmt(totBnpItemMap.get(servFeeCd).getSchdAmt().add(termFee.getSchdFeeAmt()));
						}
					}
				}
			}

			// 合计
			loanItem.getTermList().add(totTermItem);
			if (RANG_B.equals(req.getRange())) {
				for (LoanBnpItem totBnpItem : totBnpItemMap.values()) {
					totTermItem.getBnpList().add(totBnpItem);
				}
			}
		}
		return ExecuteStatus.STOP;
	}

	/**
	 * 获取期供上应还金额
	 *
	 * @param term
	 * @param bnp
	 * @return
	 */
	private BigDecimal getTermSchdAmt(ClsTerm term, String bnp) {
		switch (bnp) {
			case PRINCIPAL:
				return term.getSchdPrin();
			case INTEREST:
				return term.getSchdInt();
			case LOAN_SERV_FEE:
				return term.getSchdLoanServFee();
			case TERM_SERV_FEE:
				return term.getSchdTermServFee();
			case GUARANTEE_FEE:
				return term.getSchdGuaranteeFee();
			default:
				return BigDecimal.ZERO;
		}
	}
}
