package cn.sunline.cls.own.batch.ledgers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.jpa.impl.JPAQuery;

import cn.caijiajia.standingbook.common.req.SelfStageOrder;
import cn.caijiajia.standingbook.common.req.SelfStageOrder.SelfStagePlanData;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsTermLog;
import cn.sunline.cls.infrastructure.shared.model.QClsTermLog;
import cn.sunline.cls.own.batch.ledger.ExtraContent;
import cn.sunline.cls.own.batch.ledger.ExtraPlanContent;
import cn.sunline.cls.own.batch.ledger.LedgerRecItem;
import cn.sunline.cls.own.batch.ledger.PledgerBusiness;
import cn.sunline.cls.own.batch.ledger.StandingBookReq;
import cn.sunline.yer.dictionary.enums.AdjustType;

@Component
public class PledgersBusiness implements ItemProcessor<LineItem<LedgerRecItem>, LedgersReqItem> {
	private final Logger logger = LoggerFactory.getLogger(PledgerBusiness.class);

	private QClsTermLog qClsTermLog = QClsTermLog.clsTermLog;
	@Autowired
	private BatchStatusFacility batchFacility;

	@Value("${antic.flag:false} ")
	private Boolean anticEnable;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public LedgersReqItem process(LineItem<LedgerRecItem> line) throws Exception {
		LedgerRecItem item = line.getLineObject();
		LedgersReqItem reqItem = new LedgersReqItem();
		// 先处理调台账失败的数据 因为失败的事件一般是发生在未调台账的数据前,失败的数据是串行一条一条去调的
		List<ClsLoanLog> failLoanList = item.getFailLedgerList();
		List<FailLedgerItem> failLedgerItemList = new ArrayList<>();
		if (failLoanList != null && failLoanList.size() > 0) {
			for (ClsLoanLog failledgerLog : failLoanList) {
				// 获取该条数据记录，重新赋值请求id
				// 调台账接口
				List<SelfStageOrder> selfStageOrders1 = new ArrayList<>();
				FailLedgerItem failLedgerItem = new FailLedgerItem();
				SelfStageOrder selfStageOrder = new SelfStageOrder();
				AdjustType adjustType = failledgerLog.getAdjustType();// 订单调整类型
				selfStageOrders1 = switchType(selfStageOrders1, failledgerLog, adjustType, selfStageOrder);
				failLedgerItem.setFailSelfStageOrdersList(selfStageOrders1);
				failLedgerItem.setFailLoanLog(failledgerLog);
				failLedgerItemList.add(failLedgerItem);
			}
		}
		reqItem.setFailLedgerItemList(failLedgerItemList);
		// 再处理未调用过台账数据
		List<SelfStageOrder> selfStageOrders = new ArrayList<>();
		List<ClsLoanLog> unLedgerList = item.getUnLedgerList();
		if (unLedgerList != null && unLedgerList.size() > 0) {
			for (ClsLoanLog unledgerRec : unLedgerList) {
				SelfStageOrder selfStageOrder = new SelfStageOrder();
				// 将列表数据拼装成一个批次请求报文
				AdjustType adjustType = unledgerRec.getAdjustType();// 订单调整类型
				selfStageOrders = switchType(selfStageOrders, unledgerRec, adjustType, selfStageOrder);
				reqItem.setUnSelfStageOrdersList(selfStageOrders);
				reqItem.setUnLedgerList(unLedgerList);
			}
		}
		return reqItem;

	}

	// 订单信息
	private SelfStageOrder switchAdustType(AdjustType adjustType, ClsLoanLog log, SelfStageOrder selfStageOrder) {

		switch (adjustType) {
		case CREATION:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.CREATION));// 订单调整类型--放款
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPostOverdueStatus("M0");// 当前订单逾期状态
			selfStageOrder.setPostCutDayExceedStatus("M0");// 当前订单日切逾期状态
			break;
		case ADJUST:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.ADJUST));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));//
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原始订单逾期状态
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			break;
		case EXTEND_STAGE:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.EXTEND_STAGE));// 订单调整类型
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			break;
		case REPAY:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.REPAY));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原始订单逾期状态（前值）
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			break;
		case REPAY_REVERSE:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.REPAY_REVERSE));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原始订单逾期状态（前值）
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			break;
		case INTEREST_AND_LATE_FEE:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.INTEREST_AND_LATE_FEE));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原始订单逾期状态（前值）
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			break;
		case REFUND:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.REFUND));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原订单状态
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原订单逾期状态
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			break;
		case REFUND_AMOUNT:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.REFUND_AMOUNT));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			if (null != log.getPreOverdueStatus()) {
				selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());
			}
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			break;
		case REFUNDED_AMOUNT:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.REFUNDED_AMOUNT));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			if (null != log.getPreOverdueStatus()) {
				selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());
			}
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			break;
		case ORDER_LEND_REVERSE:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.ORDER_LEND_REVERSE));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			break;
		case TAG:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.TAG));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原订单逾期状态
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			break;
		case SHIFT_EXCEED_STATUS:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.SHIFT_EXCEED_STATUS));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原始订单逾期状态（前值）
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());// 订单日切逾期状态(前值)
			selfStageOrder.setPostCutDayExceedStatus(log.getPostCutdayExceedStatus());// 订单日切逾期状态(后值)
			break;

		}
		return selfStageOrder;
	}

	// 获取还款状态
	private String getRepayStatus(String loanStatus, Date graceDate) {
		switch (loanStatus) {
		case "N":
		case "U":
		case "W":
		case "I":
		case "X":
			return "LENDING";
		case "T":
			return "EXCEED";
		case "S":
		case "C":
		case "A":
			return "PAY_OFF";
		case "R":
			return "LEND_FAIL";
		case "E":
			return "SOLD";
		case "O":
			if (null != graceDate) {
				if (!(batchFacility.getSystemStatus().getBizDate().after(graceDate))) {
					return "LENDING";
				} else {
					return "EXCEED";
				}
			} else {
				return "EXCEED";
			}
		}
		return null;
	}

	// 订单信息请求报文
	public SelfStageOrder order(List<SelfStageOrder> selfStageOrders, ClsLoanLog log, AdjustType adjustType,
			SelfStageOrder selfStageOrder) {
		selfStageOrder.setEventId(Integer.valueOf(log.getEventId()));// 订单变动流水号

		switchAdustType(adjustType, log, selfStageOrder);

		selfStageOrder.setOrderNo(log.getBillNo());// 订单号
		selfStageOrder.setUid(log.getUid());// 用户ID
		selfStageOrder.setPrincipal(bigD2Int(log.getLoanPrin()));// 原始总本金
																	// 数据类型变化
		selfStageOrder.setBizType(log.getBizType());// 产品业务类型
		selfStageOrder.setBank(log.getBank());// 资方
		selfStageOrder.setProduct(log.getProductCd());// 产品
		selfStageOrder.setTotalStage(log.getInitTerm());// 总期数
		selfStageOrder.setOrderFeeRate(log.getIntRate());// 年化利率
		selfStageOrder.setLendDate(log.getLendingDate());// 借款日期
		selfStageOrder.setOccurrTime(log.getCreatedAt()); // 事件发生时间
		return selfStageOrder;
	}

	private SelfStagePlanData getStagePlan(SelfStagePlanData data, ClsTermLog term, AdjustType adjustType) {
		JSONObject extraCon = new JSONObject();
		switch (adjustType) {
		case CREATION:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.CREATION));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPrePrincipal(0);// 原分期总本金
			data.setPostPrincipal(bigD2Int(term.getPostSchdTotalPrin()));// 当前分期总本金
			data.setAdjustPrincipal(adjustValue(BigDecimal.ZERO, term.getPostSchdTotalPrin()));// 分期总本金调整
			data.setPreLeftPrincipal(0);// 原始分期剩余本金
			data.setPostLeftPrincipal(bigD2Int(term.getPostUnpaidPrin()));// 当前分期剩余本金
			data.setAdjustLeftPrincipal(adjustValue(BigDecimal.ZERO, term.getPostUnpaidPrin()));// 分期剩余本金调整
			data.setPreFee(0);// 原始分期总手续费
			data.setPostFee(bigD2Int(term.getPostSchdTotalInt()));// 当前分期总手续费
			data.setAdjustFee(adjustValue(BigDecimal.ZERO, term.getPostSchdTotalInt()));
			data.setPreLeftFee(0);// 原分期剩余手续费
			data.setPostLeftFee(bigD2Int(term.getPostUnpaidInt()));// 当前分期剩余手续费
			data.setAdjustLeftFee(adjustValue(BigDecimal.ZERO, term.getPostUnpaidInt()));// 分期剩余手续费调整
			data.setPreWarrantyFee(0);// 原始分期总担保费
			data.setPostWarrantyFee(bigD2Int(term.getPostSchdTotalGuarFee()));// 当前分期总担保费
			data.setAdjustWarrantyFee(adjustValue(BigDecimal.ZERO, term.getPostSchdTotalGuarFee()));
			data.setPreLeftWarrantyFee(0);// 原始分期剩余担保费
			data.setPostLeftWarrantyFee(bigD2Int(term.getPostUnpaidGuarFee()));// 当前分期剩余担保费
			data.setAdjustLeftWarrantyFee(adjustValue(BigDecimal.ZERO, term.getPostUnpaidGuarFee()));// 分期剩余担保费调整
			data.setCouponAdjustFee(bigD2Int(term.getPostCoupInt()));// 优惠券抵用手续费金额
			data.setCouponAdjustWarrantyFee(bigD2Int(term.getPostCoupGuarFee()));// 优惠券抵用担保费金额
			data.setAdjustCouponFeeReverse(0);// 优惠券抵用手续费冲销
			data.setAdjustCouponWarrantyFeeReverse(0);// 优惠券抵用担保费冲销
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			data.setExtraContent(new JSONObject());
			break;
		case ADJUST:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.ADJUST));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPrePrincipal(bigD2Int(term.getPreSchdTotalPrin()));// 原分期总本金
			data.setPostPrincipal(bigD2Int(term.getPostSchdTotalPrin()));// 当前分期总本金
			data.setAdjustPrincipal(adjustValue(term.getPreSchdTotalPrin(), term.getPostSchdTotalPrin()));// 分期总本金调整
			data.setPostLeftPrincipal(bigD2Int(term.getPostUnpaidPrin()));// 当前分期剩余本金
			data.setPreLeftPrincipal(bigD2Int(term.getPreUnpaidPrin()));
			data.setAdjustLeftPrincipal(adjustValue(term.getPreUnpaidPrin(), term.getPostUnpaidPrin()));// 分期剩余本金调整
			data.setPostFee(bigD2Int(term.getPostSchdTotalInt()));// 当前分期总手续费
			data.setPreFee(bigD2Int(term.getPreSchdTotalInt()));
			data.setAdjustFee(adjustValue(term.getPreSchdTotalInt(), term.getPostSchdTotalInt()));// 分期总手续费调整
			data.setPreLeftFee(bigD2Int(term.getPreUnpaidInt()));// 原分期剩余手续费
			data.setPostLeftFee(bigD2Int(term.getPostUnpaidInt()));// 当前分期剩余手续费
			data.setAdjustLeftFee(adjustValue(term.getPreUnpaidInt(), term.getPostUnpaidInt()));// 分期剩余手续费调整
			data.setPostWarrantyFee(bigD2Int(term.getPostSchdTotalGuarFee()));// 当前分期总担保费
			data.setPreWarrantyFee(bigD2Int(term.getPreSchdTotalGuarFee()));
			data.setAdjustWarrantyFee(adjustValue(term.getPreSchdTotalGuarFee(), term.getPostSchdTotalGuarFee()));// 分期总担保费调整
			data.setPreLeftWarrantyFee(bigD2Int(term.getPreUnpaidGuarFee()));// 原始分期剩余担保费
			data.setPostLeftWarrantyFee(bigD2Int(term.getPostUnpaidGuarFee()));// 当前分期剩余担保费
			data.setAdjustLeftWarrantyFee(adjustValue(term.getPreUnpaidGuarFee(), term.getPostUnpaidGuarFee()));// 分期剩余担保费调整
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			data.setExtraContent(new JSONObject());
			break;
		case EXTEND_STAGE:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.EXTEND_STAGE));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPrePrincipal(bigD2Int(term.getPreSchdTotalPrin()));// 原分期总本金
			data.setPostPrincipal(bigD2Int(term.getPostSchdTotalPrin()));// 当前分期总本金
			data.setAdjustPrincipal(adjustValue(term.getPreSchdTotalPrin(), term.getPostSchdTotalPrin()));// 分期总本金调整
			data.setPostLeftPrincipal(bigD2Int(term.getPostUnpaidPrin()));// 当前分期剩余本金
			data.setPreLeftPrincipal(bigD2Int(term.getPreUnpaidPrin()));
			data.setAdjustLeftPrincipal(adjustValue(term.getPreUnpaidPrin(), term.getPostUnpaidPrin()));// 分期剩余本金调整
			data.setPostFee(bigD2Int(term.getPostSchdTotalInt()));// 当前分期总手续费
			data.setPreFee(bigD2Int(term.getPreSchdTotalInt()));
			data.setAdjustFee(adjustValue(term.getPreSchdTotalInt(), term.getPostSchdTotalInt()));// 分期总手续费调整
			data.setPreLeftFee(bigD2Int(term.getPreUnpaidInt()));// 原分期剩余手续费
			data.setPostLeftFee(bigD2Int(term.getPostUnpaidInt()));// 当前分期剩余手续费
			data.setAdjustLeftFee(adjustValue(term.getPreUnpaidInt(), term.getPostUnpaidInt()));// 分期剩余手续费调整
			data.setPostWarrantyFee(bigD2Int(term.getPostSchdTotalGuarFee()));// 当前分期总担保费
			data.setPreWarrantyFee(bigD2Int(term.getPreSchdTotalGuarFee()));
			data.setAdjustWarrantyFee(adjustValue(term.getPreSchdTotalGuarFee(), term.getPostSchdTotalGuarFee()));// 分期总担保费调整
			data.setPreLeftWarrantyFee(bigD2Int(term.getPreUnpaidGuarFee()));// 原始分期剩余担保费
			data.setPostLeftWarrantyFee(bigD2Int(term.getPostUnpaidGuarFee()));// 当前分期剩余担保费
			data.setAdjustLeftWarrantyFee(adjustValue(term.getPreUnpaidGuarFee(), term.getPostUnpaidGuarFee()));// 分期剩余担保费调整
			data.setCouponAdjustFee(bigD2Int(term.getPostCoupInt()));// 优惠券抵用手续费金额
			data.setCouponAdjustWarrantyFee(bigD2Int(term.getPostCoupGuarFee()));// 优惠券抵用担保费金额
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			data.setExtraContent(new JSONObject());
			break;
		case REPAY:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.REPAY));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPrePrincipal(bigD2Int(term.getPreSchdTotalPrin()));// 原分期总本金
			data.setPostPrincipal(bigD2Int(term.getPostSchdTotalPrin()));// 当前分期总本金
			data.setAdjustPrincipal(adjustValue(term.getPreSchdTotalPrin(), term.getPostSchdTotalPrin()));// 分期总本金调整
			data.setPostLeftPrincipal(bigD2Int(term.getPostUnpaidPrin()));// 当前分期剩余本金
			data.setPreLeftPrincipal(bigD2Int(term.getPreUnpaidPrin()));
			data.setAdjustLeftPrincipal(adjustValue(term.getPreUnpaidPrin(), term.getPostUnpaidPrin()));// 分期剩余本金调整
			data.setPostFee(bigD2Int(term.getPostSchdTotalInt()));// 当前分期总手续费
			data.setPreFee(bigD2Int(term.getPreSchdTotalInt()));
			data.setAdjustFee(adjustValue(term.getPreSchdTotalInt(), term.getPostSchdTotalInt()));// 分期总手续费调整
			data.setPreLeftFee(bigD2Int(term.getPreUnpaidInt()));// 原分期剩余手续费
			data.setPostLeftFee(bigD2Int(term.getPostUnpaidInt()));// 当前分期剩余手续费
			data.setAdjustLeftFee(adjustValue(term.getPreUnpaidInt(), term.getPostUnpaidInt()));// 分期剩余手续费调整
			data.setPostWarrantyFee(bigD2Int(term.getPostSchdTotalGuarFee()));// 当前分期总担保费
			data.setPreWarrantyFee(bigD2Int(term.getPreSchdTotalGuarFee()));
			data.setAdjustWarrantyFee(adjustValue(term.getPreSchdTotalGuarFee(), term.getPostSchdTotalGuarFee()));// 分期总担保费调整
			data.setPreLeftWarrantyFee(bigD2Int(term.getPreUnpaidGuarFee()));// 原始分期剩余担保费
			data.setPostLeftWarrantyFee(bigD2Int(term.getPostUnpaidGuarFee()));// 当前分期剩余担保费
			data.setAdjustLeftWarrantyFee(adjustValue(term.getPreUnpaidGuarFee(), term.getPostUnpaidGuarFee()));// 分期剩余担保费调整
			data.setPreCompoundInterest(bigD2Int(term.getPreSchdTotalComp()));// 分期应收复利前值
			data.setPostCompoundInterest(bigD2Int(term.getPostSchdTotalComp()));// 分期应收复利后值
			data.setAdjustCompoundInterest(adjustValue(term.getPreSchdTotalComp(), term.getPostSchdTotalComp()));// 分期应收复利调整值
			data.setPreLeftCompoundInterest(bigD2Int(term.getPreUnpaidComp()));// 分期剩余未还复利前值
			data.setPostLeftCompoundInterest(bigD2Int(term.getPostUnpaidComp()));// 分期剩余未还复利后值
			data.setAdjustLeftCompoundInterest(adjustValue(term.getPreUnpaidComp(), term.getPostUnpaidComp()));// 分期剩余未还复利调整值
			data.setPreInterest(bigD2Int(term.getPreSchdTotalPen()));// 原分期总罚息
			data.setPostInterest(bigD2Int(term.getPostSchdTotalPen()));// 当前分期总罚息
			data.setAdjustInterest(adjustValue(term.getPreSchdTotalPen(), term.getPostSchdTotalPen()));// 分期总调整
			data.setPreLeftInterest(bigD2Int(term.getPreUnpaidPen()));// 分期剩余罚息
			data.setPostLeftInterest(bigD2Int(term.getPostUnpaidPen()));// 当前分期剩余罚息
			data.setAdjustLeftInterest(adjustValue(term.getPreUnpaidPen(), term.getPostUnpaidPen()));// 分期剩余罚息调整
			data.setPreLateFee(bigD2Int(term.getPreSchdTotalLateFee()));// 原分期总滞纳金
			data.setPostLateFee(bigD2Int(term.getPostSchdTotalLateFee()));// 当前分期总滞纳金
			data.setAdjustLateFee(adjustValue(term.getPreSchdTotalLateFee(), term.getPostSchdTotalLateFee()));// 分期总滞纳金调整
			data.setPreLeftLateFee(bigD2Int(term.getPreUnpaidLateFee()));// 原分期剩余滞纳金
			data.setPostLeftLateFee(bigD2Int(term.getPostUnpaidLateFee()));// 当前分期剩余滞纳金
			data.setAdjustLeftLateFee(adjustValue(term.getPreUnpaidLateFee(), term.getPostUnpaidLateFee()));// 分期剩余滞纳金调整
			data.setPrePrepaymentFee(0);// 原始分期总提前结清手续费
//			data.setPostPrepaymentFee(bigD2Int(term.getPostPrepaymentFee()));// 当前分期总提前结清手续费
//			data.setAdjustPrepaymentFee(adjustValue(BigDecimal.ZERO, term.getPostPrepaymentFee()));// 分期总提前结清手续费调整
//			data.setPreLeftPrepaymentFee(bigD2Int(term.getPrePrepaymentFee()));// 原始分期剩余提前结清手续费
//			data.setPostLeftPrepaymentFee(0);// 当前分期剩余提前结清手续费
//			data.setAdjustLeftPrepaymentFee(adjustValue(term.getPrePrepaymentFee(), BigDecimal.ZERO));// 分期剩余提前结清手续费调整
			data.setCouponAdjustFee(bigD2Int(term.getPostCoupInt()));// 优惠券抵用手续费金额
			data.setCouponAdjustWarrantyFee(bigD2Int(term.getPostCoupGuarFee()));// 优惠券抵用担保费金额
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			extraCon = extrPlan(term, adjustType);
			data.setExtraContent(extraCon);
			break;
		case REPAY_REVERSE:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.REPAY_REVERSE));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPrePrincipal(bigD2Int(term.getPreSchdTotalPrin()));// 原分期总本金
			data.setPostPrincipal(bigD2Int(term.getPostSchdTotalPrin()));// 当前分期总本金
			data.setAdjustPrincipal(adjustValue(term.getPreSchdTotalPrin(), term.getPostSchdTotalPrin()));// 分期总本金调整
			data.setPostLeftPrincipal(bigD2Int(term.getPostUnpaidPrin()));// 当前分期剩余本金
			data.setPreLeftPrincipal(bigD2Int(term.getPreUnpaidPrin()));
			data.setAdjustLeftPrincipal(adjustValue(term.getPreUnpaidPrin(), term.getPostUnpaidPrin()));// 分期剩余本金调整
			data.setPostFee(bigD2Int(term.getPostSchdTotalInt()));// 当前分期总手续费
			data.setPreFee(bigD2Int(term.getPreSchdTotalInt()));
			data.setAdjustFee(adjustValue(term.getPreSchdTotalInt(), term.getPostSchdTotalInt()));// 分期总手续费调整
			data.setPreLeftFee(bigD2Int(term.getPreUnpaidInt()));// 原分期剩余手续费
			data.setPostLeftFee(bigD2Int(term.getPostUnpaidInt()));// 当前分期剩余手续费
			data.setAdjustLeftFee(adjustValue(term.getPreUnpaidInt(), term.getPostUnpaidInt()));// 分期剩余手续费调整
			data.setPostWarrantyFee(bigD2Int(term.getPostSchdTotalGuarFee()));// 当前分期总担保费
			data.setPreWarrantyFee(bigD2Int(term.getPreSchdTotalGuarFee()));
			data.setAdjustWarrantyFee(adjustValue(term.getPreSchdTotalGuarFee(), term.getPostSchdTotalGuarFee()));// 分期总担保费调整
			data.setPreLeftWarrantyFee(bigD2Int(term.getPreUnpaidGuarFee()));// 原始分期剩余担保费
			data.setPostLeftWarrantyFee(bigD2Int(term.getPostUnpaidGuarFee()));// 当前分期剩余担保费
			data.setAdjustLeftWarrantyFee(adjustValue(term.getPreUnpaidGuarFee(), term.getPostUnpaidGuarFee()));// 分期剩余担保费调整
//			data.setPreLeftPrepaymentFee(bigD2Int(term.getPrePrepaymentFee()));// 原始分期剩余提前结清手续费
//			data.setPostLeftPrepaymentFee(bigD2Int(term.getPostPrepaymentFee()));// 当前分期剩余提前结清手续费
//			data.setAdjustLeftPrepaymentFee(adjustValue(term.getPrePrepaymentFee(), term.getPostPrepaymentFee()));// 分期剩余提前结清手续费调整
			data.setAdjustCouponFeeReverse(bigD2Int(term.getAdjustCouponFeeReverse()));// 优惠券抵用手续费冲销
			data.setAdjustCouponWarrantyFeeReverse(bigD2Int(term.getAdjustCouponWarrantyFeeReverse()));// 优惠券抵用担保费冲销
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			data.setExtraContent(new JSONObject());
			break;
		case TAG:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.TAG));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			extraCon = extrPlan(term, adjustType);
			data.setExtraContent(extraCon);
			break;
		case INTEREST_AND_LATE_FEE:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.INTEREST_AND_LATE_FEE));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPreInterest(bigD2Int(term.getPreSchdTotalPen()));// 原分期总罚息
			data.setPostInterest(bigD2Int(term.getPostSchdTotalPen()));// 当前分期总罚息
			data.setAdjustInterest(adjustValue(term.getPreSchdTotalPen(), term.getPostSchdTotalPen()));// 分期总调整
			data.setPreLeftInterest(bigD2Int(term.getPreUnpaidPen()));// 分期剩余罚息
			data.setPostLeftInterest(bigD2Int(term.getPostUnpaidPen()));// 当前分期剩余罚息
			data.setAdjustLeftInterest(adjustValue(term.getPreUnpaidPen(), term.getPostUnpaidPen()));// 分期剩余罚息调整
			data.setPreLateFee(bigD2Int(term.getPreSchdTotalLateFee()));// 原分期总滞纳金
			data.setPostLateFee(bigD2Int(term.getPostSchdTotalLateFee()));// 当前分期总滞纳金
			data.setAdjustLateFee(adjustValue(term.getPreSchdTotalLateFee(), term.getPostSchdTotalLateFee()));// 分期总滞纳金调整
			data.setPreLeftLateFee(bigD2Int(term.getPreUnpaidLateFee()));// 当前分期剩余滞纳金
			data.setPostLeftLateFee(bigD2Int(term.getPostUnpaidLateFee()));// 当前分期剩余滞纳金
			data.setAdjustLeftLateFee(adjustValue(term.getPreUnpaidLateFee(), term.getPostUnpaidLateFee()));// 分期剩余滞纳金调整
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期状态--注意数据字段转换
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			data.setExtraContent(new JSONObject());
			break;
		case REFUND:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.REFUND));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPrePrincipal(bigD2Int(term.getPreSchdTotalPrin()));// 原分期总本金
			data.setPostPrincipal(bigD2Int(term.getPostSchdTotalPrin()));// 当前分期总本金
			data.setAdjustPrincipal(adjustValue(term.getPreSchdTotalPrin(), term.getPostSchdTotalPrin()));// 分期总本金调整
			data.setPostLeftPrincipal(bigD2Int(term.getPostUnpaidPrin()));// 当前分期剩余本金
			data.setPreLeftPrincipal(bigD2Int(term.getPreUnpaidPrin()));
			data.setAdjustLeftPrincipal(adjustValue(term.getPreUnpaidPrin(), term.getPostUnpaidPrin()));// 分期剩余本金调整
			data.setPostFee(bigD2Int(term.getPostSchdTotalInt()));// 当前分期总手续费
			data.setPreFee(bigD2Int(term.getPreSchdTotalInt()));
			data.setAdjustFee(adjustValue(term.getPreSchdTotalInt(), term.getPostSchdTotalInt()));// 分期总手续费调整
			data.setPreLeftFee(bigD2Int(term.getPreUnpaidInt()));// 原分期剩余手续费
			data.setPostLeftFee(bigD2Int(term.getPostUnpaidInt()));// 当前分期剩余手续费
			data.setAdjustLeftFee(adjustValue(term.getPreUnpaidInt(), term.getPostUnpaidInt()));// 分期剩余手续费调整
			data.setPostWarrantyFee(bigD2Int(term.getPostSchdTotalGuarFee()));// 当前分期总担保费
			data.setPreWarrantyFee(bigD2Int(term.getPreSchdTotalGuarFee()));
			data.setAdjustWarrantyFee(adjustValue(term.getPreSchdTotalGuarFee(), term.getPostSchdTotalGuarFee()));// 分期总担保费调整
			data.setPreLeftWarrantyFee(bigD2Int(term.getPreUnpaidGuarFee()));// 原始分期剩余担保费
			data.setPostLeftWarrantyFee(bigD2Int(term.getPostUnpaidGuarFee()));// 当前分期剩余担保费
			data.setAdjustLeftWarrantyFee(adjustValue(term.getPreUnpaidGuarFee(), term.getPostUnpaidGuarFee()));// 分期剩余担保费调整
			data.setCouponAdjustFee(bigD2Int(term.getPostCoupInt()));// 优惠券抵用手续费金额
			data.setCouponAdjustWarrantyFee(bigD2Int(term.getPostCoupGuarFee()));// 优惠券抵用担保费金额
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
//			data.setRefundPrincipal(bigD2Int(term.getRefundPrincipal()));// 分期退货本金金额
//			data.setRefundFee(bigD2Int(term.getRefundFee()));// 分期退货手续费金额
//			data.setRefundWarrantyFee(bigD2Int(term.getRefundWarrantyFee()));// 分期退货担保费金额
//			data.setOverPaymentPrincipal(bigD2Int(term.getReturnDepositBal()));// 退货溢缴款
//			data.setRefundInterest(bigD2Int(term.getRefundInterest()));// 分期退货罚息金额
//			data.setRefundLateFee(bigD2Int(term.getRefundLateFee()));// 分期退货滞纳金金额
			data.setExtraContent(new JSONObject());
			break;
		case REFUND_AMOUNT:
		case REFUNDED_AMOUNT:
		case ORDER_LEND_REVERSE:
			data.setExtraContent(new JSONObject());
			break;
		case SHIFT_EXCEED_STATUS:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.SHIFT_EXCEED_STATUS));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态---需与台账数据字典转换对应
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态---需与台账数据字典转换对应
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			data.setExtraContent(new JSONObject());
			break;

		}
		return data;
	}

	// 分期数据请求报文
	public SelfStageOrder stagePlan(SelfStageOrder selfStageOrder, ClsLoanLog log, AdjustType adjustType) {
		List<SelfStagePlanData> stagePlans = new ArrayList<>();
		JPAQuery<ClsTermLog> query0 = new JPAQuery<ClsTermLog>(em);
		List<ClsTermLog> list = query0.select(qClsTermLog).from(qClsTermLog)
				.where(qClsTermLog.logUnionId.eq(log.getLogUnionId())).fetch();
		for (ClsTermLog term : list) {
			SelfStagePlanData data = new SelfStagePlanData();
			getStagePlan(data, term, adjustType);
			stagePlans.add(data);
		}
		selfStageOrder.setStagePlans(stagePlans);
		return selfStageOrder;
	}

	// 分期拓展信息报文
	public JSONObject extrPlan(ClsTermLog term, AdjustType adjustType) {
		JSONObject extraCon = new JSONObject();
		ExtraPlanContent cont = new ExtraPlanContent();
		switch (adjustType) {
		case REPAY:
			cont.setAmount(term.getTermRepayAmt() == null ? null : term.getTermRepayAmt().toString());
			break;
		case TAG:
			cont.setTagType(term.getTagType());
			cont.setTagTime(term.getTagTime());
			if (null != term.getTagContent()) {
				cont.setTagContent(JSONObject.parseObject(term.getTagContent()));
			} else {
				cont.setTagContent(new JSONObject());
			}
			break;
		default:
			break;
		}
		extraCon = (JSONObject) JSONObject.toJSON(cont);
		return extraCon;
	}

	// 订单拓展信息请求报文
	public SelfStageOrder extr(SelfStageOrder selfStageOrder, ClsLoanLog log, AdjustType adjustType) {
		JSONObject extraCon = new JSONObject();
		ExtraContent extraContent = new ExtraContent();
		switch (adjustType) {
		case CREATION:
			extraContent.setAssetId(log.getAssetId());// 资金包（创建事件必传）
			extraContent.setLendFundCode(log.getLendFundId());
			extraContent.setOrderCreateTime(log.getOrderCreateTime());// 订单创建时间
			extraContent.setFirstInterestDate(log.getLendingDate());// 首息日
			extraContent.setOverdueStage("M0");// 截止当前逾期阶段
			break;
		case REFUND_AMOUNT:
			extraContent.setRefundedAmount(log.getRefundedAmount());
			break;
		case REFUNDED_AMOUNT:
			extraContent.setRefundedAmount(log.getRefundedAmount());
			extraContent.setRefundChannel(log.getRefundChannel());// 退款成功渠道
			break;
		case REPAY:
			extraContent.setChannel(log.getChannel());
			extraContent.setRepayAmount(log.getRepayAmount());
			extraContent.setIncomeSerial(log.getInComeserial());
			extraContent.setWorkOrderType(log.getWorkOrderType());
			break;
		case REPAY_REVERSE:
			extraContent.setIncomeSerial(log.getInComeserial());
			break;
		}
		extraCon = (JSONObject) JSONObject.toJSON(extraContent);
		selfStageOrder.setExtraContent(extraCon);
		return selfStageOrder;

	}

	// 拼装台账请求报文
	public StandingBookReq doRec(List<SelfStageOrder> selfStageOrders) {
		String requestSerial = UUID.randomUUID().toString();
		StandingBookReq req = new StandingBookReq();
		req.setRequestSerial(requestSerial);
		req.setSelfStageOrders(selfStageOrders);
		return req;
	}

	// 台账请求适配器
	public List<SelfStageOrder> switchType(List<SelfStageOrder> selfStageOrders, ClsLoanLog log, AdjustType adjustType,
			SelfStageOrder selfStageOrder) {
		List<SelfStagePlanData> plans = new ArrayList<>();
		switch (adjustType) {
		case CREATION:
		case REPAY:
		case REPAY_REVERSE:
		case REFUND:
			// 请求参数全传
			selfStageOrder = order(selfStageOrders, log, adjustType, selfStageOrder);
			selfStageOrder = stagePlan(selfStageOrder, log, adjustType);
			selfStageOrder = extr(selfStageOrder, log, adjustType);
			selfStageOrders.add(selfStageOrder);
			break;
		case TAG:
		case EXTEND_STAGE:
		case ADJUST:
		case INTEREST_AND_LATE_FEE:
		case SHIFT_EXCEED_STATUS:
			// 请求参数传 订单和分期计划
			selfStageOrder = order(selfStageOrders, log, adjustType, selfStageOrder);
			selfStageOrder = stagePlan(selfStageOrder, log, adjustType);
			selfStageOrder.setExtraContent(new JSONObject());
			selfStageOrders.add(selfStageOrder);
			break;
		case REFUND_AMOUNT:
		case REFUNDED_AMOUNT:
			// 请求信息传 订单信息和拓展信息
			selfStageOrder = order(selfStageOrders, log, adjustType, selfStageOrder);
			selfStageOrder.setStagePlans(plans);
			selfStageOrder = extr(selfStageOrder, log, adjustType);
			selfStageOrders.add(selfStageOrder);
			break;
		case ORDER_LEND_REVERSE:
			// 请求参数只传订单信息
			selfStageOrder.setStagePlans(plans);
			selfStageOrder = order(selfStageOrders, log, adjustType, selfStageOrder);
			selfStageOrder.setExtraContent(new JSONObject());
			selfStageOrders.add(selfStageOrder);
			break;
		default:
			// 订单调整类型不匹配
		}
		return selfStageOrders;
	}

	/**
	 * BigDecimal转Integer
	 * 
	 * @param args
	 */
	public Integer bigD2Int(BigDecimal bigDecimal) {
		Integer inte = 0;
		if (null == bigDecimal) {
			return inte;
		}
		return bigDecimal.intValue();
	}

	/**
	 * 计算调账调账值
	 * 
	 * @param pre
	 * @param post
	 */
	public Integer adjustValue(BigDecimal pre, BigDecimal post) {
		Integer preint = bigD2Int(pre);
		Integer postint = bigD2Int(post);
		return postint - preint;
	}
}
