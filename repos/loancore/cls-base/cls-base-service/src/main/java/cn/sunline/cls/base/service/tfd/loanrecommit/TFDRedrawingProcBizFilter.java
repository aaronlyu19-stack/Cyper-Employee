package cn.sunline.cls.base.service.tfd.loanrecommit;

import static cn.sunline.cls.base.facility.constants.Constants.SYSTEM;
import static cn.sunline.cls.base.facility.constants.Constants.TERMINAL_TYPE_CLS;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Lists;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.api.tfd.proto.TFDLoanBatchRecommitReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDLoanBatchRecommitResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 批量放款重提接口
 * @author chenpengyu 13526652680
 * 2017年5月3日 下午4:47:10
 */
public class TFDRedrawingProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFDLoanBatchRecommitReq, TFDLoanBatchRecommitResp>>  {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;
	
	@Autowired
	private OrderManager orderManager;
	
	QClsLoanReg qReg = QClsLoanReg.clsLoanReg;
	QClsLoanAcct qContr = QClsLoanAcct.clsLoanAcct;
	QClsOrder qOrder = QClsOrder.clsOrder;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFDLoanBatchRecommitReq, TFDLoanBatchRecommitResp> context) {
		logger.debug("开始执行批量放款重提接口");
		List<String> loanRegIds = context.getReqInfo().getLoanRegIds();
		
		TFDLoanBatchRecommitResp resp = context.getRespInfo();
		
		
		if(loanRegIds == null || loanRegIds.size() == 0) {
			resp.setStatus("N");
			return ExecuteStatus.STOP;
		}
		
		List<ClsOrder> orderList = Lists.newArrayList();
		
		List<Tuple> list = queryLoanRegAndContr(loanRegIds);
		
		
		for (Tuple tuple : list) {
			ClsLoanReg reg =tuple.get(qReg);
			ClsLoanAcct contr = tuple.get(qContr);
			ClsOrder origOrder = tuple.get(qOrder);
			
			if(reg.getLoanRegStatus() != LoanRegStatus.F) {
				logger.warn("合同[{}]放款请求[{}]状态为[{}]，不允许重提", contr.getLoanAcctNo(), reg.getLoanRegId(), reg.getLoanRegStatus());
				continue;
			}
			
			Product pd = unifiedParameterFacility.retrieveParameterObject(reg.getProductCd(), Product.class);
			
			
			origOrder.setOrderStatus(OrderStatus.R);
			
			//创建新支付订单
//			OrderType.WITHDRAW
			ClsOrder order = orderManager.saveWithdrawOrder(contr, null,reg, getOrderType(pd), origOrder.getOrderAmt(),
					Indicator.Y, TERMINAL_TYPE_CLS, "-1", SYSTEM, SimpleUUIDUtils.generator(),context.getProcessDate(),
					origOrder.getExtBizOrderId(),origOrder.getExtOrderType(), origOrder.getCoupInfo());
			
			order.setOrigOrderId(origOrder.getOrderId()); //新订单记原订单编号 ORIG_ORDER_ID
			order.setOrderStatus(OrderStatus.J);
			order.setSendTime(context.getLoanInfo().getProcessTime());
			
			//reg状态改为P 更换订单号
			reg.setLoanRegStatus(LoanRegStatus.P);
			reg.setOrderId(order.getOrderId());
			
			orderList.add(order);
		}
		
		context.setOrderList(orderList);
//		
//		if(orderList != null && orderList.size() > 0) {
//			 payCaller.payOrders(orderList, context);
//		}
		
		
		resp.setStatus("Y");
		
		return ExecuteStatus.CONTINUE;
	}

	private OrderType getOrderType(Product pd) {
		switch (pd.withdrawMode) {
		case L:
		case M:
			return OrderType.WITHDRAW;
		case N:
		case P:
			return OrderType.LENDING;
		default:
			throw new ProcessException(RespCode.E_002.name(), "不支持的放款模式["+pd.withdrawMode+"]");
		}
	}

	private List<Tuple> queryLoanRegAndContr(List<String> loanRegIds) {
		return new JPAQueryFactory(em).select(qContr, qReg, qOrder).from(qContr, qReg, qOrder).where(qContr.loanAcctNo.eq(qReg.loanAcctNo), qOrder.orderId.eq(qReg.orderId), qReg.loanRegId.in(loanRegIds)).fetch();
	}
	
}
