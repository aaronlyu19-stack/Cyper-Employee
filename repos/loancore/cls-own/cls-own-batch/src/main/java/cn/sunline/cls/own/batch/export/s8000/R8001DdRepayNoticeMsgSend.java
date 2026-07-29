package cn.sunline.cls.own.batch.export.s8000;

import java.math.BigDecimal;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;

/**
 * 约定扣款短信提醒
 * <p>
 * 规则：
 * 还款日前3天、还款日前1天发送还款提醒短信
 */
public class R8001DdRepayNoticeMsgSend extends DBLargeReader<String, ClsLoan> {

	Logger logger = LoggerFactory.getLogger(this.getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private UnifiedParameterFacility parameterFacility;
	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LoanManager loanManager;

	private QClsLoan qClsLoan = QClsLoan.clsLoan;

	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).
				select(qClsLoan.billNo).from(qClsLoan).where(
				qClsLoan.loanStatus.eq(LoanStatus.N).and(
						qClsLoan.ddDate.eq(KC.date.addDays(batchFacility.getSystemStatus().getBizDate(), 3)).or(qClsLoan.ddDate.eq(KC.date.addDays(batchFacility.getSystemStatus().getBizDate(), 1)))
				));
	}

	@Override
	protected ClsLoan loadItemByKey(String billNo) {
		try {
			ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
			ClsTerm currTerm = loanInquirer.findCurrTermByBillNo(billNo, loan.getTermNo());
//			ClsCustInfo cust = custInquirer.findCust(loan.getCustId());
			// 代收金额 = 当期应还金额 - 溢缴款金额
			BigDecimal txnAmt = currTerm.getSchdAmt().subtract(loanManager.getDepositBal(loan));

			if (txnAmt.compareTo(BigDecimal.ZERO) <= 0) {
				return null;
			}
			Product product = parameterFacility.retrieveParameterObject(loan.getProductCd(), Product.class);

			LoanInfo info = new LoanInfo();
			info.setLoan(loan);
			info.setProduct(product);
			info.setCurrTerm(currTerm);

			logger.debug("生成约定扣款提醒短信：借据号{},约扣日期{},金额{}=当期金额{}-扣除溢缴款{}",billNo,loan.getDdDate(),txnAmt,currTerm.getSchdAmt(),loan.getDepositBal());
		} catch (Exception e) {
			logger.error("约定扣款提醒短信发送异常：{}", e.getMessage());
		}
		return null;
	}
}
