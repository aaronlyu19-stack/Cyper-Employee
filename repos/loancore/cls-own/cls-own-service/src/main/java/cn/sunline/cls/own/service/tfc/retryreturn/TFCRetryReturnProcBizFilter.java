package cn.sunline.cls.own.service.tfc.retryreturn;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.Lists;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.attach.ReturnItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCRetryReturnReq;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCRetryReturnResp;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 退货重提-业务处理
 *
 * @author Lisy
 * @version 1.0
 * @date 2017年3月20日
 */
@Service
public class TFCRetryReturnProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFCRetryReturnReq, TFCRetryReturnResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ActionHandler actionHandler;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private ParamManager paramService;
	@Autowired
	private LoadService loadService;
	@Autowired
	private LoanManager loanManager;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoanAcct qContr = QClsLoanAcct.clsLoanAcct;
	private QClsLoanReg qLoanReg = QClsLoanReg.clsLoanReg;
	private QClsLoan qLoan = QClsLoan.clsLoan;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFCRetryReturnReq, TFCRetryReturnResp> context) {
		TFCRetryReturnReq req = context.getReqInfo();

		List<String> failList = Lists.newArrayList();

		List<Tuple> tuples = queryReg(req.getRegIds());

		for (Tuple tuple : tuples) {
			ClsLoan loan = tuple.get(qLoan);
			ClsLoanReg loanReg = tuple.get(qLoanReg);
			ClsLoanAcct contr = tuple.get(qContr);

			if (loan.getLoanStatus().isEnd()
					|| loan.getLoanStatus() == LoanStatus.T
					|| loan.getExpireDate().before(context.getLoanInfo().getProcessDate())
					|| !contr.getIsValid().getBooleanValue()
			) {
				logger.debug("loanRegId[{}]对应借据、合同状态不能退货", loanReg.getLoanRegId());
				failList.add(loanReg.getLoanRegId());
			} else {
				if (loanReg.getLoanRegStatus() != LoanRegStatus.F) {
					logger.debug("loanRegId[{}]状态为[{}]，不能退货重提", loanReg.getLoanRegId(), loanReg.getLoanRegStatus());
					failList.add(loanReg.getLoanRegId());
				} else if (orderManager.hasJourneyOrder(loan.getBillNo()) || loanManager.hasJourneyLoanReg(loan.getBillNo())) {
					// 存在处理中订单，则状态为处理中，等待入账
					logger.debug("loanRegId[{}]对应借据存在在途交易或贷款变更", loanReg.getLoanRegId());
					loanReg.setLoanRegStatus(LoanRegStatus.F);
					failList.add(loanReg.getLoanRegId());
				} else {
					// 允许退货
					LoanInfo info = new LoanInfo();
					paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), info);
					if (!info.getProduct().returnInd.getBooleanValue()) {
						logger.debug("loanRegId[{}]对应产品不允许退货", loanReg.getLoanRegId());
						failList.add(loanReg.getLoanRegId());
					} else {
						// 加载参数
						info.setLoan(loan);
						info.setContr(contr);

						//加载期供信息
						//退货还款顺序：还到期本金-还未到期本金
						loadService.retrieveTermAndTermFee(info, loan.getBillNo());

						//加载费用定义信息
						loadService.retrieveLoanFeeDefByBillNo(info, loan.getBillNo());
						loadService.retrieveLoanDefByBillNo(info, loan.getBillNo());


						ReturnItem returnItem = KC.json.reSerializerNoNull(loanReg.getAttachInfo(), ReturnItem.class);

						// List<ClsShoppingItem> items = shoppingInquirer.findShoppingItemListById(returnItem.getShoppingItemList());

						//如果不需要审批，直接退货
						// if (!info.getProduct().isReturnAudit.getBooleanValue()) {

						//退货入账顺序：到期本金->未到期本金
						//如果退货金额>=剩余本金，则[全额退货]，退货金额-剩余本金的剩余金额，进行还款分配到期的Term的欠款；
						//如果退还金额<剩余本金，则[部分退货]，将剩余本金进行缩额；手续费、利息等均按剩余本金计算
						actionHandler.excute(info);

						//修改商品退货状态
						// for (ClsShoppingItem shoppingItem : items) {
						// 	shoppingItem.setItemStatus(ItemStatus.R);
						// }
						// }
					}
				}
			}
		}
		return ExecuteStatus.CONTINUE;
	}

	private List<Tuple> queryReg(List<String> regIds) {
		return new JPAQueryFactory(em).select(qContr, qLoanReg, qLoan).from(qContr, qLoanReg, qLoan)
				.where(qLoan.billNo.eq(qLoanReg.billNo), qLoan.loanAcctNo.eq(qContr.loanAcctNo), qLoanReg.loanRegId.in(regIds)).fetch();
	}

}
