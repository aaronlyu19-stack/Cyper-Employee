package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.htbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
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

/**
 * @Description: 华通银行-贷款合同htyh_grwtdbht
 * @Author: zhanghua
 * @CreateDate: 2019-08-07 19:29
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-08-07 19:29
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
public class HtbankGrwtdbhtESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        Date signDay = stageOrderService.getBizDate(stageOrderNo);
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
        CardVo cardVo = obtainCardService.getCardInfo(lendForm.getCreditCardNo());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        BigDecimal amount = new BigDecimal(lendForm.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        Integer warranty = 0;
//        Map<String, String> map = new HashMap<>();
//        map.put("uid", lendForm.getUid());
//        map.put("orderNo", lendForm.getStageOrderNo());
//        map.put("includePlan", "true");
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        if (loanOrdersInfo == null || CollectionUtils.isEmpty(loanOrdersInfo.getOrdersInfoList())) {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
//        }
//        warranty = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
        warranty = resourceMappingTool.getWarrantyFeeNew(lendForm.getUid(),lendForm.getStageOrderNo());
        log.info("华通银行担保费：{}", warranty);
        BigDecimal warrantyAmt = new BigDecimal(warranty)
                .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        Map<String, Object> params = Maps.newHashMap();
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userName", userInfo.getName());
        params.put("userEmail", userInfo.getEmail());
        params.put("userMobile", userInfo.getMobile());
        params.put("orderNo", stageOrderNo);
        params.put("principle", amount);
        params.put("stage", lendForm.getTotalStage());
        params.put("shuhefuwufeiall", warrantyAmt);
        params.put("contactAddr", userInfo.getIdentAddress());
        params.put("repayCardNo", cardVo.getCardNo());
        params.put("repayCardName", cardVo.getBankName());
        params.put("loanOrderNumber",lendTransBo.getLendProcess().getLendResult().getContractNo());
        params.put("loanNo",lendTransBo.getLendProcess().getLendResult().getContractNo());
        params.put("signDay",new SimpleDateFormat("yyyy年MM月dd日").format(signDay));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
