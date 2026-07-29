package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.coupon.commonv2.domain.vo.CouponVo;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.repayfront.client.CouponClient;
import cn.caijiajia.repayfront.client.LoanClient;
import cn.caijiajia.repayfront.client.LoanCoreClient;
import cn.caijiajia.repayfront.client.RiskAccountEngineClient;
import cn.caijiajia.repayfront.common.constant.SparklingParamsConstants;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.domain.bo.SettleShowContext;
import cn.caijiajia.repayfront.domain.bo.StageOrderBo;
import cn.caijiajia.repayfront.gray.RepayRuleConfigGray;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @description: 结清展示策略入参节点
 * @author: wuqingwu
 * @create: 2023/09/22 11:23
 */
@Slf4j
@Service("settleShowCheckP010001")
public class SettleShowCheckP010001Process extends BaseBizFlowProcess<SettleShowContext> {

    public static final String COUPON_TYPE_ENUM = "couponTypeEnum";
    public static final String COUPON_ID = "couponId";
    @Autowired
    private LoanClient loanClient;

    @Autowired
    private CouponClient couponClient;
    @Autowired
    private IFundConfigGather fundConfigGather;
    @Autowired
    private RepayRuleConfigGray repayRuleConfigGray;
    @Autowired
    private LoanCoreClient loanCoreClient;
    @Autowired
    private RiskAccountEngineClient riskAccountEngineClient;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<SettleShowContext> processContext, SettleShowContext settleShowContext) {

        Map<String, Object> facts = assembleFacts(settleShowContext);
        processContext.addFacts(facts);
        return createSuccessProcessResult();
    }

    private Map<String, Object> assembleFacts(SettleShowContext settleShowContext) {

        List<StageOrderBo> stageOrderBoList = loanCoreClient.queryStageOrderBoList(settleShowContext.getUid(), Lists.newArrayList(settleShowContext.getOrderNo()),
                null, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        if(CollectionUtils.isEmpty(stageOrderBoList)){
            throw ExceptionUtils.newServerException(ErrorRspCode.REPAY_AUDIT_ORDER_NO_NOT_FOUND);
        }
        StageOrderBo stageOrderBo = stageOrderBoList.get(0);

        Map<String, Object> routeFactMap = Maps.newHashMap();
        routeFactMap.put(SparklingParamsConstants.UID,settleShowContext.getUid());
        routeFactMap.put(SparklingParamsConstants.ORDER_NO,settleShowContext.getOrderNo());
        routeFactMap.put(SparklingParamsConstants.CURRENT_MAX_EXCEED_STATUS,repayRuleConfigGray.maxExceedStatusGrayConfig(settleShowContext.getUid()) ?
                riskAccountEngineClient.getMaxExceedStatus(settleShowContext.getUid()) :
                loanClient.getLendItemValues(settleShowContext.getUid(),SparklingParamsConstants.CURRENT_MAX_EXCEED_STATUS));
        routeFactMap.put(SparklingParamsConstants.ORDER_EXCEED_STATUS,stageOrderBo.getOrderExceedStatus());
        routeFactMap.put(SparklingParamsConstants.COUPON_TYPE,buildCouponType(stageOrderBo.getCouponId()));
        routeFactMap.put(SparklingParamsConstants.BUSINESS_TYPE,stageOrderBo.getBusinessType().name());
        routeFactMap.put(SparklingParamsConstants.BLOCK_CODE_LIST,riskAccountEngineClient.getBlockCode(settleShowContext.getUid(), stageOrderBo.getBusinessType()));
        routeFactMap.put(SparklingParamsConstants.CONTAIN_CLEAR_EARLY_FEE,fundConfigGather.checkContainClearEarlyFee(stageOrderBo.getProductCd(),stageOrderBo.getBank().name(),stageOrderBo.getAssetId()) ? "Y" : "N");
        routeFactMap.put(SparklingParamsConstants.EARLY_SETTLE_FEE,settleShowContext.getEarlySettleFee());
        routeFactMap.put(SparklingParamsConstants.ORDER_REBATE_AMT,settleShowContext.getOrderRebateAmt());
        routeFactMap.put(SparklingParamsConstants.ACTUAL_REBATE_AMT,settleShowContext.getActualRebateAmt());
        return routeFactMap;

    }


    /**
     * 获取优惠券类型
     * @param coupon
     * @return
     */
    private String buildCouponType(String coupon) {
        if(StringUtils.isBlank(coupon)){
            return null;
        }
        JSONObject couponJson = JSON.parseObject(coupon);
        if(couponJson == null) {
            return null;
        }
        if(StringUtils.isNotBlank(couponJson.getString(COUPON_TYPE_ENUM))){
            return couponJson.getString(COUPON_TYPE_ENUM);
        }
        if(StringUtils.isNotBlank(couponJson.getString(COUPON_ID))){
            CouponVo couponDetail = couponClient.getCouponDetail(couponJson.getString(COUPON_ID));
            if(couponDetail == null || couponDetail.getType() == null){
                return null;
            }
            return couponDetail.getType().name();
        }
        return null;
    }
}
