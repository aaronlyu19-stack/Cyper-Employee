package cn.caijiajia.lendengine.service.lend.light.v2.p040preloanad;

import cn.caijiajia.bankgateway.common.constant.AdmissionResult;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.service.lend.light.LightLendParamService;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.LightRouteUtil;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 轻资产预借款资方撞库
 *
 * @author 张能华
 * @date 2025/11/19 14:45
 */
@Slf4j
@Service
public class LightPreLoanAssetAccessService extends AbstractBizFlowLendService {

    @Autowired
    private LightLendParamService lendParamService;

    @Override
    public String getBizNodeName() {
        return "轻资产预借款资方撞库";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        // 1. 根据资方，对资金包进行分组，并过滤不需要撞库的资金包
        Map<String, List<String>> bankAssetIdMap = needCreditAccessBankAssetIdMap(processContext, context);
        if (bankAssetIdMap.isEmpty()) {
            return createSuccessProcessResult();
        }
        // 2. 获取需要撞库的资方的撞库结果
        Map<String, Boolean> creditAccessResult = queryCreditAccess(bankAssetIdMap.keySet(), context.getLendRouteReq().getUid(), context.getLendRouteReq().getBizSerial());
        // 3. 过滤资金包
        filterUnPassAssets(context, creditAccessResult, bankAssetIdMap);

        // 4. 预借款准入资金包如果过滤后还有，构建排序和上下文
        List<String> preLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        if (CollectionUtils.isNotEmpty(preLoanAdmission)) {
            processContext.getFacts().put(BizFlowConstants.PRE_LOAN_AD_RESULT_NOT_EMPTY, true);
            LightRouteUtil.buildLightSortSparklingContext(context, LightFundRouteStepEnum.PRE_LOAN_AD, preLoanAdmission, context.getLendRouteReq().getAllowPreLoan(), true);
        } else {
            processContext.getFacts().put(BizFlowConstants.PRE_LOAN_AD_RESULT_NOT_EMPTY, false);
        }

        return createSuccessProcessResult();
    }

    private Map<String, Boolean> queryCreditAccess(Set<String> bankSet, String uid, String bizSerial) {
        //调用资金撞库接口 key = bankCode value = PASS or UNPASS
        Map<String, String> resultMap = lendParamService.queryCreditAccessByBankList(new ArrayList<>(bankSet), uid, bizSerial);
        log.info("资金撞库接口返回结果 :{}", resultMap);
        return bankSet.stream()
                .collect(Collectors.toMap(
                        bankCode -> bankCode,
                        bankCode -> accessResultParse(resultMap.get(bankCode))
                ));

    }

    /**
     * 处理预借款准入后的资方信息并进行分组
     *
     * @param processContext 流程上下文
     * @param context        轻资产路由上下文
     * @return 按银行分组的资方ID映射（只包含需要撞库的资方）
     */
    private Map<String, List<String>> needCreditAccessBankAssetIdMap(ProcessContext<LightLendRouteContext> processContext,
                                                                     LightLendRouteContext context) {
        // 1. 获取预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        Map<String, List<String>> bankIdMap = new HashMap<>();

        // 2. 如果列表为空,直接返回
        if (CollectionUtils.isEmpty(processAfterPreLoanAdmission)) {
            log.info("轻资产预借款资方撞库: 预借款准入后资方列表为空, 流水-{}", context.getLendRouteReq().getBizSerial());
            return bankIdMap;
        }

        // 3. 获取资方与银行的映射关系和资方撞库需求映射
        Map<String, String> fundsAssetBankMap = context.getFundsAssetBankMap();
        Map<String, Boolean> assetNeedCreditAccessMap = context.getLightFundInfo().getAssetNeedCreditAccessMap();

        // 4. 按银行分组资方ID（只包含需要撞库的资方）
        for (String assetId : processAfterPreLoanAdmission) {
            // 判断是否需要执行撞库
            boolean needCreditAccess = assetNeedCreditAccessMap != null && BooleanUtils.isTrue(assetNeedCreditAccessMap.get(assetId));
            if (needCreditAccess) {
                String bankCode = fundsAssetBankMap.get(assetId);
                if (bankCode != null) {
                    bankIdMap.computeIfAbsent(bankCode, k -> new ArrayList<>()).add(assetId);
                } else {
                    log.warn("轻资产预借款资方撞库: 资方 {} 未找到对应的银行编码, 流水-{}",
                            assetId, context.getLendRouteReq().getBizSerial());
                }
            } else {
                log.info("轻资产预借款资方撞库: 资方 {} 无需执行撞库, 流水-{}", assetId, context.getLendRouteReq().getBizSerial());
            }
        }

        log.info("轻资产预借款资方撞库: 需要撞库的银行数量-{}, 流水-{}", bankIdMap.size(), context.getLendRouteReq().getBizSerial());
        return bankIdMap;
    }

    /**
     * 过滤撞库UNPASS的资方，记录过滤日志
     *
     * @param context                轻资产路由上下文
     * @param bankCreditAccessResult 银行编码
     * @param bankAssetIdMap         轻资产路由上下文
     */
    private void filterUnPassAssets(LightLendRouteContext context, Map<String, Boolean> bankCreditAccessResult, Map<String, List<String>> bankAssetIdMap) {
        if (CollectionUtils.isEmpty(context.getLightFundInfo().getProcessAfterPreLoanAdmission())) {
            return;
        }
        bankAssetIdMap.forEach((bankCode, assetIds) -> {
            if (BooleanUtils.isFalse(bankCreditAccessResult.get(bankCode))) {
                context.getLightFundInfo().getProcessAfterPreLoanAdmission().removeAll(assetIds);
                for (String assetId : assetIds) {
                    context.getLightFundInfo().addFilterLog(
                            LightFundRouteStepEnum.PRE_LOAN_AD,
                            String.format("银行 %s 撞库结果为 UNPASS", bankCreditAccessResult),
                            assetId
                    );
                }
            }
        });
    }

    /**
     * 判断是否未通过资金撞库（即：未返回结果 或 返回非 UNPASS）
     *
     * @param result  撞库接口返回结果
     * @return true:需要加入资方列表 false:不需要加入
     */
    private boolean accessResultParse(String result) {
        if (StringUtils.isBlank(result)) {
            // 接口返回空，默认放行
            return true;
        }
        return !AdmissionResult.UNPASS.name().equals(result);
    }
}
