package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.hamibank;

import cn.caijiajia.bankgateway.common.bo.GetLoanUseResp;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 哈密银行借款合同
 * Created by huangshimin on 2020-02-14.
 */
@Slf4j
@Service
public class HamiLoanContractESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private Configs configs;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        List<String> stringList = new ArrayList<>();
        if (configs.getBankAssetidList().containsKey(order.getFund())) {
            stringList = configs.getBankAssetidList().get(order.getFund());
        }

        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair(stringList.contains(stageOrderNo) ? "true" : "false").build();
        Map<String, Object> params = Maps.newHashMap();
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);

        String hamiRate = configurationService.getInterestRate(lendForm.getBank(), lendForm.getAssetId());
        log.info("哈密资金成本利率:{}", hamiRate);

        LprQueryResult lprInfo = defaultLprInfoResolveService.getLprInfo(BankEnum.AIBANK.name());
        if (null == lprInfo || StringUtils.isBlank(lprInfo.getBaseRate())) {
            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
        }
        String baseRate = lprInfo.getBaseRate();
        BigDecimal baseRateValue = new BigDecimal(baseRate).multiply(BigDecimal.valueOf(100));
        BigDecimal lprRate = new BigDecimal(hamiRate).subtract(baseRateValue);
        //借款用途映射
        List<GetLoanUseResp> loanUseResps = configs.getLoanUseConfig().get(lendTransBo.getBank());
        if (CollectionUtils.isEmpty(loanUseResps)) {
            loanUseResps = configs.getLoanUseConfig().get("DEFAULT");
        }
        String respInfo = order.getRespInfo();
        log.info("respInfo内容是:{}", respInfo);
        LendProcessParam lendProcessParam = JSON.parseObject(respInfo, LendProcessParam.class);
        log.info("lendProcessParam内容是:{},{}", lendProcessParam, lendProcessParam.getComUseType());
        String useType = loanUseResps.stream().filter(use -> use.getKey().equals(lendProcessParam.getComUseType()))
                .findFirst().orElse(GetLoanUseResp.builder().label("其他消费").build()).getLabel();
        log.info("useType内容是:{}", useType);
        params.put("loanUsage", useType);
        params.put("lendCardNo", order.getLendCardNo());
        params.put("contractNoNew", stageOrderNo);
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userMobile", userInfo.getMobile());
        params.put("userEmail", userInfo.getEmail());
        params.put("stage", order.getTotalStage());
        params.put("contactAddr", StringUtils.isNotEmpty(userInfo.getIdentAddress()) ? userInfo.getIdentAddress() : userInfo.getAddress());
        params.put("principle", amount);
        params.put("loanEndDate", new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(new DateTime(order.getBizDate()).plusMonths(order.getTotalStage()).toDate()));
        params.put("quotationrate", String.valueOf(baseRateValue));
        params.put("interestrate", String.valueOf(lprRate.multiply(BigDecimal.valueOf(100))));
        params.put("signDay", new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(order.getBizDate()));
        // 新增货款利率
        params.put("feeRate", hamiRate);
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
