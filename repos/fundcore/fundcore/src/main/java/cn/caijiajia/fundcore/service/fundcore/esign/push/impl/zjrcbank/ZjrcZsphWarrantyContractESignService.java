package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.zjrcbank;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 *
 * 紫金中世普慧担保协议
 *
 * Created by huangshimin on 2021-09-26.
 */
@Slf4j
@Service
public class ZjrcZsphWarrantyContractESignService implements IESignMsgSendService {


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
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
//        Map<String, String> map = new HashMap<>(3);
//        map.put("uid", lendForm.getUid());
//        map.put("orderNo", lendForm.getStageOrderNo());
//        map.put("includePlan", "true");
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        Integer warrantyFee = 0;
//        if (null != loanOrdersInfo && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList()) && LEND_STATUS_LIST.contains(loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus())) {
//            warrantyFee = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
//        } else {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE,ErrorResponse.CONTRACT_GEN_ERR_MSG);
//        }
        Integer warrantyFee = resourceMappingTool.getWarrantyFeeNew(lendForm.getUid(),lendForm.getStageOrderNo());
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo repayCard = obtainCardService.getCardInfo(lendForm.getDebitCardNo());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> params = Maps.newHashMap();
        BigDecimal amount = new BigDecimal(order.getAmount())
                .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userMobile", userInfo.getMobile());
        params.put("contractNoNew", stageOrderNo);
        params.put("principle", amount.toString());
        params.put("stage", order.getTotalStage());
        params.put("contactAddr", userInfo.getIdentAddress());
        params.put("userEmail", userInfo.getEmail());
        params.put("repayCardName", repayCard.getBankName());
        params.put("repayCardNo", repayCard.getCardNo());
        params.put("shuhefuwufeiall", new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP).toString());
        params.put("signDay", DateUtils.dateToString(order.getBizDate() !=null ? order.getBizDate() : new Date(), DateStyle.YYYY_MM_DD_CN));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}