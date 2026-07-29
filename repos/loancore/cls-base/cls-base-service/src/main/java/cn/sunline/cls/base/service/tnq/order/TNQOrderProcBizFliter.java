/** 
 * Project Name:cls-service <br/>
 * File Name:TNQOrderProcBizFliter.java <br/>
 * Package Name:cn.sunline.cls.own.service.tnq.order <br/> 
 * Date:2017年7月6日下午2:30:05 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.base.service.tnq.order;

import java.math.BigDecimal;
import java.util.*;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.param.enums.LoanAction;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanOrderItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * <p>
 * 支付订单流水查询--处理
 * </p>
 * 
 * @version 1.0 2017年7月6日 Zcoup 修改内容:初版
 */
@Service
public class TNQOrderProcBizFliter extends AbstractProcessFilter<ClsTxnContext<TNQOrderReq, TNQOrderResp>> {
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsOrder qClsOrder = QClsOrder.clsOrder;
	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
	QClsLoanDef qClsLoanDef = QClsLoanDef.clsLoanDef;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNQOrderReq, TNQOrderResp> context) {
		TNQOrderReq req = context.getReqInfo();
		TNQOrderResp resp = context.getRespInfo();

		BooleanBuilder bb = new BooleanBuilder();
		// 至少其一必输custId、contrNo、billNo表达式构建
		if (StringUtils.isNotBlank(req.getUid()))
			bb.and(qClsOrder.uid.eq(req.getUid()));
		if (StringUtils.isNotBlank(req.getContrNo()))
			bb.and(qClsOrder.loanAcctNo.eq(req.getContrNo()));
		if (!Objects.isNull(req.getBillNoList()) && !req.getBillNoList().isEmpty()) {
			bb.and(qClsOrder.billNo.in(req.getBillNoList()));
		}
		if (!Objects.isNull(req.getCusOrderNoList()) && !req.getCusOrderNoList().isEmpty()) {
			bb.and(qClsLoanReg.cusOrderNo.in(req.getCusOrderNoList()));
		}
		if (StringUtils.isNotBlank(req.getExBizOrderId()))
			bb.and(qClsOrder.extBizOrderId.eq(req.getExBizOrderId()));

		// 上传orderId、exTxnSeq的单笔查询与非单笔查询
		if (StringUtils.isNotBlank(req.getOrderId())) {
			bb.and(qClsOrder.orderId.eq(req.getOrderId()));
		}
		if (StringUtils.isNotBlank(req.getExTxnSeq())) {
			bb.and(qClsOrder.origOrderId.eq(req.getExTxnSeq()));
		}
		if (StringUtils.isNotBlank(req.getExSystem()))
			bb.and(qClsOrder.exSystem.eq(req.getExSystem()));
		if (null != req.getOrderType())
			bb.and(qClsOrder.orderType.in(req.getOrderType()));
		if (null != req.getOrderStatus())
			bb.and(qClsOrder.orderStatus.in(req.getOrderStatus()));
		if (null != req.getBegDate())
			bb.and(qClsOrder.setupDate.goe(req.getBegDate()));
		if (null != req.getEndDate())
			bb.and(qClsOrder.setupDate.loe(req.getEndDate()));

		// page、size要求同时存在或同时不存在，全量查询两种实现方法：1、page=size=null，2、page!=null,size<=0
		int page = req.getPage() == null ? 1 : (req.getPage() <= 0 ? 1 : req.getPage()); // 页码，设置了自动纠正不合格数据
		int size = req.getSize() == null ? -1 : (req.getSize() <= 0 ? -1 : req.getSize()); // 每页条数，设置了自动纠正不合格数据
		int totalData = 0; // 总数据条数，初始化为0
		int totalPage = 0; // 总分页页数，初始化为0

		List<LoanOrderItem> items = new ArrayList<LoanOrderItem>();
		List<Tuple> orders = new ArrayList<Tuple>();

		// 构建总数total
		List<Tuple> totalOrders = new JPAQueryFactory(em).select(qClsOrder, qClsLoanReg, qClsLoanDef)
				.from(qClsOrder).leftJoin(qClsLoanReg).on(qClsOrder.billNo.eq(qClsLoanReg.billNo).and(qClsLoanReg.loanAction.eq(LoanAction.A)))
				.leftJoin(qClsLoanDef).on(qClsOrder.billNo.eq(qClsLoanDef.billNo)).where(bb).fetch();

		if (totalOrders.size() <= 0) {
			// 总数list为空list，说明一条数据都没有，纠正返回分页信息
			page = 0;
		} else {
			totalData = totalOrders.size();

			// 存在总数据，先判断请求的[第page页]是否存在或是否为全量查询
			if ((page - 1) * size > totalOrders.size() || size <= 0) {
				// 请求的页面起始记录超过了总数或者全量查询，纠正返回分页信息，重设为第一页
				page = 1;
			}

			// 根据分页信息查询数据
			if (size <= 0) {
				// 全量查询
				orders = totalOrders;
				totalPage = 1;
			} else {
				orders = new JPAQueryFactory(em).select(qClsOrder, qClsLoanReg, qClsLoanDef)
						.from(qClsOrder, qClsLoanReg, qClsLoanDef).where(bb)
						.offset((page - 1) * size < 0 ? 0 : (page - 1) * size).limit(size).fetch();
				totalPage = totalData % size == 0 ? (totalData / size) : (totalData / size + 1);
			}

			// 构建返回对象
			if (orders.size() > 0) {
				for (Tuple tuple : orders) {
					items.add(this.transformItem(tuple));
				}
			}
		}

		resp.setPage(page);
		resp.setSize(size);
		resp.setTotalData(totalData);
		resp.setTotalPage(totalPage);
		resp.setOrderList(items);
		// 兼容通过流水号查询还款交易时返回总提前结清减免金额
		Integer earlySettleAmt = this.getEarlySettleAmt(req, resp, items);
		resp.setEarlySettleAmt(earlySettleAmt);
		context.setRespInfo(resp);
		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 总提前结清减免金额
	 * @param req
	 * @param resp
	 * @param items
	 */
	private Integer getEarlySettleAmt(TNQOrderReq req, TNQOrderResp resp, List<LoanOrderItem> items) {
		if (!StringUtils.isAllBlank(req.getExTxnSeq(), req.getExBizOrderId())) {
			Map<String, BigDecimal> earlySettleAmountMap = new HashMap<>(items.size());
			items.stream()
					.filter(order -> StringUtils.isNoneEmpty(order.getRepayInfo(), order.getExBizOrderId()))
					.forEach(order -> {
						IncomeOrderTrial incomeOrderTrial = JSONObject.parseObject(order.getRepayInfo(), IncomeOrderTrial.class);
						String bizKey = incomeOrderTrial.getBillNo() + order.getExBizOrderId();
						if (!earlySettleAmountMap.containsKey(bizKey)) {
							earlySettleAmountMap.put(bizKey, MathUtil.val(incomeOrderTrial.getEarlySettleAmount()));
						}
					});
			if (!earlySettleAmountMap.isEmpty()) {
				BigDecimal totalEarlySettleAmt = earlySettleAmountMap.values().stream().reduce(BigDecimal::add)
						.orElse(BigDecimal.ZERO);
				return MathUtil.intValue(totalEarlySettleAmt);
			}
		}
		return BigDecimal.ZERO.intValue();
	}

	/**
	 * <p>
	 * 转换成返回item对象
	 * </p>
	 * <p>
	 * date：2017年7月6日下午4:22:37
	 * </p>
	 * 
	 * @author Zcoup
	 * @param
	 * @return
	 */
	private LoanOrderItem transformItem(Tuple tuple) {
		LoanOrderItem item = new LoanOrderItem();
		ClsOrder order = tuple.get(qClsOrder);
		ClsLoanReg loanReg = tuple.get(qClsLoanReg);
		ClsLoanDef loanDef = tuple.get(qClsLoanDef);
		item.setOrderId(order.getOrderId().toString());
		// 20200601新增
		item.setOrigOrderId(order.getOrigOrderId());
		item.setOrderType(order.getOrderType());
		item.setOrderTypeDesc(order.getOrderType().getDesc());
		item.setOrderAmt(order.getOrderAmt());
		item.setSetupDate(order.getSetupDate());
		item.setDealAmt(order.getDealAmt());
		item.setDealTime(order.getDealTime());
		item.setOrderStatus(order.getOrderStatus());
		item.setOrderStatusDesc(order.getOrderStatus().getDesc());
		item.setUid(order.getUid());
		item.setExtOrderType(order.getExtOrderType());
		item.setChannel(order.getChannel());
		item.setBusinessType(order.getBusinessType());
		item.setTerm(order.getLoanTerm());
		item.setLockTermDetails(order.getLockTermDetails());
		item.setOrderRespCode(order.getRespCode());
		item.setOrderRespDesc(order.getRespMemo());
		item.setBillNo(order.getBillNo());
		item.setCoupInfo(order.getCoupInfo());
		item.setExBizOrderId(order.getExtBizOrderId());
		item.setGuaranteeFee(order.getGuaranteeFee());
		item.setRepayInfo(order.getRepayInfo());
		if (loanReg != null) {
			item.setBank(loanReg.getBank());
			item.setLendFundCode(loanReg.getLendFundId());
			item.setAssetId(loanReg.getAssetId());
			item.setProductCd(loanReg.getProductCd());
			if (StringUtils.isNotBlank(loanReg.getProductSubCd()) && loanReg.getProductSubCd().contains("|")) {
				item.setProductSubCd(loanReg.getProductSubCd().substring(loanReg.getProductSubCd().indexOf("|") + 1));
			}
			item.setBankCardId(loanReg.getBankCardId());
			item.setCusOrderNo(loanReg.getCusOrderNo());
			item.setLoanPrin(loanReg.getLoanPrin());
			item.setRepayMethod(loanReg.getRepayMethod());
		}
		if (loanDef != null) {
			item.setInterestRate(loanDef.getIntRate());
			item.setFundDepIntRate(loanDef.getFundDepIntRate());
			item.setFundCostIntRate(loanDef.getFundCostIntRate());
			item.setRiskIntRate(loanDef.getRiskIntRate());
		}
		item.setPayChannel(order.getPayChannel());
		return item;
	}

}
