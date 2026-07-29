package cn.sunline.cls.own.surface.trade;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.service.api.tfc.repay.proto.DeductReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.own.service.api.tnt.proto.TNTAdvSettleReq;
import cn.sunline.cls.own.surface.api.trade.IInitiativeDeductSurface;
import cn.sunline.cls.own.surface.api.trade.protocol.InitiativeDeductReq;
import cn.sunline.cls.own.surface.api.trade.protocol.InitiativeDeductResp;
import cn.sunline.cls.own.surface.api.trade.protocol.TNTAdvSettleResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;
import cn.sunline.rpc.common.txn.process.RPCHandler;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * <p>
 * 主动划扣接口实现
 * </p>
 *
 * @version 1.0 2017年3月15日 Zcoup 修改内容:初版
 */
@Service
@Transactional
public class InitiativeDeductSurface implements IInitiativeDeductSurface {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@Value("#{env['tfcQueueAddr']}")
	private String tfcQueueAddr;

	@Value("#{env['tntQueueAddr']}")
	private String tntQueueAddr;

	@Value("#{env['deductRepaySingle']}")
	private String deductRepaySingle;

	@Value("#{env['tntAdvSettle']}")
	private String tntAdvSettle;

	@Value("#{env['tfcAdvSettle']}")
	private String tfcAdvSettle;

	@Autowired
	private RClsLoan rClsLoan;

	@Autowired
	private RClsLoanReg rClsLoanReg;

	@Autowired
	private ParameterFacility parameterFacility;

//	@Autowired
//	private CardInquirer cardInquirer;

	@Autowired
	private RPCHandler rpcHandler;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoan qClsLoan = QClsLoan.clsLoan;

	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

	QClsOrder qClsOrder = QClsOrder.clsOrder;

	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;

	/*
	 * (non-Javadoc)
	 *
	 * @see
	 * cn.sunline.cls.own.surface.api.trade.IDeductSurface#queryDeductPaging(cn.
	 * sunline.cls.surface.api.trade.protocol.DeductRequest,
	 * cn.sunline.comm.page.PageInfo)
	 */
	@Override
	public PageInfo<InitiativeDeductResp> queryDeductPaging(InitiativeDeductReq param,
															PageInfo<InitiativeDeductResp> pageInfo) {
		logger.debug("查询主动划扣首页列表数据");

		BooleanBuilder bb = new BooleanBuilder();
		/**
		 * add by huangzewen 2017-09-22 主动划扣页面数据过滤——包括逾期、终止与核销的数据
		 */
		bb.and(qClsLoan.custId.eq(qClsContract.custId))
				.and(qClsLoan.loanStatus.in(LoanStatus.O, LoanStatus.T, LoanStatus.W));

		if (StringUtils.isNotBlank(param.getContrNo()))
			bb.and(qClsLoan.loanAcctNo.like(param.getContrNo().trim()));
		if (StringUtils.isNotBlank(param.getBillNo()))
			bb.and(qClsLoan.billNo.eq(param.getBillNo().trim()));
		pageInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsLoan, qClsContract).where(bb).fetchPage(pageInfo,
				new IResultMapper<Tuple, InitiativeDeductResp>() {

					@Override
					public InitiativeDeductResp mapper(Tuple resource) {
						InitiativeDeductResp deductResp = new InitiativeDeductResp();
						deductResp.setClsLoan(resource.get(qClsLoan));
						return deductResp;
					}

				});

		return pageInfo;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cn.sunline.cls.own.surface.api.trade.IInitiativeDeductSurface#
	 * queryDeductHisPaging(cn.sunline.cls.own.surface.api.trade.protocol.
	 * InitiativeDeductReq, cn.sunline.comm.page.PageInfo)
	 */
	@Override
	public PageInfo<ClsOrder> queryDeductHisPaging(InitiativeDeductReq param, PageInfo<ClsOrder> pageInfo) {
		logger.debug("查询主动划扣历史列表数据");

		BooleanBuilder bb = new BooleanBuilder();
		if (StringUtils.isNotBlank(param.getContrNo())) {
			bb.and(qClsOrder.loanAcctNo.eq(param.getContrNo()));
		}
		if (StringUtils.isNotBlank(param.getCustId())) {
			bb.and(qClsOrder.custId.eq(param.getCustId()));
		}
		if (StringUtils.isNotBlank(param.getBillNo())) {
			bb.and(qClsOrder.billNo.eq(param.getBillNo()));
		}
		bb.and(qClsOrder.orderType.eq(OrderType.OVER_DUE_REPAY));
		pageInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsOrder).where(bb).fetchPage(pageInfo);

		return pageInfo;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cn.sunline.cls.own.surface.api.trade.IDeductSurface#queryOne(java.lang.
	 * String)
	 */
	@Override
	public InitiativeDeductResp queryOne(String billNo) {
		logger.debug("查询一条主动划扣记录，参数billNo={}", billNo);
		// 查询clsLoan
		ClsLoan clsLoan = rClsLoan.findOne(qClsLoan.billNo.eq(billNo)).orElse(null);
		if (null == clsLoan) {
			logger.debug("借据信息查询失败，参数billNo={}", billNo);
			throw new ProcessException("借据信息查询失败，参数billNo=" + billNo);
		}
		// 查询clsLoneReg
		ClsLoanReg clsLoanReg = rClsLoanReg
				.findOne(qClsLoanReg.loanAction.eq(LoanAction.S).and(qClsLoanReg.billNo.eq(billNo))).orElse(null);
		if (null == clsLoanReg) {
			clsLoanReg = rClsLoanReg
					.findOne(qClsLoanReg.loanAction.eq(LoanAction.A).and(qClsLoanReg.billNo.eq(billNo))).orElse(null);
			if (null == clsLoanReg) {
				logger.debug("客户信息查询失败，参数custId={}", clsLoan.getCustId());
				throw new ProcessException("客户信息查询失败，参数custId=" + clsLoan.getCustId());
			}
		}
		// 查询产品
		Product product = parameterFacility.retrieveParameterObject(clsLoan.getProductCd(), Product.class);
		if (null == product) {
			logger.debug("产品信息查询失败，参数productCd={}", clsLoan.getProductCd());
			throw new ProcessException("客户信息查询失败，参数productCd=" + clsLoan.getProductCd());
		}
//		// 查询默认银行卡
//		ClsCustCard clsCustCard = cardInquirer.findDefaultDdCard(product, clsLoan.getCustId(), clsLoan.getLoanAcctNo());
//		if (null == clsCustCard) {
//			logger.debug("默认银行卡查询失败，参数productCd={}，custId={}，contrNo={}", clsLoan.getProductCd(), clsLoan.getCustId(),
//					clsLoan.getLoanAcctNo());
//			throw new ProcessException("默认银行卡查询失败，参数productCd=" + clsLoan.getProductCd() + "，custId="
//					+ clsLoan.getCustId() + "，contrNo=" + clsLoan.getLoanAcctNo());
//		}

		// 设置返回对象
		InitiativeDeductResp initiativeDeductResp = new InitiativeDeductResp();
		initiativeDeductResp.setClsLoan(clsLoan);
//		initiativeDeductResp.setClsCustCard(clsCustCard);

		initiativeDeductResp.setClsLoanReg(clsLoanReg);
		return initiativeDeductResp;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cn.sunline.cls.own.surface.api.trade.IInitiativeDeductSurface#
	 * getProductCodeNameMap()
	 */
	@Override
	public String getProductCodeNameMap() {
		Map<String, String> map = new HashMap<String, String>();
		List<Product> list = parameterFacility.retrieveParameterObjectList(Product.class);
		for (Product product : list) {
			map.put(product.productCd, product.productName);
		}
		return KC.json.serializerNoNull(map);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see
	 * cn.sunline.cls.own.surface.api.trade.IInitiativeDeductSurface#save(cn.sunline
	 * .cls.surface.api.trade.protocol.InitiativeDeductReq)
	 */
	@Override
	public void save(InitiativeDeductReq param) {
		logger.debug("划扣保存执行中。。。");

		DeductReq req = new DeductReq();

		if (StringUtils.isNotBlank(param.getFlag())) {
			req.setContrNo(param.getContrNo());
			req.setCardNo(param.getCardNo());
			req.setBillNo(param.getBillNo());
			if (param.getFlag().equals("Y")) {
				try {
					rpcHandler.handler(tfcQueueAddr, tfcAdvSettle, req, TNTAdvSettleResp.class);
				} catch (Exception e) {
					logger.error("主动划扣提交失败billNo={}，{}", param.getBillNo(), e.getMessage());
					throw new ProcessException("主动划扣提交失败，billNo=" + param.getBillNo() + "，" + e.getMessage());
				}
			}
		} else {
			req.setContrNo(param.getContrNo());
			req.setCardNo(param.getCardNo());
			req.setBillNo(param.getBillNo());
			req.setRepayAmt(new BigDecimal(param.getTxnAmt()));
			req.setExSystem(Constants.SYSTEM);
			req.setExTxnSeq(SimpleUUIDUtils.generator());
			req.setTerminalType(Constants.TERMINAL_TYPE_CLS);
		}

		// 减免罚息、罚金、滞纳金
		Map<String, BigDecimal> waivedMap = new HashMap<String, BigDecimal>();
		if (StringUtils.isNotBlank(param.getReducePenalty()))
			waivedMap.put("PENALTY", new BigDecimal(param.getReducePenalty()));
		if (StringUtils.isNotBlank(param.getReduceLateFee()))
			waivedMap.put("LATE_FEE", new BigDecimal(param.getReduceLateFee()));
		if (StringUtils.isNotBlank(param.getReduceMulct()))
			waivedMap.put("MULCT_FEE", new BigDecimal(param.getReduceMulct()));
		if (!waivedMap.isEmpty())
			req.setWaivedMap(waivedMap);

		try {
			rpcHandler.handler(tfcQueueAddr, deductRepaySingle, req, RepayResp.class);
		} catch (Exception e) {
			logger.error("主动划扣提交失败billNo={}，{}", param.getBillNo(), e.getMessage());
			throw new ProcessException("主动划扣提交失败，billNo=" + param.getBillNo() + "，" + e.getMessage());
		}
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see
	 * cn.sunline.cls.own.surface.api.trade.IInitiativeDeductSurface#queryCards(java
	 * .lang.String)
	 */
//	@Override
//	public PageInfo<ClsCustCard> queryCards(String billNo) {
//		logger.debug("查询查询银行卡信息，参数billNo={}", billNo);
//		// 查询clsLoan
//		ClsLoan clsLoan = rClsLoan.findOne(qClsLoan.billNo.eq(billNo)).orElse(null);
//		if (null == clsLoan) {
//			logger.debug("借据信息查询失败，参数billNo={}", billNo);
//			throw new ProcessException("借据信息查询失败，参数billNo=" + billNo);
//		}
//		// 查询产品
//		Product product = parameterFacility.retrieveParameterObject(clsLoan.getProductCd(), Product.class);
//		if (null == product) {
//			logger.debug("产品信息查询失败，参数productCd={}", clsLoan.getProductCd());
//			throw new ProcessException("客户信息查询失败，参数productCd=" + clsLoan.getProductCd());
//		}
//
//		// 查找银行卡信息
//		List<ClsCustCard> list = cardInquirer.findAllBindDdCards(product, clsLoan.getCustId(), clsLoan.getLoanAcctNo());
//
//		PageInfo<ClsCustCard> pageInfo = new PageInfo<>();
//		pageInfo.setData(list);
//		pageInfo.setTotolCount(list.size());
//		return pageInfo;
//	}

	@Override
	public InitiativeDeductResp queryClsLoanReq(String billNo) {
		// 查询clsLoneReg
		ClsLoanReg clsLoanReg = rClsLoanReg
				.findOne(qClsLoanReg.loanAction.eq(LoanAction.S).and(qClsLoanReg.billNo.eq(billNo))).orElse(null);
		InitiativeDeductResp initiativeDeductResp = new InitiativeDeductResp();
		initiativeDeductResp.setClsLoanReg(clsLoanReg);
		return initiativeDeductResp;
	}

	@Override
	public TNTAdvSettleResp getAmtByNo(String contrNo, String billNo) {
		logger.debug("查询查询提前结清信息，参数contrNo=" + contrNo + "参数billNo=" + billNo);
		TNTAdvSettleReq req = new TNTAdvSettleReq();
		req.setBillNo(billNo);
		req.setContrNo(contrNo);
		TNTAdvSettleResp resp = rpcHandler.handler(tntQueueAddr, tntAdvSettle, req, TNTAdvSettleResp.class);
		logger.debug("查询查询提前结清信息完成，总扣款金额为：" + resp.getTotalCutAmt() + ",结清手续费为：" + resp.getTxnFeeAmt());
		return resp;
	}
}
