//package cn.sunline.cls.own.batch.export.s4000;
//
//import java.math.BigDecimal;
//import java.util.List;
//import java.util.stream.Collectors;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.batch.item.ItemProcessor;
//
//import cn.sunline.batch.task.reader.file.struct.LineItem;
//import cn.sunline.cls.base.facility.fmp.FmpCodeUtil;
//import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
//import cn.sunline.cls.own.batch.context.Cls2FmpItemInfo;
//import cn.sunline.common.KC;
//import cn.sunline.ppy.dictionary.exchange.fmp.AccountTrans;
//
///**
// * 资金交易流水
// */
//public class P4007AccountTransDump implements ItemProcessor<LineItem<Cls2FmpItemInfo>, LineItem<Cls2FmpItemInfo>> {
//
//	Logger logger = LoggerFactory.getLogger(this.getClass());
//
//	@Override
//	public LineItem<Cls2FmpItemInfo> process(LineItem<Cls2FmpItemInfo> lineItem) throws Exception {
//		Cls2FmpItemInfo context = lineItem.getLineObject();
//		List<ClsOrder> orders = context.getCreditOrders();
//		List<AccountTrans> accountTrans = orders.stream()
//				.map(clsOrder -> this.mappingTrans(clsOrder, context))//映射为AccountTrans
//				.filter(trans->trans!=null)//只要不为空的
//				.collect(Collectors.toList());
//		context.setwAccountTranss(accountTrans);
//		return lineItem;
//	}
//
//	private AccountTrans mappingTrans(ClsOrder clsOrder, Cls2FmpItemInfo context){
//		String transType = FmpCodeUtil.toFmpTransType(clsOrder.getOrderType());
//		if (transType==null) {
//			logger.debug("无法识别的TransType："+clsOrder.getOrderType()+",跳过");
//			return null;
//		}
//		AccountTrans trans = new AccountTrans();
//		trans.setBizDate(KC.date.format(context.getProcessDate(), KC.date.YYYYMMDD));
//		trans.setLoanNo(clsOrder.getBillNo());
//		trans.setChannelDate(KC.date.format(clsOrder.getSetupDate(), KC.date.YYYYMMDD));
//		trans.setChannelTransNo(clsOrder.getOrderId());
//		if("LOAN_DD".equals(transType)){
//			trans.setToaccountname(clsOrder.getCustName());
//			trans.setToaccountno(clsOrder.getCardNo());
//		}else {
//			trans.setFromaccountname(clsOrder.getCustName());
//			trans.setFromaccountno(clsOrder.getCardNo());
//		}
//
//		trans.setAmt(clsOrder.getDealAmt());
//		trans.setFeeAmt(BigDecimal.ZERO);
//		trans.setTransStatus("S");
//		trans.setTransType(transType);
//		trans.setAcctingMode(context.getLoan().getAcctingMode().name());
//
//
//		return trans;
//	}
//
//
//}
