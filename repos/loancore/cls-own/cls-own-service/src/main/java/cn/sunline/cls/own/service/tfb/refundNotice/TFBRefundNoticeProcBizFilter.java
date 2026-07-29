package cn.sunline.cls.own.service.tfb.refundNotice;

import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsRefundFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRefundFlow;
import cn.sunline.cls.own.service.api.tfb.proto.TFBRefundNoticeReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBRefundNoticeResp;
import cn.sunline.cls.param.enums.RefundType;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * 退款结果通知业务实现
 *
 * @author LHG
 *
 */
public class TFBRefundNoticeProcBizFilter
		extends AbstractProcessFilter<ClsTxnContext<TFBRefundNoticeReq, TFBRefundNoticeResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RClsRefundFlow rClsRefundFlow;

	@Autowired
	private RClsLoan rClsLoan;

	@Autowired
	private LedgerCommonUtil standingBookCom;
	@Autowired
	private JointLoanService jointLoanService;

	@Autowired
	private SystemStatusService systemStatusService;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFBRefundNoticeReq, TFBRefundNoticeResp> context) {
		String org = KC.threadLocal.getCurrentOrg();
		TFBRefundNoticeReq req = context.getReqInfo();
		TFBRefundNoticeResp resp = context.getRespInfo();
		String loanAdjustId = req.getRefundSerNo();
		ClsLoan loan = context.getClsLoan();
		ClsLoan clsLoan = new ClsLoan();
		ClsLoan preLoan = clsLoan.fillValueFromBO(loan.toBO());
		logger.info("退款结果通知接口请求数据:借据号:[{}],退款流水号:[{}],应退金额:[{}],最终退款成功金额:[{}],补偿退款金额[{}]", req.getBillNo(),
				req.getRefundSerNo(), req.getSchRefundAmt(), req.getRefundAmt(), req.getCompensateRefundAmt());
		try {
			// 添加退款流水记录
			ClsRefundFlow addRefund = new ClsRefundFlow();
			addRefund.setUid(loan.getUid());
			addRefund.setOrg(org);
			addRefund.setLoanAcctNo(loan.getLoanAcctNo());
			addRefund.setBillNo(req.getBillNo());
			addRefund.setRefundSerNo(req.getRefundSerNo());
			addRefund.setRepaySerNo(req.getRepaySerNo());
			if (req.getSchRefundAmt() != null) {
				addRefund.setSchRefundAmt(req.getSchRefundAmt());
				if (loan.getSchRefundAmt() == null) {
					// 累计应退款金额
					loan.setSchRefundAmt(req.getSchRefundAmt());
				} else {
					loan.setSchRefundAmt(loan.getSchRefundAmt().add(req.getSchRefundAmt()));
				}
			}
			if (req.getRefundAmt() != null) {
				addRefund.setRefundAmt(req.getRefundAmt());
				if (loan.getTotRefundAmt() == null) {
					// 累计实退款金额
					loan.setTotRefundAmt(req.getRefundAmt());
				} else {
					loan.setTotRefundAmt(loan.getTotRefundAmt().add(req.getRefundAmt()));
				}
			}
			if (req.getCompensateRefundAmt() != null) {
				addRefund.setCompensateRefundAmt(req.getCompensateRefundAmt());
				if (loan.getTotCompensateRefund() == null) {
					// 累计补偿退款金额
					addRefund.setTotcompensateRefundAmt(req.getCompensateRefundAmt());
					loan.setTotCompensateRefund(req.getCompensateRefundAmt());
				} else {
					addRefund.setTotcompensateRefundAmt(loan.getTotCompensateRefund().add(req.getCompensateRefundAmt()));
					loan.setTotCompensateRefund(loan.getTotCompensateRefund().add(req.getCompensateRefundAmt()));
				}
			}
			addRefund.setRefundChannel(req.getRefundChannel());
			addRefund.setRefundDate(ObjectUtils.defaultIfNull(req.getTransDate(),systemStatusService.getSystemStatus().getBizDate()));
			rClsRefundFlow.save(addRefund);
			// CLS_LOAN表中记录currRefundAmt（当次退款金额）、schRefundAmt("累计应退款金额")、totRefundAmt("累计实退金额")
			loan.setCurrRefundAmt(req.getRefundAmt() == null ? BigDecimal.ZERO : req.getRefundAmt());
			rClsLoan.save(loan);
			resp.setSuccessInd(Indicator.Y);
		} catch (Exception e) {
			logger.error(String.format("RefundNotice handle error by refundSerNo %s", req.getRefundSerNo()), e);
			throw e;
		} finally {
			resp.setBillNo(req.getBillNo());
			resp.setRefundSerNo(req.getRefundSerNo());
			context.setRespInfo(resp);
		}

		// 兼容只传refundType场景时推台账条件
		compatibleWithRepayType(req);

		/**
		 * 提前结清退款事件
		 */
		if (null != req.getSchRefundAmt() && Boolean.TRUE.equals(req.getLedgerFlag())) {
			// 先生成流水号
			String logUnionId = UUID.randomUUID().toString();
			LoanLogSpecFiled filed = new LoanLogSpecFiled();
			filed.setSchRefundAmt(req.getSchRefundAmt());
			filed.setTransDate(req.getTransDate());
			standingBookCom.generateLoanLog(preLoan, loan, null, AdjustType.REFUND_AMOUNT, loanAdjustId,
					filed, logUnionId,null,null);
			// 联合贷拆分子借据
			jointLoanService.generateJointLoanSubLoan(logUnionId, loan);
		}
		if (null != req.getRefundAmt() && Boolean.TRUE.equals(req.getLedgerFlag())) {
			/**
			 * 提前结清退款成功事件
			 */
			// 先生成流水号
			String unionId = UUID.randomUUID().toString();
			LoanLogSpecFiled filed1 = new LoanLogSpecFiled();
			filed1.setRefundAmt(req.getRefundAmt());
			filed1.setRefundChannel(req.getRefundChannel());
			filed1.setTransDate(req.getTransDate());
			standingBookCom.generateLoanLog(preLoan, loan, null, AdjustType.REFUNDED_AMOUNT, loanAdjustId,
					filed1, unionId,null,null);
			// 联合贷拆分子借据
			jointLoanService.generateJointLoanSubLoan(unionId, loan);
		}
		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 兼容只传refundType场景时推台账条件
	 * @param req
	 */
	private void compatibleWithRepayType(TFBRefundNoticeReq req) {
		Boolean ledgerFlag = req.getLedgerFlag();
		String refundType = req.getRefundType();
		if (Boolean.FALSE.equals(ledgerFlag) && StringUtils.isNotBlank(refundType)) {
			if (RefundType.APPLY.name().equals(refundType)
					|| RefundType.REFUNDED.name().equals(refundType)) {
				req.setLedgerFlag(true);
			}
		}
	}

}
