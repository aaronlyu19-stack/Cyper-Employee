package cn.sunline.cls.own.batch.deduct.s2000;

import static cn.sunline.cls.base.facility.constants.Constants.SYSTEM;
import static cn.sunline.cls.base.facility.constants.Constants.TERMINAL_TYPE_CLS;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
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
 * 逾期批量代收
 *
 * @author pengjingbei
 */
@Component
public class P2001OverDueOrder implements ItemProcessor<LineItem<ClsLoan>, ClsOrder> {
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
//	@Autowired
//	private TermManager termManager;

	@PersistenceContext(unitName = "default")
	private EntityManager em;


	@Override
	public ClsOrder process(LineItem<ClsLoan> line) throws Exception {
		ClsLoan loan = line.getLineObject();
		logger.debug("逾期批量代收");
		logger.debug("contrNo -------------- " + loan.getLoanAcctNo());
		logger.debug("billNo --------------- " + loan.getBillNo());

		try {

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

			// 超过持续扣款天数, 不扣
			Product product = parameterFacility.retrieveParameterObject(loan.getProductCd(), Product.class);
			Date bizDate = batchFacility.getSystemStatus().getBizDate();

			// 持续扣款天数校验 ddDate <= bizDate < ddDate + keepingDdDays;
			if (loan.getLastDdDate() == null) {
				// 生产不会出现此问题， 只可能出现在跳过了第一个账单日的借据上
				logger.debug("借据[]的上个约扣日期为空，执行划扣。", loan.getBillNo());
			} else if (!KcDateUtils.containsDateRightOpen(bizDate, loan.getLastDdDate(), KC.date.addDays(loan.getLastDdDate(), product.keepingDdDays))) {
				logger.debug("超过持续扣款天数，业务日期[{}]，约定扣款日期[{}]，持续扣款天数[{}]", KC.date.format(bizDate, KC.datetimePattern.DATE), KC.date.format(loan.getLastDdDate(), KC.datetimePattern.DATE), product.keepingDdDays);
				return null;
			}

			// 扣款列表
//			List<BigDecimal> txnAmtList = new ArrayList<BigDecimal>();
//			switch (product.ddInd) {
//			// 全额扣款
//			case F:
//				txnAmtList.add(loan.getOverDueAmt().add(this.getDdAmt(loan, bizDate)));
//				break;
//			// 按期扣款
//			case T:
//				List<ClsTerm> overDueTermList = loanInquirer.findOverDueTermByBillNo(loan.getBillNo());
//				for(ClsTerm term : overDueTermList){
//					txnAmtList.add(termManager.getTermBalWithAcru(term, bizDate));
//				}
//				BigDecimal ddAmt = this.getDdAmt(loan, bizDate);
//				if(ddAmt.compareTo(BigDecimal.ZERO) >0){
//					txnAmtList.add(ddAmt);
//				}
//				break;
//			default:
//				throw new ProcessException("约定扣款标识异常" +product.ddInd);
//			}

			ClsLoanAcct contr = contrInquirer.findContrByContrNo(loan.getLoanAcctNo());


			// 生成订单
//			for(BigDecimal txnAmt : txnAmtList){
//				ClsOrder order = orderManager.saveOrder(contr, loan, OrderType.DD_REPAY, txnAmt, card, Indicator.N, Constants.TERMINAL_TYPE_CLS, null, Constants.SYSTEM, "", product.payOrgCd, bizDate);
//				order.setExTxnSeq("" + order.getOrderId());
//				logger.debug("生成扣款订单, 金额: " +txnAmt);
//			}

			BigDecimal txnAmt = loan.getOverDueAmt().add(this.getDdAmt(loan, bizDate));
			ClsOrder order = orderManager.saveOrder(contr, loan, OrderType.DD_REPAY, txnAmt, Indicator.N, TERMINAL_TYPE_CLS, null, SYSTEM, SimpleUUIDUtils.generator(), bizDate);
			order.setOrigOrderId("" + order.getOrderId());
			logger.debug("生成扣款订单, 金额[{}] ", txnAmt);

			return null;
		} catch (Exception e) {
			logger.error("逾期批量代收作业异常, 合同号{}", loan.getLoanAcctNo());
			throw e;
		}
	}


	/**
	 * 获取约定代收金额
	 *
	 * @param loan
	 * @param bizDate
	 */
	private BigDecimal getDdAmt(ClsLoan loan, Date bizDate) {
		BigDecimal txnAmt = BigDecimal.ZERO;
		if (KC.date.truncatedDateCompareTo(loan.getDdDate(), bizDate) == 0) {
			ClsTerm currTerm = loanInquirer.findCurrTermByBillNo(loan.getBillNo(), loan.getTermNo());
			if (currTerm != null) {
				txnAmt = txnAmt.add(currTerm.getSchdAmt());
			}
		}
		return txnAmt;
	}
}
