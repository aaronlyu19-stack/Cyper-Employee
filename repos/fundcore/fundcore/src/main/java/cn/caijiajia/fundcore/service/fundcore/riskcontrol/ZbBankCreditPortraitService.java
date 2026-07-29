package cn.caijiajia.fundcore.service.fundcore.riskcontrol;

import cn.caijiajia.bankgateway.common.form.ApplyCreditPortraitForm;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.resp.ApplyCreditPortraitResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @desc ：联合建模 征信查询
 * @auth ：majc
 * @date ：2023/9/13
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.ZBBANK)
public class ZbBankCreditPortraitService implements ICreditPortraitService {
    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private Configs configs;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public CreditPortraitStatusEnum queryPortraitStatus(String uid) {
        List<CreditPortrait> creditPortraits = creditPortraitService.listByUid(uid);

        if (CollectionUtils.isNotEmpty(creditPortraits)) {
            boolean match = creditPortraits.stream().filter(v -> {
                String orderNo = v.getRsv2();
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                return stageOrder == null;
            }).anyMatch(v -> CreditPortraitStatusEnum.SUCCESS.name().equals(v.getStatus()));
            return match ? CreditPortraitStatusEnum.SUCCESS : CreditPortraitStatusEnum.FAIL;
        }
        return CreditPortraitStatusEnum.UNKNOWN;
    }

    @Override
    public Object creditPortrait(ApplyCreditPortraitForm params) {
        DbKeyThreadlocalStore.setBankThreadLocal(params.getBank());
        List<CreditPortrait> creditPortraits = creditPortraitService.listByUid(params.getUid());
        if (creditPortraits.stream().anyMatch(v -> !Arrays.asList(CreditPortraitStatusEnum.SUCCESS.name(), CreditPortraitStatusEnum.FAIL.name()).contains(v.getStatus()))) {
            throw new RuntimeException("存在未终态的征信记录");
        }
        CreditPortraitWithBLOBs creditPortrait = creditPortraitService.queryCreditPortraitWithBlobsByLawId(params.getLawId());
        CreditPortraitStatusEnum creditPortraitStatusEnum = Optional.ofNullable(creditPortrait).map(portrait -> CreditPortraitStatusEnum.valueOf(portrait.getStatus()))
                .orElse(CreditPortraitStatusEnum.UNCREATED);
        switch (creditPortraitStatusEnum) {
            case SUCCESS:
                return successCreditPortraitStrategy(params, creditPortrait);
            case FAIL:
                return failCreditPortraitStrategy(params, creditPortrait);
            case UNCREATED:
                return unExistCreditPortraitStrategy(params, creditPortrait);
            default:
                return defaultCreditPortraitStrategy(params, creditPortrait);
        }
    }


    public ApplyCreditPortraitResp successCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait) {
        return buildCreditPortraitResult(false, null, creditPortrait.getRespInfo(), creditPortrait.getStatus());
    }

    public ApplyCreditPortraitResp failCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait) {
        return buildCreditPortraitResult(false, creditPortrait.getMessage(), creditPortrait.getRespInfo(), creditPortrait.getStatus());
    }

    public ApplyCreditPortraitResp unExistCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait) {
        LendTransBo lendTransBo = buildLendTransBo(params);
        creditPortraitService.saveCreditPortrait(lendTransBo, params.getLawId(), new JSONObject());
        runCreditPortraitBizFlow(lendTransBo);
        return buildCreditPortraitResult(true, null, null, null);
    }

    public ApplyCreditPortraitResp defaultCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait) {
        return buildCreditPortraitResult(true, creditPortrait.getMessage(), creditPortrait.getRespInfo(), creditPortrait.getStatus());
    }

    protected ApplyCreditPortraitResp buildCreditPortraitResult(boolean needQuery, String returnMsg, String reportData, String status) {
        Map<String, Integer> status2Result = new HashMap<>();
        status2Result.put(CreditPortraitStatusEnum.SUCCESS.name(), 0);
        status2Result.put(CreditPortraitStatusEnum.FAIL.name(), 1);
        ApplyCreditPortraitResp creditPortraitResult = ApplyCreditPortraitResp.builder()
                .needQuery(needQuery)
                .returnMsg(returnMsg)
                .reportData(reportData)
                .result(status2Result.get(status))
                .refuseSource("0")
                .build();

        return creditPortraitResult;
    }

    protected void runCreditPortraitBizFlow(LendTransBo lendTransBo) {
        Map<String, String> uniteRiskControlBsKey = configs.getUniteRiskControlBsKey();
        String bsKey = uniteRiskControlBsKey.get(lendTransBo.getBank());
        bizFlowFactory.runBizFlow(lendTransBo.getBank(), bsKey, lendTransBo.getLendForm().getBizSerial(), Maps.newHashMap(), lendTransBo);
    }

    protected LendTransBo buildLendTransBo(ApplyCreditPortraitForm params) {
        LendForm lendForm = new LendForm();
        lendForm.setUid(params.getUid());
        lendForm.setBank(params.getBank());
        lendForm.setIdNo(params.getCertNo());
        lendForm.setCustName(params.getName());
        String bizSerial = UUID.randomUUID().toString();
        lendForm.setBizSerial(bizSerial);
        JSONObject dataJson = new JSONObject();
        LendProcessParam lendProcessParam = new LendProcessParam();
        return LendTransBo.builder().lendForm(lendForm).bank(params.getBank()).applyCreditPortraitForm(params).lendProcess(lendProcessParam).bizSupport(BizSupportEnum.CREDIT_PORTRAIT).dataJson(dataJson).build();
    }

    /**
     * 联合风控查询
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public UserRegisterResult userCreditPortraitQuery(LendTransBo lendTransBo) {

        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.LEND_FORM, lendTransBo.getLendForm());
        dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        dataJson.put(GwParamKeyConstant.IMAGE, lendTransBo.getImagesFile());
        dataJson.put(GwParamKeyConstant.TOKEN, lendTransBo.getAccessToken());
        dataJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getDataJson().getString("applyNo"));

        return fundGatewayAdaptor.sendMsg(lendTransBo.getLendForm().getBank(), TransCodeEnum.UNITE_RISK_CONTROL,
                JSONObject.toJSONString(dataJson), UserRegisterResult.class);
    }

    @Override
    public void syncHBAuditStatus(String uid, String bank) {


    }
}
