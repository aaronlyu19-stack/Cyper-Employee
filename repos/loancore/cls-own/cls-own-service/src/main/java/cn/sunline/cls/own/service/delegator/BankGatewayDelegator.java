package cn.sunline.cls.own.service.delegator;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.sunline.cls.base.service.api.bankgateway.BankStageOrderBo;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * <pre>
 * 调用资金组相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/28
 */
@Component
public class BankGatewayDelegator {
    public Logger log = LoggerFactory.getLogger(getClass());

    private static final String BANK_STAGE_ORDER_BO = "bankStageOrderBo";

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    /**
     * 查询资方交易放款成功后的资方还款计划
     *
     * @param queryTradeReq
     * @return
     */
    public BankStageOrderBo queryTradeStatus(QueryTradeReq queryTradeReq) {
        if (queryTradeReq != null) {
            String stageOrderNo = queryTradeReq.getStageOrderNo();
            try {
                Map<String, Object> tradeStatusMap = bankGatewayProxyService.queryTradeStatus(queryTradeReq);
                if (tradeStatusMap != null && tradeStatusMap.containsKey(BANK_STAGE_ORDER_BO)) {
                    return JSON.parseObject(tradeStatusMap.get(BANK_STAGE_ORDER_BO).toString(), BankStageOrderBo.class);
                }
            } catch (HttpClientException ex) {
                log.warn(String.format("/bankGateway/queryTradeStatus HttpClientException by req %s", stageOrderNo), ex);
            } catch (Exception ex) {
                log.error(String.format("/bankGateway/queryTradeStatus Exception by req %s", stageOrderNo), ex);
            }
        }
        return null;
    }

    /**
     * 查询资方还款计划
     *
     * @param queryStageOrder
     * @return
     */
    public cn.caijiajia.loanutil.bo.BankStageOrderBo queryStageOrder(GetStageOrderReq getStageOrderReq) {
        if (getStageOrderReq != null) {
            String stageOrderNo = getStageOrderReq.getOrderNo();
            try {
                cn.caijiajia.loanutil.bo.BankStageOrderBo stageOrder = bankGatewayProxyService.getStageOrder(getStageOrderReq);
                if (Objects.nonNull(stageOrder)) {
                    return stageOrder;
                }
            } catch (HttpClientException ex) {
                log.warn(String.format("/bankGateway/getStageOrder HttpClientException by req %s", stageOrderNo), ex);
            } catch (Exception ex) {
                log.error(String.format("/bankGateway/getStageOrder Exception by req %s", stageOrderNo), ex);
            }
        }
        return null;
    }
}
