package cn.sunline.cls.base.service.tfb.ppsyn;

import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.sunline.cls.base.facility.constants.FlowNodeConstants;
import cn.sunline.cls.base.facility.util.FundProxyUtils;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.comm.respcode.WithdrawRespCode;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 支付结果同步 幂等
 * @author liruilin
 *
 */
public class TFBPPSynIdeFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private LoadService loadService;
	@Autowired
	private FundProxyUtils fundProxyUtils;

	@Override
	@FlowNode(nodeId = FlowNodeConstants.CREATE_CLS_ORDER,contextSourceType= ContextSourceType.MANUAL_SET)
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		PushReq req = context.getReqInfo();

		// ~ 手动设置日志参数 动态流程
		FlowTraceContextThreadLocal.addNo(req.getExBizOrderId());
		Map<String, String> bizData = Maps.newHashMap();
		bizData.put("respCode",req.getRespCode());
		FlowTraceContextThreadLocal.addBizData(bizData);


		PushResp resp = context.getRespInfo();
		resp.setBillNo(req.getBillNo());
		resp.setContrNo(req.getContrNo());
		resp.setTransAmt(req.getTransAmt());
		resp.setSuccessInd(SuccessType.Y);

		ClsOrder order = loadService.loadOrder(context, req.getOrderId(), false);
		if (order == null) {
			order = loadService.findOrder(context, req.getExBizOrderId());
		}
		if(order == null){
			if (StringUtils.isNotBlank(req.getRespCode()) && RespCode.isFailure(req.getRespCode())) {
				logger.warn("流水号{}:放款未成功,忽略处理", req.getOrderId());
				resp.setRespCode(RespCode.S_000.name());
				resp.setRespDesc(RespCode.S_000.getDesc()+ "[放款未成功,忽略处理]");
				context.setRespInfo(resp);
				return ExecuteStatus.STOP;
			}
			logger.error("支付结果同步，找不到支付订单，订单编号[{}],外部订单编号{}", req.getOrderId(),req.getExBizOrderId());
			RespCode.E_001.exception("找不到指定编号的支付订单");
		} else if(order.getOrderStatus() != OrderStatus.J) {
			logger.warn("支付结果同步幂等，订单[{}]状态为[{}]，不执行支付结果同步 ", order.getOrderId(), order.getOrderStatus());
			resp.setRespCode(RespCode.S_000.name());
			resp.setRespDesc(RespCode.S_000.getDesc()+ "[幂等交易]");
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}

		// 还款计划校验
		this.checkScheduleReq(req);

		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 还款计划校验
	 *
	 * @param req
	 */
	private void checkScheduleReq(PushReq req) {
		if (!RespCode.S_000.name().equals(req.getRespCode())) {
			return;
		}
		List<ScheduleReq> scheduleList = req.getScheduleList();
		// 还款计划非空校验
		if (CollectionUtils.isEmpty(scheduleList)) {
			WithdrawRespCode.PPSY_001.processException();
		}
		// 是否支持子成分校验
		String bank = req.getBank();
		String assetId = req.getAssetId();
		Map<String, LendRule> fundsLendRule = fundProxyUtils.getFundsLendRule();
		String key = Joiner.on("-").join(bank, assetId);
		Optional<LendRule> lendRuleOptional = MapUtil.getOptional(key, fundsLendRule);
		lendRuleOptional.ifPresent(lendRule -> {
			Boolean useDoubleGuarantee = lendRule.getUseDoubleGuarantee();
			logger.info("req {} bank {} assetId {} useDoubleGuarantee config is {}", req.getExBizOrderId(), bank, assetId, useDoubleGuarantee);
			if (Boolean.TRUE.equals(useDoubleGuarantee)) {
				// 资方支持双保费,但是算费没有拆分子成分
				boolean checkSubGuaranteeFee = scheduleList.stream()
						.anyMatch(scheduleReq -> MathUtil.anyLessThanZero(scheduleReq.getOrigSchdGuarFeeIn(), scheduleReq.getOrigSchdGuarFeeOut(),
								scheduleReq.getSchdGuaranteeFeeIn(), scheduleReq.getSchdGuaranteeFeeOut(),
								scheduleReq.getSchdTotalGuarFeeIn(), scheduleReq.getSchdTotalGuarFeeOut()));
				if (checkSubGuaranteeFee) {
					WithdrawRespCode.PPSY_002.processException();
				}
				// 担保费子成分和总成分金额校验
				boolean checkSubGuaranteeFeeAmt = scheduleList.stream().anyMatch(this::checkSubGuaranteeFeeAmt);
				if (checkSubGuaranteeFeeAmt) {
					WithdrawRespCode.PPSY_003.processException();
				}
			}
		});
		// 校验amc
		this.checkAmcFeeAmt(req, scheduleList);
	}

	/**
	 * 校验amc金额
	 * 1.订单不支持amc但存在amc成分
	 * 2.amc成分金额不正确
	 * @param req 请求
	 * @param scheduleList 还款计划
	 */
	private void checkAmcFeeAmt(PushReq req, List<ScheduleReq> scheduleList) {
		final Indicator whetherAmc = req.getWhetherAmc();
		final BigDecimal termOrigSchdAmcFee = scheduleList.stream().map(ScheduleReq::getOrigSchdAmcFee).reduce(MathUtil::add).orElse(BigDecimal.ZERO);
		if (!Indicator.Y.equals(whetherAmc) && MathUtil.greaterThanZero(termOrigSchdAmcFee)) {
			WithdrawRespCode.PPSY_004.processException();
		}

		if (Indicator.Y.equals(whetherAmc)) {
			final BigDecimal termSchdAmcFee = scheduleList.stream().map(ScheduleReq::getSchdAmcFee).reduce(MathUtil::add).orElse(BigDecimal.ZERO);
			final BigDecimal termPaidAmcFee = scheduleList.stream().map(ScheduleReq::getPaidAmcFee).reduce(MathUtil::add).orElse(BigDecimal.ZERO);
			final BigDecimal termUnpaidAmcFee = scheduleList.stream().map(ScheduleReq::getUnpaidAmcFee).reduce(MathUtil::add).orElse(BigDecimal.ZERO);
			final BigDecimal termAdjAmcFee = scheduleList.stream().map(ScheduleReq::getAdjAmcFee).reduce(MathUtil::add).orElse(BigDecimal.ZERO);
			final BigDecimal termCoupAmcFee = scheduleList.stream().map(ScheduleReq::getCoupAmcFee).reduce(MathUtil::add).orElse(BigDecimal.ZERO);
			// 原始 = 应还 + 优惠 - 调整
			if (!MathUtil.subtract(MathUtil.add(termSchdAmcFee, termCoupAmcFee), termAdjAmcFee).equals(termOrigSchdAmcFee)) {
				WithdrawRespCode.PPSY_005.processException();
			}
			// 应还 = 已还 + 未还
			if (!MathUtil.add(termPaidAmcFee, termUnpaidAmcFee).equals(termSchdAmcFee)) {
				WithdrawRespCode.PPSY_005.processException();
			}
		}
	}

	/**
	 * 校验保费子成分之和是否等于总成分
	 *
	 * @param scheduleReq
	 * @return
	 */
	private boolean checkSubGuaranteeFeeAmt(ScheduleReq scheduleReq) {
		return MathUtil.val(scheduleReq.getOrigSchdGuarFee()).compareTo(BigDecimal.valueOf(MathUtil.add(scheduleReq.getOrigSchdGuarFeeIn(), scheduleReq.getOrigSchdGuarFeeOut()))) != 0
				|| MathUtil.val(scheduleReq.getSchdGuaranteeFee()).compareTo(BigDecimal.valueOf(MathUtil.add(scheduleReq.getSchdGuaranteeFeeIn(), scheduleReq.getSchdGuaranteeFeeOut()))) != 0
				|| MathUtil.val(scheduleReq.getSchdTotalGuarFee()).compareTo(BigDecimal.valueOf(MathUtil.add(scheduleReq.getSchdTotalGuarFeeIn(), scheduleReq.getSchdTotalGuarFeeOut()))) != 0
				|| MathUtil.val(scheduleReq.getCoupGuarFee()).compareTo(BigDecimal.valueOf(MathUtil.add(scheduleReq.getCoupGuarFeeIn(), scheduleReq.getCoupGuarFeeOut()))) != 0
				|| MathUtil.val(scheduleReq.getAdjGuarFee()).compareTo(BigDecimal.valueOf(MathUtil.add(scheduleReq.getAdjGuarFeeIn(), scheduleReq.getAdjGuarFeeOut()))) != 0
				|| MathUtil.val(scheduleReq.getPaidGuaranteeFee()).compareTo(BigDecimal.valueOf(MathUtil.add(scheduleReq.getPaidGuaranteeFeeIn(), scheduleReq.getPaidGuaranteeFeeOut()))) != 0
				|| MathUtil.val(scheduleReq.getUnpaidGuarFee()).compareTo(BigDecimal.valueOf(MathUtil.add(scheduleReq.getUnpaidGuarFeeIn(), scheduleReq.getUnpaidGuarFeeOut()))) != 0;
	}
}
