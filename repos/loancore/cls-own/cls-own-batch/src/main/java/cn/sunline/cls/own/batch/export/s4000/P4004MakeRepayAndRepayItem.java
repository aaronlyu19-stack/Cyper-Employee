//package cn.sunline.cls.own.batch.export.s4000;
//
//import java.math.BigDecimal;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//import org.springframework.batch.item.ItemProcessor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//
//import cn.sunline.batch.task.reader.file.struct.LineItem;
//import cn.sunline.cls.base.facility.fmp.FmpCodeUtil;
//import cn.sunline.cls.base.facility.query.OrderInquirer;
//import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
//import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
//import cn.sunline.cls.infrastructure.shared.model.ClsRepayDetail;
//import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
//import cn.sunline.cls.own.batch.context.Cls2FmpItemInfo;
//import cn.sunline.common.KC;
//import cn.sunline.ppy.dictionary.exchange.fmp.Repay;
//import cn.sunline.ppy.dictionary.exchange.fmp.RepayItem;
//import cn.sunline.yer.dictionary.enums.InstructionType;
//
//
//public class P4004MakeRepayAndRepayItem implements ItemProcessor<LineItem<Cls2FmpItemInfo>, LineItem<Cls2FmpItemInfo>> {
//
//	@Value("#{env[fmpDatePartten]?:'yyyyMMdd'}")
//	private String fmpDatePartten;
//
//	@Value("#{env[fmpTimePartten]?:'HHmmss'}")
//	private String fmpTimePartten;
//
//	@Autowired
//	private OrderInquirer orderInquirer;
//
//	@Override
//	public LineItem<Cls2FmpItemInfo> process(LineItem<Cls2FmpItemInfo> line) throws Exception {
//		Cls2FmpItemInfo info = line.getLineObject();
//
//		List<ClsTxn> clsTxns = info.getTxns();
//
//		Map<String, ClsTxn> clsTxnMap = clsTxns.stream().collect(Collectors.toMap(ClsTxn::getOrderId, clsTxn -> clsTxn));
//
//		List<ClsOrder> orders = info.getCreditOrders().stream().filter(
//				t -> t.getInstrType().equals(InstructionType.CD) || t.getInstrType().equals(InstructionType.BD)).collect(Collectors.toList());
//		List<ClsRepayDetail> repayDetails = info.getRepayDetails();
//
//		//新建map 以流水txnSeq作为key,OrderId作为value 进行遍历，传入ordermap中，对流水号进行赋值
//		HashMap<String, ClsOrder> orderMap = new HashMap<>();
//		for (ClsTxn clsTxn : clsTxns) {
//			for (ClsOrder order : orders) {
//				if (clsTxn.getOrderId().equals(order.getOrderId())){
//					orderMap.put(clsTxn.getTxnSeq(), order);
//				}
//			}
//		}
//
//		List<RepayItem> repayItems = orders.stream().flatMap(order -> {//遍历orders
//			return this.makeRepayItems(info, order, repayDetails).stream();
//		}).collect(Collectors.toList());
//
//		//Map<String, ClsOrder> clsOrderMap = orders.stream().collect(Collectors.toMap(ClsOrder::getOrderId, clsOrder -> clsOrder));
//
//		List<Repay> repays = this.makeRepays(info, orderMap, repayItems);
//
//		info.setwRepayItems(repayItems);
//		info.setwRepays(repays);
//
//		return line;
//}
//
//
//	/**
//	 * 处理每一笔下的所有流水
//	 * @return
//	 */
//	private List<RepayItem> makeRepayItems(Cls2FmpItemInfo info, ClsOrder clsOrder, List<ClsRepayDetail> repayDetails){
//		List<ClsRepayDetail> repayDetailList = repayDetails.stream()
//				.filter(t ->  t.getOrderId().equals(clsOrder.getOrderId())).collect(Collectors.toList());
//		Map<Integer, List<ClsRepayDetail>> termRepayDetailMap = new HashMap<>();//key--termId //改成了termNo
//		repayDetailList.forEach(repayDetail -> {
//			List<ClsRepayDetail> termRepayDetails = termRepayDetailMap.get(repayDetail.getTermNo());
//			if (termRepayDetails == null) {
//				termRepayDetails = new ArrayList<>();
//				termRepayDetailMap.put(repayDetail.getTermNo(), termRepayDetails);
//			}
//			termRepayDetails.add(repayDetail);
//		});
//		return termRepayDetailMap.entrySet().stream()
//				.map(entry -> this.makeTxnRepayItem(info.getLoan(), info.getProcessDate(), clsOrder, entry.getKey(), entry.getValue()))
//				.collect(Collectors.toList());
//	}
//
//	/**
//	 * 每期的交易明细
//	 *
//	 * @param loan
//	 * @param batchDate
//	 * @return
//	 */
//	private RepayItem makeTxnRepayItem(ClsLoan loan, Date batchDate, ClsOrder clsOrder, Integer termNo, List<ClsRepayDetail> repayDetails){
//		RepayItem repayItem = new RepayItem();
//		/**  业务日期  */
//		repayItem.setBizDate(formatDate(batchDate));
//		/**  借据号  */
//		repayItem.setLoanNo(clsOrder.getBillNo());
//		/** 期数 */
//		repayItem.setPeriodNo(String.valueOf(termNo));
//		/**  交易日期  */
//		repayItem.setTransDate(formatDate(clsOrder.getPostDate()));
//		/**  交易时间  */
//		repayItem.setTransTime(formatDate(clsOrder.getDealTime()));
//		/**  交易流水号  */
//		repayItem.setTransNo(repayDetails.get(0).getTxnSeq());
//		/**  交易类型  */
//		repayItem.setTransCode(FmpCodeUtil.toFmpOrderType(clsOrder.getOrderType()));
//		/**  实收金额  */
//		repayItem.setActAmt(clsOrder.getDealAmt());
//		repayItem.setAcctingMode(loan.getAcctingMode().name());
//		/**  抵扣/调整利息  */
//		//		repay.setWaiveIntAmt();TODO
//		/**  抵扣/调整罚息  */
//		//		repay.setWaivePrinPenAmt();TODO
//		/**  抵扣/调整复息  */
//		//		repay.setWaivePrinIntAmt();TODO
//		/**  抵扣/调整手续费  */
//		//		repay.setWaiveFeeAmt();TODO
//		/**  提前还款手续费发生额  */
////		repayItem.setActPayFeeAmt();TODO
//		/**  服务费金额  */
//		//		repay.setProfitFeeAmt();TODO
//		//更新各余额成分发生额
//		this.makeRepayItem(repayItem, repayDetails);
//		return repayItem;
//	}
//
//	/**
//	 * 处理某一期的所有流水
//	 * @param
//	 * @return
//	 */
//	private void makeRepayItem(RepayItem repayItem, List<ClsRepayDetail> repayDetails){
//
//		repayDetails.forEach(repayDetail->{
//			this.updateRepayItemBnpAmt(repayItem, repayDetail);
//		});
//	}
//
//	private void updateRepayItemBnpAmt(RepayItem repayItem, ClsRepayDetail repayDetail){
//			repayItem.setActPrinAmt(repayDetail.getPrinAmt());
//			repayItem.setActIntAmt(repayDetail.getIntAmt());
//			repayItem.setActPrinPenAmt(repayDetail.getPenAmt());
//			repayItem.setActPrinIntAmt(repayDetail.getCompAmt());
//	}
//
//	/**
//	 * 根据RepayItem计算Repay
//	 * @return
//	 */
//	private List<Repay> makeRepays(Cls2FmpItemInfo info, Map<String, ClsOrder> clsOrderMap, List<RepayItem> repayItems){
//		Map<String, List<RepayItem>> repayItemMap = new HashMap<>();
//		repayItems.stream().forEach(repayItem -> {
//			List<RepayItem> txnItems = repayItemMap.get(repayItem.getTransNo());
//			if (txnItems==null){
//				txnItems = new ArrayList<>();
//				repayItemMap.put(repayItem.getTransNo(), txnItems);
//			}
//			txnItems.add(repayItem);
//		});
//		return repayItemMap.entrySet().stream().map(entry->
//			this.makeRepay(info.getLoan(), info.getProcessDate(), clsOrderMap.get(entry.getKey()),entry.getKey(),  entry.getValue())
//		).collect(Collectors.toList());
//	}
//
//
//
//	private Repay makeRepay(ClsLoan loan, Date batchDate, ClsOrder clsOrder, String txnSeq, List<RepayItem> repayItems){
//		Repay repay = new Repay();
//		/**  业务日期  */
//		repay.setBizDate(formatDate(batchDate));
//		/**  借据号  */
//		repay.setLoanNo(clsOrder.getBillNo());
//		/**  交易日期  */
//		repay.setTransDate(formatDate(clsOrder.getPostDate()));
//		/**  交易时间  */
//		repay.setTransTime(formatDate(clsOrder.getDealTime()));
//		/**  交易流水号  */
//		repay.setTransNo(txnSeq);
//		/**  还款银行卡号  */
//		repay.setRepayBankId(null);
//		/**  还款银行卡银行名称  */
//		repay.setRepayBankName(null);
//		/**  交易类型  */
//		repay.setTransCode(FmpCodeUtil.toFmpOrderType(clsOrder.getOrderType()));
//		/**  交易金额  */
//		repay.setPayAmt(clsOrder.getOrderAmt());
//		/**  实收金额  */
//		repay.setActAmt(clsOrder.getDealAmt());
//		repay.setAcctingMode(loan.getAcctingMode().name());
//
//		/**  抵扣/调整利息  */
////		repay.setWaiveIntAmt();TODO
//		/**  抵扣/调整罚息  */
////		repay.setWaivePrinPenAmt();TODO
//		/**  抵扣/调整复息  */
////		repay.setWaivePrinIntAmt();TODO
//		/**  抵扣/调整手续费  */
////		repay.setWaiveFeeAmt();TODO
//		/**  提前还款手续费发生额  */
////		repay.setActPayFeeAmt();TODO
//		/**  服务费金额  */
////		repay.setProfitFeeAmt();TODO
//
//		//从repayItem更新各费用项金额
//		this.updateRepayByItems(repay, repayItems);
//		return repay;
//	}
//
//
//	private void updateRepayByItems(Repay repay, List<RepayItem> repayItems){
//		repayItems.stream().forEach(repayItem -> {
//
//			if(repayItem.getActPrinAmt() != null){
//				repay.setActPrinAmt(repayItem.getActPrinAmt().add(repay.getActPrinAmt() == null ? BigDecimal.ZERO : repay.getActPrinAmt()));
//			}
//			if (repayItem.getActIntAmt() != null){
//				repay.setActIntAmt(repayItem.getActIntAmt().add(repay.getActIntAmt() == null ? BigDecimal.ZERO : repay.getActIntAmt()));
//			}
//			if (repayItem.getActPrinPenAmt() != null){
//				repay.setActPrinPenAmt(repayItem.getActPrinPenAmt().add(repay.getActPrinPenAmt() == null ? BigDecimal.ZERO : repay.getActPrinPenAmt()));
//			}
//			if (repayItem.getActPrinIntAmt() != null){
//				repay.setActPrinIntAmt(repayItem.getActPrinIntAmt().add(repay.getActPrinIntAmt() == null ? BigDecimal.ZERO : repay.getActPrinIntAmt()));
//			}
//		});
//	}
//
//	private String formatDate(Date date){
//		if (date==null) return null;
//		return KC.date.format(date, fmpDatePartten);
//	}
//
//}
