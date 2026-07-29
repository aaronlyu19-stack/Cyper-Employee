package cn.sunline.cls.base.facility.query;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.infrastructure.shared.model.ClsAcctFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.infrastructure.shared.model.QClsAcctFlow;
import cn.sunline.cls.infrastructure.shared.model.QClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsTxn;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.CompenOrderStatus;
import cn.sunline.cls.param.enums.DbCrInd;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.common.StringUtils;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * 订单类通用查询
 *
 * @see {@link cn.sunline.cls.base.facility.constants.ReadMe}
 * @author yuyang
 */
@Service
public class OrderInquirer {
	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private ParamManager paramManager;
	private QClsOrder qOrder = QClsOrder.clsOrder;
	private QClsFundCompenOrder qClsFundCompenOrder = QClsFundCompenOrder.clsFundCompenOrder;
	private QClsTxn qClsTxn = QClsTxn.clsTxn;
	private QClsAcctFlow qClsAcctFlow = QClsAcctFlow.clsAcctFlow;

	/**
	 * 按订单号查询订单
	 *
	 * @param orderId
	 * @return
	 */
	public ClsOrder findOrderByOrderId(String orderId) {
		ClsOrder order = new JPAQueryFactory(em).selectFrom(qOrder).where(qOrder.orderId.eq(orderId)).fetchOne();
		logger.trace("findOrderByOrderId, size={}", order == null ? "0" : "1");
		return order;
	}
	
	/**
	 * 按外部订单号查询订单
	 *
	 * @param exBizOrderId
	 * @return
	 */
	public ClsOrder findOrderByExOrderId(String exBizOrderId) {
		ClsOrder order = new JPAQueryFactory(em).selectFrom(qOrder).where(qOrder.extBizOrderId.eq(exBizOrderId)).fetchOne();
		logger.trace("findOrderByOrderId, size={}", order == null ? "0" : "1");
		return order;
	}
	
	/**
	 * 按外部订单号查询订单
	 *
	 * @param exBizOrderId
	 * @return
	 */
	public List<ClsOrder> findOrderListByExOrderId(String exBizOrderId) {
		List<ClsOrder> orderList = new JPAQueryFactory(em).selectFrom(qOrder).where(qOrder.extBizOrderId.eq(exBizOrderId)).fetch();
		logger.trace("findOrderByOrderId, size={}", orderList == null ? "0" :orderList.size());
		return orderList;
	}
	/**
	 * 按外部订单号,订单状态查询撤销订单
	 *
	 * @param exBizOrderId
	 * @return
	 */
	public List<ClsOrder> findOrderListByOridOrderIdAndOrderStatus(String origOrderId,OrderStatus orderStatus) {
		List<ClsOrder> orderList = new JPAQueryFactory(em).selectFrom(qOrder).where(qOrder.origOrderId.eq(origOrderId).and(qOrder.orderStatus.eq(orderStatus))).fetch();
		logger.trace("findOrderByOrderId, size={}", orderList == null ? "0" :orderList.size());
		return orderList;
	}
	/**
	 * 按外部订单号和借据号查询订单
	 *
	 * @param exBizOrderId
	 * @return
	 */
	public List<ClsOrder> findOrderListByExOrderIdAndBillNo(String exBizOrderId,String billNo) {
		List<ClsOrder> orderList = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.extBizOrderId.eq(exBizOrderId).and(qOrder.billNo.eq(billNo))).fetch();
		logger.trace("findOrderByOrderId, size={}", orderList == null ? "0" :orderList.size());
		return orderList;
	}

	/**
	 * 按还款流水号(原订单编号)查询订单
	 *
	 * @param origOrderId
	 * @return true 查询父订单，false查询子订单
	 */
	public List<ClsOrder> findOrderByOrigOrderId(String origOrderId,Boolean isParent) {
		if(isParent){
			return new JPAQueryFactory(em).selectFrom(qOrder).where(qOrder.origOrderId.eq(origOrderId),qOrder.billNo.isNull()).fetch();
		}else {
			return  new JPAQueryFactory(em).selectFrom(qOrder).where(qOrder.origOrderId.eq(origOrderId),qOrder.billNo.isNotNull()).fetch();
		}
	}


	/**
	 * 按还款流水号(原订单编号)和账期查询订单
	 *
	 * @param origOrderId
	 * @return
	 */
	public ClsOrder findOrderByOrigOrderIdAndStmtNo(String origOrderId, String StmtNo) {
		ClsOrder order = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.origOrderId.eq(origOrderId), qOrder.stmtNo.eq(StmtNo)).fetchOne();
		logger.trace("findOrderByLockSerial, size={}", order == null ? "0" : "1");
		return order;
	}

	/**
	 * 按还款流水号(原订单编号)和借据号查询订单
	 *
	 * @param origOrderId
	 * @return
	 */
	public ClsOrder findOrderByOrigOrderIdAndBillNo(String origOrderId, String billNo) {
		ClsOrder order = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.origOrderId.eq(origOrderId), qOrder.billNo.eq(billNo)).fetchOne();
		logger.trace("findOrderByLockSerial, size={}", order== null ? "0" : "1");
		return order;
	}

	/**
	 * 按订单编号和借据号查询订单
	 *
	 * @param origOrderId
	 * @return
	 */
	public List<ClsOrder> findOrderByBillNos(List<String> billNoList) {
		List<ClsOrder> orderList = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.billNo.in(billNoList),qOrder.orderType.eq(OrderType.WITHDRAW)).fetch();
		return orderList;
	}

	/**
	 * 按还款流水号(原订单编号)和借据号查询订单 返回List
	 *
	 * @param origOrderId
	 * @return
	 */
	public List<ClsOrder> findOrderByOrigOrderIdAndBillNos(String origOrderId, String billNo) {
		List<ClsOrder> orders = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.origOrderId.eq(origOrderId), qOrder.billNo.eq(billNo)).fetch();
		logger.trace("findOrderByLockSerial, size={}", orders== null ? "0" : "1");
		return orders;
	}
	/**
	 * 按外部流水号查询订单
	 * 
	 * @param exSystem
	 * @param exTxnSeq
	 * @return
	 */
	public ClsOrder findOrder(String exSystem, String exTxnSeq) {
		ClsOrder order = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.exSystem.eq(exSystem), qOrder.origOrderId.eq(exTxnSeq)).fetchFirst();
		logger.trace("findOrderByExTxnSeq, size={}", order == null ? "0" : "1");
		return order;
	}

	/**
	 * 根据借据号、订单状态查询订单
	 * 
	 * @param billNo
	 * @return
	 */
	public Long countJourneyOrder(String billNo) {
		Long cnt = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.billNo.eq(billNo),
						qOrder.orderStatus.in(OrderStatus.U, OrderStatus.J)
								.or(qOrder.orderStatus.eq(OrderStatus.S).and(qOrder.postingFlag.ne(PostingFlag.F00))))
				.fetchCount();
		logger.trace("countJourneyOrder, value={}", cnt);
		return cnt;
	}

	/**
	 * 根据合同号、订单状态查询订单
	 * 
	 * @param contrNo
	 *            合同号
	 * @return
	 */
	public Long countJourneyStmt(String contrNo) {
		Long cnt = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.loanAcctNo.eq(contrNo),
						qOrder.orderStatus.in(OrderStatus.U, OrderStatus.J)
								.or(qOrder.orderStatus.eq(OrderStatus.S).and(qOrder.postingFlag.ne(PostingFlag.F00))))
				.fetchCount();
		logger.trace("countJourneyStmt, value={}", cnt);
		return cnt;
	}
	
	/**
	 * 根据合同号、订单状态查询订单
	 * 
	 * @param contrNo
	 *            合同号
	 * @return
	 */
	public Long countOrders(String contrNo) {
		Long cnt = new JPAQueryFactory(em).select(qOrder.id).from(qOrder)
				.where(qOrder.loanAcctNo.eq(contrNo),
						qOrder.orderStatus.in(OrderStatus.U, OrderStatus.J),
						qOrder.orderType.in(OrderType.WITHDRAW,OrderType.LENDING)
						.and(qOrder.postingFlag.ne(PostingFlag.F00)))
				.fetchCount();
		logger.trace("countOrders, value={}", cnt);
		return cnt;
	}

	/**
	 * 根据合同号、订单状态查询订单
	 *
	 * @param uid
	 * @return
	 */
	public Long countOnOrderOrders(String uid,String businessType) {
		Long cnt = new JPAQueryFactory(em).select(qOrder.id).from(qOrder)
				.where(qOrder.uid.eq(uid),
						qOrder.businessType.eq(businessType),
						qOrder.orderStatus.in(OrderStatus.U, OrderStatus.J),
						qOrder.orderType.in(OrderType.WITHDRAW,OrderType.LENDING)
								.and(qOrder.postingFlag.ne(PostingFlag.F00)))
				.fetchCount();
		logger.trace("countOrders, value={}", cnt);
		return cnt;
	}

	/**
	 * 根据借据号、代偿订单状态查询代偿在途订单
	 * 
	 * @param billNo
	 * @return
	 */
	public Long countJourneyCompenOrder(String billNo) {
		Long cnt = new JPAQueryFactory(em)
				.selectFrom(
						qClsFundCompenOrder)
				.where(qClsFundCompenOrder.billNo.eq(billNo),
						qClsFundCompenOrder.compenOrderStatus.in(CompenOrderStatus.U, CompenOrderStatus.J)
								.or(qClsFundCompenOrder.compenOrderStatus.eq(CompenOrderStatus.S)
										.and(qClsFundCompenOrder.postingFlag.ne(PostingFlag.F00))))
				.fetchCount();
		logger.trace("countJourneyCompenOrder, value={}", cnt);
		return cnt;
	}

	/**
	 * 根据借据号查询在途订单
	 * 
	 * @param billNo
	 * @return
	 */
	public ClsOrder findJourneyOrder(String billNo) {
		return new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.billNo.eq(billNo),
						qOrder.orderStatus.in(OrderStatus.U, OrderStatus.J)
								.or(qOrder.orderStatus.eq(OrderStatus.S).and(qOrder.postingFlag.ne(PostingFlag.F00))))
				.fetchOne();
	}

	/**
	 * 根据借据号查询在途订单
	 * 1. 交易状态是U或者J
	 * 2. 交易状态是S但入账码不等于入账成功
	 *
	 * @param billNos 订单号列表
	 * @return
	 */
	public List<ClsOrder> findJourneyOrderList(List<String> billNos) {
		if (CollectionUtils.isEmpty(billNos)) {
			return Lists.newArrayList();
		}
		return new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.billNo.in(billNos),qOrder.orderStatus.in(OrderStatus.U, OrderStatus.J)
								.or(qOrder.orderStatus.eq(OrderStatus.S).and(qOrder.postingFlag.ne(PostingFlag.F00))))
				.fetch();
	}


    /**
     * 根据借据号查询在途订单
     *
     * @param sList
     * @return
     */
    public List<String> journeyOrders(List<String> sList) {
        return new JPAQueryFactory(em).selectFrom(qOrder).select(qOrder.billNo)
                .where(qOrder.billNo.in(sList),
                        qOrder.orderStatus.in(OrderStatus.U, OrderStatus.J)
                                .or(qOrder.orderStatus.eq(OrderStatus.S).and(qOrder.postingFlag.ne(PostingFlag.F00)))).groupBy(qOrder.billNo)
                .fetch();
    }

	/**
	 * 检查借据下是否存在还款的在途订单
	 * @param sList
	 * @return
	 */
	public List<String> journeyOrdersRepay(List<String> sList){
		if(!Objects.isNull(sList) && sList.size() != 0){
			return new JPAQueryFactory(em).select(qOrder.billNo).from(qOrder)
					.where(qOrder.billNo.in(sList)
							.and(qOrder.orderType.in(OrderType.AUTO_DEDUCT, OrderType.MANUAL_REPAY,
									OrderType.MANUAL_DEDUCT_ALL, OrderType.MANUAL_PARTIAL_DEDUCT, OrderType.OFFLINE_REPAY))
							.and(qOrder.orderStatus.eq(OrderStatus.J))).fetch();
		}
		return null;
	}


	/**
	 * 根据订单ids查询订单列表
	 * 
	 * @param orderIds
	 * @return
	 */
	public List<ClsOrder> findOrderByIds(List<String> orderIds) {
		List<ClsOrder> list = new JPAQueryFactory(em).selectFrom(qOrder).where(qOrder.orderId.in(orderIds)).fetch();
		logger.trace("findOrderByIds, size={}", list.size());
		return list;
	}

	/**
	 * 根据借据号/postDate查询还款交易订单
	 * 
	 * @param billNo
	 * @param postDate
	 * @return
	 */
	public List<ClsOrder> findPostDateCreditOrderByBillNo(String billNo, Date postDate) {
		List<ClsOrder> list = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.billNo.eq(billNo), qOrder.setupDate
						.eq(postDate)/*
										 * ,qOrder.instrType.in(InstructionType.
										 * CD, InstructionType.BD)
										 */)
				.fetch();
		logger.trace("findPostDateOrderByBillNo, size={}", list.size());
		return list;
	}

	/**
	 * 根据借据号查流水
	 * 
	 * @author chenpengyu 13526652680 2017年6月7日 下午5:52:17
	 * @param billNo
	 * @return
	 */
	public List<ClsTxn> findTxnByBillNo(String billNo) {
		List<ClsTxn> txnList = new JPAQueryFactory(em).selectFrom(qClsTxn).where(qClsTxn.billNo.eq(billNo)).fetch();
		logger.trace("findTxnByBillNo, size={}", txnList.size());
		return txnList;
	}

	/**
	 * 根据借据号查贷记流水
	 * 
	 * @author chenpengyu 13526652680 2017年6月7日 下午5:52:17
	 * @param billNo
	 * @return
	 */
	public List<ClsTxn> findCreditTxnByBillNo(String billNo) {
		List<ClsTxn> txnList = new JPAQueryFactory(em).selectFrom(qClsTxn)
				.where(qClsTxn.billNo.eq(billNo).and(qClsTxn.dbCrInd.eq(DbCrInd.C))).fetch();
		logger.trace("findTxnByBillNo, size={}", txnList.size());
		return txnList;
	}

	/**
	 * 根据外部代偿订单号查询代偿订单
	 * 
	 * @param exCompenOrderId
	 * @return
	 */
	public List<ClsFundCompenOrder> findCompenOrderByExCompenOrderId(String exCompenOrderId) {
		List<ClsFundCompenOrder> list = new JPAQueryFactory(em).selectFrom(qClsFundCompenOrder)
				.where(qClsFundCompenOrder.exFundCompenId.in(exCompenOrderId)).fetch();
		logger.trace("findCompenOrder, size={}", list.size());
		return list;
	}

	/**
	 * 根据外部代偿订单号查询代偿订单
	 * 
	 * @param compenOrderId
	 * @return
	 */
	public ClsFundCompenOrder findCompenOrderByOrderId(String compenOrderId) {
		ClsFundCompenOrder compenOrder = new JPAQueryFactory(em).selectFrom(qClsFundCompenOrder)
				.where(qClsFundCompenOrder.fundCompenId.in(compenOrderId)).fetchOne();
		return compenOrder;
	}

	/**
	 * 根据借据号/setup日期/订单类型查询订单列表
	 * 
	 * @param billNo
	 * @param currDate
	 * @param orderType
	 * @return
	 */
	public List<ClsOrder> findCurrDateOrderByBillNo(String billNo, Date currDate, OrderType orderType) {
		List<ClsOrder> list = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.billNo.eq(billNo), qOrder.setupDate.eq(currDate), qOrder.orderType.eq(orderType)).fetch();
		logger.trace("findOrder, size={}", list.size());
		return list;
	}

	/**
	 * 按外部流水号查订单号
	 * 
	 * @param exTxnSeq
	 * @return
	 */
	public ClsAcctFlow findAcctFlowOrder(String exTxnSeq) {
		return new JPAQueryFactory(em).selectFrom(qClsAcctFlow).where(qClsAcctFlow.orderId.eq(exTxnSeq)).fetchFirst();
	}

	/**
	 * 按客户UID查询订单
	 *
	 * @param
	 * @return
	 */
	public BigDecimal findOrderByUid(String uid) {
		List<Tuple> dealAmts = new JPAQueryFactory(em).select(qOrder.orderAmt, qOrder.productCd).from(qOrder)
				.where(qOrder.uid
						.eq(uid).and(qOrder.orderType.in(OrderType.AUTO_DEDUCT, OrderType.MANUAL_REPAY,
								OrderType.MANUAL_DEDUCT_ALL, OrderType.MANUAL_PARTIAL_DEDUCT, OrderType.OFFLINE_REPAY))
						.and(qOrder.orderStatus.eq(OrderStatus.J)))
				.fetch();
		BigDecimal sum = BigDecimal.ZERO;
		if (dealAmts.size() > 0) {
			for (Tuple dealAmt : dealAmts) {
				if (StringUtils.isNotBlank(dealAmt.get(1, String.class))) {
					Product product = paramManager.loadProduct(dealAmt.get(1, String.class));
					String productGroupCd = product.productGroupCd;
					ProductGroup productGroup = paramManager.loadProductGroup(productGroupCd);
					if (productGroup.productGroupType == ProductGroupType.Z) {
						sum = sum.add(dealAmt.get(0, BigDecimal.class));
					}
				}
			}
		}
		return sum;
	}

	/**
	 * 根据原订单编号查询订单表
	 *
	 * @param origOrderId
	 * @return
	 */
	public List<ClsOrder> findOrderByOrigOrderIdList(String origOrderId) {
		return new JPAQueryFactory(em).selectFrom(qOrder).where(qOrder.origOrderId.eq(origOrderId)).fetch();
	}

	/**
	 * 根据外部交易流水号查询订单表
	 * 
	 * @param extBizOrderId
	 * @return
	 */
	public List<ClsOrder> findOrderByExtBizOrderId(String extBizOrderId) {
		return new JPAQueryFactory(em).selectFrom(qOrder).where(qOrder.origOrderId.eq(extBizOrderId)).fetch();
	}
	
	/**
	 * 按还款流水号(原订单编号)、借据号和状态查询订单
	 *
	 * @param origOrderId
	 * @return
	 */
	public List<ClsOrder> findOrderByOrigOrderIdAndBillNoAndStatus(String origOrderId,List<String> billNoList,OrderStatus orderStatus){
		List<ClsOrder> orderList = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.origOrderId.eq(origOrderId),qOrder.billNo.in(billNoList),qOrder.orderStatus.eq(orderStatus)).fetch();
		logger.trace("findOrderByLockSerial, size={}", orderList==null?"0":"1");
		return orderList;
	}


	/**
	 * 按借据号和入账流水查询订单
	 *
	 * @param billNo
	 * @param incomeSerial
	 * @return
	 */
	public ClsOrder findOrderByBillNoAndIncomeSerial(String billNo, String incomeSerial) {
		ClsOrder order = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.billNo.eq(billNo).and(qOrder.extBizOrderId.eq(incomeSerial))).fetchFirst();
		logger.trace("findOrderByBillNoAndIncomeSerial, size={}", order == null ? "0" : "1");
		return order;
	}

	/**
	 * 按还款流水号和入账流水号查询订单，返回满足条件的条数
	 * @param origOrderId
	 * @param extBizOrderId
	 * @return
	 */
	public long findOrderByOrigAndBizOrderId(String origOrderId, String extBizOrderId) {
		long count = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.origOrderId.eq(origOrderId).and(qOrder.extBizOrderId.eq(extBizOrderId))).fetchCount();
		return count;
	}
	
	/**
	 * 按还款流水号和入账流水号查询订单，返回满足条件的条数
	 * @param origOrderId
	 * @param extBizOrderId
	 * @return
	 */
	public ClsOrder findOrderByBillNoAndIncomeSerialAndChannel(String billNo, String incomeSerial,String channel) {
		ClsOrder order = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.billNo.eq(billNo).and(qOrder.extBizOrderId.eq(incomeSerial)).and(qOrder.payChannel.eq(channel))).fetchFirst();
		logger.trace("findOrderByBillNoAndIncomeSerial, size={}", order == null ? "0" : "1");
		return order;
	}

	/**
	 * 按条件查询订单
	 *
	 * @param billNoList  订单号列表
	 * @param orderType   订单交易类型
	 * @param orderStatus 订单交易状态
	 * @return
	 */
	public List<ClsOrder> findOrderList(List<String> billNoList, OrderType orderType, OrderStatus orderStatus) {
		List<ClsOrder> orderList = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.billNo.in(billNoList), qOrder.orderType.eq(orderType), qOrder.orderStatus.eq(orderStatus))
				.fetch();
		return CollectionUtils.isNotEmpty(orderList) ? orderList : Lists.newArrayList();
	}

}
