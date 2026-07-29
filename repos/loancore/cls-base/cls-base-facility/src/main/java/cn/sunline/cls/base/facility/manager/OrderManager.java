package cn.sunline.cls.base.facility.manager;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.constants.ReadMe;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.PayFlag;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 订单管理员
 * 
 * @see {@link ReadMe}
 * @author pengjingbei
 */
@Service
public class OrderManager {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private OrderInquirer orderInquirer;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;


	/**
	 * 非放款 保存订单 （必须传入loan，不传入报错）
	 * @param contr
	 * @param loan
	 * @param orderType
	 * @param txnAmt
	 * @param card
	 * @param onlineFlag
	 * @param terminalType
	 * @param origOrderId
	 * @param exSystem
	 * @param exTxnSeq
	 * @param payOrgCd
	 * @param processDate
	 * @return
	 */
	public ClsOrder saveOrder(ClsLoanAcct contr, ClsLoan loan, OrderType orderType, BigDecimal txnAmt,
							  Indicator onlineFlag, String terminalType,
							  String origOrderId, String exSystem, String exTxnSeq, Date processDate){
		if (loan == null) {
			RespCode.E_001.exception("非放款交易生成订单是必续存在借据");
		}
		return this.saveOrder(contr, loan, null, orderType, txnAmt, onlineFlag, terminalType, origOrderId,
				exSystem, exTxnSeq, processDate,null,null,null);
	}

	/**
	 * 保存放款订单
	 * @param contr
	 * @param clsLoan
	 * @param orderType
	 * @param txnAmt
	 * @param onlineFlag
	 * @param terminalType
	 * @param origOrderId
	 * @param exSystem
	 * @param exTxnSeq
	 * @param acctingMode
	 * @param processDate
	 * @param exBizOrderId
	 * @param exOrderType
	 * @param coupon
	 * @return
	 */
	public ClsOrder saveWithdrawOrder(ClsLoanAcct contr, ClsLoan clsLoan, ClsLoanReg loanReg, OrderType orderType, BigDecimal txnAmt,
									  Indicator onlineFlag, String terminalType,String origOrderId, String exSystem,
									  String exTxnSeq, Date processDate,
									  String exBizOrderId, String exOrderType, String coupon){
		return this.saveOrder(contr, clsLoan, loanReg, orderType, txnAmt, onlineFlag, terminalType, origOrderId, exSystem,
				exTxnSeq, processDate, exBizOrderId, exOrderType, coupon);
	}


	/**
	 * 保存订单 指定acctingMode
	 * @param contr
	 * @param loan
	 * @param orderType
	 * @param txnAmt
	 * @param onlineFlag
	 * @param terminalType
	 * @param origOrderId
	 * @param exSystem
	 * @param exTxnSeq
	 * @param acctMode
	 * @param processDate
	 * @param exBizOrderId
	 * @param exOrderType
	 * @param coupon
	 * @return
	 */
	private ClsOrder saveOrder(ClsLoanAcct contr, ClsLoan loan, ClsLoanReg loanReg, OrderType orderType, BigDecimal txnAmt,
							   Indicator onlineFlag, String terminalType,String origOrderId, String exSystem,
							   String exTxnSeq, Date processDate,
							   String exBizOrderId, String exOrderType, String coupon){

		if(txnAmt.compareTo(BigDecimal.ZERO) <=0) return null;
		
		ClsOrder order = new ClsOrder();
		
		order.setOrderId(SimpleUUIDUtils.generator());
		order.setOrg(contr.getOrg());
		order.setLoanAcctNo(contr.getLoanAcctNo());
		if(loan != null){
			order.setBillNo(loan.getBillNo());
			order.setProductCd(loan.getProductCd());
		} else if (loanReg != null) {
			order.setBillNo(loanReg.getBillNo());
			order.setProductCd(loanReg.getProductCd());
		} else {
			order.setBillNo("");
		}

		order.setCustId(contr.getCustId());
		order.setOrderType(orderType);
		order.setOrderBrief("");
		order.setOrderAmt(txnAmt);
		order.setDealAmt(BigDecimal.ZERO);
		order.setOrderStatus(OrderStatus.U);
		order.setClearStatus(ClearStatus.U);
		order.setPostingFlag(PostingFlag.FFF);
		order.setRespCode("");
		order.setRespMemo("");
		order.setSetupDate(processDate);
		order.setSendTime(null);
		order.setRespTime(null);
		order.setPostDate(null);
		
		order.setIsOnline(onlineFlag);
		order.setInstrType(this.getInstrType(orderType, onlineFlag));
		order.setPayFlag(PayFlag.I);
		order.setTerminalType(terminalType);
		order.setExSystem(exSystem);
		order.setOrigOrderId(origOrderId);
		order.setUid(contr.getUid());
		order.setExtBizOrderId(exBizOrderId);
		order.setExtOrderType(exOrderType);
		order.setCoupInfo(coupon);
		
		em.persist(order);
		
		return order;
	}


	public ClsOrder updateOrder(ClsLoanAcct contr, ClsLoan loan, OrderType orderType, BigDecimal txnAmt,
								 Indicator onlineFlag, String terminalType,String origOrderId,
								 String exSystem, Date processDate){

		if(txnAmt.compareTo(BigDecimal.ZERO) <=0) return null;

		ClsOrder order = new ClsOrder();

		order.setOrg(contr.getOrg());
		order.setLoanAcctNo(contr.getLoanAcctNo());
		if(loan != null){
			order.setBillNo(loan.getBillNo());
		} else {
			order.setBillNo("");
		}

		order.setProductCd(loan.getProductCd());
		order.setCustId(contr.getCustId());
		order.setOrderType(orderType);
		order.setOrderBrief("");
		order.setOrderAmt(txnAmt);
		order.setDealAmt(txnAmt);
		order.setOrderStatus(OrderStatus.U);
		order.setClearStatus(ClearStatus.U);
		order.setPostingFlag(PostingFlag.FFF);
		order.setRespCode("");
		order.setRespMemo("");
		order.setSetupDate(processDate);
		order.setSendTime(processDate);
		order.setRespTime(null);
		order.setPostDate(processDate);
		SimpleDateFormat form = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String format = form.format(processDate);
		Date parse = null;
		try {
			parse = form.parse(format);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		order.setDealTime(parse);

		order.setIsOnline(onlineFlag);
		order.setInstrType(this.getInstrType(orderType, onlineFlag));
		order.setPayFlag(PayFlag.I);
		order.setTerminalType(terminalType);
		order.setExSystem(exSystem);
		order.setOrigOrderId(origOrderId);


		order.setOrderStatus(OrderStatus.S);
		em.persist(order);

		return order;
	}

	/**
	 * 解锁场景更新
	 *
	 * @param clsOrder
	 */
	public void updateOrderCancel(ClsOrder clsOrder) {
		if (clsOrder != null && OrderStatus.J.equals(clsOrder.getOrderStatus())) {
			clsOrder.setOrderStatus(OrderStatus.S);
			clsOrder.setPostingFlag(PostingFlag.F00);
			em.persist(clsOrder);
		}
	}

	/**
	 * 获取支付指令类型
	 * 
	 * @param orderType
	 * @param onlineFlag
	 * @return
	 */
	private InstructionType getInstrType(OrderType orderType, Indicator onlineFlag){
		switch (orderType) {
		case WITHDRAW:
		case LENDING:
//		case RETURN:
		case DEPOSIT:
			return onlineFlag.getBooleanValue() ? InstructionType.CP : InstructionType.BP;
		case REPAY_DEPOSIT:
		case REPAY_CURR:
		case REPAY_ALL:
		case DD_REPAY:
		case OVER_DUE_REPAY:
		case ADV_SETTLE:
		case EXTEND:
		case CYCLE_DAY:
		case ACCOUNTING_LOCK:
			return onlineFlag.getBooleanValue() ? InstructionType.CD : InstructionType.BD;
		
		default:
			throw new ProcessException("订单类型异常:" +orderType);
		}
	}

	/**
	 * 根据响应更新订单
	 * 
	 * @param order
	 * @param onlineFlag
	 * @param respCode
	 * @param dealAmt
	 */
	public void updateResp(ClsOrder order, Indicator onlineFlag, RespCode respCode, BigDecimal dealAmt, Date dealTime, Date respTime) {
		order.setRespCode(respCode.name());
		order.setRespMemo(respCode.getDesc());
		order.setRespTime(respTime);
		order.setDealAmt(dealAmt);
		order.setDealTime(dealTime);
		if(respCode==RespCode.S_000){
			order.setOrderStatus(OrderStatus.S);
		}else{
			order.setOrderStatus(OrderStatus.F);
		}
	}
	
	/**
	 * 更新入账码
	 * 
	 * @param info
	 * @param postingFlag
	 */
	public void updatePostingFlag(LoanInfo info, PostingFlag postingFlag){
		if(info.getOrder() != null){
			info.getOrder().setPostingFlag(postingFlag);
			if(postingFlag==PostingFlag.F00){
				info.getOrder().setPostDate(info.getProcessDate());
			}
		}
		if(info.getCompenOrder() != null){
			info.getCompenOrder().setPostingFlag(postingFlag);
			if(postingFlag==PostingFlag.F00){
				info.getCompenOrder().setPostDate(info.getProcessDate());
			}
		}
	}
	
	/**
	 * 检查重复交易
	 * 
	 * @param exTxnSeq 外部交易流水号
	 * @return
	 */
	public void isDuplicate(String exSystem, String exTxnSeq){
		try{
			ClsOrder order = orderInquirer.findOrder(exSystem, exTxnSeq);
			if (null != order) {
				throw new ProcessException(RespCode.E_999.name(), "重复的支付交易");
			}
		}catch(ProcessException pe){
			logger.error(pe.getMessage(), pe);
			throw pe;
		}catch(Exception e){
			logger.error(e.getMessage(), e);
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc());
		}
	}
	

	
	/**
	 * 检查借据下是否存在在途订单，存在则抛异常
	 * OrderStatus为U、J
	 * @param billNo
	 */
	public void checkJourneyOrder(String billNo){
		if(this.hasJourneyOrder(billNo)){
			RespCode.E_999.exception("借据存在在途支付订单");
		}
	}

	/**
	 * 检查当前合同号是否存在在途订单，存在则抛异常
	 * @param contrNo
	 */
	public void checkJourneyStmt(String contrNo){
		if(this.hasJourneyStmt(contrNo)){
			RespCode.E_999.exception("账单存在在途支付订单");
		}
	}
	/**
	 * 检查账单下是否存在在途订单
	 * OrderStatus为U、J
	 * @param contrNo
	 * @return
	 */
	public boolean hasJourneyStmt(String contrNo) {
		Long cnt = orderInquirer.countJourneyStmt(contrNo);
		//return cnt > 0 ? true : false;
		return cnt > 0 ? true : false;
	}

	/**
	 * 订单重提
	 * 根据原始订单重提保存新订单
	 * @param origOrder
	 * @param processDate
	 * @return
	 */
	public ClsOrder saveRevisitOrder(ClsOrder origOrder, Date processDate) {
		ClsOrder order = new ClsOrder();
		order.updateFromMap(origOrder.convertToMap());
		order.setOrderId(null);
		
		
		
		order.setDealAmt(BigDecimal.ZERO);
		order.setOrderStatus(OrderStatus.U);
		order.setClearStatus(ClearStatus.U);
		order.setPostingFlag(PostingFlag.FFF);
		order.setRespCode("");
		order.setRespMemo("");
		order.setSetupDate(processDate);
		order.setSendTime(null);
		order.setRespTime(null);
		order.setPostDate(null);
		
		order.setClearDate(null);
		order.setClearMemo(null);
		
		order.setIsOnline(Indicator.Y);
		order.setInstrType(this.getInstrType(origOrder.getOrderType(), order.getIsOnline()));
		
		//FIXME 重提时外部系统和外部流水号暂时使用原订单信息
//		order.setExSystem(null);
//		order.setExTxnSeq(null);
		order.setOrigOrderId(origOrder.getOrderId());
		return order;
	}

    /**
     * 检查借据下是否存在在途订单
     * OrderStatus为U、J
     * @param billNo
     * @return
     */
    @Deprecated
    public boolean hasJourneyOrder(String billNo){
        // cnt 大于 0 或者cnt2 大于0 都返回true
        Long cnt = orderInquirer.countJourneyOrder(billNo);
        Long cnt2 = orderInquirer.countJourneyCompenOrder(billNo);

        //return cnt > 0 ? true : false;
        return cnt>0 ? true:( cnt2 >0 ?true:false );
    }


    /**
     * 检查借据下是否存在在途订单
     * OrderStatus为U、J
     * @param sList
     * @return
     */
    public List<String> journeyOrder(List<String> sList) {
        List<String> cnt = orderInquirer.journeyOrders(sList);
		return cnt;
       /* List<String> cntRes = sList.stream().filter(item -> !cnt.contains(item)).collect(Collectors.toList());
        if(cntRes.size()  != 0) {
            RespCode.E_001.exception("存在在途订单借据号：["+ cntRes +"]");
        }*/
    }

	/**
	 * 检查借据下是否存在还款的在途订单
	 * @param sList
	 * @return
	 */
	public void journeyOrderRepay(List<String> sList) {
		List<String> stringList = orderInquirer.journeyOrdersRepay(sList);
		if(!Objects.isNull(stringList) && stringList.size() != 0){
			RespCode.E_999.exception(stringList.toString()+"正在还款处理中，请稍后再试");
		}
	}

	/**
	 * 检查借据下是否存在在途订单
	 *
	 * @param bizSerial 业务流水号
	 * @param billNos   订单号列表
	 * @return
	 */
	public void journeyOrder(String bizSerial, List<String> billNos) {
		final List<ClsOrder> journeyOrderList = orderInquirer.findJourneyOrderList(billNos);
		if (CollectionUtils.isNotEmpty(journeyOrderList)) {
			final List<ClsOrder> orders = journeyOrderList.stream()
					.filter(order -> !order.getOrigOrderId().equals(bizSerial))
					.collect(Collectors.toList());
			if (CollectionUtils.isNotEmpty(orders)) {
				RespCode.E_999.exception(orders + "正在处理中，请稍后再试");
			}
		}
	}

	/**
	 * 根据billNo查询放款的clsorder信息
	 * @param orderIdList
	 * @return
	 */
	public List<ClsOrder> queryOrderByBillNos(List<String> billNoList){
		List<ClsOrder> clsOrders = orderInquirer.findOrderByBillNos(billNoList);
		return clsOrders;
	}
}
