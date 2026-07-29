//package cn.sunline.cls.own.batch.export.s4000;
//
//import java.math.BigDecimal;
//
//import org.springframework.batch.item.ItemProcessor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//
//import cn.sunline.batch.task.reader.file.struct.LineItem;
//import cn.sunline.cls.base.facility.constants.Constants;
//import cn.sunline.cls.base.facility.fmp.FmpCodeUtil;
//import cn.sunline.cls.base.facility.posting.BlockCodeManager;
//import cn.sunline.cls.base.facility.util.KcNumberUtils;
//import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
//import cn.sunline.cls.own.batch.context.Cls2FmpItemInfo;
//import cn.sunline.common.KC;
//import cn.sunline.ppy.dictionary.exchange.fmp.FmpConstance;
//import cn.sunline.ppy.dictionary.exchange.fmp.LoanActv;
//import cn.sunline.ppy.dictionary.exchange.fmp.LoanBill;
//
//
//
//public class P4001MakeLoanBillAndLoanActv implements ItemProcessor<LineItem<Cls2FmpItemInfo>, LineItem<Cls2FmpItemInfo>> {
//
//	@Value("#{env[fmpDatePartten]?:'yyyyMMdd'}")
//	private String fmpDatePartten;
//
//	@Value("#{env[fmpTimePartten]?:'HHmmss'}")
//	private String fmpTimePartten;
//
//
//	@Autowired
//	private BlockCodeManager blockCodeManager;
//
//	@Override
//	public LineItem<Cls2FmpItemInfo> process(LineItem<Cls2FmpItemInfo> line) throws Exception {
//		Cls2FmpItemInfo info =line.getLineObject();
//		LoanBill loanBill = makeLoanBill(info);
//		info.setwLoanBill(loanBill);
//
//		if(KC.date.truncatedDateCompareTo(info.getLoan().getSetupDate(),info.getProcessDate()) == 0){
//			// 登记放款信息
//			info.setwLoanActv(makeLoanActv(info, loanBill));
//		}
//
//		return line;
//	}
//
//	/**
//	 * 构建当日放款文件
//	 * @param info
//	 * @return
//	 */
//	private LoanActv makeLoanActv(Cls2FmpItemInfo info, LoanBill loanBill) {
//		LoanActv loanActv = new LoanActv();
//		/**  业务日期*/
//		loanActv.setBizDate(KC.date.format(info.getProcessDate(), fmpDatePartten));
//		/**  贷款产品*/
//		loanActv.setPrdId(info.getLoan().getProductCd());
//		/**  贷款类型*/
//		loanActv.setLoanType(FmpConstance.LOAN_TYPE_CONSUME); // TODO loanType
//		/**  授信申请交易流水号*/
//		loanActv.setApplySerialNo(info.getContr().getApplyNo());
//		/**  合同号*/
//		loanActv.setContractNo(info.getLoan().getLoanAcctNo());
//		/**  借据号*/
//		loanActv.setLoanNo(info.getLoan().getBillNo());
//		/**  牵头方标识*/
//		loanActv.setOrigOrgId(FmpConstance.ORIG_ORG_ID_YILLION);
//		/**  合作出资方标识*/
//		loanActv.setPartnerId(info.getLoan().getFundsCd());
//		/**  合作出资方名称*/
//		loanActv.setPartnerName(info.getLoan().getFundsName());
//		/**  债权方比例*/
//		loanActv.setPrinRate(KcNumberUtils.muti100(info.getLoan().getFundsProportion()));
//		/**  客户编号*/
//		loanActv.setCustomerID(info.getLoan().getCustId());
//		/**  客户姓名*/
//		loanActv.setCusName(info.getContr().getCustName());
//		/**  证件类型*/
//		loanActv.setCertType(FmpCodeUtil.toFmpCertType(info.getContr().getCertType()));
//		/**  证件号*/
//		loanActv.setCertId(info.getContr().getCertNo());
//		/**  币种*/
//		loanActv.setCcy(FmpConstance.CNY);
//		/**  借据金额*/
//		loanActv.setLoanAmt(info.getLoan().getLoanPrin());
//		/**  申请日期*/
//		loanActv.setApplyDate(loanBill.getApplyDate());
//		/**  确认日期*/
//		loanActv.setStartDate(loanBill.getStartDate());
//		/**  放款时间*/
//		loanActv.setPutOutTime(KC.date.format(info.getLoan().getCreatedAt(), fmpDatePartten));
//		/**  到期日期*/
//		loanActv.setEndDate(loanBill.getEndDate());
//		/**  正常利率*/
//		loanActv.setRate(loanBill.getRate());
//		/**  正常利率类型*/
//		loanActv.setRateUnit(loanBill.getRateUnit());
//		/**  罚息利率*/
//		loanActv.setFinRate(loanBill.getFinRate());
//		/**  罚息利率类型*/
//		loanActv.setFinRateUnit(loanBill.getFinRateUnit());
//		/**  提前还款手续费率*/
//		loanActv.setPrePayFeeRate(loanBill.getPrePayFeeRate());
//		/**  提前还款手续费计算基准*/
//		loanActv.setPrePayFeeBase(loanBill.getPrePayFeeBase());
//		/**  还款方式*/
//		loanActv.setRpt(loanBill.getRpt());
//		/**  还款周期*/
//		loanActv.setPayFreq(loanBill.getPayFreq());
//		/**  总期数*/
//		loanActv.setTotalPeriod(loanBill.getTotalPeriod());
//		/**  还款日*/
//		loanActv.setDueDate(loanBill.getDueDate());
//		/**  宽限期天数*/
//		loanActv.setGraceDays(loanBill.getGraceDays());
//		/**  贷款用途*/
//		loanActv.setPurposeType(FmpCodeUtil.toFmpPurpose(info.getLoan().getPurpose()));
//		/**  贷款担保方式*/
//		loanActv.setVouchType(null); // TODO 担保方式
//		/**  放款状态*/
//		loanActv.setPutoutStatus("05"); // 写死已入账
//		loanActv.setAcctingMode(info.getLoan().getAcctingMode().name());
//
//		return loanActv;
//	}
//
//	/**
//	 * 构建日终借据文件对象
//	 * @param info
//	 * @return
//	 */
//	private LoanBill makeLoanBill(Cls2FmpItemInfo info) {
//		LoanBill loanBill = new LoanBill();
//		/**业务日期*/
//		loanBill.setBizDate(KC.date.format(info.getProcessDate(), fmpDatePartten));
//		/** 贷款产品*/
//		loanBill.setPrdId(info.getLoan().getProductCd());
//		/**合同号*/
//		loanBill.setContractNo(info.getLoan().getLoanAcctNo());
//		/**借据号*/
//		loanBill.setLoanNo(info.getLoan().getBillNo());
//		/**币种*/
//		loanBill.setCcy("CNY");
//		/**借据金额*/
//		loanBill.setLoanAmt(info.getLoan().getLoanPrin());
//		/**申请日期*/
//		loanBill.setApplyDate(KC.date.format(info.getLoan().getSetupDate(),fmpDatePartten));
//		/**确认日期*/
//		loanBill.setStartDate(KC.date.format(info.getLoan().getSetupDate(),fmpDatePartten));
//		/**到期日期*/
//		loanBill.setEndDate(KC.date.format(info.getLoan().getExpireDate(),fmpDatePartten));
//		/**结清日期*/
//		loanBill.setFinishDate(KC.date.format(info.getLoan().getPaidOutDate(),fmpDatePartten));
//		/**正常利率*/
//		loanBill.setRate(info.getLoan().getIntRate());// 转化为万分之
//		/**正常利率类型*/
//		loanBill.setRateUnit(FmpCodeUtil.toFmpRateUnit(info.getLoan().getIntRatePeriod()));
//		/**罚息利率*/
//		loanBill.setFinRate(info.getLoan().getPenRate());
//		/**罚息利率类型*/
//		loanBill.setFinRateUnit(FmpCodeUtil.toFmpRateUnit(info.getLoan().getPenRatePeriod()));
//		/**提前还款手续费率*/
//		loanBill.setPrePayFeeRate(null);// TODO 提前还款手续费
//		/**提前还款手续费计算基准*/
//		loanBill.setPrePayFeeBase(null);
//		/**还款方式*/
//		loanBill.setRpt(FmpCodeUtil.toFmpRepayMethod(info.getLoan().getRepayMethod()));
//		/**还款周期*/
//		loanBill.setPayFreq(FmpCodeUtil.toFmpCycleInt(info.getProduct().cycleTypeMap.get(info.getLoan().getRepayMethod())));
//		/**总期数*/
//		loanBill.setTotalPeriod(info.getLoan().getLoanTerm() + "");
//		/**当前期数*/
//		loanBill.setCurPeriod(info.getLoan().getTermNo()+"");
//		/**还款日*/
//		loanBill.setDueDate(KC.date.format(info.getLoan().getPmtDueDate(), fmpDatePartten));
//		/**宽限期天数*/
//		loanBill.setGraceDays(info.getProduct().graceDays + "");
//		/**逾期天数*/
//		loanBill.setOverDueDays(info.getLoan().getOverDueDate() == null ? "0" : KC.date.getIntervalDays(info.getLoan().getOverDueDate(), info.getProcessDate()) + 1 + "");
//		/**贷款状态*/
//		loanBill.setLoanStatus(FmpCodeUtil.toFmpLoanStatus(info.getLoan().getLoanStatus()));
//		/**贷款形态*/
//		loanBill.setBusinessStatus(FmpCodeUtil.toFmpBusinessStatus(info.getLoan().getLoanStatus()));
//		/**计息标记*/
//		loanBill.setIntCalFlag(blockCodeManager.getInterestAcruInd(info.getLoan().getBlockCode()).toString());
//		/**应还本金*/
//		loanBill.setPayPrincipal(info.getLoan().getLoanPrin());
//		/**已还本金*/
//		loanBill.setActPrincipal(info.getLoan().getPaidPrin());
//		/**正常本金余额*/
//		loanBill.setNorBalance(info.getLoan().getXfrOutPrin());
//		/**逾期本金余额*/
//		loanBill.setOrdBalance(info.getLoan().getOverDuePrin());
//		/**资金计划编码*/
//		loanBill.setFundsPlanCd(info.getLoan().getFundsPlanCd());
//		/**资金方编码*/
//		loanBill.setFundsCd(info.getLoan().getFundsCd());
//		loanBill.setAcctingMode(info.getLoan().getAcctingMode().name());
//		/**资金方占比*/
//		loanBill.setFundsProportion(info.getLoan().getFundsProportion());
//
//		BigDecimal allInt = BigDecimal.ZERO;
//		BigDecimal allPen = BigDecimal.ZERO;
//		BigDecimal acruPen = BigDecimal.ZERO;
//		for (ClsTerm clsTerm : info.getTermMap().values()) {
//			allInt = allInt.add(clsTerm.getSchdInt());
//			BigDecimal termPen = clsTerm.getAcruPen().setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_UP);
//			allPen = allPen.add(clsTerm.getAcctingPen());
//			acruPen = acruPen.add(termPen);
//		}
//
//		/**应还利息*/
//		loanBill.setPayInterestAmt(allInt);
//		/**已还利息*/
//		loanBill.setActInterestAmt(info.getLoan().getPaidInt());
//		ClsTerm currTerm = info.getTermMap().get(info.getLoan().getTermNo());
//		/**应收应计利息余额*/
//		loanBill.setAccrInterestBal(currTerm.getAcctingInt());
//		/**应收欠息余额*/
//		loanBill.setOrdInterestBal(info.getLoan().getOverDueInt());
//		/**应还罚息*/
//		loanBill.setPayPrinPenAmt(allPen);
//		/**已还罚息*/
//		loanBill.setActPrinPenAmt(info.getLoan().getPaidPen());
//		/**应收应计罚息余额*/
//		loanBill.setPrinPenBal(acruPen);
//
//		/**应还复息*/
//		loanBill.setPayIntPenAmt(info.getLoan().getTotComp());
//		/**已还复息*/
//		loanBill.setActIntPenAmt(info.getLoan().getPaidComp());
//		/**应收应计复息余额*/
//		loanBill.setIntPenBal(info.getLoan().getOverDueComp());
//		/**应还提前还款服务费*/
//		loanBill.setPayFeeAmt(BigDecimal.ZERO); // TODO 提前还款服务费
//		/**已还提前还款服务费s*/
//		loanBill.setActFeeAmt(BigDecimal.ZERO); // TODO 提前还款服务费
//		return loanBill;
//	}
//}
