package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.aibankdcp;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * bxyhdcp.zsphdbh
 * 中世普惠担保-客户《个人委托担保合同》编码
 */
@Slf4j
@Service
public class AibankdcpDbhESignService implements IESignMsgSendService {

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
        log.info("AibankdcpDbhESignService{}", JSONObject.toJSONString(lendTransBo));
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("true").build();
        // 模版参数
        Map<String, Object> params = Maps.newHashMap();
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        // 借款人（甲方）
        params.put("userName", userInfo.getName());
        // 借款人身份证号
        params.put("userIdNo", userInfo.getIdentificationNo());
        // 贷款本金
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_UP);
        // 贷款本金
        params.put("principle", amount);
        // 还款期数
        params.put("stage", order.getTotalStage());
        // 第二条第1点，附件二，担保费共计
        params.put("shuhefuwufeiall", buildWarranty(stageOrderNo, lendForm.getUid()));
        // 签章年月日

        Date signDay = new Date();
        if (order.getBizDate() != null) {
            signDay = order.getBizDate();
        }
        String now = new SimpleDateFormat("yyyy年MM月dd日").format(signDay);
        params.put("signDay", now);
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
        Integer warrantyFee = resourceMappingTool.getWarrantyFeeNew(uid, stageOrderNo);
        return new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP).toString();
//        Map<String, String> ordersReq = new HashMap<>();
//        ordersReq.put("uid", uid);
//        ordersReq.put("orderNo", stageOrderNo);
//        ordersReq.put("includePlan", "true");
//        StageOrdersResp loanOrdersInfo = loanClient.getLoanOrdersInfo(ordersReq);
//
//        if (null != loanOrdersInfo
//                && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())
//                && (loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())
//                || loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(StagePlanStatusEnum.PAY_OFF.name())
//                || loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(IESignMsgSendService.LOAN_STAGE_ORDER_EXCEED))
//        ) {
//            Integer  warrantyFee = loanOrdersInfo.getOrdersInfoList().get(0).getOriginalOrderWarrantyFee() - loanOrdersInfo.getOrdersInfoList().get(0).getCouponWarrantyFeeDownAmount();;
//            return new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP).toString();
//        } else {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
//        }
    }

}
