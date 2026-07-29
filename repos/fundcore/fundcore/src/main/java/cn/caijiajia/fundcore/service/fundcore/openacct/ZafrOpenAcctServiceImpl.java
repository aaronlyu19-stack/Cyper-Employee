package cn.caijiajia.fundcore.service.fundcore.openacct;

import cn.caijiajia.bankgateway.common.constant.fengjr.OpenAcctStatus;
import cn.caijiajia.bankgateway.common.req.OpenAcctReq;
import cn.caijiajia.bankgateway.common.resp.OpenAcctResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.prelend.InsureInfo;
import cn.caijiajia.fundcore.domain.PreLendInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.PreLendInfoService;
import cn.caijiajia.fundcore.service.fundcore.contract.multi.ZafrMultiContractUrlServiceImpl;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by huangshimin on 2022-01-06.
 */
@Component
@SupportBank(value = BankEnum.ZAFR)
@Slf4j
public class ZafrOpenAcctServiceImpl implements OpenAcctService {

    @Autowired
    private PreLendInfoService preLendInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ZafrMultiContractUrlServiceImpl zafrMultiContractUrlService;


    @Override
    public OpenAcctResp openAcct(OpenAcctReq openAcctReq) {
        PreLendInfo preLendInfo = preLendInfoService.getPreLendInfoByUidAndStageAndAmountAndRsv1(openAcctReq.getUid(), openAcctReq.getStage(), openAcctReq.getAmount(), openAcctReq.getToken());

        String loanTrialNo = null;
        if (preLendInfo == null) {
            loanTrialNo = zafrMultiContractUrlService.lendTrial(openAcctReq.getUid(), openAcctReq.getBankEnum(), openAcctReq.getAmount(), openAcctReq.getStage(), String.valueOf(openAcctReq.getDiscountRate()));
            if (StringUtils.isBlank(loanTrialNo)) {
                log.warn("众安调用试算失败:{}", openAcctReq.getUid());
                return null;
            }
            zafrMultiContractUrlService.savePreLendInfo(loanTrialNo, openAcctReq.getUid(), openAcctReq.getBankEnum(), openAcctReq.getAmount(), openAcctReq.getStage(), openAcctReq.getToken());
        }

        JSONObject request = new JSONObject();
        request.put("applyNo", preLendInfo == null ? loanTrialNo : preLendInfo.getApplyNo());
        request.put("openAcctReq", openAcctReq);
        InsureInfo insureInfo = fundGatewayAdaptor.sendMsg(openAcctReq.getBankEnum(), TransCodeEnum.INSURE_INFO, request.toJSONString(),
                InsureInfo.class);

        if (insureInfo == null || !StatusEnum.SUCCESS.equals(insureInfo.getStatus())) {
            log.warn("获取资方投保信息失败");
            return OpenAcctResp.builder().openAcctStatus(OpenAcctStatus.COMMON_FAILED).failedInfo("获取资方投保信息失败").build();
        }

        return OpenAcctResp.builder().openAcctStatus(OpenAcctStatus.SUCCESS).redirectUrl(insureInfo.getUrl()).build();
    }
}
