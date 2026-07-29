package cn.sunline.cls.own.batch.export.s8000;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;

/**
 * 扣款失败逾期后短信提醒
 * <p>
 * 规则：
 * 还款日第二天，银行第二次划扣前1~2小时
 */
public class R8002OverDueRepayNoticeMsgSend extends DBReader<String, ClsLoan> {

	Logger logger = LoggerFactory.getLogger(this.getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private UnifiedParameterFacility parameterFacility;
	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private LoanInquirer loanInquirer;

	private QClsLoan qClsLoan = QClsLoan.clsLoan;

	@Override
	protected List<String> loadKeys() {
		return new JPAQueryFactory(em).
				select(qClsLoan.billNo).from(qClsLoan).where(
				qClsLoan.loanStatus.eq(LoanStatus.O),
				qClsLoan.lastDdDate.eq(batchFacility.getBatchDate()))
				.fetch();
	}

	@Override
	protected ClsLoan loadItemByKey(String billNo) {
		try {
			ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
			// 逾期金额 = 逾期金额 - 溢缴款金额
			BigDecimal txnAmt = loan.getOverDueAmt().subtract(loan.getDepositBal());

			if (txnAmt.compareTo(BigDecimal.ZERO) <= 0) {
				return null;
			}
			Product product = parameterFacility.retrieveParameterObject(loan.getProductCd(), Product.class);

			LoanInfo info = new LoanInfo();
			info.setLoan(loan);
			info.setProduct(product);

			logger.debug("逾期后提醒还款短信：借据号{},上一个还款日{},金额{}=当期金额{}-扣除溢缴款{}", billNo, loan.getLastDdDate(), txnAmt, loan.getOverDueAmt(), loan.getDepositBal());
		} catch (Exception e) {
			logger.error("逾期后提醒还款短信发送异常：{}", e.getMessage());
		}
		return null;
	}
}
