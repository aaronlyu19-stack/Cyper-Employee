package cn.caijiajia.fundcore.service.fundcore.order;

import cn.caijiajia.bankgateway.common.bo.GetOrderInfoBo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.GetLoanReceiptReq;
import cn.caijiajia.bankgateway.common.resp.QueryOrderStatusResp;
import cn.caijiajia.fundcore.bo.fundcorebo.req.GetStageOrderReqEx;
import cn.caijiajia.fundcore.bo.fundcorebo.req.QueryTradeReqEx;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import org.assertj.core.util.Lists;

import java.util.List;
import java.util.Map;

/**
 * 订单查询接口
 *
 * @Author wangjingyuan
 * @Date 2019-05-14 15:00
 * @Version 1.0
 **/
public interface IOrderQueryService {

    List<String> LOAN_SUCCESS_FLAG = Lists.newArrayList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name());

    /**
     * 查询订单信息
     *
     * @param getStageOrderReq
     * @return
     */
    BankStageOrderBo getStageOrder(GetStageOrderReqEx getStageOrderReq);

    /**
     * 查询交易状态
     *
     * @param req
     * @return
     * @throws Exception
     */
    Map<String, Object> queryTradeStatus(QueryTradeReqEx req) throws Exception;


    /**
     * 查询订单信息
     *
     * @param loanReceiptReq
     * @return
     */
    BankStageOrderBo getStageOrder(GetLoanReceiptReq loanReceiptReq);

    /**
     * 查询订单是否代偿，资方合同号等信息
     * @param getOrderInfoBo
     * @return
     */
    QueryOrderStatusResp getOrderInfos(GetOrderInfoBo getOrderInfoBo);

    /**
     * 查询放款订单信息
     *
     * @param orderNo
     * @return
     * @throws Exception
     */
    Map<String, Object> queryLendOrder(String orderNo);


}
