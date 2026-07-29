package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.bqd;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 个人贷款委托担保合同（青岛银行)
 */

@Slf4j
@Service
public class BqdGrdkdbhtESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> contractParams = Maps.newHashMap();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(lendForm.getUid());
        CardVo cardInfo = obtainCardService.getCardInfo(lendForm.getCreditCardNo());
        contractParams.put("userName", userApplyInfoResp.getName());
        contractParams.put("userIdNo", userApplyInfoResp.getIdentificationNo());
        contractParams.put("userMobile", userApplyInfoResp.getMobile());
        contractParams.put("contractNoNew", stageOrder.getLoanReceiptNo());
        contractParams.put("principle", String.valueOf(BigDecimal.valueOf(lendForm.getAmount())
                .divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP)));
        contractParams.put("stage", String.valueOf(lendForm.getTotalStage()));
        //每月应付担保费
        contractParams.put("shuhefuwufeiall", buildWarranty(stageOrderNo, lendForm.getUid()));
//        getFuWuFeiMeiqi(lendForm,stageOrder,contractParams);
        //开户行
        contractParams.put("repayCardBank", cardInfo.getBankName());
        contractParams.put("repayCardName", cardInfo.getBankName());
        contractParams.put("repayCardNo", cardInfo.getCardNo());
        contractParams.put("cardNo", cardInfo.getCardNo());
        contractParams.put("contactAddr", StringUtils.defaultIfBlank(userApplyInfoResp.getIdentAddress(), userApplyInfoResp.getAddress()));
        contractParams.put("userEmail", userApplyInfoResp.getEmail());
        contractParams.put("signDay", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        eSignMsg.setParam(contractParams);
        return eSignMsg;
    }

    /**
     * 从loan分期计划中获取总担保费金额
     *
     * @param stageOrderNo
     * @param uid
     * @return
     */
    public String buildWarranty(String stageOrderNo, String uid) {
        Integer  warrantyFee = resourceMappingTool.getWarrantyFeeNew(uid,stageOrderNo);
        return new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP).toString();
//        Map<String, String> ordersReq = new HashMap<>();
//        ordersReq.put("uid", uid);
//        ordersReq.put("orderNo", stageOrderNo);
//        ordersReq.put("includePlan", "true");
//        StageOrdersResp loanOrdersInfo = loanClient.getLoanOrdersInfo(ordersReq);
//
//        if (null != loanOrdersInfo && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList()) && loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())) {
//            Integer warrantyFee = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
//            return new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP).toString();
//        } else {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
//        }
    }
}
