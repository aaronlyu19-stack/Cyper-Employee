package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.util.SupplyStateEnum;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service(BizFlowConstants.H_FINAL_SORT)
@Slf4j
public class FinalSortService extends AbstractLendRouteBizFlowService {

	@Autowired
	LFConfigs configs;

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_FINAL_SORT.getBeanCode() + "-" + BizFlowNodeEnum.H_FINAL_SORT.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		finalSort2(context);
		return createSuccessProcessResult();
	}

	/**
	 * 一次循环效率比多次steam效率高
	 * @param context
	 */
	private void finalSort2(LendRouteContext context) {
		List<String> buSortList = context.getFundInfo().getProcessSortAfterBu();
		if (CollectionUtils.isEmpty(buSortList)&& context.isNarrowFlag()) {
			throwErrorException(context, ErrorRspCode.NO_HIT_SORT_LIST);
		}
		List<String> lastPositionBankList = Optional.ofNullable(configs.getLastPositionBankList()).orElse(new ArrayList<>());
		//未达到放款最小
		List<String> underMin = new ArrayList<>(64);
		//达到最小金额与兜底之间
		List<String> betweenMinAndSafe = new ArrayList<>(64);
		//达到兜底与最大金额之间
		List<String> betweenSafeAndMax = new ArrayList<>(64);
		//未知
		List<String> unKnowStatus = new ArrayList<>(64);
		//后置资方
		List<String> last = new ArrayList<>(64);
		//先排除无用资方 置后资方
		if (!CollectionUtils.isEmpty(buSortList)) {
			//头寸信息
			Map<String, String> tcResult = context.getFundInfo().getProcessTcResultMap();
			setSortValue(buSortList, lastPositionBankList, underMin, betweenMinAndSafe, betweenSafeAndMax, unKnowStatus, last, tcResult);
			context.getFundInfo().setWarnUnKnowAmountStatus(unKnowStatus);
			finalSortList(context, buSortList, underMin, betweenMinAndSafe, betweenSafeAndMax, last, tcResult);
			//todo 开关 添加unKnowStatus
			addUnKnowStatusBySwitch(context, unKnowStatus);
		}

	}

	/**
	 * 设置头寸排序结合
	 *
	 * @param buSortList
	 * @param lastPositionBankList
	 * @param underMin
	 * @param betweenMinAndSafe
	 * @param betweenSafeAndMax
	 * @param unKnowStatus
	 * @param last
	 * @param tcResult
	 */
	private void setSortValue(List<String> buSortList, List<String> lastPositionBankList,
	                          List<String> underMin, List<String> betweenMinAndSafe,
	                          List<String> betweenSafeAndMax, List<String> unKnowStatus,
	                          List<String> last, Map<String, String> tcResult) {
		buSortList.forEach(bankAsset -> {
			String tcStatus = tcResult.get(bankAsset);
			if (lastPositionBankList.contains(bankAsset)) {
				last.add(bankAsset);
			} else {
				if (StringUtils.equals(tcStatus, SupplyStateEnum.LESS_THAN_MIN.getState())
						|| StringUtils.equals(tcStatus, SupplyStateEnum.EQUAL_MIN.getState())) {
					underMin.add(bankAsset);
				}
				if (StringUtils.equals(tcStatus, SupplyStateEnum.LESS_THAN_BOTTOM.getState())
						|| StringUtils.equals(tcStatus, SupplyStateEnum.EQUAL_BOTTOM.getState())
				) {
					betweenMinAndSafe.add(bankAsset);
				}
				if (StringUtils.equals(tcStatus, SupplyStateEnum.LESS_THAN_MAX.getState())) {
					betweenSafeAndMax.add(bankAsset);
				}
				if (StringUtils.equals(tcStatus, SupplyStateEnum.UNKNOW_STATE.getState())) {
					unKnowStatus.add(bankAsset);
				}
			}
		});
	}

	/**
	 * unKnow 开关
	 * @param context
	 * @param unKnowStatus
	 */
	private void addUnKnowStatusBySwitch(LendRouteContext context, List<String> unKnowStatus) {
		if (MapUtils.isNotEmpty(configs.getUnKnowStatusMap())) {
			if (configs.getUnKnowStatusMap().get(BizFlowConstants.USE_FUND_UNKNOW_STATUS_FLAG_KEY)) {
				List<String> finalList = Optional.ofNullable(context.getFundInfo().getProcessSortFinal()).orElse(new ArrayList<>());
				if (CollectionUtils.isEmpty(finalList)) {
					context.getFundInfo().setProcessSortFinal(finalList);
				}
				context.getFundInfo().getProcessSortFinal().addAll(unKnowStatus);
			}
		}
	}

	/**
	 * 最终排序
	 * @param context
	 * @param buSortList
	 * @param underMin
	 * @param betweenMinAndSafe
	 * @param betweenSafeAndMax
	 * @param last
	 * @param tcResult
	 */
	private void finalSortList(LendRouteContext context,
	                           List<String> buSortList,
	                           List<String> underMin,
	                           List<String> betweenMinAndSafe,
	                           List<String> betweenSafeAndMax,
	                           List<String> last,
	                           Map<String, String> tcResult) {
		if (!CollectionUtils.isEmpty(tcResult)) {
			List<String> list = new ArrayList<>(tcResult.keySet());
			List<String> buSortListCopy = new ArrayList<>(buSortList);
			buSortListCopy.removeAll(list);
			context.getFundInfo().setWarnMissBankLimit(buSortListCopy);
		}
		List<String> finalSortList = new ArrayList<>();
		finalSortList.addAll(underMin);
		finalSortList.addAll(betweenMinAndSafe);
		finalSortList.addAll(betweenSafeAndMax);
		finalSortList.addAll(last);
		context.getFundInfo().setProcessSortFinal(finalSortList);
	}
}
