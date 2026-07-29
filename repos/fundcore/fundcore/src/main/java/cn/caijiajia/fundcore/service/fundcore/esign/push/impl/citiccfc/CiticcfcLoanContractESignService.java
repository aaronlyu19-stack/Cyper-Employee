package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.citiccfc;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.AssetIdConstant.CITICCFC_APICHANNEL;

/**
 * Created by huangshimin on 2019-06-23.
 */
@Slf4j
@Service
public class CiticcfcLoanContractESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private ConfigurationService configurationService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        Date currentDate = new Date();
        if (order.getBizDate() != null) {
            currentDate = order.getBizDate();
        }
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo deditCardVo = obtainCardService.getCardInfo(order.getLendCardNo());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> params = Maps.newHashMap();
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        params.put("contractNoNew", stageOrderNo);
        params.put("orderNo", stageOrderNo);
        params.put("signDate", new SimpleDateFormat("yyyy年MM月dd日").format(currentDate));
        params.put("signDay", new SimpleDateFormat("yyyy年MM月dd日").format(currentDate));
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        // 当身份证地址为空时，填lbs地址
        params.put("contactAddr", StringUtils.isNotBlank(userInfo.getIdentAddress()) ? userInfo.getIdentAddress() : userInfo.getAddress());
        params.put("userMobile", userInfo.getMobile());
        params.put("capitalPrinciple", FeeToMaxUtils.change(amount.doubleValue()));
        params.put("principle", amount);
        params.put("loanUse", getPurpose(lendTransBo));
        params.put("loanUsage", getPurpose(lendTransBo));

        params.put("loanStartDate", new SimpleDateFormat("yyyy年MM月dd日").format(currentDate));
        params.put("loanEndDate", new SimpleDateFormat("yyyy年MM月dd日").format(new DateTime(currentDate).plusMonths(order.getTotalStage()).toDate()));

        String feeRate=configurationService.getInterestRateByPeriods(lendForm.getBank(),lendForm.getAssetId(), lendForm.getTotalStage());


        LprQueryResult lprInfo = defaultLprInfoResolveService.getLprInfo(lendForm.getBank());
        if (null == lprInfo || StringUtils.isBlank(lprInfo.getBaseRate())) {
            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
        }
        String baseRate = lprInfo.getBaseRate();
        if (order != null && order.getFundInterestRate() != null) {
            feeRate = order.getFundInterestRate().toString();
        }
        BigDecimal interestrate = new BigDecimal(feeRate).subtract(new BigDecimal(baseRate).multiply(BigDecimal.valueOf(100))).setScale(2, BigDecimal.ROUND_HALF_UP);
        params.put("feeRate", feeRate);
        params.put("dailyRate", new BigDecimal(feeRate).divide(BigDecimal.valueOf(360), 6, BigDecimal.ROUND_HALF_UP));
        params.put("stage", order.getTotalStage());
        params.put("bankPlanRepayDate1", new SimpleDateFormat("yyyy年MM月dd日").format(new DateTime(currentDate).plusMonths(1).toDate()));
        params.put("repaymentDay", new DateTime(currentDate).getDayOfMonth());
        params.put("lendCardNo", deditCardVo.getCardNo());
        params.put("lendCardName", deditCardVo.getBankName());
        params.put("repayCardNo", deditCardVo.getCardNo());
        params.put("repayCardName", deditCardVo.getBankName());
        //增加中信lpr利率
        params.put("interestrate", String.valueOf(interestrate));
        //对客利率
        params.put("irrFeeRate",String.valueOf(lendForm.getAnnualFeeRate()));

        eSignMsg.setParam(params);
        return eSignMsg;
    }

    // 得到借款用途
    public String getPurpose(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        if (CITICCFC_APICHANNEL.equals(lendTransBo.getLendForm().getAssetId())) {
            return Optional.ofNullable(lendForm.getComUseType()).map(userType -> {
                switch (userType) {
                    case "DEC":
                        return "装修";
                    case "EDU":
                        return "教育";
                    case "FLI":
                        return "贬值耐用";
                    case "MAR":
                        return "婚庆";
                    case "STO":
                        return "保值耐用";
                    case "TRA":
                        return "旅游";
                    default:
                        return "其他";
                }
            }).orElse("其他");
        } else {
//            PURPOSE = ["1": "DEC", "2": "EDU", "3": "FLI", "4": "MAR", "5": "OTH", "6": "STO", "0": "TRA"]
            return Optional.ofNullable(lendForm.getComUseType()).map(userType -> {
                switch (userType) {
                    case "1":
                        return "装修";
                    case "2":
                        return "婚庆";
                    case "3":
                        return "旅游";
                    default:
                        return "教育";
                }
            }).orElse("教育");
        }
    }
}
