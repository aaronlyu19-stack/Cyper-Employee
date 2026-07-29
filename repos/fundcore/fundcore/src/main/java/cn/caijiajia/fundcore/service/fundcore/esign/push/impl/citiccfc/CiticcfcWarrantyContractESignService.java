package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.citiccfc;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * Created by huangshimin on 2019-06-23.
 */
@Slf4j
@Service
public class CiticcfcWarrantyContractESignService implements IESignMsgSendService {


    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Value("${aws.s3.bucketName.contract}")
    private String contractBucket;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private ObtainDataService obtainDataService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
//        Map<String, String> map = new HashMap<>(3);
//        map.put("uid", lendForm.getUid());
//        map.put("orderNo", lendForm.getStageOrderNo());
//        map.put("includePlan", "true");
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
        Integer warrantyFee = resourceMappingTool.getWarrantyFeeNew(lendForm.getUid(),lendForm.getStageOrderNo());
        log.info("CiticcfcWarrantyContractESignService-loanOrdersInfo,{}",warrantyFee);
//        if (null != loanOrdersInfo && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList()) && LEND_STATUS_LIST.contains(loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus())) {
//            warrantyFee = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
//        } else {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE,ErrorResponse.CONTRACT_GEN_ERR_MSG);
//        }

        CardVo cardInfo = obtainDataService.getCardInfo(lendForm.getDebitCardNo());


        //TODO 检查协议是否存在，存在就覆盖——针对中信对客还款计划错误，修复
        String fileName = "esign/citiccfc_wtdbht/" + stageOrderNo + ".pdf";
        String repair = "false";
        if (s3Service.doesObjectExist(contractBucket, fileName)) {
            repair = "true";
        }

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair(repair).build();
        Map<String, Object> params = Maps.newHashMap();
        BigDecimal amount = new BigDecimal(order.getAmount())
                .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userMobile", userInfo.getMobile());
        params.put("contractNoNew", stageOrderNo);
        params.put("principle", amount.toString());
        params.put("stage", order.getTotalStage());
        params.put("contactAddr", StringUtils.isNotBlank(userInfo.getIdentAddress()) ? userInfo.getIdentAddress() : userInfo.getAddress());
        params.put("userEmail", userInfo.getEmail());
        params.put("shuhefuwufeiall", new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP).toString());
        params.put("repaymentDay", new DateTime().getDayOfMonth());
        params.put("repayCardName", cardInfo.getBankName());
        params.put("repayCardNo", lendForm.getDebitCardNo());
        params.put("signDay", new SimpleDateFormat("yyyy年MM月dd日").format(new Date()));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
