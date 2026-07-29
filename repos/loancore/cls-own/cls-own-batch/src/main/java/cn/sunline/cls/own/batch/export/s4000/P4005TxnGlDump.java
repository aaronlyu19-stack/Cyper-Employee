//package cn.sunline.cls.own.batch.export.s4000;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import org.springframework.batch.item.ItemProcessor;
//
//import cn.sunline.batch.task.reader.file.struct.LineItem;
//import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
//import cn.sunline.cls.own.batch.context.Cls2FmpItemInfo;
//import cn.sunline.common.KC;
//import cn.sunline.ppy.dictionary.exchange.fmp.TxnGl;
//
//public class P4005TxnGlDump implements ItemProcessor<LineItem<Cls2FmpItemInfo>, LineItem<Cls2FmpItemInfo>> {
//
//
//	@Override
//	public LineItem<Cls2FmpItemInfo> process(LineItem<Cls2FmpItemInfo> lineItem) throws Exception {
//		Cls2FmpItemInfo context = lineItem.getLineObject();
//		List<ClsTxnGl> clsTxnGls = context.getTxnGls();
//		if (clsTxnGls==null) return lineItem;
//		List<TxnGl> txnGls = new ArrayList<>();
//		clsTxnGls.stream().forEach(clsTxnGl -> {
//			TxnGl txnGl = new TxnGl();
//			txnGl.setBizDate(KC.date.format(context.getProcessDate(), TxnGl.DATE_FORMAT));
//			txnGl.setTxnSeq(clsTxnGl.getTxnSeq());
//			txnGl.setCustId(clsTxnGl.getCustId());
//			txnGl.setLoanAcctNo(clsTxnGl.getLoanAcctNo());
//			txnGl.setBillNo(clsTxnGl.getBillNo());
//			txnGl.setProductCd(clsTxnGl.getProductCd());
//			txnGl.setProductSubCd(clsTxnGl.getProductSubCd());
//			txnGl.setTermType(enum2String(clsTxnGl.getTermType()));
//			txnGl.setTermId(clsTxnGl.getId().toString());
//			txnGl.setTermNo(clsTxnGl.getTermNo());
//			txnGl.setOrderId(clsTxnGl.getOrderId());
//			txnGl.setOrderType(enum2String(clsTxnGl.getOrderType()));
//			txnGl.setOrderAmt(clsTxnGl.getOrderAmt());
//			txnGl.setTxnGroup(enum2String(clsTxnGl.getTxnGroup()));
//			txnGl.setTxnCode(enum2String(clsTxnGl.getTxnCode()));
//			txnGl.setTxnDesc(clsTxnGl.getTxnDesc());
//			txnGl.setDbCrInd(enum2String(clsTxnGl.getDbCrInd()));
//			txnGl.setBnpType(clsTxnGl.getBnpType());
//			txnGl.setBnpAmt(clsTxnGl.getBnpAmt());
//			txnGl.setPostAmt(clsTxnGl.getPostAmt());
//			txnGl.setPostDate(KC.date.format(clsTxnGl.getPostDate(), TxnGl.DATE_FORMAT));
//			txnGl.setTxnAmt(clsTxnGl.getTxnAmt());
//			txnGl.setTxnDate(KC.date.format(clsTxnGl.getTxnDate(), TxnGl.DATE_FORMAT));
//			txnGl.setBalSheet(enum2String(clsTxnGl.getBalSheet()));
//			txnGl.setPostGlInd(enum2String(clsTxnGl.getPostGlInd()));
//			txnGl.setOwningBranch(clsTxnGl.getOwningBranch());
//			txnGl.setPayChannel(clsTxnGl.getPayChannel());
//			txnGl.setCustSource(clsTxnGl.getCustSource());
//			txnGl.setMerPartnerCd(clsTxnGl.getMerPartnerCd());
//			txnGl.setGuarNo(clsTxnGl.getGuarNo());
//			txnGl.setFundsPlanCd(clsTxnGl.getFundsPlanCd());
//			txnGl.setFundsCd(clsTxnGl.getFundsCd());
//			txnGl.setFundsProportion(clsTxnGl.getFundsProportion());
//			txnGl.setAcctingMode(enum2String(clsTxnGl.getAcctingMode()));
//			txnGls.add(txnGl);
//		});
//
//		context.setwTxnGls(txnGls);
//		return lineItem;
//	}
//
//	public static  <T extends Enum<T>> String enum2String(T t){
//		if (t==null) return null;
//		return t.name();
//	}
//
//}
