package cn.sunline.cls.own.batch.daily.s2000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.posting.Posting;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.param.enums.TxnAdjStatus;
import cn.sunline.common.KC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Map;

/**
 * 调账入账作业
 *
 * @author yuyang
 */
public class P2101TxnAdjPost implements ItemProcessor<LineItem<ClsTxnAdjReg>, ClsTxnAdjReg> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private Posting posting;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public ClsTxnAdjReg process(LineItem<ClsTxnAdjReg> line) throws Exception {
		ClsTxnAdjReg adj = line.getLineObject();
		logger.debug("调账入账作业");
		logger.debug("billNo --------------- " + adj.getBillNo());

		try {
			KC.threadLocal.setCurrentOrg(adj.getOrg());

			LoanInfo info = new LoanInfo();
			info.setProcessDate(batchFacility.getBatchDate());
			info.setBatch(true);

			ClsLoan loan = loanInquirer.findLoanByBillNo(adj.getBillNo());
			info.setLoan(loan);

			ClsTerm currTerm = loanInquirer.findCurrTermByBillNo(adj.getBillNo(), adj.getTermNo());
			info.setCurrTerm(currTerm);

			Map<String, ClsTermFee> termFeeMap = loanInquirer.findCurrTermFeeByBillNo(adj.getBillNo(), adj.getTermNo());
			info.setTermFeeMap(termFeeMap);

			ClsTxn txn = saveTxn(adj, loan);
			posting.txnPosting(info, txn, info.getCurrTerm(), null);//FIXME 调账到termFee需要转入termFee不能null
			// 更新loan
			loanManager.statLoan(info);

			// 更新调整申请状态
			adj.setTxnAdjStatus(TxnAdjStatus.S);

			return adj;
		} catch (Exception e) {
			logger.error("调账入账处理作业异常, 借据号{}", adj.getBillNo());
			throw e;
		}
	}

	/**
	 * 创建并保存交易
	 *
	 * @param adj
	 * @param loan
	 * @return
	 */
	private ClsTxn saveTxn(ClsTxnAdjReg adj, ClsLoan loan) {
		ClsTxn txn = new ClsTxn();

		txn.setOrg(adj.getOrg());
		txn.setTxnSeq(null);
		txn.setLoanAcctNo(loan.getLoanAcctNo());
		txn.setBillNo(adj.getBillNo());
		txn.setOrderId("-1L");
		txn.setTxnAdjId(adj.getTxnAdjId());
		txn.setProductCd(loan.getProductCd());
//		txn.setTermNo(adj.getTermNo());
		txn.setTxnCode(adj.getTxnCode());
		txn.setTxnDesc(adj.getTxnDesc());
		txn.setTxnStmtDesc(adj.getTxnCode().getDescOnStmt());
		txn.setDbCrInd(adj.getTxnCode().getDbCrInd());
		txn.setPostAmt(adj.getTxnAmt());
		txn.setPostDate(batchFacility.getBatchDate());
		txn.setTxnAmt(adj.getTxnAmt());
		txn.setTxnDate(batchFacility.getBatchDate());
		txn.setTxnTime(batchFacility.getBatchDateTime());
		txn.setBlockCode(loan.getBlockCode());
		txn.setCustId(loan.getCustId());

		em.persist(txn);

		return txn;
	}
}
