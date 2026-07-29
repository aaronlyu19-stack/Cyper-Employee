package cn.sunline.cls.own.surface.loanInq;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.surface.api.loanInq.IRePostingSurface;
import cn.sunline.cls.own.surface.api.loanInq.protocol.RePostingReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.RePostingResp;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.common.KC;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;
import cn.sunline.rpc.common.txn.process.RPCHandler;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;

/**
 * 重入账
 *
 * @author chenpengyu 13526652680
 * 2017年5月24日 下午12:05:08
 */
@Service
@Transactional
public class RePostingSurface implements IRePostingSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Value("#{env['tfbQueueAddr']}")
	private String tfbQueueAddr;

	@Value("#{env['tfbReposting']}")
	private String tfbReposting;

	@Autowired
	private RPCHandler rpcHandler;

	private QClsOrder qClsOrder = QClsOrder.clsOrder;

	@Override
	public PageInfo<RePostingResp> queryRepostingPaging(RePostingReq queryParam, PageInfo<RePostingResp> pageInfo) {
		BooleanBuilder bb = new BooleanBuilder();

		bb.and(qClsOrder.orderStatus.eq(OrderStatus.S));  //成功
		bb.and(qClsOrder.postingFlag.ne(PostingFlag.F00));  //未入账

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
					res.add(orderId);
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

		if (StringUtils.isNotBlank(queryParam.getContrNo())) {
			bb.and(qClsOrder.loanAcctNo.like(BaseQueryUtils.like(queryParam.getContrNo())));
		}

		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsOrder).where(bb).order(qClsOrder.setupDate.desc())
				.fetchPage(pageInfo, new IResultMapper<ClsOrder, RePostingResp>() {

					@Override
					public RePostingResp mapper(ClsOrder order) {
						RePostingResp resp = new RePostingResp();
						resp.setOrderId(order.getOrderId());
						resp.setContrNo(order.getLoanAcctNo());
						resp.setBillNo(order.getBillNo());
						resp.setOrderType(order.getOrderType());
						resp.setPayChannel(order.getPayChannel());
						resp.setInstrType(order.getInstrType());
						resp.setOrderAmt(order.getOrderAmt());
						resp.setExTxnSeq(order.getOrigOrderId());
						resp.setPostingFlag(order.getPostingFlag());
						resp.setSetupDate(order.getSetupDate());
						resp.setRespTime(order.getRespTime());
						resp.setDealAmt(order.getDealAmt());
						resp.setDealTime(order.getDealTime());
						resp.setOrderStatus(order.getOrderStatus());
						resp.setRespCode(order.getRespCode());
						resp.setRespMemo(order.getRespMemo());
						return resp;
					}
				});

	}

	@Override
	public void rePosting(String orderIds) {
		logger.debug("重入账操作,操作人:[{}],订单编号:[{}]", KC.threadLocal.getUserId(), orderIds);
		String[] idArray = orderIds.split(",");

		ArrayList<String> orderIdList = new ArrayList<>();
		for (String id : idArray) {
			orderIdList.add(id);
		}

		List<ClsOrder> orderList = new JPAQueryFactory(em).selectFrom(qClsOrder).where(qClsOrder.orderId.in(orderIdList)).fetch();

		for (ClsOrder order : orderList) {
			PushReq req = new PushReq();

			req.setPayOrg(order.getPayOrgCd());
			req.setOrderId(order.getOrderId().toString());
			req.setTransAmt(order.getDealAmt());
			req.setChannel(order.getPayChannel());
			req.setRespCode(RespCode.S_000.name());
			req.setRespDesc(RespCode.S_000.getDesc());

			rpcHandler.handler(tfbQueueAddr, tfbReposting, req, PushReq.class);
		}

	}


}
