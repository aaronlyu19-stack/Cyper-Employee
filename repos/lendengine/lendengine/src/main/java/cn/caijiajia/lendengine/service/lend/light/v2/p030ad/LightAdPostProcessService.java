package cn.caijiajia.lendengine.service.lend.light.v2.p030ad;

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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 轻资产路由准入后置节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:08 上午
 */
@Service
public class LightAdPostProcessService extends AbstractBizFlowLendService {

    private final String DEFAULT_REJECT_REASON = "未知原因";
    private final String DEFAULT_REJECT_NO = "未知NO";
    private String adFilterLogFormat = "%s:%s";

    @Override
    public String getBizNodeName() {
        return "轻资产路由准入后置节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        // 1. 获取执行结果：leAdmissionResultList
        Object result = processContext.getFacts().get(BizFlowConstants.FACTS_ADMISSION_RESULT);
        // 2. 判断结果是否为空，若为空直接跳过当前流程
        if (ObjectUtils.isEmpty(result)) {
            logWarn(LightFundRouteStepEnum.AD, ErrorRspCode.LIGHT_ROUTE_AD_ADMISSION_RESULT_EMPTY.getMsg(), context, true);
            return createSuccessProcessResult();
        }
        // 3. 不为空进行结果解析，构建准入后资金池
        List<Map<String, Object>> resultList = (List<Map<String, Object>>) result;
        List<String> rejectNoList = Optional.ofNullable(context.getLightFundInfo().getRejectNoList()).orElse(new ArrayList<>());
        List<String> rejectReasonList = Optional.ofNullable(context.getLightFundInfo().getRejectReasonList()).orElse(new ArrayList<>());

        //过滤掉被拒绝的
        List<String> listPassAdmission = resultList
                .stream()
                .filter(x -> x != null && adFilter(x, context, rejectNoList, rejectReasonList))
                .map(x -> ((Map<String, String>) x.get(BizFlowConstants.FACTS_RISK_DEAD_KEY)).get(BizFlowConstants.FACTS_ASSET_ID)).collect(Collectors.toList());

        context.getLightFundInfo().setRejectNoList(rejectNoList);
        context.getLightFundInfo().setRejectReasonList(rejectReasonList);
        // 如果不为空，则构建排序上下文
        if (!CollectionUtils.isEmpty(listPassAdmission)) {
            context.getLightFundInfo().setProcessAfterAdmission(listPassAdmission);
            //准入成功资方列表 转换为逗号分割字符串
            processContext.getFacts().put(BizFlowConstants.FACTS_ACCEPT_BANK_NAME_LIST_STR, StringUtils.join(listPassAdmission, ","));
            processContext.getFacts().put(BizFlowConstants.AD_RESULT_NOT_EMPTY, true);
            LightRouteUtil.buildLightSortSparklingContext(context, LightFundRouteStepEnum.AD, listPassAdmission, context.getLendRouteReq().getAllowPreLoan(), false);
        }

        // 4. 返回结果
        TraceMonitor.addStep(context.getLendRouteReq().getTraceSerial(), TraceNodeConstants.LIGHT_FUND_ADMISSION);
        return createSuccessProcessResult();

    }

    /**
     * 准入过滤：解析准入策略结果，过滤不通过，assertId为空等数据，并组装策略输出的拒绝信息
     *
     * @param admissionResult
     * @param context
     * @param rejectNoList
     * @param rejectReasonList
     * @return
     */
    private boolean adFilter(Map<String, Object> admissionResult, LightLendRouteContext context,
                             List<String> rejectNoList, List<String> rejectReasonList) {
        Map<String, String> originalObject = (Map<String, String>) admissionResult.get(BizFlowConstants.FACTS_RISK_DEAD_KEY);
        String assertId = originalObject.get(BizFlowConstants.FACTS_ASSET_ID);
        if (originalObject == null || StringUtils.isBlank(assertId)) {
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
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.AD,
                    String.format(adFilterLogFormat, CollectionUtils.isEmpty(rejectNo) ? DEFAULT_REJECT_NO : rejectNo.get(0),
                            CollectionUtils.isEmpty(rejectReason) ? DEFAULT_REJECT_REASON : rejectReason.get(0)),
                    assertId);
            return false;
        }
        return true;
    }

}
