package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayPlanBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清获取资方的还款计划
 **/
@Slf4j
public abstract class AbstractClearingFetchRepayPlanHandler implements ClearingFetchRepayPlanService {

    @Autowired
    protected SequenceUtil sequenceUtil;
    @Autowired
    protected Configs configs;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    protected ClearingConfigs clearingConfigs;

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;


    private static final String CLEARING_TYPE = "clearing";

    @Override
    public RepayPlanStoreResult queryAssetRepayPlan(ClearingQueryAssetPlanContext context) {
        // TODO 这边对于单笔单批的资方会存在为空的情况，注意判断
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(context.getStageOrder().getUid()).bank(context.getStageOrder().getFund())
                .assetId(context.getStageOrder().getAssetId()).build());
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(context.getUid());

        ClearingRepayPlanBo repayPlanBo = ClearingRepayPlanBo.builder()
                .idNo(userInfo.getIdentificationNo())
                .uid(context.getUid())
                .stageOrderNo(context.getStageOrder().getStageOrderNo())
                .bank(context.getBank())
                .loanNo(context.getLoanNo())
                .transSerial(context.getStageOrder().getTransSerial())
                .creditNo(creditInfo != null ? creditInfo.getCreditNo() : "")
                .bankAccountNo(creditInfo != null ? StringUtils.isBlank(creditInfo.getBankAccountNo())
                        ? creditInfo.getCertNo() : creditInfo.getBankAccountNo() : null)
                .token(Optional.ofNullable(context.getAccessToken()).orElse(getToken(context.getBank())))
                .creditInfo(creditInfo)
                .build();

        buildParam(repayPlanBo, context);
        return sendQueryPlan(repayPlanBo);

    }

    /**
     * 如果当前参数 不符合资方需要，可通过实现当前方法来自定义
     *
     * @param repayPlanBo
     * @param context
     */
    protected abstract void buildParam(ClearingRepayPlanBo repayPlanBo, ClearingQueryAssetPlanContext context);

    private RepayPlanStoreResult sendQueryPlan(ClearingRepayPlanBo repayPlanBo) {
        String bank = repayPlanBo.getBank();
        JSONObject reqJson = new JSONObject();
        reqJson.putAll(JSONObject.parseObject(JSONObject.toJSONString(repayPlanBo)));
        reqJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
        reqJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bank));
        reqJson.put(GwParamKeyConstant.DATA, repayPlanBo.getDataJson());
        reqJson.put(GwParamKeyConstant.ORDER_NO, repayPlanBo.getStageOrderNo());
        reqJson.put(GwParamKeyConstant.UID, repayPlanBo.getUid());
        reqJson.put(GwParamKeyConstant.LOAN_NO, repayPlanBo.getLoanNo());
        reqJson.put(GwParamKeyConstant.TOKEN, repayPlanBo.getToken());
        reqJson.put(GwParamKeyConstant.BANK_ACCOUNT_NO, repayPlanBo.getBankAccountNo());
        reqJson.put(GwParamKeyConstant.FUND_ORDER_NO, repayPlanBo.getLoanNo());
        reqJson.put(GwParamKeyConstant.APPLY_NO, repayPlanBo.getTransSerial());
        reqJson.put(GwParamKeyConstant.CREDIT_NO, repayPlanBo.getCreditNo());


        // 二清查询资方还款计划的场景标志
        reqJson.put(GwParamKeyConstant.SCENE, CLEARING_TYPE);

        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.REPAY_PLAN_QUERY,
                JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
    }

    @Autowired
    private CommonService commonService;

    private String getToken(String bank) {
        if (configs.getGetBankTokenInfo().containsKey(bank)) {
            String accessToken = commonService.getAccessToken(bank);
            if (StringUtils.isNotBlank(accessToken)) {
                return accessToken;
            }
        }
        return null;
    }
}
