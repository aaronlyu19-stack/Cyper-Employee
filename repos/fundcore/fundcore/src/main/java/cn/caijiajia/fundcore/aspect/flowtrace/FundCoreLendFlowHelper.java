package cn.caijiajia.fundcore.aspect.flowtrace;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.constant.flowpoint.FlowPointConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.monitor.CreditPointSceneEnum;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.alibaba.excel.util.CollectionUtils;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.google.common.base.Joiner;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @desc ：动态流程视图 组件，通用
 * @auth ：majc
 * @date ：2023/5/15
 **/
public class FundCoreLendFlowHelper {

    /**
     * 统一 设置 视图上下文
     *
     * @param lendForm
     */
    public static void setBizData(LendForm lendForm) {
        FlowTraceContextThreadLocal.addBizData(() -> {
            if (lendForm == null) {
                return null;
            }
            Map<String, String> bizData = new HashMap<>();
            bizData.put("bizSerial", lendForm.getBizSerial());
            FlowTraceContextThreadLocal.addUid(lendForm.getUid());
            FlowTraceContextThreadLocal.addNo(lendForm.getLoanLifeToken());
            bizData.put("orderNo", lendForm.getStageOrderNo());
            bizData.put("bank", lendForm.getBank());
            return bizData;

        });
    }

    /**
     * 统一 设置 视图上下文
     *
     * @param context
     */
    public static void setBizData(ProcessContext context) {
        FlowTraceContextThreadLocal.addBizData(() -> {
            if (context.getRequestParam() instanceof LendTransBo) {
                LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
                LendForm lendForm = lendTransBo.getLendForm();
                Map<String, Object> facts = context.getFacts();
                BizSupportEnum bizSupport = lendTransBo.getBizSupport();
                if (lendForm == null) {
                    return null;
                }
                Map<String, String> bizData = new HashMap<>();
                bizData.put("bizSerial", lendForm.getBizSerial());
                FlowTraceContextThreadLocal.addUid(lendForm.getUid());
                FlowTraceContextThreadLocal.addNo(lendForm.getLoanLifeToken());
                if (facts.containsKey(BizFlowFactsConstants.TIME_PHASE_KEY)) {
                    bizData.put("timePhase", facts.get(BizFlowFactsConstants.TIME_PHASE_KEY).toString());
                }
                bizData.put("orderNo", lendForm.getStageOrderNo());
                bizData.put("bank", lendForm.getBank());
                bizData.put("bizSupport", bizSupport == null ? null : bizSupport.name());
                return bizData;
            }
            return null;
        });
    }

    private static final String EMPTY_VALUE = "D#999";


    public static void setLendCreditFetch(ProcessContext context) {
        FlowTraceContextThreadLocal.addBizData(() -> {
            if (context.getRequestParam() instanceof LendTransBo) {
                LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
                LendForm lendForm = lendTransBo.getLendForm();
                Map<String, Object> facts = context.getFacts();
                BizSupportEnum bizSupport = lendTransBo.getBizSupport();
                if (lendForm == null) {
                    return null;
                }
                Map<String, String> bizData = new HashMap<>();
                bizData.put("bizSerial", lendForm.getBizSerial());
                FlowTraceContextThreadLocal.addUid(lendForm.getUid());
                FlowTraceContextThreadLocal.addNo(lendForm.getLoanLifeToken());
                if (facts.containsKey(BizFlowFactsConstants.TIME_PHASE_KEY)) {
                    bizData.put("timePhase", facts.get(BizFlowFactsConstants.TIME_PHASE_KEY).toString());
                }
                bizData.put("bizSupport", bizSupport == null ? null : bizSupport.name());
                // uid，订单号，流水号，资方，场景，异常位
                bizData.put("orderNo", lendForm.getStageOrderNo());
                bizData.put("bank", lendForm.getBank());

                JSONObject dataJson = lendTransBo.getDataJson();
                List<String> fetchKeyList = new ArrayList<>();

                if (lendTransBo.getSparklingStrategyOutBo() != null &&
                        lendTransBo.getSparklingStrategyOutBo().getCreditDataFetch() != null
                        && !CollectionUtils.isEmpty(lendTransBo.getSparklingStrategyOutBo().getCreditDataFetch().getObtainDateExpressionBos())) {
                    SparklingStrategyOutBo.DataFetchConfig creditDataFetch = lendTransBo.getSparklingStrategyOutBo().getCreditDataFetch();

                    fetchKeyList.addAll(creditDataFetch.getObtainDateExpressionBos().stream().map(ObtainDateExpressionBo::getOutputKey).collect(Collectors.toList()));
                }
                fetchKeyList = fetchKeyList.stream().filter(v -> !dataJson.containsKey(v) || StringUtils.isEmpty(dataJson.getString(v)) || EMPTY_VALUE.equals(dataJson.getString(v))).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(fetchKeyList)) {
                    String scene = CreditPointSceneEnum.CREDIT_NOT_FETCH_WARN.getCode();
                    String msg = Joiner.on(",").join(fetchKeyList);
                    bizData.put("scene", scene);
                    bizData.put("sceneCode", msg);
                }
                return bizData;
            }
            return null;
        });
    }


    public static void setCreditCheck(ProcessContext<LendTransBo> context) {
        FlowTraceContextThreadLocal.addBizData(() -> {
            if (context.getRequestParam() instanceof LendTransBo) {
                LendTransBo lendTransBo = context.getRequestParam();
                LendForm lendForm = lendTransBo.getLendForm();
                Map<String, Object> facts = context.getFacts();
                BizSupportEnum bizSupport = lendTransBo.getBizSupport();
                if (lendForm == null) {
                    return null;
                }
                Map<String, String> bizData = new HashMap<>();
                bizData.put("bizSerial", lendForm.getBizSerial());
                FlowTraceContextThreadLocal.addUid(lendForm.getUid());
                FlowTraceContextThreadLocal.addNo(lendForm.getLoanLifeToken());
                if (facts.containsKey(BizFlowFactsConstants.TIME_PHASE_KEY)) {
                    bizData.put("timePhase", facts.get(BizFlowFactsConstants.TIME_PHASE_KEY).toString());
                }
                bizData.put("bizSupport", bizSupport == null ? null : bizSupport.name());
                bizData.put("orderNo", lendForm.getStageOrderNo());
                bizData.put("bank", lendForm.getBank());

                Object checkMessage = context.getFacts().get(FlowPointConstant.FLOW_POINT_CREDIT_CHECK_WARN);
                if (checkMessage == null) {
                    return bizData;
                }
                // uid，订单号，流水号，资方，场景，异常位
                String scene = CreditPointSceneEnum.CREDIT_CHECK_WARN.getCode();
                bizData.put("scene", scene);
                bizData.put("sceneCode", checkMessage.toString());
                return bizData;
            }
            return null;
        });
    }

}
