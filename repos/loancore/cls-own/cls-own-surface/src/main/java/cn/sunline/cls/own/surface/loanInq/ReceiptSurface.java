package cn.sunline.cls.own.surface.loanInq;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.facility.query.RepayInquirer;
import cn.sunline.cls.base.facility.rpccall.PayManager;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.surface.api.loanInq.IReceiptSurface;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ReceiptReq;
import cn.sunline.cls.param.enums.RepayRegStatus;
import cn.sunline.common.KC;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.service.structure.SystemStatus;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 收款管理服务实现
 */
@Service
@Transactional
public class ReceiptSurface implements IReceiptSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private SystemStatusService globalManagementService;
	@Autowired
	private OrderInquirer orderInquirer;
	@Autowired
	private RepayInquirer repayInquirer;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private PayManager payManager;
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	QClsOrder qClsOrder = QClsOrder.clsOrder;

	@Override
	public PageInfo<ClsOrder> findReceiptOrderPaging(ReceiptReq queryParam, PageInfo<ClsOrder> pageInfo) {
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsOrder).where(getBooleanBuilder(queryParam)).order(qClsOrder.setupDate.desc()).fetchPage(pageInfo);
	}

	private BooleanBuilder getBooleanBuilder(ReceiptReq queryParam) {
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsOrder.isNotNull());
		bb.and(qClsOrder.instrType.in(InstructionType.CD, InstructionType.BD));

		if (StringUtils.isNotBlank(queryParam.getOrderId())) {
			if (queryParam.getOrderId().contains(",") || queryParam.getOrderId().contains("，")) { //订单编号支持按 , ， 分隔查询
				List<String> res = new ArrayList<>();
				String ids = queryParam.getOrderId().replaceAll("，", ",");
				String[] sIds = ids.split(",");
				for (String orderId : sIds) {
					boolean result = orderId.matches("[0-9]+");
					if (!result) {
						RespCode.E_001.exception("非法的订单编号：" + orderId);
					}
					String id = orderId;
					res.add(id);
				}
				bb.and(qClsOrder.orderId.in(res));
			} else {
				boolean result = queryParam.getOrderId().matches("[0-9]+");
				if (!result) {
					RespCode.E_001.exception("非法的订单编号：" + queryParam.getOrderId());
				}
				bb.and(qClsOrder.orderId.eq(queryParam.getOrderId()));
			}
		}
		if (queryParam.getOrderType() != null) {
			bb.and(qClsOrder.orderType.eq(queryParam.getOrderType()));
		}

		if (StringUtils.isNotEmpty(queryParam.getSendTime())) {
			String[] dates = queryParam.getSendTime().split("~");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			bb.and(qClsOrder.sendTime.between(startDate, endDate));
		}
		if (StringUtils.isNotEmpty(queryParam.getRespTime())) {
			String[] dates = queryParam.getRespTime().split("~");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			bb.and(qClsOrder.respTime.between(startDate, endDate));
		}

		if (queryParam.getInstructionType() != null) {
			bb.and(qClsOrder.instrType.eq(queryParam.getInstructionType()));
		}
		if (queryParam.getOrderStatus() != null) {
			bb.and(qClsOrder.orderStatus.eq(queryParam.getOrderStatus()));
		}
		if (StringUtils.isNotBlank(queryParam.getContrNo())) {
			bb.and(qClsOrder.loanAcctNo.like(BaseQueryUtils.like(queryParam.getContrNo())));
		}
		if (StringUtils.isNotBlank(queryParam.getRespCode())) {
			bb.and(qClsOrder.respCode.like(BaseQueryUtils.like(queryParam.getRespCode())));
		}

		return bb;
	}

	/**
	 * 还款订单重提
	 */
	@Override
	public String revisit(List<String> orderIds) {
		String msgPattern = "选择订单数[{0}]，提交订单数[{1}]，跳过订单数[{2}]";
		List<String> typeSkipIds = Lists.newArrayList();
		List<String> statusSkipIds = Lists.newArrayList();
		List<ClsOrder> newOrders = Lists.newArrayList();

		Map<String, ClsRepayReg> repayRegMap = repayInquirer.findRepayRegMap(orderIds);
		List<ClsOrder> orders = orderInquirer.findOrderByIds(orderIds);

		SystemStatus status = globalManagementService.getSystemStatus();

		for (ClsOrder order : orders) {
			if (!order.getOrderType().isRepay()) {
				typeSkipIds.add(order.getOrderId());
				continue;
			}
			if (order.getOrderStatus() != OrderStatus.F) {
				statusSkipIds.add(order.getOrderId());
				continue;
			}

			order.setOrderStatus(OrderStatus.R);

			ClsOrder newOrder = orderManager.saveRevisitOrder(order, status.getBizDate());
			newOrder.setOrderStatus(OrderStatus.J);
			newOrder.setSendTime(status.getBizDateTime());
			newOrders.add(newOrder);

			ClsRepayReg reg = repayRegMap.get(order.getOrderId());
			if (reg != null) {
				reg.setOrderId(newOrder.getOrderId());
				reg.setRepayRegStatus(RepayRegStatus.S);// TODO 重提后还款登记状态处理
			}
		}

		PayResp payResp = null;
		try {
			payResp = payManager.deductOrders(newOrders);
		} catch (Exception e) {
			payResp = payManager.batchPayException(e);
			payManager.payRespSyn(payResp, orders);
		}

		updateOrders(payResp, orders, status.getBizDateTime());
		int skipCnt = typeSkipIds.size() + statusSkipIds.size();
		logger.debug("选择订单数[{}]，提交订单数[{}]，跳过订单数[{}]", orderIds.size(), newOrders.size(), skipCnt);

		return MessageFormat.format(msgPattern, orderIds.size(), skipCnt, newOrders.size());
	}

	private void updateOrders(PayResp payResp, List<ClsOrder> orders, Date date) {
		if (payResp != null && RespCode.isFailure(payResp.getRespCode())) {
			for (ClsOrder order : orders) {
				order.setRespCode(payResp.getRespCode());
				order.setRespMemo(payResp.getRespDesc());
				order.setExRespCode(payResp.getExRespCode());
				order.setExRespMemo(payResp.getExRespDesc());
				order.setOrderStatus(OrderStatus.F);
				order.setSendTime(date);
			}
		} else {
			for (ClsOrder order : orders) {
				order.setOrderStatus(OrderStatus.J);
				order.setSendTime(date);
			}
		}
	}

}
