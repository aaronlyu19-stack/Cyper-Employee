package cn.sunline.cls.own.batch.export.s1000;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.batch.item.ItemProcessor;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.own.batch.export.s1000.items.LoanTermFeeExpItem;
import cn.sunline.cls.param.constants.BucketConstants;

/**
 * 催收卸数文件 - 期供费用
 *
 * @author chenpengyu 13526652680
 * 2017年6月9日 上午10:31:28
 */
public class P1003MakeTermFeeFile implements ItemProcessor<I1000OverDueInfo, I1000OverDueInfo> {
//	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public I1000OverDueInfo process(I1000OverDueInfo line) throws Exception {
		I1000OverDueInfo info = line;

		List<LoanTermFeeExpItem> termFeeItemList = new ArrayList<LoanTermFeeExpItem>();

		//这三个费用在期供上保存  如果首期是0(非趸交) 且该项费用不是0 则需要推送
		ClsLoan loan = info.getLoan();
		ClsTerm xfrOutTerm = info.getXfrOutTerm();

		if (xfrOutTerm != null) {
			if (loan.getLoanServFee().compareTo(BigDecimal.ZERO) > 0 && xfrOutTerm.getSchdLoanServFee().compareTo(BigDecimal.ZERO) == 0) {
				termFeeItemList = this.addTermFee(BucketConstants.LOAN_SERV_FEE, termFeeItemList, info.getTermList());
			}

			if (loan.getTermServFee().compareTo(BigDecimal.ZERO) > 0 && xfrOutTerm.getSchdTermServFee().compareTo(BigDecimal.ZERO) == 0) {
				termFeeItemList = this.addTermFee(BucketConstants.TERM_SERV_FEE, termFeeItemList, info.getTermList());
			}

			if (loan.getGuaranteeFee().compareTo(BigDecimal.ZERO) > 0 && xfrOutTerm.getSchdGuaranteeFee().compareTo(BigDecimal.ZERO) == 0) {
				termFeeItemList = this.addTermFee(BucketConstants.GUARANTEE_FEE, termFeeItemList, info.getTermList());
			}
		}

		for (ClsTermFee termFee : info.getTermFeeList()) {

			LoanTermFeeExpItem item = new LoanTermFeeExpItem();

			item.setTermFeeId(termFee.getBillNo() + termFee.getTermNo() + termFee.getLoanFeeCd());
			item.setCustId(termFee.getCustId().toString());
			item.setContrNo(termFee.getLoanAcctNo());
			item.setBillNo(termFee.getBillNo());
			item.setTermId(termFee.getId().toString());
			item.setTermNo(termFee.getTermNo().toString());
			item.setLoanFeeCd(termFee.getLoanFeeCd());
			item.setLoanFeeName(termFee.getLoanFeeName());
			item.setSchdAmt(termFee.getSchdFeeAmt());
			item.setCtdAmt(termFee.getCtdFeeAmt());
			item.setPaidAmt(termFee.getPaidFeeAmt());
			item.setWavAmt(termFee.getWavFeeAmt());

			termFeeItemList.add(item);
		}

		if (termFeeItemList.size() > 0) {
			info.setLoanTermFeeItemList(termFeeItemList);
		}

		return info;
	}

	private List<LoanTermFeeExpItem> addTermFee(String feeType, List<LoanTermFeeExpItem> termFeeItemList, List<ClsTerm> termList) {

		for (ClsTerm term : termList) {

			LoanTermFeeExpItem item = new LoanTermFeeExpItem();

			item.setCustId(term.getCustId().toString());
			item.setContrNo(term.getLoanAcctNo());
			item.setBillNo(term.getBillNo());
			item.setTermId(term.getId().toString());
			item.setTermNo(term.getTermNo().toString());

			switch (feeType) {

				case BucketConstants.LOAN_SERV_FEE:
					item.setTermFeeId(term.getBillNo() + term.getTermNo() + BucketConstants.LOAN_SERV_FEE);
					item.setLoanFeeCd(BucketConstants.LOAN_SERV_FEE);
					item.setLoanFeeName(BucketConstants.bnpNameMap.get(BucketConstants.LOAN_SERV_FEE));
					item.setSchdAmt(term.getSchdLoanServFee());
					item.setCtdAmt(term.getCtdLoanServFee());
					item.setPaidAmt(term.getPaidLoanServFee());
					item.setWavAmt(term.getWavLoanServFee());
					break;

				case BucketConstants.TERM_SERV_FEE:
					item.setTermFeeId(term.getBillNo() + term.getTermNo() + BucketConstants.TERM_SERV_FEE);
					item.setLoanFeeCd(BucketConstants.TERM_SERV_FEE);
					item.setLoanFeeName(BucketConstants.bnpNameMap.get(BucketConstants.TERM_SERV_FEE));
					item.setSchdAmt(term.getSchdTermServFee());
					item.setCtdAmt(term.getCtdTermServFee());
					item.setPaidAmt(term.getPaidTermServFee());
					item.setWavAmt(term.getWavTermServFee());
					break;

				case BucketConstants.GUARANTEE_FEE:
					item.setTermFeeId(term.getBillNo() + term.getTermNo() + BucketConstants.GUARANTEE_FEE);
					item.setLoanFeeCd(BucketConstants.GUARANTEE_FEE);
					item.setLoanFeeName(BucketConstants.bnpNameMap.get(BucketConstants.GUARANTEE_FEE));
					item.setSchdAmt(term.getSchdGuaranteeFee());
					item.setCtdAmt(term.getCtdGuaranteeFee());
					item.setPaidAmt(term.getPaidGuaranteeFee());
					item.setWavAmt(term.getWavGuaranteeFee());
					break;
			}

			termFeeItemList.add(item);
		}

		return termFeeItemList;
	}


}
