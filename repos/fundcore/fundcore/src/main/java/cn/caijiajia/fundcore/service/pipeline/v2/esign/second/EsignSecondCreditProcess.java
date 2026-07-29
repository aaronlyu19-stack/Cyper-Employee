package cn.caijiajia.fundcore.service.pipeline.v2.esign.second;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.EsignSecondSign;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 需要回灌第一次授信成功的协议
 * Created by huangshimin on 2019-11-13.
 */
@Slf4j
@Component
public class EsignSecondCreditProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractLogService contractLogService;
    @Value("${aws.s3.bucketName.contract}")
    private String contractBucketName;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bankGatewayBucketName;
    @Autowired
    private ESignProducer eSignProducer;
    @Autowired
    private CommonService commonService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();
        String uid = lendTransBo.getLendForm().getUid();
        String orderNo = lendTransBo.getLendForm().getStageOrderNo();

        //获取到需要回灌的授信协议别名
        List<String> creditTempCode = eSignConfigs.getESignMappings().get(bank + "." + BizSupportEnum.CREDIT.name()).getInterfaceId()
                .stream().map(interfaceId -> eSignConfigs.getESignInfos().get(interfaceId))
                .filter(bankEsignInfo -> {
                    if (bankEsignInfo.getNeedRecharge() == null) {
                        return false;
                    }
                    return bankEsignInfo.getNeedRecharge();
                }).map(EsignConfig.BankEsignInfo::getTemplateCode)
                .collect(toList());

        if (CollectionUtils.isEmpty(creditTempCode)) {
            lendTransBo.setBizSupport(BizSupportEnum.LEND_END);
            return createSuccessProcessResult();
        }

        List<EsignSecondSign> creditContracts = new ArrayList<>();
        //需要取授信成功的第一笔订单的授信相关协议
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if (null != creditInfo && StatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            //获取到需要回灌的相关授信协议
            List<ContractLog> creditContractList = contractLogService.selectByOrderNoAndTemplateCodes(creditInfo.getUid(), creditTempCode);

            if (CollectionUtils.isEmpty(creditContractList)) {
                return createPausedProcessResult("授信协议未获取到");
            }

            creditContractList.forEach(creditLog -> {
                creditContracts.add(EsignSecondSign.builder()
                        .bizSerial(orderNo)
                        .templateCode(creditLog.getContractName())
                        .borrowerUid(uid)
                        .bucketName(contractBucketName)
                        .filePath(creditLog.getS3Path())
                        .build());
            });

            List<EsignSecondSign> creditSecondStatus = creditContracts.stream().filter(sign -> commonService.checkReChargeStatus(sign.getTemplateCode(), bank, orderNo)).collect(toList());

            if (creditSecondStatus.size() == creditContracts.size()) {
                lendTransBo.setBizSupport(BizSupportEnum.LEND_END);
                return createSuccessProcessResult();
            }

            List<EsignSecondSign> esignSecondSigns = new ArrayList<>();
            esignSecondSigns.addAll(creditContracts);

            //发回灌消息
            esignSecondSigns.forEach(eSignProducer::sendEsignSecond);
            return createPausedProcessResult("等待授信协议回灌完成");
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
