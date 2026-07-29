package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Component
public class SyxjCreditCheckProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Autowired
    private ContractTransitService contractTransitService;
    /**
     * ALLINPAY: 通联
     * BAOFOOPAY： 宝付
     */
    private static List<String> DEFAULT_CHANNEL = Lists.newArrayList("ALLINPAY", "BAOFOOPAY");

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        JSONObject dataJson = new JSONObject();
        LprQueryResult lprInfo = defaultLprInfoResolveService.getLprInfo(lendForm.getBank());
        //利率
        String feeRate = configurationService.getInterestRate(lendForm.getBank(), lendForm.getAssetId());
        //获取支付协议号
        dataJson.put("channelInfo", getContractNo(lendForm.getDebitCardNo()));
        dataJson.put("lprInfo", lprInfo);
        dataJson.put("syxjFeeRate", feeRate);
        if (lendTransBo.getDataJson() != null) {
            lendTransBo.getDataJson().putAll(dataJson);
        } else {
            lendTransBo.setDataJson(dataJson);
        }
        if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank())){
            //设置协议传输节点，衔接标准协议流程
            processContext.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT.name());
            processContext.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
            processContext.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    private PaymentContractNoResp getContractNo(String cardNo) {
        List<PaymentContractNoResp> contractNos = paymentFeignClient.getContractNosByCardNo(cardNo);
        if (CollectionUtils.isEmpty(contractNos)) {
            return null;
        }

        List<PaymentContractNoResp> contractNoList = contractNos.stream().filter(contractNoResp -> DEFAULT_CHANNEL.contains(contractNoResp.getChannel())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(contractNoList)) {
            return null;
        }
        //默认取通联
        for (PaymentContractNoResp contractNoResp : contractNoList) {
            if (contractNoResp.getChannel().equals("ALLINPAY")) {
                return contractNoResp;
            }
        }
        return contractNoList.get(0);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
