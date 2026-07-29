package cn.sunline.cls.own.batch.daily.s7000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnGl;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.enums.TxnGroup;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.INTEREST;

/**
 * 代收渠道费
 * TODO 代偿还款返佣处理
 *
 * @author yuyang
 */
@Component
public class P7001AgentFee implements ItemProcessor<LineItem<ClsLoan>, ClsLoan> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private ParamManager paramService;
	@Autowired
	private TxnManager txnManager;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsTxnGl qTxnGl = QClsTxnGl.clsTxnGl;
	QClsLoan qLoan = QClsLoan.clsLoan;

	@Override
	public ClsLoan process(LineItem<ClsLoan> line) throws Exception {
		ClsLoan loan = line.getLineObject();
		logger.debug("代收渠道费, 借据[{}]", loan.getBillNo());

		try {
			Product product = paramService.loadProduct(loan.getProductCd());
			Date batchDate = KC.date.truncate(batchFacility.getBatchDate(), Calendar.DATE);

			// 加载该借据实收利息的gl
			List<ClsTxnGl> paidIntGls = new JPAQueryFactory(em).selectFrom(qTxnGl)
					.where(qTxnGl.billNo.eq(loan.getBillNo()),
							qTxnGl.txnGroup.eq(TxnGroup.REPAY).or(qTxnGl.txnCode.eq(TxnCode.G900)),
							qTxnGl.bnpType.eq(INTEREST),
							qTxnGl.postDate.eq(batchDate))
					.fetch();
			logger.debug("代收渠道费, 实收利息会计流水条数[{}]", paidIntGls.size());

			for (ClsTxnGl paidIntGl : paidIntGls) {
				BigDecimal agentFeeAmt = calcAgentFeeAmt(loan, paidIntGl, product);
				if (KcNumberUtils.gtZero(agentFeeAmt)) {
					logger.debug("代收渠道费, 会计流水[{}], 实收利息[{}], 代收渠道费[{}]", paidIntGl.getId(), paidIntGl.getBnpAmt(), agentFeeAmt);
					txnManager.saveAgentFeeTxnGl(agentFeeAmt, paidIntGl, batchDate);
				}
			}

			return loan;
		} catch (Exception e) {
			logger.error("代收渠道费作业异常, 借据[{}]", loan.getBillNo());
			throw e;
		}
	}

	private BigDecimal calcAgentFeeAmt(ClsLoan loan, ClsTxnGl paidIntGl, Product product) {
		switch (product.agentFeeType) {
			case N:
				return BigDecimal.ZERO;
			case R:
				BigDecimal yearRate = Calculator.calcYearIntRt(loan.getIntRate(), loan.getIntRatePeriod());
				return paidIntGl.getBnpAmt().multiply(product.agentFeeRate).divide(yearRate, RESULT_SCALE, ROUNDING_MODE);
			case P:
				return paidIntGl.getBnpAmt().multiply(product.agentFeeRate).setScale(RESULT_SCALE, ROUNDING_MODE);
			default:
				throw new ProcessException(RespCode.E_003.name(), "不存在的代渠道协作方收费方式[" + product.agentFeeType + "]");
		}
	}
}
