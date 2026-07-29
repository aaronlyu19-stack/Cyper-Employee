package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.htbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ESignSourceEnum;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Description: 华通银行-个人消费贷合同htyh_grxfdkht
 * @Author: zhanghua
 * @CreateDate: 2019-08-07 19:29
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-08-07 19:29
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
public class HtbankGrxfdkhtESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;
    /**
     * 借款用途
     */
    public static Map<String, String> LOAN_PURPOSE = Maps.newHashMap();

    public static Map<String, String> PURPOSE = Maps.newHashMap();

    static {
        LOAN_PURPOSE.put("1", "8");
        LOAN_PURPOSE.put("3", "12");
        LOAN_PURPOSE.put("4", "10");
        LOAN_PURPOSE.put("8", "11");
    }

    static {
        PURPOSE.put("1", "教育");
        PURPOSE.put("2", "装修");
        PURPOSE.put("3", "家用电器");
        PURPOSE.put("4", "手机数码");
        PURPOSE.put("5", "旅游");
        PURPOSE.put("6", "婚庆");
        PURPOSE.put("7", "汽车周边");
        PURPOSE.put("8", "装修房屋");
        PURPOSE.put("9", "购置大宗消费品");
        PURPOSE.put("10", "支付教育支出");
        PURPOSE.put("11", "支付医疗支出");
        PURPOSE.put("12", "支付旅游支出");
        PURPOSE.put("13", "支付其他消费款");
    }

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        Date signDay = new Date();
        if (order != null) {
            signDay = order.getBizDate();
        }
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        BigDecimal amount = new BigDecimal(lendForm.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        List<StagePlan> stagePlan = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        stagePlan.sort(Comparator.comparing(StagePlan::getStageNo));
        Map<String, Object> params = Maps.newHashMap();
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userMobile", userInfo.getMobile());
        params.put("loanUse", PURPOSE.get(LOAN_PURPOSE.get(lendForm.getComUseType()) != null ? LOAN_PURPOSE.get(lendForm.getComUseType()) : "13"));
        params.put("loanUsage",PURPOSE.get(LOAN_PURPOSE.get(lendForm.getComUseType()) != null ? LOAN_PURPOSE.get(lendForm.getComUseType()) : "13"));
        params.put("signDay", new SimpleDateFormat("yyyy年MM月dd日").format(signDay));
        params.put("principle", amount);
        params.put("capitalPrinciple", FeeToMaxUtils.change(amount.doubleValue()));
        params.put("stage", lendForm.getTotalStage());
        params.put("loanStartDate", DateUtils.dateToString(signDay, DateStyle.YYYY_MM_DD_CN));
        params.put("loanEndDate", DateUtils.dateToString(stagePlan.get(stagePlan.size() - 1).getRepayDate(), DateStyle.YYYY_MM_DD_CN));
        params.put("loanOrderNumber", lendTransBo.getLendProcess().getLendResult().getContractNo());
        params.put("loanNo",lendTransBo.getLendProcess().getLendResult().getContractNo());
        String lprNo = lendTransBo.getLendProcess().getLendResult().getLpr();
        params.put("interestrate", lprNo != null ? new BigDecimal(lprNo).setScale(2, RoundingMode.HALF_UP).doubleValue() : 0);
        params.put("guaranteeCutQuotationRate",lprNo != null ? new BigDecimal(lprNo).setScale(2, RoundingMode.HALF_UP).doubleValue() : 0);
        String feeRate=configurationService.getInterestRate(lendForm.getBank(), lendForm.getAssetId());
        if(order!=null&&order.getFundInterestRate()!=null){
            feeRate=order.getFundInterestRate().toString();
        }
        params.put("feeRate", feeRate);
        params.put("irrFeeRate",String.valueOf(lendTransBo.getLendForm().getAnnualFeeRate().setScale(2, BigDecimal.ROUND_HALF_EVEN)));//对客利率
        params.put("lendCardNo",order.getLendCardNo());//借款卡号
        //借款卡信息
        CardVo lendCardInfo = resourceMappingTool.getCardNo(order.getLendCardNo(), Lists.newArrayList(ESignSourceEnum.LEND_CARD));
        params.put("lendCardName",lendCardInfo.getCardName());//借款卡名称
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
