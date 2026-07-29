package cn.caijiajia.fundcore.service.fundcore.openacct;

import cn.caijiajia.bankgateway.common.constant.fengjr.OpenAcctStatus;
import cn.caijiajia.bankgateway.common.req.OpenAcctReq;
import cn.caijiajia.bankgateway.common.resp.OpenAcctResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.prelend.InsureInfo;
import cn.caijiajia.fundcore.domain.PreLendInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.division.DivisionCodeResp;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.PreLendInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.division.ObtainDivisionService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @author 胡彪
 * @date 2020-03-04
 */
@Component
@SupportBank(value = BankEnum.CCICBANK)
@Slf4j
public class CcicOpenAcctServiceImpl implements OpenAcctService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private PreLendInfoService preLendInfoService;
    @Autowired
    private ObtainDivisionService obtainDivisionService;


    @Override
    public OpenAcctResp openAcct(OpenAcctReq openAcctReq) {

        try {
            UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(openAcctReq.getUid());
            JSONObject divisionCode = obtainUserInfoService.getDivisionCode(userInfo.getProvince(), userInfo.getCity(), userInfo.getCountryTown());
            DivisionCodeResp divisionCodeResp = obtainDivisionService.getDvisionInfo(userInfo.getIdentAddress());
            String seqNo = sequenceUtil.getSeqNo(openAcctReq.getBankEnum(), BizSupportEnum.LEND);
            if (StringUtils.isBlank(seqNo)) {
                log.warn("生产序列号失败");
                return OpenAcctResp.builder().openAcctStatus(OpenAcctStatus.COMMON_FAILED).failedInfo("获取请求号失败").build();
            }

            JSONObject request = new JSONObject();
            request.put("applyNo", seqNo);
            request.put("data", userInfo);
            request.put("divisionCode", divisionCode);
            request.put("divisionInfo", divisionCodeResp);
            request.put("openAcctReq", openAcctReq);
            InsureInfo insureInfo = fundGatewayAdaptor.sendMsg(openAcctReq.getBankEnum(), TransCodeEnum.INSURE_INFO, request.toJSONString(),
                    InsureInfo.class);
            if (insureInfo == null || !StatusEnum.SUCCESS.equals(insureInfo.getStatus())) {
                log.warn("获取资方投保信息失败");
                return OpenAcctResp.builder().openAcctStatus(OpenAcctStatus.COMMON_FAILED).failedInfo("获取资方投保信息失败").build();
            }

            savePreLendInfo(openAcctReq, seqNo, insureInfo);
            return OpenAcctResp.builder().openAcctStatus(OpenAcctStatus.SUCCESS).redirectUrl(insureInfo.getUrl()).build();
        } catch (Exception e) {
            log.warn("用户{}投保信息异常", openAcctReq.getUid(), e);
            return OpenAcctResp.builder().openAcctStatus(OpenAcctStatus.COMMON_FAILED).failedInfo("投保异常").build();

        }
    }

    private void savePreLendInfo(OpenAcctReq openAcctReq, String seqNo, InsureInfo insureInfo) {
        PreLendInfo preLendInfo = new PreLendInfo();
        preLendInfo.setUid(openAcctReq.getUid());
        preLendInfo.setAmount(openAcctReq.getAmount());
        preLendInfo.setApplyNo(seqNo);
        preLendInfo.setFundApplyNo(insureInfo.getFundApplyNo());
        preLendInfo.setTotalStage(openAcctReq.getStage());
        preLendInfo.setCreatedAt(new Date());
        preLendInfo.setLendInfoStatus(StatusEnum.SUCCESS.name());
        preLendInfo.setBizSerial(openAcctReq.getToken());
        preLendInfo.setFund(openAcctReq.getBankEnum());
        preLendInfo.setAssetId(openAcctReq.getAssetId());
        preLendInfoService.insertOrUpdatePreLendInfo(preLendInfo);
    }

}
