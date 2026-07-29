package cn.caijiajia.channelcoreapi.integration.fundcore.impl;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.convertor.FundCoreMapping;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.BankAccessBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyResultBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.fundcore.IFundCoreDelegator;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class HbFundCoreDelegator extends BaseHbDelegator implements IFundCoreDelegator {

    /**
     * 资方撞库通过
     */
    private static final String ACCESS_PASS = "PASS";

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Override
    public BankAccessBO lightAccess(String bank, AccessBO accessB) {
        return super.apply(() -> {
            String result = bankGatewayProxyService.queryCreditAccess(null, bank, accessB.getIdNoMd5(), accessB.getMobileMd5(), null);
            if (StringUtils.defaultIfBlank(result, "").equals(ACCESS_PASS)) {
                return new BankAccessBO().setAccessStatus(AccessStatus.ACCEPTED);
            }
            return new BankAccessBO().setAccessStatus(AccessStatus.REJECT);
        });
    }

    @Override
    public OrderSettleCertApplyResultBO applySettleCert(OrderSettleCertApplyBO orderSettleCertApplyBO) {
        return super.apply(() -> {
            ValidateUtil.validate(orderSettleCertApplyBO);
            OrderSettleCertApplyReq applyReq = FundCoreMapping.INSTANCE.convertToSettleCertReq(orderSettleCertApplyBO);
            OrderSettleCertApplyResp applyResp = bankGatewayProxyService.applySettleCert(applyReq);
            return FundCoreMapping.INSTANCE.convertToSettleCertResultBO(applyResp);
        });
    }

    @Override
    public OrderSettleCertApplyResultBO querySettleCert(OrderSettleCertApplyBO orderSettleCertApplyBO) {
        return super.apply(() -> {
            ValidateUtil.validate(orderSettleCertApplyBO);
            OrderSettleCertApplyReq queryReq = FundCoreMapping.INSTANCE.convertToSettleCertReq(orderSettleCertApplyBO);
            OrderSettleCertApplyResp queryResp = bankGatewayProxyService.querySettleCert(queryReq);
            return FundCoreMapping.INSTANCE.convertToSettleCertResultBO(queryResp);
        });
    }


    @Override
    protected String callError() {
        return CallError.CALL_FUNDCORE_ERROR.getMsg();
    }
}