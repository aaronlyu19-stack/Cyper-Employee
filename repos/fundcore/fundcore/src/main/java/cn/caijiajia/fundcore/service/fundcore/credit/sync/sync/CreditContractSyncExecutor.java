package cn.caijiajia.fundcore.service.fundcore.credit.sync.sync;

import cn.caijiajia.fundcore.bo.credit.ContractNoSyncReq;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncResponse;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/**
 * 签约信息同步执行器
 *
 * @Author wangjingyuan
 * @Date 2020/11/26 3:49 下午
 * @Version 1.0
 **/
@Slf4j
@Primary
@Service
public class CreditContractSyncExecutor implements ICreditContractSyncExecutor {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    /**
     * 同步签约协议
     *
     * @param bank
     * @param contractInfo
     */
    @Override
    public void sync(String bank, CreditContractInfo contractInfo, String uid, LendTransBo lendTransBo) {
        ContractNoSyncReq req = ContractNoSyncReq.builder()
                .bank(bank)
                .creditContractInfo(contractInfo)
                .dataJson(new JSONObject())
                .build();

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);

        if (userInfo != null) {
            req.getDataJson().put(GwParamKeyConstant.USER_INFO, userInfo);
        }
        req.getDataJson().put("assetId", lendTransBo.getAssetId());
        if (lendTransBo.getLendForm() != null && lendTransBo.getLendForm().getStageOrderNo() != null) {
            req.setStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
        }
        if (lendTransBo.getLoanReceiptNo() != null) {
            req.setLoanReceiptNo(lendTransBo.getLoanReceiptNo());
        }
        ContractNoSyncResponse response = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CONTRACT_NO_SYNC,
                JSONObject.toJSONString(req),
                ContractNoSyncResponse.class);
        if (response.getStatus() != StatusEnum.SUCCESS) {
            throw new CjjClientException(ErrorResponse.CONTRACT_NO_SYNC_FAIL_CODE, ErrorResponse.CONTRACT_NO_SYNC_FAIL_MSG);
        }
    }
}
