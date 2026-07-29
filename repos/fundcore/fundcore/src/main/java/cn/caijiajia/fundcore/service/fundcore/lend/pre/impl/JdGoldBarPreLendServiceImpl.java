package cn.caijiajia.fundcore.service.fundcore.lend.pre.impl;

import cn.caijiajia.bankgateway.common.bo.LendFundBo;
import cn.caijiajia.bankgateway.common.bo.PreLendReq;
import cn.caijiajia.bankgateway.common.bo.PreLendResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.credit.AgreementInfoResp;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.lend.pre.PreLendService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Auhtor wuhongwei
 * @Date 2021/11/22
 */
@Service
@SupportBank(value = BankEnum.JDGOLDBAR)
public class JdGoldBarPreLendServiceImpl implements PreLendService {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditAccessService creditAccessService;
    @Override
    public PreLendResp preLend(PreLendReq req) {
        JSONObject param = new JSONObject();
        CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(req.getUid(), req.getBankEnum().name(), TransType.LEND_ADMISSION.name());
        param.put(GwParamKeyConstant.UID, req.getUid());
        param.put(GwParamKeyConstant.APPLY_NO,creditPreInfo.getApplyNo());
        param.put("loanTrailNo",creditPreInfo.getLoanTrailNo());
        param.put(GwParamKeyConstant.SCENE,"LOAN_PROTOCOL");
        AgreementInfoResp resp = fundGatewayAdaptor.sendMsg(req.getBankEnum().name(), TransCodeEnum.QUERY_AGREEMENT, param.toJSONString(), AgreementInfoResp.class);
        if (resp == null || !StatusEnum.SUCCESS.equals(resp.getStatus())
        ||CollectionUtils.isEmpty(resp.getAgreementList())) {
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, "查询资方借钱预匹配协议失败");
        }
        LendFundBo lendFundBo = LendFundBo.builder().bankName(req.getBankEnum().getBankName()).bankCode(req.getBankEnum().name()).build();
        String contractUrl = resp.getAgreementList().get(0).getUrl();
        PreLendResp preLendResp = PreLendResp.builder().assetId(req.getBankEnum().name()).fund(lendFundBo).status(StatusEnum.SUCCESS.name()).url(contractUrl).build();
        return preLendResp;
    }
}
