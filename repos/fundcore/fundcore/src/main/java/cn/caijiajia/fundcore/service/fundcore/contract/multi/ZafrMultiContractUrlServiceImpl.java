package cn.caijiajia.fundcore.service.fundcore.contract.multi;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.LendTrialBo;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.domain.PreLendInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.PreLendInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * Created by huangshimin on 2022-01-05.
 */
@Slf4j
@Service
@SupportBank(BankEnum.ZAFR)
public class ZafrMultiContractUrlServiceImpl implements MultiContractUrlService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private PreLendInfoService preLendInfoService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private ObtainCardService obtainCardService;

    @Autowired
    private SequenceUtil sequenceUtil;


    @Override
    public ListContractUrlResp buildMultiProtocolTemp(ListContractUrlReq contractReq) {
        if (contractReq == null || StringUtils.isEmpty(contractReq.getUid())) {
            return null;
        }

        JSONObject dataJson = new JSONObject();

        String loanTrialNo = lendTrial(contractReq.getUid(), contractReq.getBankEnum(), contractReq.getAmount(), contractReq.getStage(), contractReq.getDiscountRate());
        if (StringUtils.isBlank(loanTrialNo)) {
            log.warn("众安调用试算失败:{}", contractReq.getUid());
            return null;
        }

        dataJson.put("loanTrialNo", loanTrialNo);
        dataJson.put("uid", contractReq.getUid());


        ListContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(contractReq.getBankEnum(), TransCodeEnum.PROTOCOL_TEMP,
                JSONObject.toJSONString(dataJson), ListContractUrlResp.class);
        if (contractUrlResp == null || !StatusEnum.SUCCESS.equals(contractUrlResp.getStatus())) {
            return null;
        }

        savePreLendInfo(loanTrialNo, contractReq.getUid(), contractReq.getBankEnum(), contractReq.getAmount(), contractReq.getStage(), contractReq.getLendToken());

        return contractUrlResp;
    }

    public void savePreLendInfo(String loanTrialNo, String uid, String bank, Integer amount, Integer stage, String lendToken) {
        PreLendInfo preLendInfo = new PreLendInfo();
        preLendInfo.setUid(uid);
        preLendInfo.setAmount(amount);
        preLendInfo.setApplyNo(loanTrialNo);
        preLendInfo.setFundApplyNo(loanTrialNo);
        preLendInfo.setTotalStage(stage);
        preLendInfo.setCreatedAt(new Date());
        preLendInfo.setLendInfoStatus(StatusEnum.SUCCESS.name());
        preLendInfo.setBizSerial(loanTrialNo);
        preLendInfo.setRsv1(lendToken);
        preLendInfo.setFund(bank);
        preLendInfoService.insertOrUpdatePreLendInfo(preLendInfo);
    }


    public String lendTrial(String uid, String bank, Integer amount, Integer stage, String discountRate) {
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(uid);
        if (userApplyInfoResp == null) {
            log.info("众安获取用户取数失败uid:{}", uid);
            return null;
        }

        String cardNo = userApplyInfoResp.getDebitCardNo() != null ? userApplyInfoResp.getDebitCardNo() : userApplyInfoResp.getCreditCardNo();
        JSONObject dataJson = new JSONObject();
        dataJson.put("userApplyInfoResp", userApplyInfoResp);
        dataJson.put("card", obtainCardService.getCardInfo(cardNo));

        String loanTrialNo = sequenceUtil.getSeqNo(bank, BizSupportEnum.LEND_TRIAL);
        LendTrialBo lendTrialBo = LendTrialBo.builder()
                .requestNo(loanTrialNo)
                .trialDate(new Date())
                .idCardNo(userApplyInfoResp.getIdentificationNo())
                .uid(uid)
                .loanAmount(amount)
                .stageNo(stage)
                .annualRate(new BigDecimal(discountRate).setScale(2, RoundingMode.HALF_UP))
                .data(dataJson)
                .build();

        LendTrialResult resp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.LEND_TRIAL, JSONObject.toJSONString(lendTrialBo),
                LendTrialResult.class);
        if (resp != null && StatusEnum.SUCCESS.equals(resp.getStatus())) {
            return loanTrialNo;
        }
        return null;
    }

    @Override
    public ListContractUrlResp buildMultiContractUrl(ListContractUrlReq contractReq) {
        return null;
    }
}
