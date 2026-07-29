/**
 * Project Name:cls-surface <br/>
 * File Name:LetterAuditSurface.java <br/>
 * Package Name:cn.sunline.cls.own.surface.limit <br/>
 * Date:2017年2月16日下午6:28:29 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved.
 */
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

import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayReg;
import cn.sunline.cls.own.surface.api.trade.IPublicRepaymentSurface;
import cn.sunline.cls.own.surface.api.trade.protocol.PublicRepaymentReq;
import cn.sunline.cls.own.surface.api.trade.protocol.PublicRepaymentResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.RepayType;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;

/**
 * <p>
 * 对公还款接口实现
 * </p>
 *
 * @version 1.0 2017年3月15日 Zcoup 修改内容:初版
 */
@Service
@Transactional
public class PublicRepaymentSurface implements IPublicRepaymentSurface {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@Value("#{env['tfcQueueAddr']}")
	private String tfcQueueAddr;

	@Value("#{env['tfcAdvSettleOffline']}")
	private String tfcAdvSettleOffline;

	@Value("#{env['corpRepaySingle']}")
	private String corpRepaySingle;

	@Autowired
	private RClsLoan rClsLoan;

	@Autowired
	private RClsLoanReg rClsLoanReg;

	@Autowired
	private ParameterFacility parameterFacility;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsRepayReg qClsRepayReg = QClsRepayReg.clsRepayReg;

	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

	QClsLoan qClsLoan = QClsLoan.clsLoan;

	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;

	/*
	 * (non-Javadoc)
	 *
	 * @see cn.sunline.cls.own.surface.api.trade.IPublicRepaymentSurface#
	 * queryPublicRepaymentPaging(cn.sunline.cls.infrastructure.shared.model.
	 * ClsRepayReg, cn.sunline.base.support.page.PageInfo)
	 */
	@Override
	public PageInfo<PublicRepaymentResp> queryPublicRepaymentPaging(PublicRepaymentReq param,
																	PageInfo<PublicRepaymentResp> pageInfo) {
		logger.debug("查询对公还款列表数据....");

		// 查询表达式构建
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsRepayReg.custId.eq(qClsContract.custId));
		if (StringUtils.isNotBlank(param.getBillNo())) {
			bb.and(qClsRepayReg.billNo.eq(param.getBillNo()));
		}
		if (StringUtils.isNotBlank(param.getXfrAcctNo()))
			bb.and(qClsRepayReg.xfrAcctNo.eq(param.getXfrAcctNo()));
		if (StringUtils.isNotBlank(param.getXfrAcctName()))
			bb.and(qClsRepayReg.xfrAcctName.eq(param.getXfrAcctName()));

		if (StringUtils.isNotBlank(param.getPromiseAmt()))
			bb.and(qClsRepayReg.promiseAmt.eq(new BigDecimal(param.getPromiseAmt())));

		if (StringUtils.isNotBlank(param.getCustId()))
			bb.and(qClsRepayReg.custId.eq(param.getCustId()));
		bb.and(qClsRepayReg.repayType.eq(RepayType.C));
		PageInfo<PublicRepaymentResp> resultPageInfo = QueryDslJpaBuilder.getBuilder(em)
				.selectFrom(qClsRepayReg, qClsContract).where(bb)
				.fetchPage(pageInfo, new IResultMapper<Tuple, PublicRepaymentResp>() {

					@Override
					public PublicRepaymentResp mapper(Tuple resource) {
						PublicRepaymentResp prp = new PublicRepaymentResp();
						prp.setClsRepayReg(resource.get(qClsRepayReg));
						return prp;
					}
				});

		return resultPageInfo;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see
	 * cn.sunline.cls.own.surface.api.trade.IPublicRepaymentSurface#queryLoanPaging(
	 * cn.sunline.cls.own.surface.api.trade.protocol.PublicRepaymentReq,
	 * cn.sunline.base.support.page.PageInfo)
	 */
	@Override
	public PageInfo<PublicRepaymentResp> queryLoanPaging(PublicRepaymentReq param,
														 PageInfo<PublicRepaymentResp> pageInfo) {
		logger.debug("查询还款计划列表数据....");

		// 查询表达式构建
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsLoan.custId.eq(qClsContract.custId));

		// 四大大组合查询参数custName/certNo/contrNo/billNo
		if (StringUtils.isNotBlank(param.getContrNo().trim()))
			bb.and(qClsLoan.loanAcctNo.eq(param.getContrNo().trim()));
		if (StringUtils.isNotBlank(param.getBillNo().trim()))
			bb.and(qClsLoan.billNo.eq(param.getBillNo().trim()));

		PageInfo<PublicRepaymentResp> resultPageInfo = QueryDslJpaBuilder.getBuilder(em)
				.selectFrom(qClsLoan, qClsContract).where(bb)
				.fetchPage(pageInfo, new IResultMapper<Tuple, PublicRepaymentResp>() {

					@Override
					public PublicRepaymentResp mapper(Tuple resource) {
						PublicRepaymentResp prp = new PublicRepaymentResp();
						prp.setClsLoan(resource.get(qClsLoan));
						return prp;
					}
				});

		return resultPageInfo;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see
	 * cn.sunline.cls.own.surface.api.trade.IPublicRepaymentSurface#save(cn.sunline.
	 * cls.surface.api.trade.protocol.PublicRepaymentReq)
	 */
	@Override
	public void save(PublicRepaymentReq param) {
//		// 计算并校验流水现有的可用额度freeAmt
//		BigDecimal freeAmt = clsBankFlow.getTxnAmt().subtract(clsBankFlow.getPostAmt());
//		if (BigDecimal.ZERO.compareTo(freeAmt) >= 0) {
//			freeAmt = BigDecimal.ZERO;
//			logger.error("流水可用金额不足：{}元；bankFlowNo={}", freeAmt, param.getBankFlowNo());
//			throw new ProcessException("流水可用金额不足：" + freeAmt + "元；bankFlowNo=" + param.getBankFlowNo());
//		}
//
//		OfflineRepayReq req = new OfflineRepayReq();
//
//		if (StringUtils.isNotBlank(param.getFlag())) {
//			req.setContrNo(param.getContrNo());
//			req.setBillNo(param.getBillNo());
//			if (param.getFlag().equals("Y")) {
//				try {
//					rpcHandler.handler(tfcQueueAddr, tfcAdvSettleOffline, req, TFCAdvSettleOfflineResp.class);
//				} catch (Exception e) {
//					logger.error("主动划扣提交失败billNo={}，{}", param.getBillNo(), e.getMessage());
//					throw new ProcessException("主动划扣提交失败，billNo=" + param.getBillNo() + "，" + e.getMessage());
//				}
//			}
//		} else {
//			// req.setBankCode(null); // 没有数据，写成null
//			req.setBillNo(param.getBillNo());
//			req.setCardNo(param.getXfrAcctNo());
//			req.setContrNo(param.getContrNo());
//			req.setCorpRepay(Indicator.Y); // 是否为对公还款
//			req.setCustName(param.getXfrAcctName());
//			// req.setDepositPostMethod(DepositPostMethod.D);
//			req.setExSystem(Constants.SYSTEM);
//			// req.setExTxnSeq(param.getExBankFlowNo()); //
//			// 用exBankFLowNo存会在一笔流水发起第二次对公还款时幂等
//			req.setExTxnSeq(SimpleUUIDUtils.generator()); // UUID生成唯一的外部交易流水号
//			req.setRepayAmt(new BigDecimal(param.getTxnAmt()));
//			req.setTerminalType(Constants.TERMINAL_TYPE_CLS);
//			req.setBankFlowNo(param.getBankFlowNo()); // cls_bank_flow表的交易流水号（主键）
//			// 承诺还款表的主键
//			if (StringUtils.isNotBlank(param.getRepayRegId()))
//				req.setRepayRegId(param.getRepayRegId());
//		}
//		// 减免罚息、罚金、滞纳金
//		Map<String, BigDecimal> waivedMap = new HashMap<String, BigDecimal>();
//		if (StringUtils.isNotBlank(param.getReducePenalty()))
//			waivedMap.put("PENALTY", new BigDecimal(param.getReducePenalty()));
//		if (StringUtils.isNotBlank(param.getReduceLateFee()))
//			waivedMap.put("LATE_FEE", new BigDecimal(param.getReduceLateFee()));
//		if (StringUtils.isNotBlank(param.getReduceMulct()))
//			waivedMap.put("MULCT_FEE", new BigDecimal(param.getReduceMulct()));
//		if (!waivedMap.isEmpty())
//			req.setWaivedMap(waivedMap);
//
//		try {
//			rpcHandler.handler(tfcQueueAddr, corpRepaySingle, req, RepayResp.class);
//		} catch (Exception e) {
//			logger.error("对公还款提交失败，{}", param.getBillNo(), e.getMessage());
//			throw new ProcessException("对公还款提交失败，" + e.getMessage());
//		}

	}

	@Override
	public PublicRepaymentResp queryPayInData(PublicRepaymentReq param) {
		PublicRepaymentResp resp = new PublicRepaymentResp();
		// 流水信息
		resp.setExBankFlowNo(param.getExBankFlowNo());
		resp.setTxnAmt(param.getTxnAmt());
		resp.setPostAmt(param.getPostAmt());
		resp.setFreeAmt(new BigDecimal(param.getTxnAmt()).subtract(new BigDecimal(param.getPostAmt())).toString());
		// 借据信息
		ClsLoan clsLoan = rClsLoan.findOne(qClsLoan.billNo.eq(param.getBillNo())).orElse(null);
		// 查询clsLoneReg
		ClsLoanReg clsLoanReg = rClsLoanReg
				.findOne(qClsLoanReg.loanAction.eq(LoanAction.S).and(qClsLoanReg.billNo.eq(param.getBillNo()))).orElse(null);
		if (null == clsLoanReg) {
			clsLoanReg = rClsLoanReg
					.findOne(qClsLoanReg.loanAction.eq(LoanAction.A).and(qClsLoanReg.billNo.eq(param.getBillNo()))).orElse(null);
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
		// 查询默认银行卡
//		ClsCustCard clsCustCard = cardInquirer.findDefaultDdCard(product, clsLoan.getCustId(), clsLoan.getLoanAcctNo());
//		if (null == clsCustCard) {
//			logger.debug("默认银行卡查询失败，参数productCd={}，custId={}，contrNo={}", clsLoan.getProductCd(), clsLoan.getCustId(),
//					clsLoan.getLoanAcctNo());
//			throw new ProcessException("默认银行卡查询失败，参数productCd=" + clsLoan.getProductCd() + "，custId="
//					+ clsLoan.getCustId() + "，contrNo=" + clsLoan.getLoanAcctNo());
//		}

//		resp.setClsCustCard(clsCustCard);
		resp.setClsLoanReg(clsLoanReg);
		resp.setClsLoan(clsLoan);
		return resp;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cn.sunline.cls.own.surface.api.trade.IPublicRepaymentSurface#
	 * getProductCodeName()
	 */
	@Override
	public Map<String, String> getProductCodeName() {
		Map<String, String> map = new HashMap<String, String>();
		List<Product> list = parameterFacility.retrieveParameterObjectList(Product.class);
		for (Product product : list) {
			map.put(product.productCd, product.productName);
		}
		return map;
	}

	/**
	 * 获取符合要求的ClsLoanReg
	 */
	@Override
	public PublicRepaymentResp queryClsLoanReq(PublicRepaymentReq param) {
		// 查询clsLoneReg
		ClsLoanReg clsLoanReg = rClsLoanReg
				.findOne(qClsLoanReg.loanAction.eq(LoanAction.S).and(qClsLoanReg.billNo.eq(param.getBillNo()))).orElse(null);
		PublicRepaymentResp publicRepaymentResp = new PublicRepaymentResp();
		publicRepaymentResp.setClsLoanReg(clsLoanReg);
		return publicRepaymentResp;
	}

//	/**
//	 * 查找银行卡号
//	 */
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

}
