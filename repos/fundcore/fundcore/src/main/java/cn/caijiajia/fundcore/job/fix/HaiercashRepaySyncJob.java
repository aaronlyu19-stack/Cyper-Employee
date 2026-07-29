package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * stageOrderNo,stageNo,repayTime
 */
@Slf4j
@JobInfo(jobName = "HaiercashRepaySyncJob")
public class HaiercashRepaySyncJob extends FundcoreJobExecutor {

	@Autowired
	private RepayConfigs repayConfigs;

	@Autowired
	private BizFlowFactory bizFlowFactory;

	@Autowired
	private StagePlanService stagePlanService;

	@Autowired
	private StageOrderService stageOrderService;

	@Autowired
	private LoanIncomeInfoService loanIncomeInfoService;

	@Autowired
	protected TransLogService transLogService;
	
	@Autowired
	protected RepayDetailLogService repayDetailLogService;

	@Override
	protected void executeInternal(String externalData) {
		if (Objects.nonNull(externalData)) {
			List<String> stringList = Splitter.on(",").splitToList(externalData);
			for (String stageNo : stringList) {
				StagePlan stagePlan = stagePlanService.selectByPrimaryKey(Integer.parseInt(stageNo));
				createBizFlow(stagePlan);
			}
		} else {
			List<StagePlan> stagePlans = stagePlanService.getStagePlanByStatusAndIsMargin(
					StagePlanStatusEnum.PAY_OFF.name(), StagePlanStatusEnum.PAY_OFF.name(), true);
			for (StagePlan stagePlan : stagePlans) {
				// 过滤已经推送成功的订单号分期
				List<TransLog> transLogs = transLogService
						.ifExistsRepayTransLogsSyncSuccess(stagePlan.getStageOrderNo(), stagePlan.getStageNo());
				if (CollectionUtils.isEmpty(transLogs)) {
					createBizFlow(stagePlan);
				}
			}
		}
	}

	private void createBizFlow(StagePlan stagePlan) {
		StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
		String bsKey = repayConfigs.getRepayBizkey().get(order.getFund());
		List<LoanIncomeInfoLog> loanIncomeInfoLogs = loanIncomeInfoService
				.queryIncomeInfoByOrderNoAndStageNo(stagePlan.getStageOrderNo(), stagePlan.getStageNo());
		Integer amount = loanIncomeInfoLogs.stream().mapToInt(LoanIncomeInfoLog::getAmount).sum();
		JSONObject dataJson = new JSONObject();
		dataJson.put(DecisionInputConstant.FACT_REPAY_CHECK, TransType.DEBT_REPAY.toString());
		String bizSerial = UUID.randomUUID().toString();
		List<RepayReq.StagePlanBo> stagePlanList = new ArrayList<>();
		RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder().stageOrderNo(stagePlan.getStageOrderNo())
				.totalStage(stagePlan.getTotalStage()).stage(stagePlan.getStageNo()).build();
		stagePlanList.add(stagePlanBo);
		List<Integer> integerList = new ArrayList<>();
		integerList.add(stagePlan.getStageNo());
		// 还款上下文
		RepayTransBo bo = RepayTransBo.builder().bizSerial(bizSerial).bank(order.getFund())
				.bizSupport(BizSupportEnum.REPAY).assetId(order.getAssetId())
				.repayReq(RepayReq.builder().orderNo(order.getStageOrderNo()).uid(order.getUid()).bizSerial(bizSerial)
						.repayTotal(amount).stagePlans(stagePlanList).cardNo(order.getLendCardNo()).build())
				.dataJson(dataJson).stageNoList(integerList).loanNo(order.getLoanReceiptNo()).uid(order.getUid())
				.orderNo(order.getStageOrderNo()).settle(StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus()))
				.amount(amount).build();

		TransLog repayLog = new TransLog();
		repayLog.setTransSerial(bizSerial);
		repayLog.setBizSerial(bizSerial);
		repayLog.setUid(order.getUid());
		repayLog.setStageOrderNo(order.getStageOrderNo());
		repayLog.setBeginStage(Collections.min(integerList));
		repayLog.setEndStage(Collections.max(integerList));
		repayLog.setTransType(TransType.DEBT_REPAY.toString());
		repayLog.setSubTransType(TransType.DEBT_REPAY.toString());
		repayLog.setResult(TransResultStatus.UNKNOWN.toString());
		repayLog.setBank(order.getFund());
		repayLog.setAssetId(order.getAssetId());
		repayLog.setDeductChannel(loanIncomeInfoLogs.get(0).getDeductChannel());
		transLogService.insertSelective(repayLog);
		bizFlowFactory.createBizFlow(bsKey, bizSerial, Maps.newHashMap(), bo);
	}

	/**
	 * 设置动态数据源
	 *
	 * @param externalData
	 */
	@Override
	protected String analysisDbKey(String externalData) {
		DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HAIERCASH.name());
		return externalData;
	}
}
