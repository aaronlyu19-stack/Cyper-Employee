package cn.sunline.cls.own.batch.deduct.s3000;

import static cn.sunline.cls.base.facility.constants.Constants.SYSTEM;
import static cn.sunline.cls.base.facility.constants.Constants.TERMINAL_TYPE_CLS;

import java.math.BigDecimal;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * 约定批量代收
 *
 * @author pengjingbei
 */
public class P3001DdOrder implements ItemProcessor<LineItem<ClsLoan>, ClsLoan> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private UnifiedParameterFacility parameterFacility;
	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private ContrInquirer contrInquirer;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanManager loanManager;


	@Override
	public ClsLoan process(LineItem<ClsLoan> line) throws Exception {
		ClsLoan loan = line.getLineObject();
		logger.debug("约定批量代收");
		logger.debug("contrNo -------------- " + loan.getLoanAcctNo());
		logger.debug("billNo --------------- " + loan.getBillNo());

		// 产品不批扣
		if (loan.getDdDate() == null) {
			logger.debug("该产品不批扣");
			return null;
		}

		// 在途不扣
		if (orderManager.hasJourneyOrder(loan.getBillNo())) {
			logger.debug("借据在途, 不扣");
			return null;
		}
		Product product = parameterFacility.retrieveParameterObject(loan.getProductCd(), Product.class);

		Date bizDate = batchFacility.getSystemStatus().getBizDate();

		// 持续扣款天数校验 ddDate <= bizDate < ddDate + keepingDdDays;
		if (!KcDateUtils.containsDateRightOpen(bizDate, loan.getDdDate(), KC.date.addDays(loan.getDdDate(), product.keepingDdDays))) {
			logger.debug("超过持续扣款天数，业务日期[{}]，约定扣款日期[{}]，持续扣款天数[{}]", KC.date.format(bizDate, KC.datetimePattern.DATE), loan.getDdDate(), product.keepingDdDays);
			return null;
		}

		ClsTerm currTerm = loanInquirer.findCurrTermByBillNo(loan.getBillNo(), loan.getTermNo());

		// 代收金额 = 当期应还金额 - 溢缴款金额
		BigDecimal txnAmt = currTerm.getSchdAmt().subtract(loanManager.getDepositBal(loan));
		logger.debug("schdAmt -------------- " + currTerm.getSchdAmt());
		logger.debug("depositBal ----------- " + loanManager.getDepositBal(loan));

		if (txnAmt.compareTo(BigDecimal.ZERO) <= 0) {
			return null;
		}

		ClsLoanAcct contr = contrInquirer.findContrByContrNo(loan.getLoanAcctNo());


		// 生成订单
		ClsOrder order = orderManager.saveOrder(contr, loan, OrderType.DD_REPAY, txnAmt, Indicator.N, TERMINAL_TYPE_CLS, null, SYSTEM, SimpleUUIDUtils.generator(), bizDate);
		order.setOrigOrderId("" + order.getOrderId());

		logger.debug("生成扣款订单, 金额: " + txnAmt);

		return null;
	}
}
