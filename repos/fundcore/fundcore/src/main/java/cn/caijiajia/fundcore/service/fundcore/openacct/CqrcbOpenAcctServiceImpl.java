package cn.caijiajia.fundcore.service.fundcore.openacct;

import cn.caijiajia.bankgateway.common.constant.fengjr.OpenAcctStatus;
import cn.caijiajia.bankgateway.common.req.OpenAcctReq;
import cn.caijiajia.bankgateway.common.resp.OpenAcctResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.prelend.InsureInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.PreLendInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.PreLendInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@SupportBank(value = BankEnum.CQRCB)
@Slf4j
public class CqrcbOpenAcctServiceImpl implements OpenAcctService {

    @Autowired
    private PreLendInfoService preLendInfoService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public OpenAcctResp openAcct(OpenAcctReq openAcctReq) {
        if (Objects.isNull(openAcctReq.getUid())) {
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }
        String contractSignApplylNo = sequenceUtil.getSeqNo(openAcctReq.getBankEnum(), BizSupportEnum.REGISTER);
        //资金配置中心利率【对资】
        String costOfCapital = configurationService.getInterestRateByPeriods(openAcctReq.getBankEnum(), openAcctReq.getAssetId(), openAcctReq.getStage());

        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(openAcctReq.getUid()).bank(openAcctReq.getBankEnum())
                .assetId(openAcctReq.getAssetId()).build());

        JSONObject request = new JSONObject();
        request.put("applyNo", contractSignApplylNo);
        request.put("costOfCapital", costOfCapital);
        request.put("openAcctReq", openAcctReq);
        request.put("userInfo", obtainUserInfoService.getUserInfo(openAcctReq.getUid()));
        // TODO 目前这边只有大地、众安分润使用，网关脚本无需更改，后续按照新的传cardBo即可
        request.put("cardInfo", fundCoreCustomerCardService.getCardByCardId(openAcctReq.getUid(), openAcctReq.getCardId()));
        request.put("creditInfo", creditInfo);
        if(openAcctReq.getExtInfoMap()!=null) {
            request.put("stageWarrantyFee", openAcctReq.getExtInfoMap().get("stageWarrantyFee"));
        }
        InsureInfo insureInfo = fundGatewayAdaptor.sendMsg(openAcctReq.getBankEnum(), TransCodeEnum.INSURE_INFO, JSON.toJSONString(request), InsureInfo.class);

        if (insureInfo == null || !StatusEnum.SUCCESS.equals(insureInfo.getStatus())) {
            log.warn("获取资方签约H5地址失败");
            return OpenAcctResp.builder().openAcctStatus(OpenAcctStatus.COMMON_FAILED).failedInfo("获取资方签约H5地址失败").build();
        }

        savePrelendInfo(openAcctReq, contractSignApplylNo);

        return OpenAcctResp.builder().openAcctStatus(OpenAcctStatus.SUCCESS).redirectUrl(insureInfo.getUrl()).build();
    }

    private void savePrelendInfo(OpenAcctReq openAcctReq, String applyNo) {
        PreLendInfo preLendInfo = new PreLendInfo();
        preLendInfo.setUid(openAcctReq.getUid());
        preLendInfo.setAmount(openAcctReq.getAmount());
        preLendInfo.setApplyNo(applyNo);
        preLendInfo.setTotalStage(openAcctReq.getStage());
        preLendInfo.setLendInfoStatus(StatusEnum.SUCCESS.name());
        preLendInfo.setBizSerial(openAcctReq.getToken());
        preLendInfo.setFund(openAcctReq.getBankEnum());
        preLendInfo.setAssetId(openAcctReq.getAssetId());
        preLendInfoService.insertOrUpdatePreLendInfo(preLendInfo);
    }
}
