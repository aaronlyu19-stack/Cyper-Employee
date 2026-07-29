package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.bo.PageResult;
import cn.caijiajia.bankgateway.common.req.operations.PendingRepayOrderReq;
import cn.caijiajia.bankgateway.common.req.operations.PendingStageOrderReq;
import cn.caijiajia.bankgateway.common.resp.operations.PendingRepayOrderResp;
import cn.caijiajia.bankgateway.common.resp.operations.PendingStageOrderResp;
import cn.caijiajia.fundcore.job.repay.dto.FundcoreBankRepayPausedRepairDto;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.operations.PendingOrderService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 卡单查寻相关接口
 * @author bazhandao
 * @date 2023-06-16
 */
@RestController
@RequestMapping(value = "/pending-order")
public class PendingOrderController {

    @Resource
    private PendingOrderService pendingOrderService;

    /**
     * 分页查寻还款卡单
     * @author bazhandao
     * @date 2023-06-17
     * @param req
     * @return
     */
    @PostMapping(value = "/queryRepayPendingOrder")
    public PageResult<PendingRepayOrderResp> queryRepayPendingOrder(@RequestBody PendingRepayOrderReq req) {
        DbKeyThreadlocalStore.setBankThreadLocal(req.getBank());
        try {
            return pendingOrderService.queryRepayPendingOrder(req);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 根据付款bizSerial流水号查寻卡单信息
     * @author bazhandao
     * @date 2023-06-17
     * @param req
     * @return
     */
    @PostMapping(value = "/getRepayPendingOrder")
    public PendingRepayOrderResp getRepayPendingOrder(@RequestBody PendingRepayOrderReq req) {
        DbKeyThreadlocalStore.setBankThreadLocal(req.getBank());
        try {
            return pendingOrderService.getRepayPendingOrder(req.getBizSerial());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 获取放款卡单信息
     * @author bazhandao
     * @date 2023-06-17
     * @param req
     * @return
     */
    @PostMapping(value = "/getLendPendingOrder")
    public PendingStageOrderResp getLendPendingOrder(@RequestBody PendingStageOrderReq req) {
        DbKeyThreadlocalStore.setBankThreadLocal(req.getBank());
        try {
            return pendingOrderService.getStagePendingOrder(req);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 入账卡单设置失败
     * 默认 12 个小时以前的未处理的入账业务流
     * 逻辑，获取近三天内的未终态的入账流水
     * 防止慢查询：三天按照 循环 12 个小时取所有的入账流水
     *
     * @param fundcoreBankRepayPausedRepairDto
     * @return
     * @author sea
     * @date 2024-05-14
     */
    @PostMapping(value = "/setIncomeOrderFailed")
    public void setIncomeOrderFailed(@RequestBody FundcoreBankRepayPausedRepairDto fundcoreBankRepayPausedRepairDto) {
        DbKeyThreadlocalStore.setBankThreadLocal(fundcoreBankRepayPausedRepairDto.getBank());
        try {
            pendingOrderService.incomeUnknownSetFailed(fundcoreBankRepayPausedRepairDto);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

}
