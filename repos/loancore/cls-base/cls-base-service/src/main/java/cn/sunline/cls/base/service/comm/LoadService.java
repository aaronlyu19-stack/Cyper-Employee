package cn.sunline.cls.base.service.comm;

import cn.caijiajia.feecalculator.common.bo.config.LendConfigs;
import cn.caijiajia.feecalculator.common.bo.config.LoanConfigs;
import cn.caijiajia.feecalculator.common.bo.config.PenaltyConfigs;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.CalculatorVersionEnum;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.*;
import cn.sunline.cls.base.facility.stmt.StmtParam;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.enums.LoanType;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.api.pp.protocol.LoanExtBo;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 统一加载服务
 * @author liruilin
 *
 */
@Component
public class LoadService {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	private QClsTerm qClsTerm = QClsTerm.clsTerm;
	@Autowired
	private ContrInquirer contrInquirer;
	@Autowired
	private RepayInquirer repayInquirer;
	@Autowired
	private OrderInquirer orderInquirer;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private CustInquirer custInquirer;
	@Autowired
	private StmtInquirer stmtInquirer;
	
	/**
	 * 根据合同号加载合同，如果为空报错
	 * @param info
	 * @param contrNo
	 * @return
	 */
	public ClsLoanAcct loadContr(LoanInfo info, String contrNo){
		ClsLoanAcct contr = this.retrieveContr(info, contrNo);
		if(contr == null){
			RespCode.E_001.exception("加载合同失败，找不到合同号为["+ contrNo +"]的合同");
		}
		return contr;
	}
	
	/**
	 * 根据合同号加载合同
	 * @param info
	 * @param contrNo
	 * @return
	 */
	public ClsLoanAcct retrieveContr(LoanInfo info, String contrNo){
		ClsLoanAcct contr = contrInquirer.findContrByContrNo(contrNo);
		if(null!=info){
			info.setContr(contr);
		}
		return contr;
	}
	
	
	/**
	 * 根据借据号加载借据，如果为空报错
	 * @param context
	 * @param billNo
	 * @return
	 */
	public ClsLoan loadLoan(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String billNo){
		ClsLoan loan = this.retrieveLoan(context, billNo);
		if(loan == null){
			RespCode.E_001.exception("加载借据失败，找不到借据号为["+ billNo +"]的借据");
		}
		return loan;
	}
	
	/**
	 * 根据借据号加载借据
	 * @param context
	 * @param billNo
	 * @return
	 */
	public ClsLoan retrieveLoan(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String billNo){
		ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
		if(null!=context){
			context.getLoanInfo().setLoan(loan);
		}
		return loan;
	}
	
	/**
	 * 根据订单号加载订单，如果为空报错
	 * @param context
	 * @param orderId
	 * @return
	 */
	public ClsOrder loadOrder(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String orderId){
		return loadOrder(context, orderId, true);
	}
	
	/**
	 * 根据订单号加载订单，如果为空报错
	 * @param context
	 * @param orderId
	 * @return
	 */
	public ClsOrder loadOrder(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String orderId, boolean valiNullOrder){
		ClsOrder order = null;
		if (KC.string.isNotBlank(orderId)) {
			order = this.retrieveOrder(context, orderId);
		}
		if(valiNullOrder && order == null){
			RespCode.E_001.exception("加载支付订单失败，找不到订单号为["+ orderId +"]的订单");
		}
		return order;
	}


	/**
	 * 根据还款流水号、账期或借据号加载在途订单，如果为空报错
	 * @param context
	 * @param origOrderId 还款流水号
	 * @param stmtNo  账期
	 * @param billNoList   借据号集合
	 * @return
	 */
	public List<ClsOrder> loadOrder(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String origOrderId,String stmtNo,List<String> billNoList){
		List<ClsOrder> orderList = this.retrieveOrder(context, origOrderId,stmtNo,billNoList);
		if(orderList.isEmpty()){
			RespCode.E_001.exception("加载支付订单失败，没有找不到还款流水号为["+ origOrderId +"]的订单");
		}
		return orderList;
	}


	/**
	 * 根据还款流水号、账期或借据号加载订单
	 * @param context
	 * @param origOrderId 还款流水号
	 * @param stmtNo  账期
	 * @param billNoList   借据号
	 * @return
	 */
	public List<ClsOrder> retrieveOrder(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String origOrderId,String stmtNo,List<String> billNoList){
		List<ClsOrder> orderList = new ArrayList<>();
		if(!Objects.isNull(stmtNo)){
			ClsOrder clsOrder = orderInquirer.findOrderByOrigOrderIdAndStmtNo(origOrderId, stmtNo);
			if(clsOrder == null){
				RespCode.E_001.exception("加载支付订单失败，找不到还款流水号为["+ origOrderId +"],'账期为["+ stmtNo +"]的订单");
			}
			orderList.add(clsOrder);
		}
		if(!Objects.isNull(billNoList) && billNoList.size()!= 0){
			for (String billNo: billNoList) {
			  ClsOrder clsOrder = orderInquirer.findOrderByOrigOrderIdAndBillNo(origOrderId,billNo);
				if(clsOrder == null){
					RespCode.E_001.exception("加载支付订单失败，找不到还款流水号为["+ origOrderId +"],'借据号为["+ billNo +"]的订单");
				}
			  orderList.add(clsOrder);
			}
		}
		context.getLoanInfo().setClsOrderList(orderList);
		return orderList;
	}

	/**
	 *  通过还款流水号查询支付订单，如果billNo为空，查询还款流水号下所以子订单，否则查询指定的还款流水号下billNo的clsorder
	 * @param context
	 * @param origOrderId
	 * @param billNo
	 * @return
	 */
	public List<ClsOrder> retrieveOrderByOrigOrderIdOrBillNo(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context,String origOrderId,String billNo){
		List<ClsOrder> orderList = new ArrayList<>();
		if(Objects.isNull(billNo)){
			orderList = orderInquirer.findOrderByOrigOrderId(origOrderId, false);
		}else {
			orderList =orderInquirer.findOrderByOrigOrderIdAndBillNos(origOrderId,billNo);
		}
		context.setOrderList(orderList);
		return  orderList;
	}

	/**
	 * 通过还款流水号查询订单
	 * @param origOrderId 还款流水号
	 * @param isParent  true 查询父订单，false查询子订单
	 * @return
	 */
	public  List<ClsOrder> retrieveOrderByOrigOrderId(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context,String origOrderId,Boolean isParent){
		List<ClsOrder> clsOrderList = orderInquirer.findOrderByOrigOrderId(origOrderId, isParent);
		if(!Objects.isNull(clsOrderList) && clsOrderList.size() ==0){
			if(isParent){
				logger.warn("加载支付订单失败，找不到还款流水号为["+ origOrderId +"]的父订单");
			}else {
				logger.warn("加载支付订单失败，找不到还款流水号为["+ origOrderId +"]的子订单");
			}
		}
		if(isParent){
			context.setClsOrderList(clsOrderList);
		}
		return clsOrderList;
	}


	/**
	 * 通过入账流水号查询订单 ;如果billNo为null时查询入账流水号下的借据，不为空则查询指定借据的数据
	 * @param context
	 * @param extBizOrderId
	 * @param billNo
	 * @return
	 */
	public List<ClsOrder> retrieveOrder(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context,String extBizOrderId,String billNo){
		List<ClsOrder> list = new ArrayList<>();
		if(Objects.isNull(billNo)){
			list = this.retrieveOrderByExtBizOrderId(extBizOrderId);
		}else {
			list = this.retrieveOrderByExtBizOrderIdAndBillNo(extBizOrderId,billNo);
		}
		context.setOrderList(list);
		return list;
	}

	/**
	 * 通过入账流水号查询订单
	 * @param extBizOrderId 入账流水号
	 * @return
	 */
	public  List<ClsOrder> retrieveOrderByExtBizOrderId(String extBizOrderId){
		List<ClsOrder> clsOrderList = orderInquirer.findOrderListByExOrderId(extBizOrderId);
		if(!Objects.isNull(clsOrderList) && clsOrderList.size() ==0){
			RespCode.E_001.exception("加载支付订单失败，找不到入账流水号为["+ extBizOrderId +"]的入账订单");
		}
		return clsOrderList;
	}
	/**
	 * 通过入账流水号和借据号查询订单
	 * @param extBizOrderId 入账流水号
	 * @return
	 */
	public  List<ClsOrder> retrieveOrderByExtBizOrderIdAndBillNo(String extBizOrderId,String billNo){
		List<ClsOrder> clsOrderList = orderInquirer.findOrderListByExOrderIdAndBillNo(extBizOrderId,billNo);
		if(!Objects.isNull(clsOrderList) && clsOrderList.size() ==0){
			RespCode.E_001.exception("加载支付订单失败，找不到入账流水号为["+ extBizOrderId +"]借据号为["+billNo+"]的入账订单");
		}
		return clsOrderList;
	}

	/**
	 * 根据订单号加载订单
	 * @param context
	 * @param orderId
	 * @return
	 */
	public ClsOrder retrieveOrder(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String orderId){
		ClsOrder order = orderInquirer.findOrderByOrderId(orderId);
		context.getLoanInfo().setOrder(order);
		return order;
	}

	/**
	 * 根据外部订单号加载订单
	 * @param context
	 * @param orderId
	 * @return
	 */
	public ClsOrder findOrder(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String exBizOrderId){
		ClsOrder order = orderInquirer.findOrderByExOrderId(exBizOrderId);
		context.getLoanInfo().setOrder(order);
		return order;
	}


	// /**
	//  * 加载客户浮动利率
	//  * @param context
	//  * @param custId
	//  * @return
	//  */
//	public BigDecimal retrieveFloatRate(TxnContext<? extends ReqInfo, ? extends RespInfo> context, Long custId){
//		BigDecimal floatRate = custInquirer.findFloatRate(custId);
//		context.getLoanInfo().setFloatRate(floatRate);
//		return floatRate;
//	}
	
	/**
	 * 根据订单号加载借款登记信息，如果为空报错
	 * @param context
	 * @param orderId
	 * @return
	 */
	public ClsLoanReg loadLoanRegByOrderId(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String orderId){
		ClsLoanReg loanReg = this.retrieveLoanRegByOrderId(context, orderId);
		context.getLoanInfo().setLoanReg(loanReg);
		if(loanReg == null){
			RespCode.E_001.exception("加载借款登记失败，找不到订单号为["+ orderId +"]的借款登记");
		}
		return loanReg;
	}
	
	/**
	 * 根据外部订单号加载借款登记信息，如果为空报错
	 * @param context
	 * @param orderId
	 * @return
	 */
	public ClsLoanReg loadLoanRegByExBizOrderId(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String exBizOrderId){
		ClsLoanReg loanReg = loanInquirer.findLoanRegByExBizOrderId(exBizOrderId);
		context.getLoanInfo().setLoanReg(loanReg);
		if(loanReg == null){
			RespCode.E_001.exception("加载借款登记失败，找不到外部订单号为["+ exBizOrderId +"]的借款登记");
		}
		return loanReg;
	}
	
	/**
	 * 根据订单号加载借款登记信息
	 * @param context
	 * @param orderId
	 * @return
	 */
	public ClsLoanReg retrieveLoanRegByOrderId(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String orderId){
		ClsLoanReg loanReg = loanInquirer.findLoanRegByOrderId(orderId);
		context.getLoanInfo().setLoanReg(loanReg);
		return loanReg;
	}
	
	/**
	 * 根据借款登记号加载借款定义信息，如果为空报错
	 * @param context
	 * @param loanRegId
	 * @return
	 */
	public ClsLoanDef loadLoanDefByLoanRegId(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String loanRegId){
		ClsLoanDef loanDef = this.retrieveLoanDefByLoanRegId(context, loanRegId);
		if(loanDef == null){
			RespCode.E_001.exception("加载借款定义失败，找不到借款登记号为["+ loanRegId +"]的借款定义");
		}
		return loanDef;
	}
	
	/**
	 * 根据借款登记号加载借款定义信息
	 * @param context
	 * @param loanRegId
	 * @return
	 */
	public ClsLoanDef retrieveLoanDefByLoanRegId(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String loanRegId){
		ClsLoanDef loanDef = loanInquirer.findLoanDefByLoanRegId(loanRegId);
		context.getLoanInfo().setLoanDef(loanDef);
		return loanDef;
	}
	
	/**
	 * 根据借款登记号加载借款费用定义列表，如果为空报错
	 * @param context
	 * @param loanRegId
	 * @return
	 */
	public List<ClsLoanFeeDef> loadLoanFeeDefByLoanRegId(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String loanRegId){
		List<ClsLoanFeeDef> loanFeeDefs = this.retrieveLoanFeeDefByLoanRegId(context, loanRegId);
		if(loanFeeDefs == null){
			RespCode.E_001.exception("加载借款费用定义失败，找不到借款登记号为["+ loanRegId +"]的借款费用定义");
		}
		return loanFeeDefs;
	}
	
	/**
	 * 根据借款登记号加载借款费用定义列表
	 * @param context
	 * @param loanRegId
	 * @return
	 */
	public List<ClsLoanFeeDef> retrieveLoanFeeDefByLoanRegId(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String loanRegId){
		List<ClsLoanFeeDef> loanFeeDefs = loanInquirer.findLoanFeeDefListByLoanRegId(loanRegId);
		context.getLoanInfo().setLoanFeeDefList(loanFeeDefs);
		return loanFeeDefs;
	}

	/**
	 * 根据借据号加载借款费用定义列表
	 * @param context
	 * @param billNo
	 * @return
	 */
	public List<ClsLoanFeeDef> retrieveLoanFeeDefByBillNo(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String billNo){
		List<ClsLoanFeeDef> loanFeeDefs = loanInquirer.findLoanFeeDefList(billNo);
		context.getLoanInfo().setLoanFeeDefList(loanFeeDefs);
		return loanFeeDefs;
	}

	/**
	 * 根据借据号加载借款费用定义列表
	 *
	 * @param info
	 * @param billNo
	 * @return
	 */
	public List<ClsLoanFeeDef> retrieveLoanFeeDefByBillNo(LoanInfo info, String billNo) {
		List<ClsLoanFeeDef> loanFeeDefs = loanInquirer.findLoanFeeDefList(billNo);
		info.setLoanFeeDefList(loanFeeDefs);
		return loanFeeDefs;
	}
	
	/**
	 * 根据借据号加载贷款定义列表
	 * @param context
	 * @param billNo
	 * @return
	 */
	public ClsLoanDef retrieveLoanDefByBillNo(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String billNo){
		ClsLoanDef loanDef = loanInquirer.findLoanDef(billNo);
		context.getLoanInfo().setLoanDef(loanDef);
		return loanDef;
	}

	/**
	 * 根据借据号加载贷款定义列表
	 *
	 * @param info
	 * @param billNo
	 * @return
	 */
	public ClsLoanDef retrieveLoanDefByBillNo(LoanInfo info, String billNo) {
		ClsLoanDef loanDef = loanInquirer.findLoanDef(billNo);
		info.setLoanDef(loanDef);
		return loanDef;
	}

	/**
	 * 加载termList（到期的未还清的xfrInterm）、termMaps（所有期的term的Map）、xfrOurTerm（转出计划term）、feeMap（所有期的termFeeMap）
	 * @param context
	 * @param billNo
	 * @return
	 */
	public void retrieveTermAndTermFee(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String billNo) {
		LoanInfo info = context.getLoanInfo();

		List<ClsTerm> allTerms = loanInquirer.findTermByBillNo(billNo);

		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		List<ClsTerm> terms = Lists.newArrayList();
		List<ClsTerm> paidOutTermList = new ArrayList<ClsTerm>();
		int currTerm = info.getLoan().getTermNo().intValue();

		for(ClsTerm term : allTerms){
			termMap.put(term.getTermNo(), term);

			if (term.getTermNo() < currTerm) {
				terms.add(term);
			}

			if(term.getTermType().isXfrOut()){
				info.setXfrOutTerm(term);
				continue;
			}

			if(term.getTermStatus().isEnd()){
				paidOutTermList.add(term);
				continue;
			}
		}

		terms.remove(info.getXfrOutTerm());
		terms.removeAll(paidOutTermList);

		if(termMap.get(currTerm).getTermStatus().isOverDue()){
			// currTerm逾期也需要还款等处理
			terms.add(termMap.get(currTerm));
		}

		context.getLoanInfo().setTermList(terms);
		context.getLoanInfo().setCurrTerm(termMap.get(currTerm));
		context.getLoanInfo().setTermMap(termMap);

		// 加载完整的期供费用termFeeMap
		Map<String, ClsTermFee> termFeeMap = loanInquirer.findTermFeeByBillNo(billNo);
		info.setTermFeeMap(termFeeMap);

	}

	/**
	 * 加载termList
	 * @param info
	 * @param billNo
	 */
	public void retrieveTermAndTermFeeNew(LoanInfo info, String billNo) {

		List<ClsTerm> allTerms = loanInquirer.findTermByBillNo(billNo);

		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		List<ClsTerm> terms = Lists.newArrayList();
		List<ClsTerm> paidOutTermList = new ArrayList<ClsTerm>();
		int currTerm = info.getLoan().getTermNo().intValue();

		for(ClsTerm term : allTerms){
			termMap.put(term.getTermNo(), term);

			if (term.getTermNo() < currTerm) {
				terms.add(term);
			}

			if(term.getTermType().isXfrOut()){
				info.setXfrOutTerm(term);
				continue;
			}

			if(term.getTermStatus().isEnd()){
				paidOutTermList.add(term);
				continue;
			}
		}

		terms.remove(info.getXfrOutTerm());
		terms.removeAll(paidOutTermList);

		if(termMap.get(currTerm).getTermStatus().isOverDue()){
			// currTerm逾期也需要还款等处理
			terms.add(termMap.get(currTerm));
		}

		info.setTermList(terms);
		info.setCurrTerm(termMap.get(currTerm));
		info.setTermMap(termMap);

		// 加载完整的期供费用termFeeMap
		Map<String, ClsTermFee> termFeeMap = loanInquirer.findTermFeeByBillNo(billNo);
		info.setTermFeeMap(termFeeMap);

	}

	/**
	 * 根据借据号查询该借据下所有的期供
	 */
	public void retrieveTermByBillNo(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String billNo){
		List<ClsTerm> allTerms = loanInquirer.findTermByBillNo(billNo);

		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		Map<String, ClsTerm> termIdMap = Maps.newLinkedHashMap();
		for(ClsTerm term : allTerms){
			termMap.put(term.getTermNo(), term);
			termIdMap.put(term.getTermId(), term);
		}
		context.getLoanInfo().setTermMap(termMap);
		context.getLoanInfo().setTermIdMap(termIdMap);
	}

	/**
	 * 根据借据号查询该借据下所有的期供
	 */
	public void retrieveTermByBillNoNotTermId(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String billNo){
		List<ClsTerm> allTerms = loanInquirer.findTermByBillNo(billNo);

		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		for(ClsTerm term : allTerms){
			termMap.put(term.getTermNo(), term);
		}
		context.getLoanInfo().setTermMap(termMap);
	}

	/**
	 * 加载termList（到期的为还清的xfrInterm）、termMaps（所有期的term的Map）、xfrOurTerm（转出计划term）、feeMap（所有期的termFeeMap）
	 *
	 * @param info
	 * @param billNo
	 * @return
	 */
	public void retrieveTermAndTermFee(LoanInfo info, String billNo) {

		List<ClsTerm> allTerms = loanInquirer.findTermByBillNo(billNo);

		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		List<ClsTerm> terms = Lists.newArrayList();
		List<ClsTerm> paidOutTermList = Lists.newArrayList();
		int currTerm = info.getLoan().getTermNo();

		for (ClsTerm term : allTerms) {
			termMap.put(term.getTermNo(), term);

			if (term.getTermNo() < currTerm) {
				terms.add(term);
			}

			if (term.getTermType().isXfrOut()) {
				info.setXfrOutTerm(term);
				continue;
			}

			if (term.getTermStatus().isEnd()) {
				paidOutTermList.add(term);
			}
		}

		terms.remove(info.getXfrOutTerm());
		terms.removeAll(paidOutTermList);

		if (termMap.get(currTerm).getTermStatus().isOverDue()) {
			// currTerm逾期也需要还款等处理
			terms.add(termMap.get(currTerm));
		}

		info.setTermList(terms);
		info.setCurrTerm(termMap.get(currTerm));
		info.setTermMap(termMap);

		// 加载完整的termFeeMap
		Map<String, ClsTermFee> termFeeMap = loanInquirer.findTermFeeByBillNo(billNo);
		info.setTermFeeMap(termFeeMap);

	}


	/**
	 * 账单重分期加载可以重分期的期供（未结清的期供和未分期的）
	 *
	 * @param info
	 * @param contrNo 合同号
	 * @param stmtNo 账期
	 * @return
	 */
	public List<ClsTerm> retrieveStmtTerm(LoanInfo info, String contrNo,String stmtNo) {

		List<ClsTerm> allTerms = this.retrieveTermByContrNoAndStmtNo(contrNo,stmtNo);
		List<ClsTerm> isNotTermList = Lists.newArrayList();
		for (ClsTerm term : allTerms) {
			TermStatus termStatus = term.getTermStatus();
			if(TermStatus.S != termStatus){
				//去加载借据，看贷款类型是否是分期过得借据
				String billNo = term.getBillNo();
				ClsLoan clsLoan = loanInquirer.findLoanByBillNo(billNo);
				LoanType loanType = clsLoan.getLoanType();
				if(LoanType.T != loanType){
					isNotTermList.add(term);
				}
			}
		}
//		info.setIsNotTermList(isNotTermList);
		return isNotTermList;
		/*for (ClsTerm term : allTerms) {
			termMap.put(term.getTermNo(), term);

			if (term.getTermNo() < currTerm) {
				terms.add(term);
			}

			if (term.getTermType().isXfrOut()) {
				info.setXfrOutTerm(term);
				continue;
			}

			if (term.getTermStatus().isEnd()) {
				paidOutTermList.add(term);
			}
		}

		terms.remove(info.getXfrOutTerm());
		terms.removeAll(paidOutTermList);

		if (termMap.get(currTerm).getTermStatus().isOverDue()) {
			// currTerm逾期也需要还款等处理
			terms.add(termMap.get(currTerm));
		}

		info.setTermList(terms);
		info.setCurrTerm(termMap.get(currTerm));
		info.setTermMap(termMap);

		// 加载完整的termFeeMap
		Map<String, ClsTermFee> termFeeMap = loanInquirer.findTermFeeByContrNoAndStmtNo(contrNo,stmtNo);*/
	}


	/**
	 * 加载还款登记
	 * @param context
	 * @param orderId
	 * @return
	 */
	public ClsRepayReg retrieveRepayReg(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String orderId){
		ClsRepayReg reg = repayInquirer.findRepayReg(orderId);
		context.getLoanInfo().setRepayReg(reg);
		return reg;
	}
	
	
	/**
	 * 加载还款登记，如果为空报错
	 * @param context
	 * @param repayRegId
	 * @return
	 */
	public ClsRepayReg loadRepayReg(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String repayRegId){
		ClsRepayReg reg = this.retrieveRepayReg(context, repayRegId);
		if(reg == null){
			RespCode.E_001.exception("加载还款登记失败，找不到订单号为["+ repayRegId +"]的还款登记");
		}
		return reg;
	}


	/**
	 * 根据合同号和账期加载账单信息，如果为空报错
	 * @param info
	 * @param contrNo 合同号
	 * @param stmtNo 账期
	 * @return
	 */
	public ClsStmt retrieveClsStmt(LoanInfo info, String contrNo,String stmtNo){
		ClsStmt clsStmt = stmtInquirer.findClsStmtByContrNoAndStmtNo(contrNo,stmtNo);
		if (Objects.isNull(clsStmt)){
			RespCode.E_001.exception("加载加载账单信息失败，找不到合同号为["+ contrNo +"]，账期为[" +stmtNo+"的账单信息");
		}
		info.setClsStmt(clsStmt);
		return clsStmt;
	}

	/**
	 * 按合同号和账期查询所有期供
	 * @param contrNo
	 * @param stmtNo
	 * @return
	 */
	public List<ClsTerm> retrieveTermByContrNoAndStmtNo(String contrNo,String stmtNo){
		return loanInquirer.findTermByContrNoAndStmtNo(contrNo,stmtNo);
	}

	/**
	 * 按和账期查询所有期供
	 * @param uid 客户唯一标识
	 * @param stmtNo 期供
	 * @return
	 */
	public List<ClsTerm> retrieveTermByUidAndStmtNo(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context,String uid,String stmtNo){
		List<ClsTerm> clsTermList = loanInquirer.findTermByUidAndStmtNo(uid, stmtNo);
		if(clsTermList.isEmpty()){
			RespCode.E_001.exception("加载期供信息失败，找不到uid为["+ uid +"]，账期为[" +stmtNo+"的期供信息");
		}
		context.setClsTermList(clsTermList);
		//加载所以的期供，并保存为map类型
		Map<String, ClsTerm> termMap = Maps.newLinkedHashMap();
		for (ClsTerm term:clsTermList) {
			termMap.put(term.getTermId(), term);
		}
		context.getLoanInfo().setTermIdMap(termMap);
		return clsTermList;
	}

	/**
	 * 账单制根据期供信息加载借据信息
	 * @return
	 */
	public List<ClsLoan> retrieveByTermList(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context,List<ClsTerm> termList){
		List<ClsLoan> loanList = new ArrayList<>();
		for (ClsTerm clsTerm: termList) {
			String billNo1 = clsTerm.getBillNo();
			ClsLoan clsLoan = this.retrieveByBillNo(billNo1);
			loanList.add(clsLoan);
		}
		context.getLoanInfo().setClsLoanList(loanList);
		return loanList;
	}

	/**
	 * 根据借据号加载借据信息
	 * @param billNo
	 * @return
	 */
	public  ClsLoan retrieveByBillNo(String billNo){
		ClsLoan clsLoan = loanInquirer.findLoanByBillNo(billNo);
		if(Objects.isNull(clsLoan)){
			RespCode.E_001.exception("加载期供信息失败，找不到billNo为["+ billNo +"]的借据表信息");
		}
		return clsLoan;
	}

	/**
	 * @return
	 * @exception
	 * @author zzq
	 * @date 2020/6/15 11:38 上午
	 * <p>
	 *    根据传入借据列表，返回对应的借据对象
     *    !!! 此方法使用 in 不同数据库的in 是有不同的大小限制的，谨慎使用!!!
	 * </p>
	 */
	public List<ClsLoan> retrieveByBillNos(List<String> billNos){
        List<ClsLoan> loanByBillNos = loanInquirer.findLoanByBillNos(billNos);
        List<String> loanListBill = new ArrayList<>();
		for (ClsLoan clsLoan:loanByBillNos) {
			loanListBill.add(clsLoan.getBillNo());
		}
       List<String> differenceList = billNos.stream().filter(billNo-> !loanListBill.contains(billNo)).collect(Collectors.toList());
        if (differenceList.size() > 0) {
            RespCode.E_001.exception("加载期供信息失败，找不到billNo为["+ differenceList.toString() +"]的借据表信息");
        }
        return  loanByBillNos;
    }
	/**
	 * 根据合同号查询所有的借据
	 * @param contrNo
	 * @return
	 */
	public List<ClsLoan> retrieveClsLoanByContrNo(String contrNo){
		return loanInquirer.findLoanByContrNo(contrNo);
	}
	/**
	 * 根据uid查询所有的借据
	 * @param uid
	 * @return
	 */
	public List<ClsLoan> retrieveClsLoanByUid(String uid){
		return loanInquirer.findLoanByUid(uid);
	}
	/**
	 * 根据uid查询所有的借据
	 * @param uids
	 * @return
	 */
	public List<ClsLoan> retrieveClsLoanByUids(List<String> uids){
		return loanInquirer.findLoanByUids(uids);
	}

	/**
	 * 按照合同还查询合同表
	 * @param contrNo
	 * @return
	 */
	public ClsLoanAcct loadContractByNo(String contrNo) {
		return contrInquirer.findContrByContrNo(contrNo);
	}
	
	/**
	 * 按照主键查询合同表
	 * @param uid
	 * @return
	 */
	public ClsLoanAcct loadContractByUid(String uid) {
		return contrInquirer.loadContractByUid(uid);
	}
	/**
	 * 按照参数查询合同表
	 * @param parmMap
	 * @return
	 */
	public ClsLoanAcct loadContractByParam(Map<String, String> parmMap) {
		return contrInquirer.loadContractByParam(parmMap);
	}
	/**
	 * 按照合同还查询客户账单更新表
	 * @param contrNo
	 * @return
	 */
	public ClsCustStmtUpdate loadCustStmtByNo(String contrNo) {
		return custInquirer.loadCustStmtByNo(contrNo);
	}

	/**
	 * 根据合同号查所有期供
	 * @param stmtParam
	 * @return
	 */
	public List<ClsStmt> findStmtByContract(StmtParam stmtParam) {
		return stmtInquirer.findClsStmtByContrNoAndStatus(stmtParam);
	}

	/**
	 * 根据uid查询状态为还款中的账单制分期，剩余未还金额汇总
	 *
	 * @param uid 用户id
	 * @return
	 */
	public BigDecimal payingAmt(String uid) {
		final List<ClsTerm> unSettleTermByUid = loanInquirer.findUnSettleTermByUid(uid);
		return unSettleTermByUid.stream()
				.filter(clsTerm -> Indicator.Y.name().equals(clsTerm.getPayFlag()))
				.filter(clsTerm -> StringUtils.isNotBlank(clsTerm.getStmtNo()))
				.map(ClsTerm::getUnpaidAmt).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
	}

	/**
	 * 根据合同号和期号查询term表
	 * @param contrNo
	 * @param stmtNo
	 * @return
	 */
	public ClsStmt findClsStmtByCAndN(String contrNo,String stmtNo) {
		return stmtInquirer.findClsStmtByCAndN(contrNo,stmtNo);
	}

	/**
	 * 根据原订单编号查询订单表列表
	 * @param origOrderId
	 * @return
	 */
	public List<ClsOrder> loadOrderByOrigOrderIdList(String origOrderId) {
		return orderInquirer.findOrderByOrigOrderIdList(origOrderId);
	}

	/**
	 * 根据入账流水号订单表列表
	 * @param extBizOrderId
	 * @return
	 */
	public List<ClsOrder> loadOrderByExtBizOrderId(String extBizOrderId) {
		return orderInquirer.findOrderByExtBizOrderId(extBizOrderId);
	}

	/**
	 * 根据客户id和账期查询账单信息
	 * @param uid
	 * @param stmtNo
	 * @return
	 */
	public void loadClsStmtByUidAndStmNo(ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context,String uid,String stmtNo) {
		ClsStmt clsStmt = stmtInquirer.findClsStmtByUidAndStmNo(uid, stmtNo);
		if(Objects.isNull(clsStmt)){
			RespCode.E_001.exception("加载账单失败，找不到客户号为["+ uid +"],'账期为["+ stmtNo +"]的账单");
		}
		context.getLoanInfo().setClsStmt(clsStmt);
	}

	/**
	 * 保存指定账单信息
	 * @param clsStmt
	 */
	public void saveClsStmt(ClsStmt clsStmt){
		stmtInquirer.saveClsStmt(clsStmt);
	}
	
	
	/**
	 * 根据还款流水号、借据号和状态加载订单
	 * @param origOrderId 还款流水号
	 * @param billNoList   借据号
	 * @param orderStatus   状态
	 * @return
	 */
	public List<ClsOrder> retrieveOrders(String origOrderId,List<String> billNoList,OrderStatus orderStatus){
		List<String> stringList = new ArrayList<>();
		List<ClsOrder> orderList= orderInquirer.findOrderByOrigOrderIdAndBillNoAndStatus(origOrderId, billNoList, orderStatus);
		for (ClsOrder order:orderList) {
			stringList.add(order.getBillNo());
		}
		List<String> differenceList = billNoList.stream().filter(billNo-> !stringList.contains(billNo)).collect(Collectors.toList());
		if (differenceList.size() > 0) {
//			RespCode.E_001.exception("加载期供信息失败，找不到billNo为["+ differenceList.toString() +"]的借据表信息");
			RespCode.E_001.exception("加载支付订单失败，找不到还款流水号为["+ origOrderId +"],'借据号为["+ differenceList.toString() +"],状态为["+orderStatus+"]的订单");
		}
		/*if(!Objects.isNull(billNoList) && billNoList.size()!= 0){
			for (String billNo: billNoList) {
			  ClsOrder clsOrder = orderInquirer.findOrderByOrigOrderIdAndBillNoAndStatus(origOrderId, billNo, orderStatus);
				if(clsOrder == null){
					RespCode.E_001.exception("加载支付订单失败，找不到还款流水号为["+ origOrderId +"],'借据号为["+ billNo +"],状态为["+orderStatus+"]的订单");
				}
			  orderList.add(clsOrder);
			}
		}*/
//		context.getLoanInfo().setClsOrderList(orderList);
		return orderList;
	}
	/**
	 * 根据借据号查询list
	 * @param billNo
	 * @return
	 */
	public List<ClsTerm> findTermlistByBillNo(String billNo){
		return new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.billNo.eq(billNo).and(qClsTerm.termStatus.eq(TermStatus.O))).fetch();
	}

	/**
	 * 根据借据号查询期供
	 * @param billNo
	 * @return
	 */
	public List<ClsTerm> findTermBillNo(String billNo){
		List<ClsTerm> clsTermList = new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.billNo.eq(billNo)).fetch();
		if(Objects.isNull(clsTermList) || clsTermList.size() ==0){
			RespCode.E_001.exception("加载期供信息失败，找不到billNo号为["+ billNo +"]的期供信息");
		}
		return clsTermList;
	}

	/**
	 * 根据term号查询期供表
	 * @param termId
	 */
	public ClsTerm findTermById(String termId) {
		ClsTerm clsTerm = new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.termId.eq(termId)).fetchFirst();
		if(Objects.isNull(clsTerm)){
			RespCode.E_001.exception("加载期供信息失败，找不到termId号为["+ termId +"]的期供信息");
		}
		return clsTerm;
	}

	/**
	 * 根据还款流水号、入账流水号查询order表，判断是否存在数据，若存在返回ture，否则返回false
	 * @param origOrderId 还款流水号
	 * @param extBizOrderId  入账流水号
	 * @return
	 */
	public Boolean retrieveOrdersByOrigAndBizOrderId(String origOrderId,String extBizOrderId){
		long count = orderInquirer.findOrderByOrigAndBizOrderId(origOrderId, extBizOrderId);
		if(count >0){
			return true;
		}
		return false;
	}

	/**
	 * 保存cls_loan_ext信息
	 * @param uid
	 * @param billNo
	 * @param req
	 */
	public void saveClsLoanExt(String uid, String billNo, PushReq req){
		Boolean existValue = false;
		LoanConfigs loanConfigs = req.getLoanConfigs();
		BigDecimal applyPrincipal = req.getApplyPrincipal();
		ClsLoanExt clsLoanExt = new ClsLoanExt();
		if(!Objects.isNull(loanConfigs)){
			existValue = true;
			BigDecimal lpr = loanConfigs.getLpr();
			BigDecimal upperLimitOfRate = loanConfigs.getUpperLimitOfRate();
			LendConfigs lendConfigs = loanConfigs.getLendConfigs();
			PenaltyConfigs penaltyConfigs = loanConfigs.getPenaltyConfigs();
			SettleConfigs settleConfigs = loanConfigs.getSettleConfigs();
			CalculatorVersionEnum calculatorVersion = loanConfigs.getCalculatorVersion();

			LoanExtBo loanExtBo = new LoanExtBo();
			loanExtBo.setLendConfigs(lendConfigs);
			loanExtBo.setSettleConfigs(settleConfigs);
			loanExtBo.setPenaltyConfigs(penaltyConfigs);
			loanExtBo.setCalculatorVersionEnum(calculatorVersion);
			loanExtBo.setReverseGuaranteeEntity(req.getReverseGuaranteeEntity());
			loanExtBo.setUnionMasterReverseGuaranteeEntity(req.getUnionMasterReverseGuaranteeEntity());
			loanExtBo.setUnionUnionReverseGuaranteeEntity(req.getUnionUnionReverseGuaranteeEntity());
		//	loanExtBo.setLoanGuarFee(req.getLoanGuarFee());

			clsLoanExt.setUpperLimitRate(upperLimitOfRate);
			clsLoanExt.setLpr(lpr);
			String stringLoanExtBo = KC.json.serializerNoNull(loanExtBo);
			clsLoanExt.setExtension(stringLoanExtBo);
		}

		if(!Objects.isNull(applyPrincipal)){
			existValue = true;
			clsLoanExt.setOrigLendPrin(applyPrincipal);
		}
		if(existValue){
			clsLoanExt.setBillNo(billNo);
			clsLoanExt.setUid(uid);
			loanInquirer.saveClsLoanExt(clsLoanExt);
		}

	}

}
