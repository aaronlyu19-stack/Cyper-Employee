package cn.sunline.cls.own.batch.ledger;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.standingbook.common.req.PushSelfStageOrderReq;
import cn.caijiajia.standingbook.common.req.SelfStageOrder;
import cn.caijiajia.standingbook.common.req.SelfStageOrder.SelfStagePlanData;
import cn.caijiajia.standingbook.common.resp.Response;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.migrate.LoanLogExtInfo;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.jpa.impl.JPAQuery;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 调台账业务处理
 *
 * @author huyc
 */
@Component
public class PledgerBusiness implements ItemProcessor<LineItem<LedgerRecItem>, LedgerRecItem> {
	private final Logger logger = LoggerFactory.getLogger(PledgerBusiness.class);

	@Autowired
	private UnifiedParameterFacility parameterFacility;
	@Autowired
	private BatchStatusFacility batchFacility;

	@Autowired
	private StandingBookFeignClient standingBookFeignClient;

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsLoanLog rClsLoanLog;
	@Autowired
	private ledgerBusinessRepair ledgerBusinessRepair;

	private QClsTermLog qClsTermLog = QClsTermLog.clsTermLog;
	private QClsTermExtLog qClsTermExtLog = QClsTermExtLog.clsTermExtLog;

	@Value("${antic.flag:false} ")
	private Boolean anticEnable;

	@Override
	public LedgerRecItem process(LineItem<LedgerRecItem> line) throws Exception {
		LedgerRecItem item = line.getLineObject();
		// 先处理调台账失败的数据 因为失败的事件一般是发生在未调台账的数据前,失败的数据是串行一条一条去调的
		List<ClsLoanLog> failLoanList = item.getFailLedgerList();
		if (failLoanList != null && failLoanList.size() > 0) {
			for (ClsLoanLog failledgerLog : failLoanList) {
				// 获取该条数据记录，重新赋值请求id
				// 调台账接口
				List<SelfStageOrder> selfStageOrders = new ArrayList<>();
				SelfStageOrder selfStageOrder = new SelfStageOrder();
				AdjustType adjustType = failledgerLog.getAdjustType();// 订单调整类型
				selfStageOrders = switchType(selfStageOrders, failledgerLog, adjustType, selfStageOrder);
				StandingBookReq req = doRec(selfStageOrders);
				PushSelfStageOrderReq push = new PushSelfStageOrderReq();
				push.setRequestSerial(req.getRequestSerial());
				push.setSelfStageOrders(req.getSelfStageOrders());
				try {
					logger.debug("==========================单笔台账请求报文{}：", push);
					Response resp = standingBookFeignClient.receiveOrderEvent(push);
					logger.debug("==========================单笔台账返回报文{}：", resp);
					// 根据返回报文，更新台账记录表状态
					if (!anticEnable) {
						if (RespCodeConstants.isSuccess(resp.getCode())) {
							failledgerLog.setAdjustStatus("S");
						} else {
							failledgerLog.setAdjustStatus("F");
						}
					} else {
						failledgerLog.setAdjustStatus("S");
					}

					rClsLoanLog.save(failledgerLog);
				} catch (Exception e) {
					failledgerLog.setAdjustStatus("F");
					rClsLoanLog.save(failledgerLog);
					logger.error("调用 台账接口请求失败,批量执行步骤将此类异常catch住，不抛出异常，日志打印异常原因，批量程序继续往下执行,e{}", e.getMessage());
				}

			}
		}
		// 再处理未调用过台账数据
		List<ClsLoanLog> unLedgerList = item.getUnLedgerList();
		if (unLedgerList != null && unLedgerList.size() > 0) {
			List<SelfStageOrder> selfStageOrders = new ArrayList<>();
			StandingBookReq req = null;
			for (ClsLoanLog unledgerRec : unLedgerList) {
				SelfStageOrder selfStageOrde = new SelfStageOrder();
				// 将列表数据拼装成一个批次请求报文
				AdjustType adjustType = unledgerRec.getAdjustType();// 订单调整类型
				selfStageOrders = switchType(selfStageOrders, unledgerRec, adjustType, selfStageOrde);
			}
			req = doRec(selfStageOrders);
			PushSelfStageOrderReq push = new PushSelfStageOrderReq();
			push.setRequestSerial(req.getRequestSerial());
			push.setSelfStageOrders(req.getSelfStageOrders());

			// 调用台账接口
			try {
				logger.debug("==========================台账请求报文{}：", push);
				Response resp = standingBookFeignClient.receiveOrderEvent(push);
				logger.debug("==========================台账返回报文{}：", resp);
				// 根据返回报文，更新台账记录表状态
				if (!anticEnable) {
					if (RespCodeConstants.isSuccess(resp.getCode())) {
						// 根据返回报文，更新整个列表的台账记录状态
						for (ClsLoanLog unledgerRec : unLedgerList) {
							unledgerRec.setAdjustStatus("S");
							rClsLoanLog.save(unledgerRec);
						}
					} else {
						for (ClsLoanLog unledgerRec : unLedgerList) {
							unledgerRec.setAdjustStatus("F");
							rClsLoanLog.save(unledgerRec);
						}
					}
				} else {
					for (ClsLoanLog unledgerRec : unLedgerList) {
						unledgerRec.setAdjustStatus("S");
						rClsLoanLog.save(unledgerRec);
					}
				}

			} catch (Exception e) {
				for (ClsLoanLog unledgerRec : unLedgerList) {
					unledgerRec.setAdjustStatus("F");
					rClsLoanLog.save(unledgerRec);
				}
				logger.error("批量执行步骤将此类异常catch住，不抛出异常，日志打印异常原因，批量程序继续往下执行,{}", e.getMessage());
			}

		}
		// 处理数据修复台账数据
		List<ClsLoanLog> repairLedgerList = item.getRepairLedgerList();
		ledgerBusinessRepair.pushRepairLedger(repairLedgerList);

		return null;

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
			selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());// 订单日切逾期状态(前值)
			selfStageOrder.setPostCutDayExceedStatus(log.getPostCutdayExceedStatus());// 订单日切逾期状态(后值)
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
			selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());// 订单日切逾期状态(前值)
			selfStageOrder.setPostCutDayExceedStatus(log.getPostCutdayExceedStatus());// 订单日切逾期状态(后值)
			break;
		case REPAY_REVERSE:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.REPAY_REVERSE));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原始订单逾期状态（前值）
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());// 订单日切逾期状态(前值)
			selfStageOrder.setPostCutDayExceedStatus(log.getPostCutdayExceedStatus());// 订单日切逾期状态(后值)
			break;
		case INTEREST_AND_LATE_FEE:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.INTEREST_AND_LATE_FEE));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原始订单逾期状态（前值）
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());// 订单日切逾期状态(前值)
			selfStageOrder.setPostCutDayExceedStatus(log.getPostCutdayExceedStatus());// 订单日切逾期状态(后值)
			break;
		case REFUND:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.REFUND));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原订单状态
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原订单逾期状态
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());// 订单日切逾期状态(前值)
			selfStageOrder.setPostCutDayExceedStatus(log.getPostCutdayExceedStatus());// 订单日切逾期状态(后值)
			break;
		case REFUND_AMOUNT:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.REFUND_AMOUNT));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			if (null != log.getPreOverdueStatus()) {
				selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());
			}
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());// 订单日切逾期状态(前值)
			selfStageOrder.setPostCutDayExceedStatus(log.getPostCutdayExceedStatus());// 订单日切逾期状态(后值)
			break;
		case REFUNDED_AMOUNT:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.REFUNDED_AMOUNT));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			if (null != log.getPreOverdueStatus()) {
				selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());
			}
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());// 订单日切逾期状态(前值)
			selfStageOrder.setPostCutDayExceedStatus(log.getPostCutdayExceedStatus());// 订单日切逾期状态(后值)
			break;
		case ORDER_LEND_REVERSE:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.ORDER_LEND_REVERSE));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());// 订单日切逾期状态(前值)
			selfStageOrder.setPostCutDayExceedStatus(log.getPostCutdayExceedStatus());// 订单日切逾期状态(后值)
			break;
		case TAG:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.TAG));// 订单调整类型
			selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));// 原始订单还款状态（前值）
			selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));// 当前订单还款状态
			selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());// 原订单逾期状态
			selfStageOrder.setPostOverdueStatus(log.getPostOverdueStatus());// 当前订单逾期状态
			selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());// 订单日切逾期状态(前值)
			selfStageOrder.setPostCutDayExceedStatus(log.getPostCutdayExceedStatus());// 订单日切逾期状态(后值)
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
		case REPAIR_EXCEED_STATUS:
			selfStageOrder.setAdjustType(String.valueOf(AdjustType.REPAIR_EXCEED_STATUS));// 订单调整类型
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
		// 事件发生时间
		selfStageOrder.setOccurrTime(ObjectUtils.defaultIfNull(log.getTransDate(), log.getCreatedAt()));
		return selfStageOrder;
	}

	private SelfStagePlanData getStagePlan(SelfStagePlanData data, ClsTermLog term, AdjustType adjustType, Map<String, ClsTermExtLog> clsTermExtLogMap) {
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
			data.setCouponAdjustFee(bigD2Int(term.getCoupIntAdjust()));// 优惠券抵用手续费金额
			data.setCouponAdjustWarrantyFee(bigD2Int(term.getCoupGuarFeeAdjust()));// 优惠券抵用担保费金额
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
			data.setPrePrepaymentFee(bigD2Int(term.getPreSchdTotalPreFee()));// 原始分期总提前结清手续费
			data.setPostPrepaymentFee(bigD2Int(term.getPostSchdTotalPreFee()));// 当前分期总提前结清手续费
			data.setAdjustPrepaymentFee(adjustValue(term.getPreSchdTotalPreFee(), term.getPostSchdTotalPreFee()));// 分期总提前结清手续费调整
			data.setPreLeftPrepaymentFee(bigD2Int(term.getPreUnpaidPreFee()));// 原始分期剩余提前结清手续费
			data.setPostLeftPrepaymentFee(bigD2Int(term.getPostUnpaidPreFee()));// 当前分期剩余提前结清手续费
			data.setAdjustLeftPrepaymentFee(adjustValue(term.getPreUnpaidPreFee(), term.getPostUnpaidPreFee()));// 分期剩余提前结清手续费调整
			
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			extraCon = extrPlan(term, adjustType);
			data.setExtraContent(extraCon);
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
			data.setCouponAdjustFee(bigD2Int(term.getCoupIntAdjust()));// 优惠券抵用手续费金额
			data.setCouponAdjustWarrantyFee(bigD2Int(term.getCoupGuarFeeAdjust()));// 优惠券抵用担保费金额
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
			data.setPrePrepaymentFee(bigD2Int(term.getPreSchdTotalPreFee()));// 原始分期总提前结清手续费
			data.setPostPrepaymentFee(bigD2Int(term.getPostSchdTotalPreFee()));// 当前分期总提前结清手续费
			data.setAdjustPrepaymentFee(adjustValue(term.getPreSchdTotalPreFee(), term.getPostSchdTotalPreFee()));// 分期总提前结清手续费调整
			data.setPreLeftPrepaymentFee(bigD2Int(term.getPreUnpaidPreFee()));// 原始分期剩余提前结清手续费
			data.setPostLeftPrepaymentFee(bigD2Int(term.getPostUnpaidPreFee()));// 当前分期剩余提前结清手续费
			data.setAdjustLeftPrepaymentFee(adjustValue(term.getPreUnpaidPreFee(), term.getPostUnpaidPreFee()));// 分期剩余提前结清手续费调整
			// 优惠券抵用手续费金额，取优惠券利息调整值
			data.setCouponAdjustFee(bigD2Int(term.getCoupIntAdjust()));// 优惠券抵用手续费金额
			// 优惠券抵用手续费金额，取优惠券担保费调整值
			data.setCouponAdjustWarrantyFee(bigD2Int(term.getCoupGuarFeeAdjust()));// 优惠券抵用担保费金额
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
			data.setPrePrepaymentFee(bigD2Int(term.getPreSchdTotalPreFee()));// 原始分期总提前结清手续费
			data.setPostPrepaymentFee(bigD2Int(term.getPostSchdTotalPreFee()));// 当前分期总提前结清手续费
			data.setAdjustPrepaymentFee(adjustValue(term.getPreSchdTotalPreFee(), term.getPostSchdTotalPreFee()));// 分期总提前结清手续费调整
			data.setPreLeftPrepaymentFee(bigD2Int(term.getPreUnpaidPreFee()));// 原始分期剩余提前结清手续费
			data.setPostLeftPrepaymentFee(bigD2Int(term.getPostUnpaidPreFee()));// 当前分期剩余提前结清手续费
			data.setAdjustLeftPrepaymentFee(adjustValue(term.getPreUnpaidPreFee(), term.getPostUnpaidPreFee()));// 分期剩余提前结清手续费调整
			
			data.setAdjustCouponFeeReverse(bigD2Int(term.getAdjustCouponFeeReverse()));// 优惠券抵用手续费冲销
			data.setAdjustCouponWarrantyFeeReverse(bigD2Int(term.getAdjustCouponWarrantyFeeReverse()));// 优惠券抵用担保费冲销
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			extraCon = extrPlan(term, adjustType);
			data.setExtraContent(extraCon);
			break;
		case TAG:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.TAG));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			extraCon = extrPlan(term, adjustType);
			data.setExtraContent(extraCon);
			break;
		case INTEREST_AND_LATE_FEE:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.INTEREST_AND_LATE_FEE));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			
			data.setPreCompoundInterest(bigD2Int(term.getPreSchdTotalComp()));// 分期应收复利前值  //2020-07-20新增复利金额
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
			data.setPreLeftLateFee(bigD2Int(term.getPreUnpaidLateFee()));// 当前分期剩余滞纳金
			data.setPostLeftLateFee(bigD2Int(term.getPostUnpaidLateFee()));// 当前分期剩余滞纳金
			data.setAdjustLeftLateFee(adjustValue(term.getPreUnpaidLateFee(), term.getPostUnpaidLateFee()));// 分期剩余滞纳金调整
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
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
			data.setPrePrepaymentFee(bigD2Int(term.getPreSchdTotalPreFee()));// 原始分期总提前结清手续费
			data.setPostPrepaymentFee(bigD2Int(term.getPostSchdTotalPreFee()));// 当前分期总提前结清手续费
			data.setAdjustPrepaymentFee(adjustValue(term.getPreSchdTotalPreFee(), term.getPostSchdTotalPreFee()));// 分期总提前结清手续费调整
			data.setPreLeftPrepaymentFee(bigD2Int(term.getPreUnpaidPreFee()));// 原始分期剩余提前结清手续费
			data.setPostLeftPrepaymentFee(bigD2Int(term.getPostUnpaidPreFee()));// 当前分期剩余提前结清手续费
			data.setAdjustLeftPrepaymentFee(adjustValue(term.getPreUnpaidPreFee(), term.getPostUnpaidPreFee()));// 分期剩余提前结清手续费调整
			
			data.setCouponAdjustFee(bigD2Int(term.getCoupIntAdjust()));// 优惠券抵用手续费金额
			data.setCouponAdjustWarrantyFee(bigD2Int(term.getCoupGuarFeeAdjust()));// 优惠券抵用担保费金额
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			data.setRefundPrincipal(bigD2Int(term.getRefundPrinAdjust()));// 分期退货本金金额
			data.setRefundFee(bigD2Int(term.getRefundIntAdjust()));// 分期退货手续费金额
			data.setRefundWarrantyFee(bigD2Int(term.getRefundGuarFeeAdjust()));// 分期退货担保费金额
			data.setOverPaymentPrincipal(bigD2Int(term.getRefundDepBalAdjust()));// 退货溢缴款
			data.setRefundInterest(bigD2Int(term.getRefundPenAdjust()));// 分期退货罚息金额
			data.setRefundLateFee(bigD2Int(term.getRefundLateFeeAdjust()));// 分期退货滞纳金金额
			extraCon = extrPlan(term, adjustType);
			data.setExtraContent(extraCon);
			break;
		case REFUND_AMOUNT:
		case REFUNDED_AMOUNT:
			data.setExtraContent(new JSONObject());
			break;
		case ORDER_LEND_REVERSE:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.ORDER_LEND_REVERSE));// 调整类型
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
			data.setPrePrepaymentFee(bigD2Int(term.getPreSchdTotalPreFee()));// 原始分期总提前结清手续费
			data.setPostPrepaymentFee(bigD2Int(term.getPostSchdTotalPreFee()));// 当前分期总提前结清手续费
			data.setAdjustPrepaymentFee(adjustValue(term.getPreSchdTotalPreFee(), term.getPostSchdTotalPreFee()));// 分期总提前结清手续费调整
			
			data.setPreLeftPrepaymentFee(bigD2Int(term.getPreUnpaidPreFee()));// 原始分期剩余提前结清手续费
			data.setPostLeftPrepaymentFee(bigD2Int(term.getPostUnpaidPreFee()));// 当前分期剩余提前结清手续费
			data.setAdjustLeftPrepaymentFee(adjustValue(term.getPreUnpaidPreFee(), term.getPostUnpaidPreFee()));// 分期剩余提前结清手续费调整
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态
			data.setPostRepaymentStatus("LEND_FAIL");// 当前分期还款状态
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			// 设置优惠抵用金额
			data.setAdjustCouponFeeReverse(MathUtil.abs(term.getCoupIntAdjust()));
			data.setAdjustCouponWarrantyFeeReverse(MathUtil.abs(term.getCoupGuarFeeAdjust()));

			extraCon = extrPlan(term, adjustType);
			data.setExtraContent(extraCon);
			break;
		case SHIFT_EXCEED_STATUS:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.SHIFT_EXCEED_STATUS));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPrePrincipal(bigD2Int(term.getPreSchdTotalPrin()));// 原分期总本金
			data.setPostPrincipal(bigD2Int(term.getPreSchdTotalPrin()));// 当前分期总本金
			data.setAdjustPrincipal(0);// 分期总本金调整
			data.setPostLeftPrincipal(bigD2Int(term.getPreUnpaidPrin()));// 当前分期剩余本金
			data.setPreLeftPrincipal(bigD2Int(term.getPreUnpaidPrin()));
			data.setAdjustLeftPrincipal(0);// 分期剩余本金调整
			data.setPostFee(bigD2Int(term.getPreSchdTotalInt()));// 当前分期总手续费
			data.setPreFee(bigD2Int(term.getPreSchdTotalInt()));
			data.setAdjustFee(0);// 分期总手续费调整
			data.setPreLeftFee(bigD2Int(term.getPreUnpaidInt()));// 原分期剩余手续费
			data.setPostLeftFee(bigD2Int(term.getPreUnpaidInt()));// 当前分期剩余手续费
			data.setAdjustLeftFee(0);// 分期剩余手续费调整
			data.setPostWarrantyFee(bigD2Int(term.getPreSchdTotalGuarFee()));// 当前分期总担保费
			data.setPreWarrantyFee(bigD2Int(term.getPreSchdTotalGuarFee()));
			data.setAdjustWarrantyFee(0);// 分期总担保费调整
			data.setPreLeftWarrantyFee(bigD2Int(term.getPreUnpaidGuarFee()));// 原始分期剩余担保费
			data.setPostLeftWarrantyFee(bigD2Int(term.getPreUnpaidGuarFee()));// 当前分期剩余担保费
			data.setAdjustLeftWarrantyFee(0);// 分期剩余担保费调整
			data.setPreCompoundInterest(bigD2Int(term.getPreSchdTotalComp()));// 分期应收复利前值
			data.setPostCompoundInterest(bigD2Int(term.getPreSchdTotalComp()));// 分期应收复利后值
			data.setAdjustCompoundInterest(0);// 分期应收复利调整值
			data.setPreLeftCompoundInterest(bigD2Int(term.getPreUnpaidComp()));// 分期剩余未还复利前值
			data.setPostLeftCompoundInterest(bigD2Int(term.getPreUnpaidComp()));// 分期剩余未还复利后值
			data.setAdjustLeftCompoundInterest(0);// 分期剩余未还复利调整值
			data.setPreInterest(bigD2Int(term.getPreSchdTotalPen()));// 原分期总罚息
			data.setPostInterest(bigD2Int(term.getPreSchdTotalPen()));// 当前分期总罚息
			data.setAdjustInterest(0);// 分期总调整
			data.setPreLeftInterest(bigD2Int(term.getPreUnpaidPen()));// 分期剩余罚息
			data.setPostLeftInterest(bigD2Int(term.getPreUnpaidPen()));// 当前分期剩余罚息
			data.setAdjustLeftInterest(0);// 分期剩余罚息调整
			data.setPreLateFee(bigD2Int(term.getPreSchdTotalLateFee()));// 原分期总滞纳金
			data.setPostLateFee(bigD2Int(term.getPreSchdTotalLateFee()));// 当前分期总滞纳金
			data.setAdjustLateFee(0);// 分期总滞纳金调整
			data.setPreLeftLateFee(bigD2Int(term.getPreUnpaidLateFee()));// 原分期剩余滞纳金
			data.setPostLeftLateFee(bigD2Int(term.getPreUnpaidLateFee()));// 当前分期剩余滞纳金
			data.setAdjustLeftLateFee(0);// 分期剩余滞纳金调整
			data.setPrePrepaymentFee(bigD2Int(term.getPreSchdTotalPreFee()));// 原始分期总提前结清手续费
			data.setPostPrepaymentFee(bigD2Int(term.getPreSchdTotalPreFee()));// 当前分期总提前结清手续费
			data.setAdjustPrepaymentFee(0);// 分期总提前结清手续费调整
			data.setPreLeftPrepaymentFee(bigD2Int(term.getPreUnpaidPreFee()));// 原始分期剩余提前结清手续费
			data.setPostLeftPrepaymentFee(bigD2Int(term.getPreUnpaidPreFee()));// 当前分期剩余提前结清手续费
			data.setAdjustLeftPrepaymentFee(0);// 分期剩余提前结清手续费调整
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态---需与台账数据字典转换对应
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态---需与台账数据字典转换对应
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			data.setExtraContent(new JSONObject());
			break;
		case REPAIR_EXCEED_STATUS:
			data.setSelfStagePlanNo(term.getTermId());// 分期号
			data.setStage(term.getTermNo());// 期数
			data.setAdjustType(String.valueOf(AdjustType.REPAIR_EXCEED_STATUS));// 调整类型
			data.setRepaymentDate(term.getPmtDueDate());// 原始还款日期
			data.setPrePrincipal(bigD2Int(term.getPreSchdTotalPrin()));// 原分期总本金
			data.setPostPrincipal(bigD2Int(term.getPreSchdTotalPrin()));// 当前分期总本金
			data.setAdjustPrincipal(0);// 分期总本金调整
			data.setPostLeftPrincipal(bigD2Int(term.getPreUnpaidPrin()));// 当前分期剩余本金
			data.setPreLeftPrincipal(bigD2Int(term.getPreUnpaidPrin()));
			data.setAdjustLeftPrincipal(0);// 分期剩余本金调整
			data.setPostFee(bigD2Int(term.getPreSchdTotalInt()));// 当前分期总手续费
			data.setPreFee(bigD2Int(term.getPreSchdTotalInt()));
			data.setAdjustFee(0);// 分期总手续费调整
			data.setPreLeftFee(bigD2Int(term.getPreUnpaidInt()));// 原分期剩余手续费
			data.setPostLeftFee(bigD2Int(term.getPreUnpaidInt()));// 当前分期剩余手续费
			data.setAdjustLeftFee(0);// 分期剩余手续费调整
			data.setPostWarrantyFee(bigD2Int(term.getPreSchdTotalGuarFee()));// 当前分期总担保费
			data.setPreWarrantyFee(bigD2Int(term.getPreSchdTotalGuarFee()));
			data.setAdjustWarrantyFee(0);// 分期总担保费调整
			data.setPreLeftWarrantyFee(bigD2Int(term.getPreUnpaidGuarFee()));// 原始分期剩余担保费
			data.setPostLeftWarrantyFee(bigD2Int(term.getPreUnpaidGuarFee()));// 当前分期剩余担保费
			data.setAdjustLeftWarrantyFee(0);// 分期剩余担保费调整
			data.setPreCompoundInterest(bigD2Int(term.getPreSchdTotalComp()));// 分期应收复利前值
			data.setPostCompoundInterest(bigD2Int(term.getPreSchdTotalComp()));// 分期应收复利后值
			data.setAdjustCompoundInterest(0);// 分期应收复利调整值
			data.setPreLeftCompoundInterest(bigD2Int(term.getPreUnpaidComp()));// 分期剩余未还复利前值
			data.setPostLeftCompoundInterest(bigD2Int(term.getPreUnpaidComp()));// 分期剩余未还复利后值
			data.setAdjustLeftCompoundInterest(0);// 分期剩余未还复利调整值
			data.setPreInterest(bigD2Int(term.getPreSchdTotalPen()));// 原分期总罚息
			data.setPostInterest(bigD2Int(term.getPreSchdTotalPen()));// 当前分期总罚息
			data.setAdjustInterest(0);// 分期总调整
			data.setPreLeftInterest(bigD2Int(term.getPreUnpaidPen()));// 分期剩余罚息
			data.setPostLeftInterest(bigD2Int(term.getPreUnpaidPen()));// 当前分期剩余罚息
			data.setAdjustLeftInterest(0);// 分期剩余罚息调整
			data.setPreLateFee(bigD2Int(term.getPreSchdTotalLateFee()));// 原分期总滞纳金
			data.setPostLateFee(bigD2Int(term.getPreSchdTotalLateFee()));// 当前分期总滞纳金
			data.setAdjustLateFee(0);// 分期总滞纳金调整
			data.setPreLeftLateFee(bigD2Int(term.getPreUnpaidLateFee()));// 原分期剩余滞纳金
			data.setPostLeftLateFee(bigD2Int(term.getPreUnpaidLateFee()));// 当前分期剩余滞纳金
			data.setAdjustLeftLateFee(0);// 分期剩余滞纳金调整
			data.setPrePrepaymentFee(bigD2Int(term.getPreSchdTotalPreFee()));// 原始分期总提前结清手续费
			data.setPostPrepaymentFee(bigD2Int(term.getPreSchdTotalPreFee()));// 当前分期总提前结清手续费
			data.setAdjustPrepaymentFee(0);// 分期总提前结清手续费调整
			data.setPreLeftPrepaymentFee(bigD2Int(term.getPreUnpaidPreFee()));// 原始分期剩余提前结清手续费
			data.setPostLeftPrepaymentFee(bigD2Int(term.getPreUnpaidPreFee()));// 当前分期剩余提前结清手续费
			data.setAdjustLeftPrepaymentFee(0);// 分期剩余提前结清手续费调整
			data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));// 原始分期还款状态---需与台账数据字典转换对应
			data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));// 当前分期还款状态---需与台账数据字典转换对应
			data.setPreOverdueStatus(term.getPreOverdueStatus());// 原始分期逾期状态
			data.setPostOverdueStatus(term.getPostOverdueStatus());// 当前分期逾期状态
			data.setExtraContent(new JSONObject());
			break;

		}
		// 设置返现金额
		setRebateAmt(data, term);
		// 设置优惠券相关前值后值
		setCoupAmt(data, term);
		// 设置双担保相关前值后值
		setClsTermExtLog(data, term, clsTermExtLogMap);
		// 设置amc相关
		setAmcAmt(data, term);
		return data;
	}

	/**
	 * 设置amc相关前值后值
	 * @param data 台账分期
	 * @param term 分期日志
	 */
	private void setAmcAmt(SelfStagePlanData data, ClsTermLog term) {
		data.setPreAmcFee(bigD2Int(term.getPreSchdTotalAmcFee()));
		data.setAdjustAmcFee(bigD2Int(term.getSchdTotalAmcFeeAdjust()));
		data.setPostAmcFee(bigD2Int(term.getPostSchdTotalAmcFee()));
		data.setPreLeftAmcFee(bigD2Int(term.getPreUnpaidAmcFee()));
		data.setAdjustLeftAmcFee(bigD2Int(term.getUnpaidAmcFeeAdjust()));
		data.setPostLeftAmcFee(bigD2Int(term.getPostUnpaidAmcFee()));
		data.setOriginAmcFee(bigD2Int(term.getPostOrigSchdAmcFee()));
		data.setPreCouponAmcFee(bigD2Int(term.getPreCoupAmcFee()));
		data.setPostCouponAmcFee(bigD2Int(term.getPostCoupAmcFee()));
		data.setCouponAdjustAmcFee(bigD2Int(term.getCoupAmcFeeAdjust()));
		data.setPreRebateAmcFee(term.getPreSchdTotalRebateAmcFee());
		data.setPostRebateAmcFee(term.getPostSchdTotalRebateAmcFee());
		data.setAdjustRebateAmcFee(term.getSchdTotalRebateAmcFeeAdj());
		data.setPreRebatedAmcFee(term.getPreRebatedAmcFee());
		data.setPostRebatedAmcFee(term.getPostRebatedAmcFee());
		data.setAdjustRebatedAmcFee(term.getRebatedAmcFeeAdj());
	}

	/**
	 * 设置双担保相关前值后值
	 *
	 * @param data
	 * @param term
	 */
	private void setClsTermExtLog(SelfStagePlanData data, ClsTermLog term, Map<String, ClsTermExtLog> clsTermExtLogMap) {
		Optional<ClsTermExtLog> termExtLogOptional = MapUtil.getOptional(term.getTermId() + term.getLogUnionId(), clsTermExtLogMap);
		termExtLogOptional.ifPresent(clsTermExtLog -> {
			data.setOrigSchdGuarFeeIn(clsTermExtLog.getOrigSchdGuarFeeIn());
			data.setOrigSchdGuarFeeOut(clsTermExtLog.getOrigSchdGuarFeeOut());
			data.setPreSchdTotalGuarFeeIn(clsTermExtLog.getPreSchdTotalGuarFeeIn());
			data.setPostSchdTotalGuarFeeIn(clsTermExtLog.getPostSchdTotalGuarFeeIn());
			data.setSchdTotalGuarFeeInAdj(MathUtil.subtract(clsTermExtLog.getPostSchdTotalGuarFeeIn(), clsTermExtLog.getPreSchdTotalGuarFeeIn()));
			data.setPreSchdTotalGuarFeeOut(clsTermExtLog.getPreSchdTotalGuarFeeOut());
			data.setPostSchdTotalGuarFeeOut(clsTermExtLog.getPostSchdTotalGuarFeeOut());
			data.setSchdTotalGuarFeeOutAdj(MathUtil.subtract(clsTermExtLog.getPostSchdTotalGuarFeeOut(), clsTermExtLog.getPreSchdTotalGuarFeeOut()));
			data.setPreCoupGuarFeeIn(clsTermExtLog.getPreCoupGuarFeeIn());
			data.setPostCoupGuarFeeIn(clsTermExtLog.getPostCoupGuarFeeIn());
			data.setCoupGuarFeeInAdj(MathUtil.subtract(clsTermExtLog.getPostCoupGuarFeeIn(), clsTermExtLog.getPreCoupGuarFeeIn()));
			data.setPreCoupGuarFeeOut(clsTermExtLog.getPreCoupGuarFeeOut());
			data.setPostCoupGuarFeeOut(clsTermExtLog.getPostCoupGuarFeeOut());
			data.setCoupGuarFeeOutAdj(MathUtil.subtract(clsTermExtLog.getPostCoupGuarFeeOut(), clsTermExtLog.getPreCoupGuarFeeOut()));
			data.setPreUnpaidGuarFeeIn(clsTermExtLog.getPreUnpaidGuarFeeIn());
			data.setPostUnpaidGuarFeeIn(clsTermExtLog.getPostUnpaidGuarFeeIn());
			data.setUnpaidGuarFeeInAdj(MathUtil.subtract(clsTermExtLog.getPostUnpaidGuarFeeIn(), clsTermExtLog.getPreUnpaidGuarFeeIn()));
			data.setPreUnpaidGuarFeeOut(clsTermExtLog.getPreUnpaidGuarFeeOut());
			data.setPostUnpaidGuarFeeOut(clsTermExtLog.getPostUnpaidGuarFeeOut());
			data.setUnpaidGuarFeeOutAdj(MathUtil.subtract(clsTermExtLog.getPostUnpaidGuarFeeOut(), clsTermExtLog.getPreUnpaidGuarFeeOut()));
		});
	}

	/**
	 * 设置优惠券相关前值后值
	 * @param data
	 * @param term
	 */
	private void setCoupAmt(SelfStagePlanData data, ClsTermLog term) {
		data.setPreCouponPrincipal(MathUtil.intValue(term.getPreCoupPrin()));
		data.setPostCouponPrincipal(MathUtil.intValue(term.getPostCoupPrin()));
		data.setPreCouponFee(MathUtil.intValue(term.getPreCoupInt()));
		data.setPostCouponFee(MathUtil.intValue(term.getPostCoupInt()));
		data.setPreCouponWarrantyFee(MathUtil.intValue(term.getPreCoupGuarFee()));
		data.setPostCouponWarrantyFee(MathUtil.intValue(term.getPostCoupGuarFee()));
		data.setPreCouponInterest(MathUtil.intValue(term.getPreCoupPen()));
		data.setPostCouponInterest(MathUtil.intValue(term.getPostCoupPen()));
		data.setPreCouponCompoundInterest(MathUtil.intValue(term.getPreCoupComp()));
		data.setPostCouponCompoundInterest(MathUtil.intValue(term.getPostCoupComp()));
		data.setPreCouponLateFee(MathUtil.intValue(term.getPreCoupLateFee()));
		data.setPostCouponLateFee(MathUtil.intValue(term.getPostCoupLateFee()));
		data.setPreCouponPrepaymentFee(MathUtil.intValue(term.getPreCoupPreFee()));
		data.setPostCouponPrepaymentFee(MathUtil.intValue(term.getPostCoupPreFee()));
		data.setCouponAdjustPrincipal(MathUtil.intValue(term.getCoupPrinAdjust()));
		data.setCouponAdjustFee(MathUtil.intValue(term.getCoupIntAdjust()));
		data.setCouponAdjustWarrantyFee(MathUtil.intValue(term.getCoupGuarFeeAdjust()));
		data.setCouponAdjustInterest(MathUtil.intValue(term.getCoupPenAdjust()));
		data.setCouponAdjustCompoundInterest(MathUtil.intValue(term.getCoupCompAdjust()));
		data.setCouponAdjustLateFee(MathUtil.intValue(term.getCoupLateFeeAdjust()));
		data.setCouponAdjustPrepaymentFee(MathUtil.intValue(term.getCoupPreFeeAdjust()));
	}

	/**
	 * 设置返现金额
	 * @param data
	 * @param term
	 */
	private void setRebateAmt(SelfStagePlanData data, ClsTermLog term) {
		data.setPreRebateAmt(term.getPreSchdTotalRebateAmt());
		data.setPostRebateAmt(term.getPostSchdTotalRebateAmt());
		data.setAdjustRebateAmt(term.getSchdTotalRebateAmtAdj());
		data.setPreRebatedAmt(term.getPreRebatedAmt());
		data.setPostRebatedAmt(term.getPostRebatedAmt());
		data.setAdjustRebatedAmt(term.getRebatedAmtAdj());

		data.setPreRebatePrincipal(term.getPreSchdTotalRebatePrin());
		data.setPostRebatePrincipal(term.getPostSchdTotalRebatePrin());
		data.setAdjustRebatePrincipal(term.getSchdTotalRebatePrinAdj());
		data.setPreRebatedPrincipal(term.getPreRebatedPrin());
		data.setPostRebatedPrincipal(term.getPostRebatedPrin());
		data.setAdjustRebatedPrincipal(term.getRebatedPrinAdj());

		data.setPreRebateInterest(term.getPreSchdTotalRebateInt());
		data.setPostRebateInterest(term.getPostSchdTotalRebateInt());
		data.setAdjustRebateInterest(term.getSchdTotalRebateIntAdj());
		data.setPreRebatedInterest(term.getPreRebatedInt());
		data.setPostRebatedInterest(term.getPostRebatedInt());
		data.setAdjustRebatedInterest(term.getRebatedIntAdj());

		data.setPreRebateWarrantyFee(term.getPreSchdTotalRebateGuarFee());
		data.setPostRebateWarrantyFee(term.getPostSchdTotalRebateGuarFee());
		data.setAdjustRebateWarrantyFee(term.getSchdTotalRebateGuarFeeAdj());
		data.setPreRebatedWarrantyFee(term.getPreRebatedGuarFee());
		data.setPostRebatedWarrantyFee(term.getPostRebatedGuarFee());
		data.setAdjustRebatedWarrantyFee(term.getRebatedGuarFeeAdj());

		data.setPreRebatePreFee(term.getPreSchdTotalRebatePreFee());
		data.setPostRebatePreFee(term.getPostSchdTotalRebatePreFee());
		data.setAdjustRebatePreFee(term.getSchdTotalRebatePreFeeAdj());
		data.setPreRebatedPreFee(term.getPreRebatedPreFee());
		data.setPostRebatedPreFee(term.getPostRebatedPreFee());
		data.setAdjustRebatedPreFee(term.getRebatedPreFeeAdj());
	}

	// 分期数据请求报文
	public SelfStageOrder stagePlan(SelfStageOrder selfStageOrder, ClsLoanLog log, AdjustType adjustType) {
		List<SelfStagePlanData> stagePlans = new ArrayList<>();
		List<ClsTermLog> list = new JPAQuery<ClsTermLog>(em).select(qClsTermLog).from(qClsTermLog)
				.where(qClsTermLog.logUnionId.eq(log.getLogUnionId())).fetch();
		List<ClsTermExtLog> clsTermExtLogs = new JPAQuery<ClsTermExtLog>(em).select(qClsTermExtLog).from(qClsTermExtLog)
				.where(qClsTermExtLog.logUnionId.eq(log.getLogUnionId())).fetch();
		Map<String, ClsTermExtLog> clsTermExtLogMap = null;
		if (CollectionUtils.isNotEmpty(clsTermExtLogs)) {
			clsTermExtLogMap = clsTermExtLogs.stream().collect(Collectors.toMap(clsTermExtLog -> clsTermExtLog.getTermId() + clsTermExtLog.getLogUnionId(), clsTermExtLog -> clsTermExtLog));
		}
		for (ClsTermLog term : list) {
			SelfStagePlanData data = new SelfStagePlanData();
			getStagePlan(data, term, adjustType, clsTermExtLogMap);
			// TODO 分期拓展信息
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
			cont.setAdjustId(term.getAdjustId());
			cont.setAmount(term.getTermRepayAmt() == null ? null : term.getTermRepayAmt().toString());
			break;
		case TAG:
			cont.setAdjustId(term.getAdjustId());
			cont.setTagType(term.getTagType());
			cont.setTagTime(term.getTagTime());
			if (null != term.getTagContent()) {
				cont.setTagContent(JSONObject.parseObject(term.getTagContent()));
			} else {
				cont.setTagContent(new JSONObject());
			}
			break;
		case REPAY_REVERSE:
		case ADJUST:
		case ORDER_LEND_REVERSE:
		case REFUND:
			cont.setAdjustId(term.getAdjustId());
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
		if(Indicator.Y.name().equals(log.getIsJointLoan())){
			extraContent.setLoanType(LoanTypeEnum.JOINT_LOAN_MAIN);
		}else {
			extraContent.setLoanType(LoanTypeEnum.NORMAL);
		}
		// 将优惠券id传给台账系统
		String coupInfo = log.getCoupInfo();
		JSONObject copuJson = new JSONObject();
		if (KC.string.isNotBlank(coupInfo)) {
			copuJson = JSONObject.parseObject(coupInfo);
		}
		//JSONObject logExtJson = new JSONObject();
		LoanLogExtInfo logExtJson = new LoanLogExtInfo();
		if (KC.string.isNotBlank(log.getExtInfo())){
			logExtJson = KC.json.reSerializerNoType(log.getExtInfo(), LoanLogExtInfo.class);
		}
		switch (adjustType) {
		case CREATION:
			extraContent.setAssetId(log.getAssetId());// 资金包（创建事件必传）
			extraContent.setLendFundCode(log.getLendFundId());
			extraContent.setOrderCreateTime(log.getOrderCreateTime());// 订单创建时间
			extraContent.setFirstInterestDate(log.getLendingDate());// 首息日
			extraContent.setOverdueStage("M0");// 截止当前逾期阶段
			extraContent.setCoupon(copuJson);
			extraContent.setTransSerial(log.getAdjustId());
			if(logExtJson.getInstantDiscountUse() != null){
				extraContent.setInstantDiscountUse(logExtJson.getInstantDiscountUse());
			}
			extraContent.setCollaborativeEntity(logExtJson.getCollaborativeEntity());
			extraContent.setReverseGuaranteeEntity(logExtJson.getReverseGuaranteeEntity());
			extraContent.setUnionMasterReverseGuaranteeEntity(logExtJson.getUnionMasterReverseGuaranteeEntity());
			extraContent.setUnionUnionReverseGuaranteeEntity(logExtJson.getUnionUnionReverseGuaranteeEntity());
			break;
		case REFUND_AMOUNT:
			extraContent.setRefundAmount(log.getRefundedAmount());
			extraContent.setRefundType(log.getRefundType());
			extraContent.setRebateDetails(log.getRebateDetails());
			extraContent.setRefundSerial(log.getAdjustId());
			extraContent.setAdjustId(log.getAdjustId());
			break;
		case REFUNDED_AMOUNT:
			extraContent.setRefundedAmount(log.getRefundedAmount());
			extraContent.setRefundChannel(log.getRefundChannel());// 退款成功渠道
			extraContent.setRefundType(log.getRefundType());
			extraContent.setRebateDetails(log.getRebateDetails());
			extraContent.setRefundSerial(log.getAdjustId());
			extraContent.setAdjustId(log.getAdjustId());
			break;
		case REPAY:
			extraContent.setChannel(log.getChannel());
			extraContent.setRepayAmount(log.getRepayAmount());
			extraContent.setIncomeSerial(log.getInComeserial());
			extraContent.setWorkOrderType(log.getWorkOrderType());
			extraContent.setCoupon(copuJson);
			extraContent.setAdjustId(log.getAdjustId());
			if (logExtJson != null && logExtJson.getFinalOrderRepaymentStatus() != null) {
				extraContent.setFinalOrderRepaymentStatus(this.getRepayStatus(logExtJson.getFinalOrderRepaymentStatus(), null));
			}
			break;
		case REPAY_REVERSE:
			extraContent.setChannel(log.getChannel());
			extraContent.setRepayAmount(log.getRepayAmount());
			extraContent.setIncomeSerial(log.getInComeserial());
			extraContent.setWorkOrderType(log.getWorkOrderType());
			extraContent.setAdjustId(log.getAdjustId());
			extraContent.setCoupon(copuJson);
			break;
		case ORDER_LEND_REVERSE:
			extraContent.setCoupon(copuJson);
			extraContent.setAdjustId(log.getAdjustId());
			break;
		case REFUND:
			extraContent.setTransSerial(log.getAdjustId());
			if(logExtJson.getMarketingRefundAmt() != null){
				extraContent.setInstantDiscountReverse(logExtJson.getMarketingRefundAmt());
			}
			if(StringUtils.isNotBlank(logExtJson.getRefundType())){
				ExtraRefundContent refundContent = new ExtraRefundContent();
				refundContent.setRefundType(logExtJson.getRefundType());
				extraContent.setRefund(refundContent);
			}
			break;
		case TAG:
		case ADJUST:
			extraContent.setAdjustId(log.getAdjustId());
			break;
		}
		Optional.ofNullable(logExtJson.isUseDoubleGuarantee()).ifPresent(extraContent::setUseDoubleGuarantee);
		// amc字段
		extraContent.setAmcFlag(log.getWhetherAmc());
		extraContent.setAmcCompany(log.getAmcCompany());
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
		case ORDER_LEND_REVERSE:
		case TAG:
		case ADJUST:
		case SHIFT_EXCEED_STATUS:
		case INTEREST_AND_LATE_FEE:
			// 请求参数全传
			selfStageOrder = order(selfStageOrders, log, adjustType, selfStageOrder);
			selfStageOrder = stagePlan(selfStageOrder, log, adjustType);
			selfStageOrder = extr(selfStageOrder, log, adjustType);
			selfStageOrders.add(selfStageOrder);
			break;
		case EXTEND_STAGE:
		case REPAIR_EXCEED_STATUS:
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
		// // 请求参数只传订单信息
		// selfStageOrder.setStagePlans(plans);
		// selfStageOrder = order(selfStageOrders, log, adjustType,
		// selfStageOrder);
		// selfStageOrder.setExtraContent(new JSONObject());
		// selfStageOrders.add(selfStageOrder);
		// break;
		default:
			// 订单调整类型不匹配
		}
		return selfStageOrders;
	}

	/**
	 * BigDecimal转Integer
	 * 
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
