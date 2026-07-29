package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizService;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * @author caochen
 */
@Service(BizFlowConstants.H_FRONT_ASSEMBLY)
public class FundAssemblyService extends AbstractLendRouteBizService {
	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_FRONT_ASSEMBLY.getBeanCode() + "-" + BizFlowNodeEnum.H_FRONT_ASSEMBLY.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		LendRouteV2Resp resp = new LendRouteV2Resp();
		context.setLendRouteResp(resp);
		setBank(context);
		setRepayTypeWithOutCustomerConfig(context);
		return createSuccessProcessResult();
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
