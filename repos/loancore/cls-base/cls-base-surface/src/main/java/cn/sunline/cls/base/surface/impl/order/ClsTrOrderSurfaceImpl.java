package cn.sunline.cls.base.surface.impl.order;

import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.surface.impl.rpc.RpcClient;
import cn.sunline.cls.base.surface.order.ClsTrOrderSurface;
import cn.sunline.cls.infrastructure.model.bo.BClsOrder;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.common.KC;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * <p>
 * CLS_ORDER : 支付订单信息表 Surface 实现类
 * </p>
 * @version 1.0 2019-07-05 修改内容:初版
 */
@Service
public class ClsTrOrderSurfaceImpl implements ClsTrOrderSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Value("#{env['tfbQueueAddr']}")
	private String tfbQueueAddr;
	@Autowired
	private RpcClient rpcClient;
	@Value("#{env['tfbReposting']}")
	private String tfbReposting;
	@Autowired
	private RClsOrder rClsOrder;
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.controller.order.surface.ClsOrderSurface#queryClsOrderList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsOrderList(FetchRequest request) throws Exception {
		QClsOrder qClsOrder = QClsOrder.clsOrder;
		JPAQuery<ClsOrder> query = new JPAQueryFactory(em).select(qClsOrder).from(qClsOrder);
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_ID))) {
			String orderId = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_ID),"UTF-8");
			query.where(qClsOrder.orderId.eq(orderId));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_TYPE))) {
			String orderType = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_TYPE),"UTF-8");
			query.where(qClsOrder.orderType.eq(OrderType.valueOf(orderType)));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_STATUS))) {
			String orderStatus = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_STATUS),"UTF-8");
			query.where(qClsOrder.orderStatus.eq(OrderStatus.valueOf(orderStatus)));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_DEAL_TIME))) {
			Date dealTime = new Date(Long.valueOf(request.getParameter(ClsOrder.P_DEAL_TIME)));		
			query.where(qClsOrder.dealTime.eq(dealTime));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_RESP_CODE))) {
			String respCode = URLDecoder.decode(request.getParameter(ClsOrder.P_RESP_CODE),"UTF-8");
			query.where(qClsOrder.respCode.eq(respCode));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_INSTR_TYPE))) {
			String instrType = URLDecoder.decode(request.getParameter(ClsOrder.P_INSTR_TYPE),"UTF-8");
			query.where(qClsOrder.instrType.eq(InstructionType.valueOf(instrType)));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsOrder).build();
	}
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.controller.order.surface.ClsOrderSurface#findAllClsOrder()
	 */
	@Override
	public List<BClsOrder> findAllClsOrder() throws Exception {
		return ClsOrder.convertToBOList(rClsOrder.findAll());
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.controller.order.surface.ClsOrderSurface#findClsOrderByOrderId(String orderId)
	 */
	@Override
	public BClsOrder findClsOrderByOrderId(String orderId) throws Exception {
		ClsOrder clsOrder = rClsOrder.findByOrderId(orderId);
		return clsOrder == null ? null : clsOrder.toBO();
	}
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.controller.order.surface.ClsOrderSurface#queryClsOrderList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsOrderReceList(FetchRequest request) throws Exception {
		QClsOrder qClsOrder = QClsOrder.clsOrder;
		JPAQuery<ClsOrder> query = new JPAQueryFactory(em).select(qClsOrder).from(qClsOrder).orderBy(qClsOrder.createdAt.desc());
		query.where(qClsOrder.instrType.in(InstructionType.CD,InstructionType.BD));
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_ID))) {
			String orderId = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_ID),"UTF-8");
			query.where(qClsOrder.orderId.eq(orderId));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_TYPE))) {
			String orderType = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_TYPE),"UTF-8");
			query.where(qClsOrder.orderType.eq(OrderType.valueOf(orderType)));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_STATUS))) {
			String orderStatus = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_STATUS),"UTF-8");
			query.where(qClsOrder.orderStatus.eq(OrderStatus.valueOf(orderStatus)));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_DEAL_TIME))) {
			Date dealTime = KC.date.parse(request.getParameter(ClsOrder.P_DEAL_TIME),"yyyy-MM-dd");
			query.where(qClsOrder.dealTime.eq(dealTime));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_RESP_CODE))) {
			String respCode = URLDecoder.decode(request.getParameter(ClsOrder.P_RESP_CODE),"UTF-8");
			query.where(qClsOrder.respCode.eq(respCode));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_INSTR_TYPE))) {
			String instrType = URLDecoder.decode(request.getParameter(ClsOrder.P_INSTR_TYPE),"UTF-8");
			query.where(qClsOrder.instrType.eq(InstructionType.valueOf(instrType)));
		}
		
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsOrder).build();
	}
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.controller.order.surface.ClsOrderSurface#queryClsOrderList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsOrderPayList(FetchRequest request) throws Exception {
		QClsOrder qClsOrder = QClsOrder.clsOrder;
		JPAQuery<ClsOrder> query = new JPAQueryFactory(em).select(qClsOrder).from(qClsOrder).orderBy(qClsOrder.createdAt.desc());
		query.where(qClsOrder.instrType.in(InstructionType.CP,InstructionType.BP));
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_ID))) {
			String orderId = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_ID),"UTF-8");
			query.where(qClsOrder.orderId.eq(orderId));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_TYPE))) {
			String orderType = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_TYPE),"UTF-8");
			query.where(qClsOrder.orderType.eq(OrderType.valueOf(orderType)));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_STATUS))) {
			String orderStatus = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_STATUS),"UTF-8");
			query.where(qClsOrder.orderStatus.eq(OrderStatus.valueOf(orderStatus)));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_DEAL_TIME))) {
			Date dealTime = KC.date.parse(request.getParameter(ClsOrder.P_DEAL_TIME),"yyyy-MM-dd");
			query.where(qClsOrder.dealTime.eq(dealTime));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_RESP_CODE))) {
			String respCode = URLDecoder.decode(request.getParameter(ClsOrder.P_RESP_CODE),"UTF-8");
			query.where(qClsOrder.respCode.eq(respCode));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_INSTR_TYPE))) {
			String instrType = URLDecoder.decode(request.getParameter(ClsOrder.P_INSTR_TYPE),"UTF-8");
			query.where(qClsOrder.instrType.eq(InstructionType.valueOf(instrType)));
		}
		
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsOrder).build();
	}
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.controller.order.surface.ClsOrderSurface#queryClsOrderList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsOrderAccountList(FetchRequest request) throws Exception {
		QClsOrder qClsOrder = QClsOrder.clsOrder;
		JPAQuery<ClsOrder> query = new JPAQueryFactory(em).select(qClsOrder).from(qClsOrder);
		query.where(qClsOrder.orderStatus.eq(OrderStatus.S).and(qClsOrder.postingFlag.ne(PostingFlag.F00)));
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_ID))) {
			String orderId = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_ID),"UTF-8");
			query.where(qClsOrder.orderId.eq(orderId));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsOrder.P_LOAN_ACCT_NO),"UTF-8");
			query.where(qClsOrder.loanAcctNo.eq(contrNo));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsOrder).build();
	}
	
	@Override
	public void rePosting(String orderIds) throws Exception{
		logger.debug("重入账操作,操作人:[{}],订单编号:[{}]", KC.threadLocal.getUserId(), orderIds);
		String[] idArray = orderIds.split(",");
		List<String> orderIdList = new ArrayList<String>();
		for (String id : idArray) {
			orderIdList.add(id);
		}
		QClsOrder qClsOrder = QClsOrder.clsOrder;
		List<ClsOrder> orderList = new JPAQueryFactory(em).select(qClsOrder).from(qClsOrder)
				.where(qClsOrder.orderId.in(orderIdList))
				.fetch();
		for (ClsOrder order : orderList) {
			PushReq req = new PushReq();
			req.setPayOrg(order.getPayOrgCd());
			req.setOrderId(order.getOrderId().toString());
			req.setTransAmt(order.getDealAmt());
			req.setChannel(order.getPayChannel());
			req.setRespCode(RespCode.S_000.name());
			req.setRespDesc(RespCode.S_000.getDesc());
			rpcClient.rePosting(req,null);
		}
	}
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.controller.order.surface.ClsOrderSurface#queryClsOrderList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsErrOrderList(FetchRequest request) throws Exception {
		QClsOrder qClsOrder = QClsOrder.clsOrder;
		JPAQuery<ClsOrder> query = new JPAQueryFactory(em).select(qClsOrder).from(qClsOrder);
		query.where(qClsOrder.orderStatus.eq(OrderStatus.F));
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_ID))) {
			String orderId = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_ID),"UTF-8");
			query.where(qClsOrder.orderId.eq(orderId));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsOrder.P_LOAN_ACCT_NO),"UTF-8");
			query.where(qClsOrder.loanAcctNo.eq(contrNo));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_ORDER_TYPE))) {
			String orderType = URLDecoder.decode(request.getParameter(ClsOrder.P_ORDER_TYPE),"UTF-8");
			query.where(qClsOrder.orderType.eq(OrderType.valueOf(orderType)));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsOrder).build();
	}
	
	@Override
	@Transactional
	public void updateClsErrOrder(String[] orderIds) {
			QClsOrder qClsOrder = QClsOrder.clsOrder;
			List<ClsOrder> orders = new JPAQueryFactory(em).selectFrom(qClsOrder).where(qClsOrder.orderId.in(orderIds))
					.fetch();
			for (ClsOrder clsOrder : orders) {
				clsOrder.setOrderStatus(OrderStatus.J);
			}
			rClsOrder.saveAll(orders);
	}
}
