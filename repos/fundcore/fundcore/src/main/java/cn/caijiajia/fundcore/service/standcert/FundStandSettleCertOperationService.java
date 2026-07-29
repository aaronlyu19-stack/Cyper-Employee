package cn.caijiajia.fundcore.service.standcert;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;

/**
 * 结清证明
 */
public interface FundStandSettleCertOperationService {

    /**
     * 结清证明申请
     * @param req
     */
    OrderSettleCertApplyResp applySettleCert(OrderSettleCertApplyReq req);

    /**
     * 结清证明查询
     * @param req
     * @return
     */
    OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req);

    /**
     * 是否支持
     * @param req 请求
     * @return 支持
     */
    boolean support(OrderSettleCertApplyReq req);
}
