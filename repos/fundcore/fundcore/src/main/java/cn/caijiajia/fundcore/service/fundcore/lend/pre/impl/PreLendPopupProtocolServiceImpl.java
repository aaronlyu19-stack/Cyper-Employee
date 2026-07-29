package cn.caijiajia.fundcore.service.fundcore.lend.pre.impl;

import cn.caijiajia.bankgateway.common.bo.LendFundBo;
import cn.caijiajia.bankgateway.common.bo.PreLendReq;
import cn.caijiajia.bankgateway.common.bo.PreLendResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.lend.pre.PreLendService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 强弹协议
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ORANGEFUND,supportBanks = {BankEnum.ZHONGANDAI})
public class PreLendPopupProtocolServiceImpl implements PreLendService {

    @Resource
    private CreditInfoService creditInfoService;

    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 预借款查询协议
     *
     * @param preLendReq req
     * @return 预借款申请响应
     */
    @Override
    public PreLendResp preLend(PreLendReq preLendReq) {
        log.info("方法PreLendPopupProtocolServiceImpl#preLend的入参[{}]", JSON.toJSONString(preLendReq));
        if (preLendReq == null || StringUtils.isEmpty(preLendReq.getUid())) {
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(preLendReq.getUid()).bank(preLendReq.getBankEnum().name())
                // 未传资金包，默认bank
                .assetId(preLendReq.getBankEnum().name()).build());
        if(creditInfo == null){
            return null;
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
        dataJson.put("creditNo", creditInfo.getCreditNo());
        dataJson.put("certNo", creditInfo.getCertNo());
        dataJson.put("creditInfo", creditInfo);

        ListContractUrlResp ListContractUrlResp = fundGatewayAdaptor.sendMsg(preLendReq.getBankEnum().name(), TransCodeEnum.PROTOCOL_TEMP,
                JSON.toJSONString(dataJson), ListContractUrlResp.class);
        if (ListContractUrlResp == null || !StatusEnum.SUCCESS.equals(ListContractUrlResp.getStatus())) {
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, "查询资方借钱预匹配协议失败");
        }
        LendFundBo lendFundBo = LendFundBo.builder().bankName(preLendReq.getBankEnum().getBankName()).bankCode(preLendReq.getBankEnum().name()).build();
        PreLendResp preLendResp = PreLendResp.builder().assetId(preLendReq.getBankEnum().name())
                .fund(lendFundBo).status(StatusEnum.SUCCESS.name())
                .popupProtocolUrl(ListContractUrlResp.getPopupProtocolUrl()).build();
        if(CollectionUtils.isNotEmpty(ListContractUrlResp.getContractList())){
            preLendResp.setUrl(ListContractUrlResp.getContractList().get(0).getUrl());
        }
        return preLendResp;
    }
}