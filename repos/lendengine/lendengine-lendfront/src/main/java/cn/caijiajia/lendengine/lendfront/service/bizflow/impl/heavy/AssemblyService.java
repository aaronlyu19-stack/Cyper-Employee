package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 装备数据
 * 组装返回数据
 */
@Service(BizFlowConstants.H_ASSEMBLY)
@Slf4j
public class AssemblyService extends AbstractLendRouteBizService {

	@Autowired
	LFConfigs configs;

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_ASSEMBLY.getBeanCode() + "-" + BizFlowNodeEnum.H_ASSEMBLY.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		assemblyResponseData(processContext, context);
		return createSuccessProcessResult();
	}

	/**
	 * 装配流程
	 *
	 * @param context
	 */
	public void assemblyResponseData(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		LendRouteV2Resp resp = new LendRouteV2Resp();
		context.setLendRouteResp(resp);
		setBank(context);
		setRepayTypeWithCustomerConfig(context);

	}


	/**
	 * 以后兼容资金方案的降级逻辑
	 *
	 * @param context
	 */
	private void setRepayTypeV4(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		if (MapUtils.isNotEmpty(configs.getDowngradeMap()) && Boolean.TRUE.equals(configs.getDowngradeMap().get(BizFlowConstants.USE_SAFE_PROCESS_FLAG_KEY))) {
			if (context.getFundInfo().isOnlyUseFundFlag()) {
				setRepayTypeWithOutCustomerConfig(context);
				return;
			}
		}

	}

	/**
	 * v3版本
	 *
	 * @param context
	 */
	private void setRepayTypeWithCustomerConfig(LendRouteContext context) {
		List<RepayTypeBo> fundRepayTypeBos = context.getFundInfo().getAssetRepayTypes();
		List<RepayTypeBo> customerRepayBos = context.getCustomerStrategy().getProcessRepayTypes();
		LinkedHashMap<String, RepayTypeBo> customerRepayMap = new LinkedHashMap<>();
		LinkedHashMap<String, RepayTypeBo> fundRepayMap = new LinkedHashMap<>();
		LinkedHashSet<String> customerRepayCodeSet = new LinkedHashSet<>();
		LinkedHashSet<String> fundRepayCodeSet = new LinkedHashSet<>();
		buildRepayForAssembly(fundRepayTypeBos, customerRepayBos, customerRepayMap, fundRepayMap, customerRepayCodeSet, fundRepayCodeSet);

		customerRepayCodeSet.retainAll(fundRepayCodeSet);
		if (CollectionUtils.isEmpty(customerRepayCodeSet)) {
			throwErrorException(context, ErrorRspCode.NO_RETAIN_REPAY_ERROR);
		}
		//todo repay
		List<RepayTypeBo> repayTypeBos = Lists.newArrayList();

		for (String repayTypeCode : customerRepayCodeSet) {
			RepayTypeBo customerRepayBo = customerRepayMap.get(repayTypeCode);
			RepayTypeBo fundRepayBo = fundRepayMap.get(repayTypeCode);
			List<StageBoV2> customerStageList = customerRepayBo.getStageBoV2List();
			List<StageBoV2> fundStageList = fundRepayBo.getStageBoV2List();
			if (CollectionUtils.isEmpty(customerStageList) || CollectionUtils.isEmpty(fundStageList)) {
				continue;
			}

			LinkedHashMap<Integer, StageBoV2> customerStageMap = new LinkedHashMap<>();
			LinkedHashMap<Integer, StageBoV2> fundStageMap = new LinkedHashMap<>();
			LinkedHashSet<Integer> customerStageCodeSet = new LinkedHashSet<>();
			LinkedHashSet<Integer> fundStageCodeSet = new LinkedHashSet<>();
			//保证原始顺序 营销
			customerStageList.forEach(stageBoV2 -> {
				putStage(context, stageBoV2, customerStageMap, customerStageCodeSet);
			});

			fundStageList.forEach(stageBoV2 -> {
				putStage(context, stageBoV2, fundStageMap, fundStageCodeSet);
			});
			customerStageCodeSet.retainAll(fundStageCodeSet);
			if (CollectionUtils.isEmpty(customerStageCodeSet)) {
				continue;
			}

			customerRepayBo.getStageBoV2List().clear();
			customerStageCodeSet.forEach(stageCode -> {
				StageBoV2 customerStageBo = customerStageMap.get(stageCode);
				StageBoV2 fundStageBo = fundStageMap.get(stageCode);
				Integer min = Math.max(customerStageBo.getMin(), fundStageBo.getMin());
				Integer max = Math.min(customerStageBo.getMax(), fundStageBo.getMax());
				if (max>=min) {
					customerStageBo.setMin(min);
					customerStageBo.setMax(max);
					customerRepayBo.getStageBoV2List().add(customerStageBo);
				}

			});
			repayTypeBos.add(customerRepayBo);
		}

		if (CollectionUtils.isEmpty(repayTypeBos)) {
			throwErrorException(context, ErrorRspCode.NO_RETAIN_REPAY_ERROR);
		}


		setCoreReturnByRepay(context, repayTypeBos);

	}

	private void buildRepayForAssembly(List<RepayTypeBo> fundRepayTypeBos, List<RepayTypeBo> customerRepayBos, LinkedHashMap<String, RepayTypeBo> customerRepayMap, LinkedHashMap<String, RepayTypeBo> fundRepayMap, LinkedHashSet<String> customerRepayCodeSet, LinkedHashSet<String> fundRepayCodeSet) {
		//保证原始顺序 营销
		customerRepayBos.forEach(repayTypeBo -> {
			customerRepayCodeSet.add(repayTypeBo.getRepayTypCode());
			putRepayType(repayTypeBo, customerRepayMap);
		});

		fundRepayTypeBos.forEach(repayTypeBo -> {
			fundRepayCodeSet.add(repayTypeBo.getRepayTypCode());
			putRepayType(repayTypeBo, fundRepayMap);
		});
	}

	/**
	 * v3版本
	 *
	 * @param context
	 */
	private void setRepayTypeWithOutCustomerConfig(LendRouteContext context) {
		List<RepayTypeBo> fundRepayTypeBos = context.getFundInfo().getAssetRepayTypes();
		LinkedHashMap<String, RepayTypeBo> fundRepayMap = new LinkedHashMap<>();
		LinkedHashSet<String> fundRepayCodeSet = new LinkedHashSet<>();

		fundRepayTypeBos.forEach(repayTypeBo -> {
			fundRepayCodeSet.add(repayTypeBo.getRepayTypCode());
			putRepayType(repayTypeBo, fundRepayMap);
		});
		List<RepayTypeBo> repayTypeBos = Lists.newArrayList();
		for (String repayTypeCode : fundRepayCodeSet) {
			RepayTypeBo fundRepayBo = fundRepayMap.get(repayTypeCode);
			List<StageBoV2> fundStageList = fundRepayBo.getStageBoV2List();
			if (CollectionUtils.isEmpty(fundStageList)) {
				continue;
			}
			LinkedHashMap<Integer, StageBoV2> fundStageMap = new LinkedHashMap<>();
			LinkedHashSet<Integer> fundStageCodeSet = new LinkedHashSet<>();

			fundStageList.forEach(stageBoV2 -> {
				putStage(context, stageBoV2, fundStageMap, fundStageCodeSet);
			});
			repayTypeBos.add(fundRepayBo);
		}

		if (CollectionUtils.isEmpty(repayTypeBos)) {
			throwErrorException(context, ErrorRspCode.NO_RETAIN_REPAY_ERROR);
		}
		setCoreReturnByRepay(context, repayTypeBos);
	}





}
