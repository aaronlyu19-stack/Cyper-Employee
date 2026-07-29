package cn.caijiajia.channelcoreapi.api.handler.settlecert;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertQueryResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.convertor.SettleCertMapping;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertQueryBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertResultBO;
import cn.caijiajia.channelcoreapi.service.settlecert.SettleCertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 结清证明查询
 *
 * @author liuchenglong
 * @date 2025-09-01 11:24
 */
@Service
public class SettleCertQueryApiHandlerImpl implements IApiHandler<SettleCertQueryReq, SettleCertQueryResp> {

    @Autowired
    private SettleCertService settleCertService;

    @Override
    public String method() {
        return Method.SETTLE_CERT_QUERY.getMethod();
    }

    @Override
    public SettleCertQueryResp handle(SettleCertQueryReq settleCertQueryReq) {
        SettleCertQueryBO settleCertQueryBO = SettleCertMapping.INSTANCE.convertToSettleCertQueryBO(settleCertQueryReq);
        SettleCertResultBO settleCertResultBO = settleCertService.querySettleCert(settleCertQueryBO);
        return SettleCertMapping.INSTANCE.convertToSettleCertQueryResp(settleCertResultBO);
    }

    @Override
    public Class<SettleCertQueryReq> requestClass() {
        return SettleCertQueryReq.class;
    }
}
