package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.bobank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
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
 * 个人借款合同（hb生成，蓝海回传）--放款前
 */
@Slf4j
@Service
public class BoBankJkhtESignService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private ObtainCardService obtainCardService;

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;

    @Autowired
    private Configs configs;


    /**
     * 借款用途
     */
    public static Map<String, String> LOAN_PURPOSE = Maps.newHashMap();

    static {
        LOAN_PURPOSE.put("1", "装修");
        LOAN_PURPOSE.put("2", "婚庆");
        LOAN_PURPOSE.put("3", "婚庆");
        LOAN_PURPOSE.put("4", "婚庆");
        LOAN_PURPOSE.put("5", "租房");
        LOAN_PURPOSE.put("6", "旅游支出");
        LOAN_PURPOSE.put("7", "手机数码");
        LOAN_PURPOSE.put("8", "医疗支出");
    }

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

        // 协议编号规则：按还呗规则填充，协议编号通过放款接口传给行方
        params.put("contractNoNew", StringUtils.replaceAll(lendForm.getBizSerial(), "-", ""));
        // 借款人姓名
        params.put("userName", userInfo.getName());
        // 身份证号码
        params.put("userIdNo", userInfo.getIdentificationNo());
        // 借款人住址
        params.put("contactAddr", userInfo.getIdentAddress());
        // 借款人手机号
        params.put("userMobile", userInfo.getMobile());
        // 借款人电子邮箱
        params.put("userEmail", userInfo.getEmail());
        // 放款卡
        CardVo creditCardVo = obtainCardService.getCardInfo(order.getLendCardNo());
        // 借款人收款银行账号
        params.put("lendCardNo", creditCardVo.getCardNo());
        // 借款人收款银行名称
        params.put("bankName", creditCardVo.getBankName());
        // 贷款总金额（本金）
        params.put("principle", MoneyUtil.fen2YuanString(lendForm.getAmount()));
        // 借款金额大写
        params.put("capitalPrinciple", FeeToMaxUtils.change(Double.parseDouble(MoneyUtil.fen2YuanString(lendForm.getAmount()))));
        // 对应蓝海的借款用途
        params.put("loanUse", LOAN_PURPOSE.get(lendForm.getComUseType()) != null ? LOAN_PURPOSE.get(lendForm.getComUseType()) : "其他");
        // 还款期数
        params.put("stage", order.getTotalStage());
        // 借款日日期：客户在平台上签署合同的日期 || 借款人日期：还呗推送给行方的日期，应是同一天
        params.put("signDay", new SimpleDateFormat("yyyy年MM月dd日").format(new Date()));

        Map<String, String> fundInterestRate = configs.getFundInterestRate();
        String interestRateStr = fundInterestRate.get("BOBANK");
        BigDecimal interestRate = new BigDecimal(interestRateStr).multiply(new BigDecimal("100"));
        // LPR浮动费率信息
        LprQueryResult lprResult = defaultLprInfoResolveService.getLprInfo("AIBANK");
        // 发布日期
        String publishDate = lprResult.getPublishDate();
        params.put("publishDate", DateUtils.dateToString(DateUtils.stringToDate(publishDate), DateStyle.YYYY_MM_DD_CN));
        // 基础费率
        String baseRateStr = lprResult.getBaseRate();
        BigDecimal baseRate = new BigDecimal(baseRateStr).multiply(new BigDecimal("100")).setScale(2,BigDecimal.ROUND_HALF_DOWN);
        params.put("quotationrate", baseRate);
        // 浮动费率
        BigDecimal floatRate = interestRate.subtract(baseRate).multiply(new BigDecimal(100)).setScale(0);
        params.put("interestrate", floatRate);

        eSignMsg.setParam(params);

        return eSignMsg;
    }
}
