package cn.caijiajia.lendengine.service.lend.light.v2.p040preloanad;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.LightRouteUtil;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 轻资产路由预借款准入后置处理节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:09 上午
 */
@Service
public class LightPreLoanAdPostProcessService extends AbstractBizFlowLendService {

    private final String DEFAULT_REJECT_REASON = "未知原因";
    private final String DEFAULT_REJECT_NO = "未知NO";
    private String preLoanAdFilterLogFormat = "预借款准入过滤:%s:%s";

    @Override
    public String getBizNodeName() {
        return "轻资产路由预借款准入后置处理节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        // 1. 获取执行结果：leAdmissionResultList
        Object result = processContext.getFacts().get(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT);
        // 2. 判断结果是否为空，若为空直接跳过当前流程
        if (ObjectUtils.isEmpty(result)) {
            logWarn(LightFundRouteStepEnum.PRE_LOAN_AD, ErrorRspCode.LIGHT_ROUTE_PRE_LOAN_AD_ADMISSION_RESULT_EMPTY.getMsg(), context, true);
            return createSuccessProcessResult();
        }
        // 3. 不为空进行结果解析，构建准入后资金池
        List<Map<String, Object>> resultList = (List<Map<String, Object>>) result;
        List<String> rejectNoList = Optional.ofNullable(context.getLightFundInfo().getRejectNoList()).orElse(new ArrayList<>());
        List<String> rejectReasonList = Optional.ofNullable(context.getLightFundInfo().getRejectReasonList()).orElse(new ArrayList<>());
        Map<String, Boolean> assetNeedCreditAccessMap = new HashMap<>();

        //过滤掉被拒绝的
        List<String> listPassAdmission = resultList
                .stream()
                .filter(x -> x != null && preLoanAdFilter(x, context, rejectNoList, rejectReasonList, assetNeedCreditAccessMap))
                .map(x -> ((Map<String, String>) x.get(BizFlowConstants.FACTS_RISK_DEAD_KEY)).get(BizFlowConstants.FACTS_ASSET_ID))
                .collect(Collectors.toList());
        context.getLightFundInfo().setRejectNoList(rejectNoList);
        context.getLightFundInfo().setRejectReasonList(rejectReasonList);
        context.getLightFundInfo().setAssetNeedCreditAccessMap(assetNeedCreditAccessMap);
        if (!CollectionUtils.isEmpty(listPassAdmission)) {
            // 如果不为空，则构建排序上下文
            context.getLightFundInfo().setProcessAfterPreLoanAdmission(listPassAdmission);
            processContext.getFacts().put(BizFlowConstants.PRE_LOAN_AD_RESULT_NOT_EMPTY, true);
            //准入成功资方列表 转换为逗号分割字符串
            processContext.getFacts().put(BizFlowConstants.FACTS_ACCEPT_BANK_NAME_LIST_STR, StringUtils.join(listPassAdmission, ","));
            LightRouteUtil.buildLightSortSparklingContext(context, LightFundRouteStepEnum.PRE_LOAN_AD, listPassAdmission, context.getLendRouteReq().getAllowPreLoan(), true);
        }
        TraceMonitor.addStep(context.getLendRouteReq().getTraceSerial(), TraceNodeConstants.LIGHT_PRE_LOAN_FUND_ADMISSION);
        // 4. 返回结果
        return createSuccessProcessResult();

    }

    /**
     * 预借款准入过滤：解析准入策略结果，过滤不通过，assertId为空等数据，并组装策略输出的拒绝信息
     *
     * @param admissionResult
     * @param context
     * @param rejectNoList
     * @param rejectReasonList
     * @param assetNeedCreditAccessMap
     * @return
     */
    private boolean preLoanAdFilter(Map<String, Object> admissionResult, LightLendRouteContext context,
                                    List<String> rejectNoList, List<String> rejectReasonList, Map<String, Boolean> assetNeedCreditAccessMap) {
        Map<String, String> originalObject = (Map<String, String>) admissionResult.get(BizFlowConstants.FACTS_RISK_DEAD_KEY);
        String assertId = originalObject.get(BizFlowConstants.FACTS_ASSET_ID);
        if (StringUtils.isBlank(assertId)) {
            return false;
        }
        if (!StringUtils.equals(String.valueOf(admissionResult.get(BizFlowConstants.LIGHT_ROUTE_DECISION_RESULT_KEY)),
                BizFlowConstants.LIGHT_ROUTE_DECISION_RESULT_PASS)) {
            List<String> rejectNo = (List<String>) admissionResult.get(BizFlowConstants.LIGHT_ROUTE_REJECT_NO_KEY);
            List<String> rejectReason = (List<String>) admissionResult.get(BizFlowConstants.LIGHT_ROUTE_REJECT_REASON_KEY);
            if (rejectNo != null) {
                rejectNoList.addAll(rejectNo);
            }
            if (rejectReason != null) {
                rejectReasonList.addAll(rejectReason);
            }
            // 添加过滤日志，rejectNo:rejectReason
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.PRE_LOAN_AD,
                    String.format(preLoanAdFilterLogFormat, CollectionUtils.isEmpty(rejectNo) ? DEFAULT_REJECT_NO : rejectNo.get(0),
                            CollectionUtils.isEmpty(rejectReason) ? DEFAULT_REJECT_REASON : rejectReason.get(0)),
                    assertId);
            return false;
        }
        // 设置是否需要执行资方撞库
        assetNeedCreditAccessMap.put(assertId, Integer.valueOf(1).equals(admissionResult.get(BizFlowConstants.LIGHT_ROUTE_AC_ZC_KEY)));
        return true;
    }
}
