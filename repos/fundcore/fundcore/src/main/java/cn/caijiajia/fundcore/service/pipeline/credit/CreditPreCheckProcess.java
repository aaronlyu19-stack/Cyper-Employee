package cn.caijiajia.fundcore.service.pipeline.credit;


import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.impl.CommonCreditApplyService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 授信前置检查
 * 说明：授信过程中的某些值，如果是资方要求必传值，但是魔方取数取不到，则授信前置检查失败
 * 注意：需要放在creditCheckProcess流程后面，以免值被覆盖
 */
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_PREPARE)
public class CreditPreCheckProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private Configs configs;
    @Autowired
    private CommonCreditApplyService creditApplyService;

    private static final String errorCode = "D#999";

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        //青岛银行经营贷 或者 assertId = BQDBANK_BL_ZHX，需要行业投向
        if ("BQDBANK_BL_ZHX".equals(lendTransBo.getLendForm().getAssetId())
                || "BQDBANK_BL_ZHX_FDB".equals(lendTransBo.getLendForm().getAssetId())){
            doBusiness(processContext,lendTransBo);
        }
        return next();
    }

    private ProcessResult doBusiness(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo){
        //魔方取数结果
        JSONObject jsonObject = creditApplyService.obtainData(lendTransBo);
        JSONObject dataJson = processContext.getRequestParam().getDataJson();
        dataJson.putAll(jsonObject);
        log.info("CreditPreCheckProcess取数结果 = {}",dataJson.toJSONString());
        Map<String, List<ObtainDateExpressionBo>> obtainDataBySelfConfig = configs.getObtainDataBySelfConfig();
        //资方魔方配置项
        List<ObtainDateExpressionBo> obtainDateExpressionBos = obtainDataBySelfConfig.get(lendTransBo.getBank() + "/" + ObtainTypeEnum.CREDIT);
        log.info("CreditPreCheckProcess资方魔方配置项,{},{}", lendTransBo.getBank() + "/" + ObtainTypeEnum.CREDIT,JSONArray.toJSONString(obtainDateExpressionBos));
        if (CollectionUtils.isNotEmpty(obtainDateExpressionBos)) {
            //如果必须的数据则将其设置为授信失败并且处理并且记录失败结果
            JSONObject json = new JSONObject();
            for (ObtainDateExpressionBo obtainDateExpressionBo : obtainDateExpressionBos) {
                if (Boolean.TRUE.equals(obtainDateExpressionBo.getExist())) {
                    String jsonStr = JSONObject.toJSONString(dataJson.getJSONObject(obtainDateExpressionBo.getOutputKey()));
                    json = JSONObject.parseObject(jsonStr);
                    log.info("CreditPreCheckProcess#doBusiness,json = {}",json);
                    if (!dataJson.containsKey(obtainDateExpressionBo.getOutputKey()) || dataJson.get(obtainDateExpressionBo.getOutputKey()) == null
                            || json == null || json.size() == 0) {
                        return doFail(obtainDateExpressionBo, lendTransBo, processContext);
                    }
                    //判断行业投向&&营业执照，获取不到信息，放款失败
                    for (String s : obtainDateExpressionBo.getPreCheck()){
                        if (json.get(s) == null || StringUtils.isEmpty((String)json.get(s)) || errorCode.equals(json.get(s))){
                            return doFail(obtainDateExpressionBo, lendTransBo, processContext);
                        }
                    }
                }
            }
        }
        return next();
    }

    private ProcessResult doFail(ObtainDateExpressionBo obtainDateExpressionBo, LendTransBo lendTransBo, ProcessContext<LendTransBo> processContext) {
        lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                .uid(lendTransBo.getLendForm().getUid()).bank(lendTransBo.getLendForm().getBank())
                .applyNo(null).status(StatusEnum.FAIL)
                .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                .retMsg(obtainDateExpressionBo.getOutputKey() + "数据不存在,无法获取设置为放款失败")
                .build());
        processContext.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
        return next();
    }
}
