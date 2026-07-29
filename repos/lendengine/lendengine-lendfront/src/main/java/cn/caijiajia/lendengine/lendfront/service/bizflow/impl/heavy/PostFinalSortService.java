package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bankgateway.common.bo.PreLendReq;
import cn.caijiajia.bankgateway.common.bo.PreLendResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service(BizFlowConstants.H_POST_FINAL_SORT)
@Slf4j
public class PostFinalSortService extends AbstractLendRouteBizFlowService {
	@Autowired
	private BankGatewayProxyService bankGatewayProxyService;
	@Autowired
	private LFConfigs configs;


	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_POST_FINAL_SORT.getBeanCode() + "-" + BizFlowNodeEnum.H_POST_FINAL_SORT.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		doSortPostLogic(processContext, context);
		return createSuccessProcessResult();
	}

	private void doSortPostLogic(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {

		Map<String, List<String>> excludeMap = configs.getSpecialExclude();
		List<String> finalSort = context.getFundInfo().getProcessSortFinal();
		context.getFundInfo().setBeforePostprocessSortFinal(finalSort);
		String[] bankAsset = null;
		try {
			if (!CollectionUtils.isEmpty(finalSort)) {
				bankAsset = finalSort.get(0).split("-");
				if (excludeMap.containsKey(bankAsset[0])) {
					String realAssetId = getRealAssetId(sendToBankGateWay(context, bankAsset[0]));
					if (!StringUtils.equals(realAssetId, bankAsset[1])) {
						bankAsset[1] = realAssetId;
						finalSort.set(0, StringUtils.join(bankAsset, "-"));
					}
				}
			}
		} catch (Exception e) {
			//这里处理降级逻辑 当资方调用异常 忽略掉此bank下所有资方
			log.warn("最终排序后置调用{} 资方异常", e);
			postFilterFinalSort(context, buildExcludeList(context, excludeMap, bankAsset));

		}
	}

	/**
	 * 构建需要过滤的bank-assetId列表
	 *
	 * @param context
	 * @param excludeMap
	 * @param bankAsset
	 */
	private List<String> buildExcludeList(LendRouteContext context, Map<String, List<String>> excludeMap, String[] bankAsset) {
		List<String> excludeBankAssetList = new ArrayList<>();
		if (!ArrayUtils.isEmpty(bankAsset)) {
			if (!CollectionUtils.isEmpty(excludeMap.get(bankAsset[0]))) {
				excludeBankAssetList.addAll(excludeMap.get(bankAsset[0]));
			} else {
				excludeBankAssetList.addAll(context.getFundInfo().getProcessBankMap().get(bankAsset[0]));
			}
		}
		return excludeBankAssetList;
	}

	/**
	 * 最终排除后置过滤
	 *w
	 * @param context
	 * @param excludeBankAssetList
	 */
	private void postFilterFinalSort(LendRouteContext context, List<String> excludeBankAssetList) {
		if(!CollectionUtils.isEmpty(context.getFundInfo().getProcessSortFinal())){
			List<String> postFinalSort = context.getFundInfo().getProcessSortFinal().stream()
					.filter(bankAsset -> !excludeBankAssetList.contains(bankAsset)).collect(Collectors.toList());
			if (CollectionUtils.isEmpty(postFinalSort)) {
				if (context.isNarrowFlag()) {
					throwErrorException(context, ErrorRspCode.POST_FINAL_SORT_LIST_EMPTY);
				} else {
					throwErrorException(context, ErrorRspCode.POST_FINAL_SORT_LIST_EMPTY_FIRST_IN);
				}
			}
			context.getFundInfo().setProcessSortFinal(postFinalSort);
		}
	}


	/**
	 * 调用资金网关
	 *
	 * @param context
	 * @return
	 */
	private PreLendResp sendToBankGateWay(LendRouteContext context, String bank) {
		PreLendReq preLendReq = PreLendReq.builder().uid(context.getUid())
				.amount(context.getLendRouteV2Bo().getLendAmount())
				.bankEnum(BankEnum.valueOf(bank)).build();
		PreLendResp preLendResp = bankGatewayProxyService.preLend(preLendReq);
		return preLendResp;
	}

	/**
	 * 特殊资方的后置处理
	 *
	 * @param preLendResp
	 */
	private String getRealAssetId(PreLendResp preLendResp) {
		if (!ObjectUtils.isEmpty(preLendResp) && TransResultStatus.SUCCESS.name().equals(preLendResp.getStatus())) {
			if (!ObjectUtils.isEmpty(preLendResp.getFund())) {
				return preLendResp.getFund().getBankCode();
			}
		}
		return null;
	}

}
