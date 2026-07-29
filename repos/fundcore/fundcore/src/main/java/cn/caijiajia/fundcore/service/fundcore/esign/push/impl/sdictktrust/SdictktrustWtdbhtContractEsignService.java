package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.sdictktrust;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.ContractConstant.*;

/**
 * 国投泰康信托：个人贷款委托担保合同
 */
@Service
public class SdictktrustWtdbhtContractEsignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;

    @Autowired
    private ResourceMappingTool resourceMappingTool;


    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
        return EsignMsg.builder().bizSerial(lendForm.getStageOrderNo())
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false")
                .param(buildParams(lendTransBo, userInfo)).build();
    }

    private Map<String, Object> buildParams(LendTransBo lendTransBo, UserApplyInfoResp userInfo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> params = Maps.newHashMap();
        params.put(USER_NAME, userInfo.getName());
        params.put(USER_ID_NO, userInfo.getIdentificationNo());
        params.put(USER_MOBILE, userInfo.getMobile());
        params.put(PRINCIPLE, MoneyUtil.fen2YuanString(lendForm.getAmount()));
        params.put(STAGE, String.valueOf(lendForm.getTotalStage()));
        params.put(CONTACT_ADDR, userInfo.getIdentAddress());
        params.put(USER_EMAIL, userInfo.getEmail());

        DecimalFormat df = new DecimalFormat("00.00");
        BigDecimal annualFeeRate = new BigDecimal(df.format(lendForm.getAnnualFeeRate()));

        // LPR浮动费率信息
        LprQueryResult lprResult = defaultLprInfoResolveService.getLprInfo("AIBANK");
        // 基础费率
        String baseRateStr = lprResult.getBaseRate();
        BigDecimal baseRate = new BigDecimal(baseRateStr).multiply(new BigDecimal("100"));
        BigDecimal _annualFeeRate = new BigDecimal(df.format(baseRate));
        params.put(INTEREST_RATE, annualFeeRate.subtract(_annualFeeRate));

        DateFormat dateFormat = new SimpleDateFormat("yyyy年MM月dd日");
        if (lendTransBo.getLendProcess() == null || lendTransBo.getLendProcess().getLendResult() == null ||
                lendTransBo.getLendProcess().getLendResult().getActualLendDt() == null) {
            params.put(SIGN_DAY, dateFormat.format(new Date()));
        } else {
            params.put(SIGN_DAY, dateFormat.format(lendTransBo.getLendProcess().getLendResult().getActualLendDt()));
        }

        Map<String, Object> contractParams = resourceMappingTool.selectResource(lendTransBo, getResourceNames());
        params.putAll(contractParams);
        return params;
    }

    protected List<String> getResourceNames() {
        return Lists.newArrayList(SHUHE_FUWUFEI_ALL, CONTRACT_NO_NEW, REPAY_CARD_NAME, REPAY_CARD_NO);
    }

}
