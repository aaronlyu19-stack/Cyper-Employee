package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.req.repay.RepayTrialReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @description: loan服务调用代理类
 * @author: xiajiyun
 * @createDate: 2021-08-04 5:08 下午
 */
@Service
@Slf4j
public class LoanProxy {

    @Autowired
    @Setter
    private LoanRpcService loanRpcService;

    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;

    @Autowired
    @Setter
    private LoanFeignClientProxy loanFeignClientProxy;

    /**
     * 获取订单信息
     *
     * @param orderNo 订单号
     * @param uid     用户id
     * @param status  订单状态
     * @return 订单信息查询结果
     */
    @Deprecated
    public StageOrdersResp getOrdersInfo(List<String> orderNo, String uid, List<String> status) {
        StageOrdersReq stageOrdersReq = new StageOrdersReq();
        stageOrdersReq.setOrderNo(orderNo);
        stageOrdersReq.setUid(uid);
        stageOrdersReq.setIncludePlan(true);
        stageOrdersReq.setStatuses(status);
        log.info("查询 getOrdersInfo, 入参 = {}", stageOrdersReq);
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(stageOrdersReq);
        if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            throw new CjjClientException(12001, "未查到订单信息");
        }
        return stageOrdersResp;
    }

    /**
     * 查询试算订单信息
     *
     * @param repayTrialReq
     * @return
     */
    public RepayTrialResp repayInfoTrial(RepayTrialReq repayTrialReq) {
        RepayTrialResp repayTrialResp = loanFeignClientProxy.repayInfoTrial(repayTrialReq);
        return repayTrialResp;
    }

    /**
     * 获取客户信息
     *
     * @param uid
     * @return
     */
    public CustomerResp getCustomerByUid(String uid) {
        log.info("查询 getCustomerByUid, 入参 = {}", uid);
        CustomerResp customer = loanCustomerFeignClientProxy.getCustomerByUid(uid);
        if (customer == null) {
            throw new CjjClientException(12002, String.format("uid = [%s], 未查询到信息", uid));
        }
        return customer;
    }

    /**
     * 获取客户信息
     *
     * @param customerNo
     * @return
     */
    public CustomerResp getCustomerByCustomerNo(String customerNo) {
        CustomerResp customerResp = loanCustomerFeignClientProxy.get(customerNo);
        if (customerResp == null) {
            throw new CjjClientException(12002, String.format("客户号 = [%s], 未查询到信息", customerNo));
        }
        return customerResp;
    }


}
