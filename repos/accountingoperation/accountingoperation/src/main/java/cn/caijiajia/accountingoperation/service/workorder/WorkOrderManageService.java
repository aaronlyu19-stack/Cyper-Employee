package cn.caijiajia.accountingoperation.service.workorder;

import cn.caijiajia.accountingoperation.bo.RefundPaymentBo;
import cn.caijiajia.accountingoperation.common.constants.RecreateOrderSnapshotStatus;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.req.WorkOrderQueryReq;
import cn.caijiajia.accountingoperation.common.resp.WorkOrderQueryResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.PayTradeHandleStatus;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import cn.caijiajia.accountingoperation.repository.RefundRepository;
import cn.caijiajia.accountingoperation.service.recreate.RecreateMapperProxy;
import cn.caijiajia.accountingoperation.service.repayreverse.WorkOrderRepayReverseRepository;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfo;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfoQueryReq;
import cn.caijiajia.loan.feignclient.service.StageOrderInfoService;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 工单管理服务类
 *
 * @author: wuqingwu
 * @create: 2025/09/02 17:37
 */
@Service
public class WorkOrderManageService {

    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private WorkOrderRepayReverseRepository workOrderRepayReverseRepository;
    @Autowired
    private RecreateMapperProxy recreateMapperProxy;

    @Autowired
    private Configs configs;


    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;
    @Autowired
    private StageOrderInfoService stageOrderInfoService;



    /**
     * 获取处理中工单，查询工单表中处理中的工单对应的订单号，查询核心订单明细，如订单所属uid为入参uid，则对应的工单返回。
     * 1、查询补偿退款工单
     * 2、查询还款冲销工单
     * 3、查询重建订单工单
     * @param workOrderQueryReq 查询工单入参
     * @return 处理中的工单
     */
    public WorkOrderQueryResp queryUnfinishWorkOrder(WorkOrderQueryReq workOrderQueryReq) {

        List<WorkOrderQueryResp.WorkOrderDetailVo> workOrderDetailVoList = Lists.newArrayList();

        Date afterDate = DateUtil.addDays(DateUtil.getNow(), - configs.getQueryBeforeDay());
        //查询退款工单
        List<WorkOrderQueryResp.WorkOrderDetailVo> refundWorkOrders = queryRefundWorkOrder(workOrderQueryReq.getUid(), afterDate);
        if(CollectionUtils.isNotEmpty(refundWorkOrders)){
            workOrderDetailVoList.addAll(refundWorkOrders);
        }

        //查询冲销工单
        List<WorkOrderQueryResp.WorkOrderDetailVo> reverseWorkOrders = queryReverseWorkOrder(workOrderQueryReq.getUid(),afterDate);
        if(CollectionUtils.isNotEmpty(reverseWorkOrders)){
            workOrderDetailVoList.addAll(reverseWorkOrders);
        }

        //查询重建订单工单
        List<WorkOrderQueryResp.WorkOrderDetailVo> reCreateOrderWorkOrders = queryReCreateOrderWorkOrder(workOrderQueryReq.getUid(),afterDate);
        if(CollectionUtils.isNotEmpty(reCreateOrderWorkOrders)){
            workOrderDetailVoList.addAll(reCreateOrderWorkOrders);
        }
        return WorkOrderQueryResp.builder().uid(workOrderQueryReq.getUid()).workOrderDetailVoList(workOrderDetailVoList).build();
    }

    /**
     * 查询重建订单工单
     * @param uid 用户标识
     * @param updateAt 更新时间
     * @return 退款工单
     */
    private List<WorkOrderQueryResp.WorkOrderDetailVo> queryReCreateOrderWorkOrder(String uid, Date updateAt) {

        List<RecreateOrderSnapshot> recreateOrderSnapshots = recreateMapperProxy.queryReOrderByStatusAndUpdateAt(Lists.newArrayList(RecreateOrderSnapshotStatus.PROCESSING), updateAt);
        if(CollectionUtils.isEmpty(recreateOrderSnapshots)){
            return Lists.newArrayList();
        }
        List<String> orderNos = recreateOrderSnapshots.stream().filter(item -> StringUtils.isNotBlank(item.getDockingOrderNo())).map(RecreateOrderSnapshot::getLoanOrderNo).distinct().collect(Collectors.toList());

        List<StageOrderInfo> stageOrderInfos = stageOrderInfoService.queryStageOrderInfos(StageOrderInfoQueryReq.builder()
                .uid(uid)
                .orderNos(orderNos)
                .includeStagePlan(false)
                .build(), loanCoreFeignClient);
        if(CollectionUtils.isEmpty(stageOrderInfos)){
            return Lists.newArrayList();
        }
        return stageOrderInfos.stream().map(StageOrderInfo::getOrderNo).map(orderNo -> {
            return WorkOrderQueryResp.WorkOrderDetailVo.builder()
                    .orderNo(orderNo)
                    .workOrderNo(queryReOrderNo(recreateOrderSnapshots.stream().filter(item -> StringUtils.equals(item.getDockingOrderNo(), orderNo)).findFirst().get().getRecreateNo()))
                    .workOrderType(WorkOrderTypeEnum.RECREATE_ORDER.name())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 查询重建订单工单
     * @param recreateNo 重建订单号
     * @return 退款工单
     */
    private String queryReOrderNo(String recreateNo) {
        RecreateTicket byRecreateNo = recreateMapperProxy.findByRecreateNo(recreateNo);
        return byRecreateNo == null ? null : byRecreateNo.getAuditNo();
    }

    /**
     * 查询还款冲销工单
     * @param uid 用户标识
     * @param updateAt 更新时间
     * @return 退款工单
     */
    private List<WorkOrderQueryResp.WorkOrderDetailVo> queryReverseWorkOrder(String uid, Date updateAt) {
        List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = workOrderRepayReverseRepository.queryReverseByStatusAndUpdateAt(Lists.newArrayList(WorkOrderStatusEnum.APPROVING,WorkOrderStatusEnum.PENDING), updateAt,WorkOrderTypeEnum.BASE_TRADE.name());
        if(CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)){
            return Lists.newArrayList();
        }
        List<String> orderNos = workOrderRepayReverseWithBLOBs.stream().filter(item -> StringUtils.isNotBlank(item.getStageOrderNo())).map(WorkOrderRepayReverseWithBLOBs::getStageOrderNo).distinct().collect(Collectors.toList());

        List<StageOrderInfo> stageOrderInfos = stageOrderInfoService.queryStageOrderInfos(StageOrderInfoQueryReq.builder()
                .uid(uid)
                .orderNos(orderNos)
                .includeStagePlan(false)
                .build(), loanCoreFeignClient);
        if(CollectionUtils.isEmpty(stageOrderInfos)){
            return Lists.newArrayList();
        }
        return stageOrderInfos.stream().map(StageOrderInfo::getOrderNo).map(orderNo -> {
            return WorkOrderQueryResp.WorkOrderDetailVo.builder()
                    .orderNo(orderNo)
                    .workOrderNo(workOrderRepayReverseWithBLOBs.stream().filter(item -> StringUtils.equals(item.getStageOrderNo(), orderNo)).findFirst().get().getWorkOrderNo())
                    .workOrderType(WorkOrderTypeEnum.REPAY_REVERSE.name())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 查询退款工单
     * @param uid 用户标识
     * @param updateAt 更新时间
     * @return 退款工单
     */
    private List<WorkOrderQueryResp.WorkOrderDetailVo> queryRefundWorkOrder(String uid, Date updateAt) {
        List<RefundPaymentBo> refundPaymentBos = refundRepository.queryRefundPaymentByStatusAndUpdateAt(Lists.newArrayList(PayTradeHandleStatus.PROCESSING,PayTradeHandleStatus.INIT), updateAt);
        if(CollectionUtils.isEmpty(refundPaymentBos)){
            return Lists.newArrayList();
        }
        List<String> orderNos = refundPaymentBos.stream().filter(item -> StringUtils.isNotBlank(item.getOrderNo())).map(RefundPaymentBo::getOrderNo).distinct().collect(Collectors.toList());

        List<StageOrderInfo> stageOrderInfos = stageOrderInfoService.queryStageOrderInfos(StageOrderInfoQueryReq.builder()
                .uid(uid)
                .orderNos(orderNos)
                .includeStagePlan(false)
                .build(), loanCoreFeignClient);
        if(CollectionUtils.isEmpty(stageOrderInfos)){
            return Lists.newArrayList();
        }
        return stageOrderInfos.stream().map(StageOrderInfo::getOrderNo).map(orderNo -> {
            return WorkOrderQueryResp.WorkOrderDetailVo.builder()
                    .orderNo(orderNo)
                    .workOrderNo(refundPaymentBos.stream().filter(item -> StringUtils.equals(item.getOrderNo(), orderNo)).findFirst().get().getRefundNo())
                    .workOrderType(WorkOrderTypeEnum.REFUND.name())
                    .build();
        }).collect(Collectors.toList());
    }
}
