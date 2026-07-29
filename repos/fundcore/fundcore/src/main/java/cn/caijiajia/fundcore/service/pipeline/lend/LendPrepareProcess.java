package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CheckStatus;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.pipeline.lend.prepare.LendCheckerFactory;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.CommonConstant.FUND_CORE;

/**
 * Created by huangshimin on 2019-06-25.
 */
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_PREPARE)
public class LendPrepareProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private LendLogService lendLogService;
    @Autowired
    private Configs configs;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;
    @Autowired
    private LendCheckerFactory lendCheckerFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        BizSupportEnum bizSupport = lendTransBo.getBizSupport();
        String lendCardNo = "";
        if (!BizSupportEnum.CREDIT_PORTRAIT.equals(bizSupport)) {
            boolean supportDebitCard = lendLogService.supportDebitCard(lendForm.getBank());
            lendCardNo = supportDebitCard ? lendForm.getDebitCardNo() : lendForm.getCreditCardNo();
        }
        Map<String, Object> params = new HashMap<>(2);
        params.put("uid", lendForm.getUid());
        params.put("cardNo", lendCardNo);
        JSONObject dataJson = obtainDataFlowService.obtainData(lendForm.getBank(), ObtainTypeEnum.CREDIT, params);
        if (null == dataJson) {
            return createPausedProcessResult("放款前校验体系化取数失败");
        }
        Map<String, JSONObject> map = commonConfigs.getAssetIdFeeRateConfig();
        if (map.get(lendForm.getBank() + "." + lendForm.getAssetId()) != null) {
            JSONObject obj = map.get(lendForm.getBank() + "." + lendForm.getAssetId());
            log.info("getAssetIdFeeRateConfig:{},{}", obj.toJSONString(), JSONObject.toJSONString(lendForm));
            if (obj == null || lendForm.getAnnualFeeRate().compareTo(new BigDecimal(obj.getString("minFeeRate") != null ? obj.getString("minFeeRate") : "0")) <= 0
                    || lendForm.getAnnualFeeRate().compareTo(new BigDecimal(obj.getString("maxFeeRate") != null ? obj.getString("maxFeeRate") : "35.99")) > 0) {
                processContext.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.FAIL);
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg("[内部]不支持该放款利率:" + lendForm.getAnnualFeeRate())
                        .orderNo(lendForm.getStageOrderNo())
                        .useAmt(lendForm.getAmount())
                        .build());
                return createSuccessProcessResult();
            }
        }
        if (!BizSupportEnum.CREDIT_PORTRAIT.equals(bizSupport) && !isLogicalCard(dataJson, lendForm.getBank())) {
            log.warn("资方:{}不支持放款卡，请求参数:{},银行名称:{}", lendForm.getBank(), JSONObject.toJSONString(lendForm), dataJson.getString("bankName"));
            processContext.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.FAIL);
            lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg("不支持放款卡:" + lendCardNo)
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount())
                    .build());
            return createSuccessProcessResult();
        }

        CheckStatus check = lendCheckerFactory.getChecker(lendTransBo).check(processContext, lendTransBo);
        if (CheckStatus.WARN.equals(check)) {
            return createPausedProcessResult("放款检查异常");
        }
        if (CheckStatus.UN_PASS.equals(check)) {
            return createSuccessProcessResult();
        }
        processContext.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    /**
     * 紫金放款区域判断
     *
     * @param dataJson
     * @param lendForm
     * @return
     */
    private boolean checkAddress(JSONObject dataJson, LendForm lendForm) {
        Map<String, Object> bankParams = configs.getBankProperties().get(lendForm.getBank());
        if (MapUtils.isNotEmpty(bankParams)) {
            String province = dataJson.getString("province");
            String liveAddress = dataJson.getString("address");
            String idAddress = dataJson.getString("idAddress");
            String zjrcProvince = (String) bankParams.get("province");
            String idNo = dataJson.getString("idNo");
            String mobileProvince = getMobileProvince(lendForm.getUid());
            //如果lbs定位地址是江苏省就过
            if (StringUtils.isNotBlank(province) && province.equals(zjrcProvince)) {
                return true;
                //如果居住地址是江苏省就过
            } else if (StringUtils.isNotBlank(liveAddress) && liveAddress.contains(zjrcProvince)) {
                return true;
                //如果身份证地址是江苏省就过
            } else if (StringUtils.isNotBlank(idAddress) && idAddress.contains(zjrcProvince)) {
                return true;
            } else if (StringUtils.isNotBlank(idNo) && idNo.startsWith("32")) {
                return true;
                //手机号归属地是江苏省就过
            } else if (!Strings.isNullOrEmpty(mobileProvince) && zjrcProvince.contains(mobileProvince)) {
                return true;
            } else {
                //其他不支持
                return false;
            }
        }
        return true;
    }

    /**
     * 获取用户手机号归属地
     *
     * @param uid
     * @return
     */
    public String getMobileProvince(String uid) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.MOBILE_PROVINCE, params);
        String mobileProvince = (String) ((JSONObject) json).get(FeatureKeyConstant.MOBILE_PROVINCE);
        return mobileProvince;
    }

    private boolean isLogicalCard(JSONObject dataJson, String bank) {
        String bankName = dataJson.getString("bankName");
        JSONArray jsonArray = configs.getCardSupportBanks().getJSONArray(bank);
        if (CollectionUtils.isNotEmpty(jsonArray)) {
            if (!jsonArray.contains(bankName)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
