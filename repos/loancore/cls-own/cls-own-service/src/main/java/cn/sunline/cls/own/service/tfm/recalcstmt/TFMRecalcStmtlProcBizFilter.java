package cn.sunline.cls.own.service.tfm.recalcstmt;

import cn.sunline.cls.base.facility.attach.ExtendItem;
import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendResp;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRecalcStmtReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRecalcStmtResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanFeeMethod;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static cn.sunline.cls.base.facility.constants.Constants.*;
import static cn.sunline.cls.param.constants.BucketConstants.servFeeList;

/** 
 * 账单分期(重分期)-业务处理
 * 
 * @author Lisy
 * @version 1.0 
 */
@Service
public class TFMRecalcStmtlProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFMRecalcStmtReq, TFMRecalcStmtResp>>{
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private ActionHandler actionHandler;

	@PersistenceContext(unitName = "default")
	public EntityManager em;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFMRecalcStmtReq, TFMRecalcStmtResp> context) {
		//获取账单内待分期期供
		LoanInfo loanInfo = context.getLoanInfo();
//		List<ClsTerm> clsTerms = loanInfo.getIsNotTermList();

		/*BigDecimal recalcAmt = BigDecimal.ZERO;
		for (ClsTerm clsTerm:clsTerms) {
			recalcAmt.add(clsTerm.getSchdAmt());
		}*/

		//入账后面做，需求不明确

		//根据产品、子产品、重分期总金额创建账单分期借据，loanType为重分期
		Product product = loanInfo.getProduct();
		ProductSub productSub = loanInfo.getProductSub();

		//生成LoanReg
		ClsLoanReg loanReg = loanManager.saveLoanReg(loanInfo.getContr(), loanInfo.getLoan(),LoanAction.I,null,
				null, null, null,
				loanInfo.getProduct().isExtendAudit, null, loanInfo);


		return null;
	}


	/**
	 * 创建贷款登记信息
	 * @param wd
	 * @param needAudit
	 * @param withdrawTxnFee
	 * @param info
	 * @return
	 *//*
	private ClsLoanReg newLoanReg(WithdrawReq wd, String needAudit, BigDecimal withdrawTxnFee, LoanInfo info) {
		BigDecimal lendingAmt = wd.getWithdrawAmt().subtract(withdrawTxnFee);
		BigDecimal loanPrin = wd.getWithdrawAmt();
		Map<String, BigDecimal> feeMap = Maps.newHashMap();

		// 固定服务费
		for (String bnpType : servFeeList) {
			if(serviceFeeManager.isServFeeProduct(bnpType, info.getProduct())){
				LoanFeeMethod method = serviceFeeManager.getServFeeMethod(bnpType, info.getLoanDef(), null);
				if (method.charge(SINGLE_TERM_NO)) {
					BigDecimal serviceFee = serviceFeeManager.calcServiceFeeAmt(bnpType, wd.getWithdrawAmt(), info.getLoanDef(), null);
					feeMap.put(bnpType, serviceFee);
					if (method == LoanFeeMethod.D) {
						lendingAmt = lendingAmt.subtract(serviceFee);
					} else if(method == LoanFeeMethod.S){
						loanPrin = loanPrin.add(serviceFee);
					}
				}
			}
		}

		// 自定义费项
		for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			LoanFeeMethod method = serviceFeeManager.getServFeeMethod(loanFeeDef.getLoanFeeCd(), info.getLoanDef(), loanFeeDef);
			if (method.charge(SINGLE_TERM_NO)) {
				BigDecimal serviceFee = serviceFeeManager.calcServiceFeeAmt(loanFeeDef.getLoanFeeCd(), wd.getWithdrawAmt(), info.getLoanDef(), loanFeeDef);
				feeMap.put(loanFeeDef.getLoanFeeCd(), serviceFee);
				if (method == LoanFeeMethod.D) {
					lendingAmt = lendingAmt.subtract(serviceFee);
				} else if(method == LoanFeeMethod.S){
					loanPrin = loanPrin.add(serviceFee);
				}
			}
		}


		// 放款附加信息
		WithdrawItem attachInfo = new WithdrawItem();
		attachInfo.setLoanPrin(loanPrin);
		attachInfo.setLendingAmt(lendingAmt);
		attachInfo.setWithdrawAmt(wd.getWithdrawAmt());
		attachInfo.setLoanTerm(wd.getLoanTerm()==null ? info.getProductSub().cycleCnt : wd.getLoanTerm());
		attachInfo.setSingleFeeMap(feeMap);
		info.setAttachInfo(attachInfo);

		// 借据登记信息
		ClsLoanReg loanReg = loanManager.newLoanReg(info.getContr(), null, attachInfo.getLoanPrin(), wd.getExBizOrderId(), info.getProductSub().repayMethod, LoanAction.A,
				BigDecimal.ZERO,
				null, null,
				needAudit,
				needAudit!=null ? Indicator.Y : Indicator.N,
				attachInfo, info);

		loanReg.setTxnFeeAmt(withdrawTxnFee);
		return loanReg;
	}


	private void saveLoanRegLoanDef(LoanInfo info, ClsLoanReg loanReg) {
		em.persist(loanReg);

		info.getLoanDef().setLoanRegId(loanReg.getLoanRegId());
		em.persist(info.getLoanDef());

		for(ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			loanFeeDef.setLoanRegId(loanReg.getLoanRegId());
			em.persist(loanFeeDef);
		}
	}*/
}