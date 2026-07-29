package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.light;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.common.resp.LightAssetSortedFundsPartnerResp;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.campaignloan.feignclient.CampaignLoanFeignClient;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.CustomerStrategy;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.LFunctionService;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import cn.caijiajia.lendengine.lendfront.util.BizFLowUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * 营销配置客群策略
 */
@Service(BizFlowConstants.L_CUSTOMER_STRATEGY)
@Slf4j
public class CustomerStrategyForLightService extends AbstractLendRouteBizFlowService {


    @Autowired
    private CampaignLoanFeignClient planMatchFeignClient;

    @Autowired
    LFunctionService lFunctionService;

    @Autowired
    TcInputMySqlSalveService tcInputMySqlService;

    @Autowired
    LFConfigs lfConfigs;

    public static final int SUCCESS = 200;
    public static final int FAIL_NO_LIMIT = 2002;
    public static final int FAIL_NO_CONFIG = 2003;

    @Override
    public String getBizNodeName() {
        return BizFlowNodeEnum.L_CUSTOMER_STRATEGY.getBeanCode() + "-" + BizFlowNodeEnum.L_CUSTOMER_STRATEGY.getNodeDesc();
    }

    @Override
    public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {

        LendRouteV2Bo lendRouteV2Bo = context.getLendRouteV2Bo();
        // 如果没有传资方，调用营销获取轻资产排序
        if (Strings.isNullOrEmpty(lendRouteV2Bo.getBank())) {

            CommonResp sortedLightAssetResp = planMatchFeignClient.getSortedLightAssetList(lendRouteV2Bo.getUid());

            if (sortedLightAssetResp == null || sortedLightAssetResp.getCode() != 200 || sortedLightAssetResp.getData() == null) {
                throwErrorException(context, ErrorRspCode.LIGHT_FUND_LIST_EMPTY);
            }

            JSONArray jsonArray = (JSONArray) sortedLightAssetResp.getData();
            if (jsonArray.isEmpty()) {
                throwErrorException(context, ErrorRspCode.LIGHT_FUND_LIST_EMPTY);
            }
            log.info("资方列表"+JSONObject.toJSONString(jsonArray));
            Object assetObj = jsonArray.get(0);
            LightAssetSortedFundsPartnerResp lightFund = JSON.parseObject(JSON.toJSONString(assetObj), LightAssetSortedFundsPartnerResp.class);
            if(lightFund == null){
                throwErrorException(context, ErrorRspCode.LIGHT_FUND_LIST_EMPTY);
            }
            lendRouteV2Bo.setBank(lightFund.getBankCode());
            lendRouteV2Bo.setAssetId(lightFund.getAssetId());

            // 重新转换bizType
            String realBizType = lFunctionService.calcActualAccType(lendRouteV2Bo.getUid(), lendRouteV2Bo.getBizType(),
                    lendRouteV2Bo.getBank(), lendRouteV2Bo.getAssetId());
            lendRouteV2Bo.setBizType(realBizType);
        }

        //获取营销策略
        CommonResp commonResp = planMatchFeignClient.getUserLoanPlan(lendRouteV2Bo.getUid(),
                Integer.parseInt(AssetTypeEnum.LIGHT.getAssetType()),
                lendRouteV2Bo.getAssetId(), context.getBizType());

        if (commonResp == null) {
            throwErrorException(context, ErrorRspCode.CUSTOMER_CONFIG_FAILURE);
        }

        // 判断营销方案
        if (commonResp != null && commonResp.getCode() == SUCCESS & !ObjectUtils.isEmpty(commonResp.getData())) {
            JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect));
            LoanPlanResp loanPlanResp = JSON.toJavaObject(jsonObject,LoanPlanResp.class);

            CustomerStrategy customerStrategy = Optional.ofNullable(context.getCustomerStrategy())
                    .orElseGet(CustomerStrategy::new);
            customerStrategy.setSourceRepaymentMethodRespList(BizFLowUtils.transToRepayBoList(loanPlanResp));
            customerStrategy.setSourceAvailableLimit(loanPlanResp.getAvailableLimit().intValue());
            customerStrategy.setSourceLoanPlanResp(loanPlanResp);
            context.setCustomerStrategy(customerStrategy);

            context.setLendRouteV2Bo(lendRouteV2Bo);
        } else if (commonResp.getCode() == FAIL_NO_LIMIT) {
            JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect));
            LoanPlanResp loanPlanResp = JSON.toJavaObject(jsonObject,LoanPlanResp.class);
            LendRouteV2Resp lendRouteV2Resp = new LendRouteV2Resp();
            lendRouteV2Resp.setMinLend(loanPlanResp.getMinLoanAmount().intValue());
            context.setLendRouteResp(lendRouteV2Resp);
            throwErrorException(context, ErrorRspCode.USER_AMOUNT_UNDER_LIMIT);
        } else if(commonResp.getCode() == FAIL_NO_CONFIG){
            throwErrorException(context, ErrorRspCode.CUSTOMER_USER_NO_CONFIG);
        } else {
            throwErrorException(context, ErrorRspCode.CUSTOMER_CONFIG_FAILURE);
        }

        return createSuccessProcessResult();
    }

    private Object tcFilterLightAsset(JSONArray assetArray, Map<String, Integer> tcCurMysqlMap, Integer lendAmount, LendRouteContext context){
        if(tcCurMysqlMap == null){
            throwErrorException(context, ErrorRspCode.LIGHT_FUND_TC_EMPTY);
        }
        if(lfConfigs.getTcLightAssetMap() == null){
            throwErrorException(context, ErrorRspCode.LIGHT_FUND_TC_EMPTY);
        }
        log.info("配置中心配置轻资产头寸"+JSONObject.toJSONString(lfConfigs.getTcLightAssetMap()));
        Object assetObject =  assetArray.stream().filter(assetObj -> {
            LightAssetSortedFundsPartnerResp lightFund = JSON.parseObject(JSON.toJSONString(assetObj), LightAssetSortedFundsPartnerResp.class);
            Integer todayLentAmount = tcCurMysqlMap.get(lightFund.getAssetId()) == null ? 0 : tcCurMysqlMap.get(lightFund.getAssetId());
            if(StringUtils.isEmpty(lfConfigs.getTcLightAssetMap().get(lightFund.getAssetId()))){
                return false;
            }
            log.info("配置的头寸{}", lfConfigs.getTcLightAssetMap().get(lightFund.getAssetId()));
            log.info("当日头寸{}", todayLentAmount);
            //单位万
            if(new BigDecimal(lfConfigs.getTcLightAssetMap().get(lightFund.getAssetId())).multiply(new BigDecimal(10000)).intValue() - todayLentAmount >=0){
                return true;
            }
            return false;
        }).findFirst();
        return assetObject;
    }

    /**
     * 单个资方的头寸过滤逻辑
     * @param assetId
     * @param tcCurMysqlMap
     * @param lendAmount
     * @param context
     * @return
     */
    private boolean tcFilterLightAsset(String assetId, Map<String, Integer> tcCurMysqlMap, Integer lendAmount, LendRouteContext context){
        if(tcCurMysqlMap == null){
            throwErrorException(context, ErrorRspCode.LIGHT_FUND_TC_EMPTY);
        }
        Integer todayLentAmount = tcCurMysqlMap.get(assetId) == null ? 0 : tcCurMysqlMap.get(assetId);
        log.info("配置的头寸{}", lfConfigs.getTcLightAssetMap().get(assetId));
        log.info("当日头寸{}", todayLentAmount);
        if(StringUtils.isEmpty(lfConfigs.getTcLightAssetMap().get(assetId))){
            return false;
        }
        if(new BigDecimal(lfConfigs.getTcLightAssetMap().get(assetId)).multiply(new BigDecimal(10000)).intValue() - todayLentAmount  >= 0){
            return true;
        }

        return false;
    }
}
