//package cn.sunline.cls.own.batch.export.s4000;
//
//import java.math.BigDecimal;
//import java.util.Date;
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
//import cn.sunline.cls.base.facility.manager.TermManager;
//import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
//import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
//import cn.sunline.cls.own.batch.context.Cls2FmpItemInfo;
//import cn.sunline.common.KC;
//import cn.sunline.ppy.dictionary.exchange.fmp.RepayActvPlan;
//import cn.sunline.ppy.dictionary.exchange.fmp.RepayPlan;
//
//
//public class P4002MakeRepayPlanAndActv implements ItemProcessor<LineItem<Cls2FmpItemInfo>, LineItem<Cls2FmpItemInfo>> {
//
//	@Value("#{env[fmpDatePartten]?:'yyyyMMdd'}")
//	private String fmpDatePartten;
//
//	@Value("#{env[fmpTimePartten]?:'HHmmss'}")
//	private String fmpTimePartten;
//	@Autowired
//	private TermManager termManager;
//
//	@Override
//	public LineItem<Cls2FmpItemInfo> process(LineItem<Cls2FmpItemInfo> line) throws Exception {
//		Cls2FmpItemInfo info =line.getLineObject();
//		ClsLoan loan = info.getLoan();
//		Map<Integer, ClsTerm> termMap = info.getTermMap();
//		List<RepayPlan> repayPlans = termMap.entrySet().stream()
//				.map(entry -> this.makeRepayPlan(info.getProcessDate(), loan, entry.getValue()))
//				.collect(Collectors.toList());
//		info.setwRepayPlans(repayPlans);
//		if(KC.date.truncatedDateCompareTo(info.getLoan().getSetupDate(), info.getProcessDate()) != 0){
//			return line;
//		}
//		List<RepayActvPlan> repayActvPlans = termMap.entrySet().stream()
//				.map(entry -> this.makeRepayActvPlan(info.getProcessDate(), loan, entry.getValue()))
//				.collect(Collectors.toList());
//		info.setwRepayActvPlan(repayActvPlans);
//		return line;
//	}
//	/**
//	 * 日终分期计划
//	 * @param clsLoan
//	 * @param term
//	 * @return
//	 */
//	private RepayActvPlan makeRepayActvPlan(Date batchDate, ClsLoan clsLoan, ClsTerm term){
//
//		RepayActvPlan repayPlan = new RepayActvPlan();
//		/**  业务日期  */
//		repayPlan.setBizDate(formatDate(batchDate));
//		/**  借据号  */
//		repayPlan.setLoanNo(clsLoan.getBillNo());
//		/**  期序  */
//		repayPlan.setPeriodNo(String.valueOf(term.getTermNo()));
//		/**  到期日期  */
//		repayPlan.setPayDate(formatDate(term.getPmtDueDate()));
//		/**  结清日期  */
//		repayPlan.setFinishDate(formatDate(term.getPaidOutDate()));
//		/**  应还本金  */
//		repayPlan.setPayPrincipal(term.getSchdPrin());
//		/**  已还本金  */
//		repayPlan.setActPrincipal(term.getPaidPrin());
//		/**  调整本金  */
////		repayPlan.setWaivePrincipal();
//		/**  应还利息  */
//		repayPlan.setPayInterestAmt(termManager.getTotalInt(term));
//		/**  已还利息  */
//		repayPlan.setActInterestAmt(term.getPaidInt());
//		/**  应还罚息  */
//		repayPlan.setPayPrinPenAmt(term.getTotPen());
//		/**  已还罚息  */
//		repayPlan.setActPrinPenAmt(term.getPaidPen());
//
//		/**  应还复息  */
//		repayPlan.setPayIntPenAmt(term.getTotComp());
//		/**  已还复息  */
//		repayPlan.setActIntPenAmt(term.getPaidComp());
//
//		/**  应还提前还款手续费  */
//		repayPlan.setPayFeeAmt(BigDecimal.ZERO); // TODO
//		/**  已还提前还款手续费  */
//		repayPlan.setActFeeAmt(BigDecimal.ZERO);  // TODO
//		/**  本期状态  */
//		repayPlan.setPeriodStatus(FmpCodeUtil.toFmpTermStatus(term.getTermStatus()));
//		/**计提利息*/
//		repayPlan.setAcctingInt(term.getAcctingInt());
//		repayPlan.setAcctingMode(clsLoan.getAcctingMode().name());
//		return repayPlan;
//	}
//
//	/**
//	 * 日终分期计划
//	 * @param clsLoan
//	 * @param term
//	 * @return
//	 */
//	private RepayPlan makeRepayPlan(Date batchDate, ClsLoan clsLoan, ClsTerm term){
//		RepayPlan repayPlan = new RepayPlan();
//		repayPlan.setLoanNo( clsLoan.getBillNo());
//		repayPlan.setPeriodNo(term.getTermNo().toString());
//		/**  业务日期  */
//		repayPlan.setBizDate(formatDate(batchDate));
//
//		/**  到期日期  */
//		repayPlan.setPayDate(formatDate(term.getPmtDueDate()));
//		/**  结清日期  */
//		repayPlan.setFinishDate(formatDate(term.getPaidOutDate()));
//		/**  应还本金  */
//		repayPlan.setPayPrincipal(term.getSchdPrin());
//		/**  已还本金  */
//		repayPlan.setActPrincipal(term.getPaidPrin());
//		/**  调整本金  */
//		repayPlan.setWaivePrincipal(BigDecimal.ZERO); // TODO 默认不支持减免本金
//		/**  本金余额  */
//		repayPlan.setPrincipalBal(term.getCtdPrin());
//		/**  应还利息  */
//		repayPlan.setPayInterestAmt(termManager.getTotalInt(term));
//		/**  已还利息  */
//		repayPlan.setActInterestAmt(term.getPaidInt());
//		/**  调整利息  */
//		repayPlan.setWaiveInterestAmt(term.getWavInt());
//		/**  利息余额  */
//		repayPlan.setInterestBal(term.getCtdInt());
//		/**  应还罚息  */
//		repayPlan.setPayPrinPenAmt(term.getAcctingPen());
//		/**  已还罚息  */
//		repayPlan.setActPrinPenAmt(term.getPaidPen());
//		/**  调整罚息  */
//		repayPlan.setWaivePrinPenAmt(term.getWavPen());
//		/**  罚息余额  */
//		repayPlan.setPrinPenBal(term.getCtdPen());
//		/**  应还复息  */
//		repayPlan.setPayIntPenAmt(term.getTotComp());
//		/**  已还复息  */
//		repayPlan.setActIntPenAmt(term.getPaidComp());
//		/**  调整复息  */
//		repayPlan.setWaiveIntPenAmt(term.getWavComp());
//		/**  复息余额  */
//		repayPlan.setIntPenBal(term.getCtdComp());
//		/**  应还提前还款手续费  */
//		repayPlan.setPayFeeAmt(BigDecimal.ZERO); // TODO
//		/**  已还提前还款手续费  */
//		repayPlan.setActFeeAmt(BigDecimal.ZERO); // TODO
//		/**  本期状态  */
//		repayPlan.setPeriodStatus(FmpCodeUtil.toFmpTermStatus(term.getTermStatus()));
//
//		/**计提利息*/
//		repayPlan.setAcctingInt(term.getAcctingInt());
//		repayPlan.setAcctingMode(clsLoan.getAcctingMode().name());
//		return repayPlan;
//	}
//
//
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
////				System.out.println("\t/**  "+split[0]+"  */");
////				System.out.println("\trepayPlan.set"+split[1].substring(0,1).toUpperCase()+split[1].substring(1)+"();");
////			}
////		} catch (FileNotFoundException e) {
////			e.printStackTrace();
////		} catch (IOException e) {
////			e.printStackTrace();
////		}
////	}
//
//}
