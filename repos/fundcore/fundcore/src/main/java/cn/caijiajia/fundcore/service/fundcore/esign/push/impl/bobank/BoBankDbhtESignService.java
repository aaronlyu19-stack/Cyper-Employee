package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.bobank;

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
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 个人贷款委托担保合同
 */
@Slf4j
@Service
public class BoBankDbhtESignService implements IESignMsgSendService {

    @Autowired
    private ObtainCardService obtainCardService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;


    @Autowired
    private ResourceMappingTool resourceMappingTool;

    /**
     * 封装ESign消息
     *
     * @param bankESignInfo
     * @return
     */
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());

        // 模版参数
        Map<String, Object> params = Maps.newHashMap();
        // 借款人姓名
        params.put("userName", userInfo.getName());
        // 借款人身份证号
        params.put("userIdNo", userInfo.getIdentificationNo());
        // 借款人手机号
        params.put("userMobile", userInfo.getMobile());
        // 借款合同编号
        params.put("contractNoNew", StringUtils.replaceAll(lendForm.getBizSerial(), "-", ""));
        // 贷款金额
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_UP);
        // 贷款金额
        params.put("principle", amount);
        // 还款期数
        params.put("stage", order.getTotalStage());
        // 应付担保费用
        params.put("shuhefuwufeiall", buildWarranty(stageOrderNo, lendForm.getUid()));
        // 还款卡
        CardVo creditCardVo = obtainCardService.getCardInfo(lendForm.getDebitCardNo());
        // 还款卡账号
        params.put("repayCardNo", creditCardVo.getCardNo());
        // 还款卡开户银行名称
        params.put("repayCardName", creditCardVo.getBankName());
        // 借款人地址
        params.put("contactAddr", userInfo.getIdentAddress());
        // 借款人客户邮箱
        params.put("userEmail", userInfo.getEmail());
        // 合同签订时间
        params.put("signDay", new SimpleDateFormat("yyyy年MM月dd日").format(new Date()));
        eSignMsg.setParam(params);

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
