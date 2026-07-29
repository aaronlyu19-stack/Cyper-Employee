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
//import org.springframework.beans.factory.annotation.Value;
//
//import cn.sunline.batch.task.reader.file.struct.LineItem;
//import cn.sunline.cls.base.facility.fmp.FmpCodeUtil;
//import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
//import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
//import cn.sunline.cls.own.batch.context.Cls2FmpItemInfo;
//import cn.sunline.cls.param.constants.BucketConstants;
//import cn.sunline.common.KC;
//import cn.sunline.common.StringUtils;
//import cn.sunline.ppy.dictionary.exchange.fmp.Repay;
//import cn.sunline.ppy.dictionary.exchange.fmp.RepayItem;
//import cn.sunline.yer.dictionary.enums.RespCode;
//
//@Deprecated
//public class P4004MakeRepayAndItem implements ItemProcessor<LineItem<Cls2FmpItemInfo>, LineItem<Cls2FmpItemInfo>> {
//
//	@Value("#{env[fmpDatePartten]?:'yyyyMMdd'}")
//	private String fmpDatePartten;
//
//	@Value("#{env[fmpTimePartten]?:'HHmmss'}")
//	private String fmpTimePartten;
//
//
//	@Override
//	public LineItem<Cls2FmpItemInfo> process(LineItem<Cls2FmpItemInfo> line) throws Exception {
//		Cls2FmpItemInfo info =line.getLineObject();
//
//		List<ClsTxnGl> txnGls = info.getTxnGls();
//		List<ClsOrder> orders = info.getCreditOrders();
//
//		if (orders != null && orders.size() > 0){
//			List<RepayItem> repayItems = orders.stream().flatMap(order -> {//遍历orders
//				return this.makeOrderRepayItems(info, order, txnGls).stream();
//			}).collect(Collectors.toList());
//
//			Map<String, ClsOrder> clsOrderMap = orders.stream().collect(Collectors.toMap(ClsOrder::getOrderId, order -> order));
//			List<Repay> repays = this.makeRepays(info, clsOrderMap, repayItems);
//
//			info.setwRepayItems(repayItems);
//			info.setwRepays(repays);
//		}
//
//		return line;
//	}
//
//
//
//	/**
//	 * 根据RepayItem计算Repay
//	 * @param info
//	 * @param clsOrderMap
//	 * @param repayItems
//	 * @return
//	 */
//	private List<Repay> makeRepays(Cls2FmpItemInfo info, Map<String, ClsOrder> clsOrderMap, List<RepayItem> repayItems){
//		Map<String, List<RepayItem>> repayItemMap = new HashMap<>();
//		repayItems.stream().forEach(repayItem -> {
//			List<RepayItem> orderItems = repayItemMap.get(repayItem.getTransNo());
//			if (orderItems==null){
//				orderItems = new ArrayList<>();
//				repayItemMap.put(repayItem.getTransNo(), orderItems);
//			}
//			orderItems.add(repayItem);
//		});
//		return repayItemMap.entrySet().stream().map(entry->
//			this.makeRepay(info.getProcessDate(), clsOrderMap.get(entry.getKey()), entry.getValue())
//		).collect(Collectors.toList());
//	}
//
//
//	/**
//	 * 处理每一笔order下的所有流水
//	 * @param order
//	 * @param txnGls
//	 * @return
//	 */
//	private List<RepayItem> makeOrderRepayItems(Cls2FmpItemInfo info, ClsOrder order, List<ClsTxnGl> txnGls){
//		List<ClsTxnGl> gls = txnGls.stream()
//				.filter(t -> StringUtils.isEmpty(t.getOrderId())? false : t.getOrderId().equals(order.getOrderId())).collect(Collectors.toList());//筛选相同orderId的流水
//		Map<Long, List<ClsTxnGl>> termGlMap = new HashMap<>();//key--termId
//		gls.forEach(gl -> {
//			List<ClsTxnGl> termGls = termGlMap.get(gl.getId());
//			if (termGls == null) {
//				termGls = new ArrayList<>();
//				termGlMap.put(gl.getId(), termGls);
//			}
//			termGls.add(gl);
//		});
//		List<RepayItem> termRepayItems = termGlMap.entrySet().stream()
//				.map(entry -> this.makeRepayItem(info.getProcessDate(), order, entry.getKey().toString(), entry.getValue()))
//				.collect(Collectors.toList());
//		return termRepayItems;
//	}
//
//	/**
//	 * 处理某一期的所有流水
//	 * @param gls
//	 * @return
//	 */
//	private RepayItem makeRepayItem(RepayItem repayItem, List<ClsTxnGl> gls){
//
//		gls.stream().forEach(gl->{
//			this.updateRepayItemBnpAmt(repayItem, gl);
//		});
//		return null;
//
//	}
//	private void updateRepayItemBnpAmt(RepayItem repayItem, ClsTxnGl gl){
//		switch (gl.getBnpType()){
//			case BucketConstants.PRINCIPAL:
//				repayItem.setActPrinAmt(gl.getBnpAmt());
//				return;
//			case BucketConstants.INTEREST:
//				repayItem.setActIntAmt(gl.getBnpAmt());
//				return;
//			case BucketConstants.PENALTY:
//				repayItem.setActPrinPenAmt(gl.getBnpAmt());
//				return;
//			case BucketConstants.COMPOUND:
//				repayItem.setActPrinIntAmt(gl.getBnpAmt());
//				return;
//			default:
//				RespCode.E_001.exception("不支持的余额成分");
//		}
//	}
//
//
//	/**
//	 * 每期的交易明细
//	 * @param batchDate
//	 * @param clsOrder
//	 * @param termId
//	 * @return
//	 */
//	private RepayItem makeRepayItem(Date batchDate, ClsOrder clsOrder, String termId, List<ClsTxnGl> txnGls){
//		RepayItem repayItem = new RepayItem();
//		/**  业务日期  */
//		repayItem.setBizDate(formatDate(batchDate));
//		/**  借据号  */
//		repayItem.setLoanNo(clsOrder.getBillNo());
//		/** 期数 */
//		repayItem.setPeriodNo(termId);
//		/**  交易日期  */
//		repayItem.setTransDate(formatDate(clsOrder.getPostDate()));
//		/**  交易时间  */
//		repayItem.setTransTime(formatDate(clsOrder.getDealTime()));
//		/**  交易流水号  */
//		repayItem.setTransNo(clsOrder.getOrderId());
//		/**  交易类型  */
//		repayItem.setTransCode(FmpCodeUtil.toFmpOrderType(clsOrder.getOrderType()));
//		/**  实收金额  */
//		repayItem.setActAmt(clsOrder.getDealAmt());
//		/**  抵扣/调整利息  */
//	//		repay.setWaiveIntAmt();TODO
//		/**  抵扣/调整罚息  */
//	//		repay.setWaivePrinPenAmt();TODO
//		/**  抵扣/调整复息  */
//	//		repay.setWaivePrinIntAmt();TODO
//		/**  抵扣/调整手续费  */
//	//		repay.setWaiveFeeAmt();TODO
//		/**  提前还款手续费发生额  */
////		repayItem.setActPayFeeAmt();TODO
//		/**  服务费金额  */
//	//		repay.setProfitFeeAmt();TODO
//		//更新各余额成分发生额
//		this.makeRepayItem(repayItem, txnGls);
//		return repayItem;
//	}
//	private Repay makeRepay(Date batchDate, ClsOrder clsOrder, List<RepayItem> repayItems){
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
//		repay.setTransNo(clsOrder.getOrderId());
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
//			if(repay.getActPrinAmt()==null){
//				repay.setActPrinIntAmt(BigDecimal.ZERO);
//			}
//			if (repay.getActIntAmt()==null){
//				repay.setActIntAmt(BigDecimal.ZERO);
//			}
//			if (repay.getActPrinPenAmt()==null){
//				repay.setActPrinPenAmt(BigDecimal.ZERO);
//			}
//			if (repay.getActPrinIntAmt()==null){
//				repay.setActPrinIntAmt(BigDecimal.ZERO);
//			}
//			/**  本金发生额  */
//			repay.setActPrinAmt(repayItem.getActPrinAmt());
//			/**  利息发生额  */
//			repay.setActIntAmt(repayItem.getActIntAmt());
//			/**  罚息发生额  */
//			repay.setActPrinPenAmt(repayItem.getActPrinPenAmt());
//			/**  复息发生额  */
//			repay.setActPrinIntAmt(repayItem.getActPrinIntAmt());
//
//		});
//	}
//
//	private String formatDate(Date date){
//		if (date==null) return null;
//		return KC.date.format(date, fmpDatePartten);
//	}
//
////	public static void main(String[] args) {
////		try (BufferedReader bufferedReader = new BufferedReader(new FileReader(new File("C:\\Users\\lang\\Desktop\\test.txt")))) {
////			String line = null;
////			while ((line = bufferedReader.readLine())!=null){
////				String[] split = line.split("\t");
////				System.out.println("\t/**  "+split[1]+"  */");
////				System.out.println("\trepay.set"+split[0].substring(0,1).toUpperCase()+split[0].substring(1)+"();");
////			}
////		} catch (FileNotFoundException e) {
////			e.printStackTrace();
////		} catch (IOException e) {
////			e.printStackTrace();
////		}
////	}
//
//}
