package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.zybank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 中原银行-委托担保合同
 */
@Slf4j
@Service
public class ZybankWtdbhtESignService implements IESignMsgSendService {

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
        Integer  warrantyFee = resourceMappingTool.getWarrantyFeeNew(lendTransBo.getLendForm().getUid(),lendTransBo.getLendForm().getStageOrderNo());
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
        params.put("contractNoNew", order.getTransSerial());
        params.put("principle", amount.toString());
        params.put("stage", order.getTotalStage());
        params.put("shuhefuwufeiall", new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP).toString());
        params.put("repayCardName", repayCard.getBankName());
        params.put("repayCardNo", repayCard.getCardNo());
        params.put("contactAddr", userInfo.getIdentAddress());
        params.put("userEmail", userInfo.getEmail());
        params.put("signDay", new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(order.getBizDate()));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
