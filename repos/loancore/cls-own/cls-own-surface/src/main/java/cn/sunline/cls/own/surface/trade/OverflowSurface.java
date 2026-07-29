/**
 * Project Name:cls-surface <br/>
 * File Name:OverflowSurface.java <br/>
 * Package Name:cn.sunline.cls.own.surface.trade <br/>
 * Date:2017年3月13日下午12:05:44 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved.
 */
package cn.sunline.cls.own.surface.trade;

import java.math.BigDecimal;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositResp;
import cn.sunline.cls.own.surface.api.trade.IOverflowSurface;
import cn.sunline.cls.own.surface.api.trade.protocol.OverflowQueryReq;
import cn.sunline.cls.own.surface.api.trade.protocol.OverflowQueryResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;
import cn.sunline.rpc.common.txn.process.RPCHandler;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * <p>
 * //TODO 溢缴款转出Service
 * </p>
 *
 * @version 1.0 2017年3月13日 yangwq 修改内容:初版
 */
@Service
@Transactional
public class OverflowSurface implements IOverflowSurface {

	@Value("#{env['tfdQueueAddr']}")
	private String tfdQueueAddr;

	@Value("#{env['tfdDepositSingle']}")
	private String tfdDepositSingle;

	@Autowired
	private RPCHandler rpcHandler;

	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RClsLoan rClsLoan;

	@Autowired
	private ParameterFacility parameterFacility;

	private QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

	private QClsLoan qClsLoan = QClsLoan.clsLoan;

	private QClsOrder qClsOrder = QClsOrder.clsOrder;

	/**
	 * 查询溢缴款列表数据
	 */
	@Override
	public PageInfo<OverflowQueryResp> queryOverflowListData(OverflowQueryReq req,
															 PageInfo<OverflowQueryResp> pageInfo) {
		logger.debug("查询列表数据开始");
		PageInfo<OverflowQueryResp> resultInfo = null;
		try {
			resultInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsContract, qClsLoan)
					.where(getBooleanBuilder(req).and(qClsLoan.depositBal.gt(0))
							.and(qClsContract.custId.eq(qClsLoan.custId)))
					.fetchPage(pageInfo, new IResultMapper<Tuple, OverflowQueryResp>() {

						@Override
						public OverflowQueryResp mapper(Tuple resource) {
							OverflowQueryResp resp = new OverflowQueryResp();
							resp.setClsLoan(resource.get(qClsLoan));
							// resp.setClsOrder(resource.get(qClsOrder));
							return resp;
						}
					});
		} catch (Exception e) {
			throw new ProcessException("查询溢缴款列表数据异常" + e.getMessage());
		}
		logger.debug("查询列表数据结束");
		return resultInfo;
	}

	/**
	 * <p>
	 * date：2017年3月13日下午12:17:01
	 * </p>
	 *
	 * @author yangwq
	 * @param req
	 * @return
	 */
	private BooleanBuilder getBooleanBuilder(OverflowQueryReq req) {
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsLoan.isNotNull().and(qClsContract.custId.eq(qClsLoan.custId))
				.and(qClsLoan.depositBal.stringValue().notLike("0.00")));
		if (StringUtils.isNotBlank(req.getContrNo())) {
			bb.and(qClsLoan.loanAcctNo.like(BaseQueryUtils.like(req.getContrNo())));
		}
		if (StringUtils.isNotBlank(req.getqBillNo())) {
			bb.and(qClsLoan.billNo.like(BaseQueryUtils.like(req.getqBillNo())));
		}
		return bb;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see
	 * cn.sunline.cls.own.surface.api.trade.IOverflowSurface#getLoanAndCust(java.
	 * lang.String)
	 */
	@Override
	public Tuple getLoanAndCust(String billNo) {

		Tuple tuple = null;
		try {
			tuple = new JPAQueryFactory(em).select(qClsLoan, qClsContract, qClsContract)
					.from(qClsLoan, qClsContract, qClsContract)
					.where(qClsLoan.isNotNull().and(qClsLoan.custId.eq(qClsContract.custId))
							.and(qClsLoan.loanAcctNo.eq(qClsContract.loanAcctNo)).and(qClsLoan.billNo.eq(billNo)))
					.fetchOne();
		} catch (Exception e) {
			throw new ProcessException(e.getMessage());
		}
		return tuple;
	}

	/*
	 * 查询转出历史数据
	 */
	@Override
	public PageInfo<ClsOrder> queryTransferHisData(String billNo, PageInfo<ClsOrder> pageInfo) {
		PageInfo<ClsOrder> resultInfo = null;
		try {
			resultInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsOrder)
					.where(new BooleanBuilder().and(qClsOrder.isNotNull().and(qClsOrder.billNo.eq(billNo)))
							.and(qClsOrder.orderType.eq(OrderType.DEPOSIT)))
					.fetchPage(pageInfo);
		} catch (Exception e) {
			throw new ProcessException("查询溢缴款转出历史数据异常" + e.getMessage());
		}
		return resultInfo;
	}

	public String getCradPackage(String billNo) {
		ClsLoan clsLoan = rClsLoan.findOne(qClsLoan.billNo.eq(billNo)).orElse(null);

		if (null == clsLoan) {
			logger.debug("借据信息查询失败，参数billNo={}", billNo);
			throw new ProcessException("借据信息查询失败，参数billNo=" + billNo);
		}
		// 查询产品
		Product product = parameterFacility.retrieveParameterObject(clsLoan.getProductCd(), Product.class);
		if (null == product) {
			logger.debug("产品信息查询失败，参数productCd={}", clsLoan.getProductCd());
			throw new ProcessException("客户信息查询失败，参数productCd=" + clsLoan.getProductCd());
		}
		// new JPAQueryFactory(em).selectFrom(QClsLoan.clsLoan).where(QClsLoan.clsLoan.billNo.eq(billNo)).distinct();
		StringBuilder sb = new StringBuilder();
		sb.append("[");
		try {
			// Iterable<ClsCustCard> cardArray =
			// rClsCustCard.findAll(qClsCustCard.custId.eq(clsLoan.getCustId()));
			// Iterable<ClsCustCard> cardArray = (Iterable<ClsCustCard>)
			// new JPAQueryFactory(em).selectFrom(QClsLoan.clsLoan).where(qClsCustCard.custId.eq(clsLoan.getCustId())).groupBy(qClsCustCard.custId).distinct();
			// 查找银行卡信息
//			List<ClsCustCard> cardArray = cardInquirer.findAllBindDdCards(product, clsLoan.getCustId(),
//					clsLoan.getLoanAcctNo());
//			for (ClsCustCard clsCustCard : cardArray) {
//				System.out.println(clsCustCard.getCardNo());
//				sb.append("{");
//				sb.append("\"name\":\"" + clsCustCard.getBankName() + "\",\"no\":\"" + clsCustCard.getCardNo() + "\"");
//				sb.append("},");
//			}
		} catch (Exception e) {
			throw new ProcessException("查询客户卡包数据异常" + e.getMessage());
		}
		// 银行卡json字符串拼接
		String cardJson = sb.append("]").toString();
		if (cardJson.length() > 2) {
			cardJson = cardJson.substring(0, cardJson.lastIndexOf(",")) + "]";
		}
		return cardJson;
	}

	/**
	 * 溢缴款转出
	 */
	@Override
	public void transfer(String cardNo, String contrNo, String billNo, String amount) {

		TFDDepositReq req = new TFDDepositReq();
		req.setCardNo(cardNo);
		req.setAmount(new BigDecimal(amount));
		req.setBillNo(billNo);
		req.setContrNo(contrNo);
		req.setExTxnSeq(SimpleUUIDUtils.generator());
		req.setExSystem(Constants.SYSTEM);
		req.setTerminalType(Constants.TERMINAL_TYPE_CLS);
		rpcHandler.handler(tfdQueueAddr, tfdDepositSingle, req, TFDDepositResp.class);
	}

}
