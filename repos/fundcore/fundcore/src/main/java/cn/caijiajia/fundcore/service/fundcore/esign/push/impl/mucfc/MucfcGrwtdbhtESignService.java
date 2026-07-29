package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.mucfc;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 中世普惠担保-客户《个人委托担保合同》编码
 */
@Slf4j
@Service
public class MucfcGrwtdbhtESignService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private StagePlanService stagePlanService;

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
        // 个人额度借款支用单编号
//        params.put("contractNoNew", stageOrderNo);
        // 贷款本金
        params.put("principle", MoneyUtil.fen2YuanString(lendForm.getAmount()));
        // 还款期数
        params.put("stage", order.getTotalStage());
        // 担保费共计（元）
        params.put("shuhefuwufeiall", buildWarranty(stageOrderNo, lendForm.getUid()));
        // 分期信息
        List<StagePlan> stagePlan = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        Calendar cal = Calendar.getInstance();
        cal.setTime(stagePlan.get(0).getRepayDate());

        // 还款日
        params.put("repaymentDay", cal.get(Calendar.DAY_OF_MONTH));
        // 借款人邮箱
        params.put("userEmail", userInfo.getEmail());
        // 签章年月日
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
//        log.info("mucfc 担保费用： {}", JSONObject.toJSON(loanOrdersInfo));
//
//        if (null != loanOrdersInfo && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList()) && LEND_STATUS_LIST.contains(loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus())) {
//            Integer warrantyFee = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
//            return new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP).toString();
//        } else {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
//        }
    }

}
