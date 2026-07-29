package cn.caijiajia.fundcore.service.fundcore.riskcontrol;

import cn.caijiajia.bankgateway.common.form.ApplyCreditPortraitForm;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static cn.caijiajia.fundcore.constant.CommonConstant.FUND_CORE;

@Component
public class DefaultCreditPortraitStrategy implements ICreditPortraitStrategy {

    @Autowired
    protected Configs configs;

    @Autowired
    protected BizFlowFactory bizFlowFactory;

    @Autowired
    protected CreditPortraitService creditPortraitService;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    public Object successCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait) {
        return buildCreditProtraitResult(false, null, creditPortrait.getRespInfo(), creditPortrait.getStatus(), creditPortrait.getRsv2());
    }

    @Override
    public Object failCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait) {
        return buildCreditProtraitResult(false, creditPortrait.getMessage(), creditPortrait.getRespInfo(), creditPortrait.getStatus(), creditPortrait.getRsv2());
    }

    @Override
    public Object unexistCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait) {
        LendTransBo lendTransBo = buildLendTransBo(params);
        creditPortraitService.creditPortrait(lendTransBo);
        runCreditProtraitBizFlow(lendTransBo);
        return buildCreditProtraitResult(true, null, null, null, null);
    }

    @Override
    public Object defaultCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait) {
        return buildCreditProtraitResult(true, creditPortrait.getMessage(), creditPortrait.getRespInfo(), creditPortrait.getStatus(), creditPortrait.getRsv2());
    }

    protected Object buildCreditProtraitResult(boolean needQuery, String returnMsg, String reportData, String status, String refuseSource) {
        Map creditPortraitResult = new HashMap<String, Object>(4);
        creditPortraitResult.put("needQuery", needQuery);
        creditPortraitResult.put("returnMsg", returnMsg);
        creditPortraitResult.put("reportData", reportData);
        Optional.ofNullable(status).ifPresent(st -> {
            if (CreditPortraitStatusEnum.SUCCESS.toString().equals(st)) {
                creditPortraitResult.put("result", 0);
            } else if (CreditPortraitStatusEnum.FAIL.toString().equals(st)) {
                creditPortraitResult.put("result", 1);
                if (StringUtils.isNotBlank(refuseSource) && DbKeyThreadlocalStore.getBankThreadLocal().equals(refuseSource)) {
                    creditPortraitResult.put("refuseSource", 0);
                } else if (StringUtils.isNotBlank(refuseSource) && FUND_CORE.equals(refuseSource)) {
                    creditPortraitResult.put("refuseSource", "1");
                }
            }
        });
        return creditPortraitResult;
    }

    protected void runCreditProtraitBizFlow(LendTransBo lendTransBo) {
        Map<String, String> uniteRiskControlBsKey = configs.getUniteRiskControlBsKey();
        String bsKey = uniteRiskControlBsKey.get(lendTransBo.getBank());
        bizFlowFactory.runBizFlow(lendTransBo.getBank(), bsKey, lendTransBo.getLendForm().getBizSerial(), Maps.newHashMap(), lendTransBo);
    }

    protected LendTransBo buildLendTransBo(ApplyCreditPortraitForm params) {
        String applyNo = sequenceUtil.getSeqNo(params.getBank(), BizSupportEnum.UNITE_RISK_CONTROL);
        LendForm lendForm = new LendForm();
        lendForm.setUid(params.getUid());
        lendForm.setBank(params.getBank());
        lendForm.setDebitCardNo(params.getCertNo());
        String bizSerial = UUID.randomUUID().toString();
        lendForm.setBizSerial(bizSerial);
        JSONObject dataJson = new JSONObject();
        Map<String, Object> dataMap = configs.getBankProperties().get(params.getBank());
        Optional.ofNullable(dataMap).ifPresent(map -> dataJson.putAll(map));
        if(BankEnum.SRCBANK.toString().equals(params.getBank())){
            JSONObject srcbData=new JSONObject();
            srcbData.put("isQuery","0");
            dataJson.putAll(srcbData);
        }
        LendProcessParam lendProcessParam = new LendProcessParam();
        Optional.ofNullable(applyNo).ifPresent(value -> lendProcessParam.setCreditApplyNo(value));
        return LendTransBo.builder().lendForm(lendForm).bank(params.getBank()).lendProcess(lendProcessParam).bizSupport(BizSupportEnum.CREDIT_PORTRAIT).dataJson(dataJson).build();
    }
}
