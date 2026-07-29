package cn.caijiajia.fundcore.service.fundcore.lend.pre.impl;

import cn.caijiajia.bankgateway.common.bo.LendFundBo;
import cn.caijiajia.bankgateway.common.bo.PreLendReq;
import cn.caijiajia.bankgateway.common.bo.PreLendResp;
import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.contract.ContractUrlResp;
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
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 放款前资方协议url查询
 *
 * @author wangyue
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.FENQILEFUND, supportBanks = {BankEnum.PPDAIFUND, BankEnum.WXQZC, BankEnum.HBXJBANK,
        BankEnum.SMYFUND,BankEnum.CREDITFLY,BankEnum.YQGFUND,BankEnum.JRFUND,BankEnum.XYFUND, BankEnum.XYFUNDV2,
        BankEnum.XHQB, BankEnum.YXHFUND,BankEnum.QMQB,BankEnum.HXHFUND,BankEnum.BRQXL,BankEnum.BRFUND,BankEnum.HAOFENQI,BankEnum.GOMEFUND,
        BankEnum.XIAOHUIFU,BankEnum.LXJFUND,BankEnum.SMYFUNDV2
})
public class PreLendContractServiceImpl implements PreLendService {

    @Resource
    private CreditInfoService creditInfoService;

    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 资方openId
     */
    private static final String BANK_ACCOUNT_NO = "bankAccountNo";

    /**
     * 分期总期数
     */
    private static final String LOAN_TERM = "loanTerm";

    /**
     * 放款总金额
     */
    private static final String LOAN_PRINCIPAL = "loanPrincipal";

    private static final String CERT_NO = "certNo";

    @Override
    public PreLendResp preLend(PreLendReq preLendReq) {
        log.info("方法PreLendContractServiceImpl#preLend的入参[{}]", JSON.toJSONString(preLendReq));
        if (preLendReq == null || StringUtils.isEmpty(preLendReq.getUid())) {
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(preLendReq.getUid()).bank(preLendReq.getBankEnum().name())
                // 未传资金包，默认bank
                .assetId(preLendReq.getBankEnum().name()).build());
        ContractReq contractReq = new ContractReq();
        Map<String, String> params = new HashMap<>(16);
        params.put(BANK_ACCOUNT_NO, creditInfo.getBankAccountNo());
        params.put(LOAN_TERM, String.valueOf(preLendReq.getStage()));
        params.put(LOAN_PRINCIPAL, String.valueOf(preLendReq.getAmount()));
        params.put(CERT_NO, creditInfo.getCertNo());
        params.put(GwParamKeyConstant.UID, preLendReq.getUid());
        params.put(GwParamKeyConstant.CREDIT_NO,creditInfo.getCreditNo());
        contractReq.setParams(params);
        ContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(preLendReq.getBankEnum().name(), TransCodeEnum.CONTRACT_URL,
                JSON.toJSONString(contractReq), ContractUrlResp.class);
        if (contractUrlResp == null || !StatusEnum.SUCCESS.equals(contractUrlResp.getStatus())) {
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, "查询资方借钱预匹配协议失败");
        }
        LendFundBo lendFundBo = LendFundBo.builder().bankName(preLendReq.getBankEnum().getBankName()).bankCode(preLendReq.getBankEnum().name()).build();
        PreLendResp preLendResp = PreLendResp.builder().assetId(preLendReq.getBankEnum().name()).fund(lendFundBo).status(StatusEnum.SUCCESS.name()).url(contractUrlResp.getContractUrl()).build();
        return preLendResp;
    }
}
