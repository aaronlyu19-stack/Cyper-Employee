package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.fuqicbhb;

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
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@Slf4j
@Service
public class FuqicbhbDbhtContractEsignService implements IESignMsgSendService {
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
        Integer warranty = 0;
//        Map <String, String> map = new HashMap<>();
//        map.put("uid", lendForm.getUid());
//        map.put("orderNo", lendForm.getStageOrderNo());
//        map.put("includePlan", "true");
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        if (loanOrdersInfo == null || CollectionUtils.isEmpty(loanOrdersInfo.getOrdersInfoList())) {
//            throw new cn.caijiajia.framework.exceptions.CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
//        }
//        warranty = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
        warranty = resourceMappingTool.getWarrantyFeeNew(lendForm.getUid(),lendForm.getStageOrderNo());
        log.info("福琪金协议保费：{}", warranty);
        Map <String, Object> params = Maps.newHashMap();
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo).borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        BigDecimal warrantyAmt = new BigDecimal(warranty).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo deditCardVo = obtainCardService.getCardInfo(order.getLendCardNo());
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userMobile", userInfo.getMobile());
        params.put("contractNoNew", stageOrderNo);
        params.put("principle", amount.toString());
        params.put("stage", order.getTotalStage());
        params.put("shuhefuwufeiall", warrantyAmt.toString());
        params.put("repayCardName", deditCardVo.getBankName());
        params.put("repayCardNo", deditCardVo.getCardNo());
        params.put("contactAddr", userInfo.getIdentAddress());
        params.put("userEmail", userInfo.getEmail());
        params.put("signDay", new SimpleDateFormat("yyyy年MM月dd日").format(new Date()));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
