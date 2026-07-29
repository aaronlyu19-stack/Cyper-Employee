package cn.sunline.cls.base.facility.loan.action;

import static cn.sunline.cls.base.facility.constants.BlockCodeConstants.BLOCK_CODE_W;
import static cn.sunline.cls.base.facility.constants.LoanEventConstants.WRITE_OFF;
import static cn.sunline.cls.param.constants.BucketConstants.PRINCIPAL;
import static cn.sunline.cls.param.constants.BucketConstants.settleBnps;

import java.math.BigDecimal;

import cn.sunline.cls.base.facility.loan.action.BaseAction;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo;
import cn.sunline.cls.base.facility.loan.action.term.BuilderHelper;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.base.facility.attach.WriteOffItem;
import cn.sunline.cls.base.facility.loan.interest.IntSettleManager;
import cn.sunline.cls.base.facility.posting.BlockCodeManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.AgeCodeManager;
import cn.sunline.cls.base.facility.posting.PaymentHier;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.param.def.FiveTierAccting;
import cn.sunline.cls.param.def.HierarchyTable;
import cn.sunline.cls.param.enums.AgingChgMode;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.FiveTier;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.exception.ProcessException;


/**
 * 固定期限核销
 *
 * @author yuyang
 */
@Service("termQActionWriteOff")
public class TermQActionWriteOff extends BaseAction {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private UnifiedParameterFacility parameterFacility;
	@Autowired
	private BlockCodeManager blockCodeManager;
	@Autowired
	private IntSettleManager intSettleManager;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private AgeCodeManager ageCodeManager;
	@Autowired
	private BuilderHelper buildHelper;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private PaymentHier paymentHier;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private BnpManager bnpManager;

	@Override
	protected void process(LoanInfo info, ITermBuilder builder, boolean isTrial) {
		logger.debug("核销执行开始");

		WriteOffItem attachInfo = (WriteOffItem) info.getAttachInfo();
		ClsLoan loan = info.getLoan();

		// 期供转移历史表
		ClsTerm nextTerm = buildHelper.refreshTerm(info, isTrial);

		// 往期结息
		for (ClsTerm term : info.getTermList()) {
			logger.debug("往期期供处理, 第[{}]期", term.getTermNo());
			for (String bnp : settleBnps) {
				intSettleManager.settleTermInt(info, term, bnp);
			}
		}


		// 下期处理
		ClsTerm currTerm;
		if (nextTerm != null) {
			logger.debug("下期期供处理, 第[{}]期", nextTerm.getTermNo());

			builder.build(info, BuildInfo.buildInfo(loan.getXfrOutPrin(), nextTerm.getAcctingInt(), info.getProcessDate(), nextTerm.getTermNo()), isTrial);
			currTerm = info.getCurrTerm();
			currTerm.setTermStatus(TermStatus.O);

			// 归本
			txnManager.postingTxn(info, info.getOrder(), currTerm, TxnCode.G104, loan.getXfrOutPrin());
			currTerm.setCtdPrin(loan.getXfrOutPrin());

			// 结息, 当天不计息
			txnManager.postingTxn(info, info.getOrder(), currTerm, TxnCode.G201, nextTerm.getAcctingInt());
			currTerm.setAcctingInt(nextTerm.getAcctingInt());

			// 重新统计费用
			buildHelper.statFee(info, loan);

			// 统计一下
			loanManager.statLoan(info);
			ageCodeManager.updateAgeCode(info, AgingChgMode.W);
		} else {
			currTerm = info.getTermMap().get(loan.getTermNo());
		}

		if (KcNumberUtils.gtZero(loan.getDepositBal())) {
			// 还存在溢缴款则分配
			paymentHier.depositHier(info);
			loanManager.statLoan(info);
		}

		// 核销交易
		ClsTxn txn = txnManager.saveTxn(info.getLoan(), info.getOrder(), currTerm, TxnCode.G891, loan.getOverDueAmt(), info.getProcessDate(), info.getProcessTime());

		// 会计流水
		logger.debug("产品代码[{}]，账龄[{}]", loan.getProductCd(), loan.getAgeCd());
		HierarchyTable hierTable = parameterFacility.retrieveParameterObject(info.getProduct().hierarchyTableMap.get(loan.getAgeCd()), HierarchyTable.class);
		logger.debug("还款冲销代码[{}]，核销执行期内BNP顺序{}", hierTable.hierarchyTableCd, hierTable.hierarchyList);
		if (hierTable.hierarchyList == null) {
			throw new ProcessException("未配置还款冲销顺序参数hierarchyList");
		}

		for (ClsTerm term : info.getTermMap().values()) {
			if (!term.getTermStatus().isOverDue()) continue;
			for (String bnp : hierTable.hierarchyList) {
				BigDecimal bnpAmt = bnpManager.getDueBnpBal(term, info.getTermFeeMap(), bnp);
				ClsTxnGl txnGl = txnManager.saveTxnGl(info.getLoan(), term, bnpManager.getBnpType(bnp), bnpAmt, TxnCode.G891, acctingManager.getBalSheet(term, info.getProcessDate(), info.isBatch()), info.getProcessDate());
				if (txnGl != null) {
					txnGl.setTxnSeq(txn.getTxnSeq());
				}
			}
		}

		// 更新借据
		loan.setLoanTerm(loan.getTermNo());
		loan.setXfrOutPrin(BigDecimal.ZERO);
		loan.setExpireDate(info.getProcessDate());
		loan.setLoanStatus(LoanStatus.W);
		loan.setBlockCode(blockCodeManager.addBlockCode(loan.getBlockCode(), BLOCK_CODE_W));
		loan.setFiveTierAuto(FiveTier.E);
		loan.setFiveTier(FiveTier.E);

		// 更新合同
		info.getContr().setBlockCode(blockCodeManager.addBlockCode(info.getContr().getBlockCode(), BLOCK_CODE_W));

		//记录贷款事件
		loanManager.saveLoanEvent(loan, WRITE_OFF, info.getProcessTime(), "核销金额[" + loan.getOverDueAmt() + "], 逾期天数[" + attachInfo.getOverDueDays() + "]");

		logger.debug("核销执行完成, 核销金额[{}]", loan.getOverDueAmt());
	}

}
