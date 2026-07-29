package cn.caijiajia.fundcore.controller;

import cn.caijiajia.fundcore.bo.workorder.*;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.workorder.WorkOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 客服工单对接Controller
 *
 * @Author huangzhida
 * @Date 2025-11-26 15:08
 * @Version 1.0
 **/
@Slf4j
@RestController
public class WorkOrderController {

    @Autowired
    private WorkOrderService workOrderService;

    /**
     * 创建工单 资方to数禾
     * @param req
     * @return
     */
    @PostMapping("/workOrder/create")
    public WorkOrderBaseResp createWorkOrder(@RequestBody CreateOrderReq req) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(req.getChannel());
            return workOrderService.createWorkOrder(req);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

    }

    /**
     * 处理工单结果 数禾to资方
     * @param req
     * @return
     */
    @PostMapping("/workOrder/handleResult")
    public WorkOrderBaseResp handleResult(@RequestBody HandleResultReq req) {
        try {
            return workOrderService.handleResult(req);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 催办工单 资方to数禾
     * @param req
     * @return
     */
    @PostMapping("/workOrder/urge")
    public WorkOrderBaseResp urge(@RequestBody UrgeReq req) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(req.getChannel());
            return workOrderService.urge(req);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 补充工单信息 资方to数禾
     * @param req
     * @return
     */
    @PostMapping("/workOrder/supplement")
    public WorkOrderBaseResp supplement(@RequestBody SupplementReq req) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(req.getChannel());
            return workOrderService.supplement(req);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 查询工单处理进度 资方to数禾（中原消金接口 4.3）
     * @param req
     * @return
     */
    @PostMapping("/workOrder/queryProgress")
    public WorkOrderBaseResp queryProgress(@RequestBody QueryProgressReq req) {
        try {
            if (req.getChannel() != null) {
                DbKeyThreadlocalStore.setBankThreadLocal(req.getChannel());
            }
            return workOrderService.queryProgress(req);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
