package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.constants.LendStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.RebuildAuditStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.RemarkEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.req.RebuildAuditReq;
import cn.caijiajia.accountingoperation.common.resp.RebuildFailOrderResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.delegator.LoanFeignDelegator;
import cn.caijiajia.accountingoperation.domain.MetaRebuildFailOrder;
import cn.caijiajia.accountingoperation.domain.MetaRebuildFailOrderExample;
import cn.caijiajia.accountingoperation.domain.WorkOrderRebuildFailOrder;
import cn.caijiajia.accountingoperation.domain.WorkOrderRebuildFailOrderExample;
import cn.caijiajia.accountingoperation.mapper.MetaRebuildFailOrderMapper;
import cn.caijiajia.accountingoperation.mapper.WorkOrderRebuildFailOrderMapper;
import cn.caijiajia.accountingoperation.service.meta.MigrationRebuildFailOrderService;
import cn.caijiajia.bankgateway.common.dto.QueryFundOrderInfoReq;
import cn.caijiajia.bankgateway.common.dto.QueryFundOrderInfoResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feignclient.LoanCustomerFeignClient;
import cn.caijiajia.feignclient.LoanOrderFeignClient;
import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.flowplus.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RebuildFailOrderService {

    @Autowired
    private Configs configs;

    @Autowired
    private WorkOrderRebuildFailOrderMapper workOrderRebuildFailOrderMapper;

    @Qualifier("transactionManager0")
    private DataSourceTransactionManager transactionManager;

    @Autowired
    private MetaRebuildFailOrderMapper metaRebuildFailOrderMapper;

    @Autowired
    private MigrationRebuildFailOrderService migrationRebuildFailOrderService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private LoanFeignDelegator loanFeignDelegator;

    @Autowired
    private FlowplusFeignDelegator flowplusFeignDelegator;

    @Autowired
    private LoanCustomerFeignClient loanCustomerFeignClient;
    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;

    @Autowired
    private LoanOrderFeignClient loanOrderFeignClient;
    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClientProxy;

    public static final String PROCESS_KEY = "RECREATE_ORDER";

    public void sendWorkOrder(String externalData) {
        moveMetaRebuildFailOrder(externalData);
        List<MetaRebuildFailOrder> failOrderBOList = fetchFailedOrder(externalData, 0);
        while (!CollectionUtils.isEmpty(failOrderBOList)) {
            int cursor = failOrderBOList.get(failOrderBOList.size() - 1).getId();
            initRebuildFailOrder(failOrderBOList);
            failOrderBOList = fetchFailedOrder(externalData, cursor);
        }
    }

    private void moveMetaRebuildFailOrder(String externalData) {
        Date fetchDate = StringUtils.isEmpty(externalData) ? DateTime.now().minusDays(1).toDate() : DateTime.parse(externalData, DateTimeFormat.forPattern("yyyyMMdd")).toDate();
        int pageNum = 1;
        List<MetaRebuildFailOrder> metaRebuildFailOrders;
        do {
            PageHelper.startPage(pageNum, 200, false);
            metaRebuildFailOrders = migrationRebuildFailOrderService.selectByDay(fetchDate);
            filterExistedData(metaRebuildFailOrders, fetchDate);
            if (!CollectionUtils.isEmpty(metaRebuildFailOrders)) {
                metaRebuildFailOrderMapper.batchInsert(metaRebuildFailOrders);
            }
            pageNum++;
        } while (!CollectionUtils.isEmpty(metaRebuildFailOrders));
    }


    private void filterExistedData(List<MetaRebuildFailOrder> metaRebuildFailOrders, Date fetchDate) {
        MetaRebuildFailOrderExample example = new MetaRebuildFailOrderExample();
        Iterator<MetaRebuildFailOrder> iterator = metaRebuildFailOrders.iterator();
        while (iterator.hasNext()) {
            MetaRebuildFailOrder metaRebuildFailOrder = iterator.next();
            example.createCriteria().andOrderNoEqualTo(metaRebuildFailOrder.getOrderNo()).andDayEqualTo(fetchDate);
            if (metaRebuildFailOrderMapper.countByExample(example) > 0) {
                example.clear();
                iterator.remove();
            }
        }
    }

    private void initRebuildFailOrder(List<MetaRebuildFailOrder> metaRebuildFailOrderList) {
        TransactionStatus status = transactionManager.getTransaction(null);
        try {
            String workOrderNo = sendFlowPlus();
            for (MetaRebuildFailOrder metaRebuildFailOrder : metaRebuildFailOrderList) {
                WorkOrderRebuildFailOrder rebuildFailOrder = new WorkOrderRebuildFailOrder();
                rebuildFailOrder.setWorkOrderNo(workOrderNo);
                rebuildFailOrder.setStageOrderNo(metaRebuildFailOrder.getOrderNo());
//                StageOrderResp stageOrder = stageOrderRpc.getStageOrder(metaRebuildFailOrder.getOrderNo());
//                StageOrderResp stageOrder = loanFeignDelegator.getStageOrder(metaRebuildFailOrder.getOrderNo());

                Object object = loanOrderFeignClientProxy.getStageOrder(metaRebuildFailOrder.getOrderNo());
                StageOrderResp stageOrder = JSON.parseObject(object.toString(), StageOrderResp.class);

//                CustomerResp customer = customerRpc.getCustomerByUid(stageOrder.getUid());
//                CustomerResp customer = loanFeignDelegator.getCustomerByUid(stageOrder.getUid());
                CustomerResp customer = loanCustomerFeignClientProxy.getCustomerByUid(stageOrder.getUid());
                List<QueryFundOrderInfoResp> fundOrderInfoList = bankGatewayProxyService.queryFundOrderInfo(QueryFundOrderInfoReq.builder().orderNo(stageOrder.getOrderNo()).fund(stageOrder.getBank()).build());
                rebuildFailOrder.setMobile(customer.getMobile());
                rebuildFailOrder.setCustomerName(customer.getName());
                rebuildFailOrder.setBussinessType(stageOrder.getBusinessType());
                rebuildFailOrder.setLendBank(stageOrder.getBank());
                rebuildFailOrder.setStage(stageOrder.getStage());
                rebuildFailOrder.setPrincipal(stageOrder.getPrinciple());
                rebuildFailOrder.setLendDate(CollectionUtils.isEmpty(fundOrderInfoList) ? new Date() : fundOrderInfoList.get(0).getValueDate());
                rebuildFailOrder.setFirstPlanRepaymentDate(new DateTime(stageOrder.getFirstInterestDate()).plusDays(30).toDate());
                rebuildFailOrder.setAuditStatus(RebuildAuditStatusEnum.INIT.toString());
                rebuildFailOrder.setHbLendStatus(LendStatusEnum.FAIL.toString());
                rebuildFailOrder.setBankLendStatus(LendStatusEnum.SUCCESS.toString());
                rebuildFailOrder.setRemark(RemarkEnum.FAILED_ORDER_REBUILD.getDesc());
                rebuildFailOrder.setWorkOrderType(WorkOrderTypeEnum.SYSTEM.toString());
                workOrderRebuildFailOrderMapper.insertSelective(rebuildFailOrder);
            }
            transactionManager.commit(status);
        } catch (Exception e) {
            log.error("【重建失败工单异常】", e);
            transactionManager.rollback(status);
        }
    }

    private String sendFlowPlus() {
        ProcessInstanceReq processInstanceReq = new ProcessInstanceReq();
        processInstanceReq.setProcessKey(PROCESS_KEY);
        processInstanceReq.setDueDate(DateTime.now().plusDays(configs.getFailOrderConfig().getWorkOrderEffectDays()).toDate());
        processInstanceReq.setVariables(Maps.newHashMap());
        ProcessInstanceResp processInstanceResp = flowplusFeignDelegator.startProcess(processInstanceReq);
        return processInstanceResp.getOrderNo();
    }


    private List<MetaRebuildFailOrder> fetchFailedOrder(String externalData, int cursor) {
        Date fetchDate = DateTime.now().minusDays(1).withTimeAtStartOfDay().toDate();
        if (StringUtils.isNotEmpty(externalData)) {
            fetchDate = new DateTime(externalData).toDate();
        }
        List<MetaRebuildFailOrder> failOrderBOList = fetchData(fetchDate, configs.getFailOrderConfig().getBatchSize(), cursor);
        removeDirtyData(failOrderBOList);
        return failOrderBOList;

    }

    private void removeDirtyData(List<MetaRebuildFailOrder> failOrderBOList) {
        if (!CollectionUtils.isEmpty(failOrderBOList)) {
            Iterator<MetaRebuildFailOrder> iterator = failOrderBOList.iterator();
            while (iterator.hasNext()) {
                MetaRebuildFailOrder metaRebuildFailOrder = iterator.next();
                try {
//                    StageOrderResp stageOrder = stageOrderRpc.getStageOrder(metaRebuildFailOrder.getOrderNo());
//                    StageOrderResp stageOrder = loanFeignDelegator.getStageOrder(metaRebuildFailOrder.getOrderNo());

                    Object object = loanOrderFeignClientProxy.getStageOrder(metaRebuildFailOrder.getOrderNo());
                    StageOrderResp stageOrder = JSON.parseObject(object.toString(), StageOrderResp.class);

                    //  分众小贷
                    List<QueryFundOrderInfoResp> fundOrderInfoList = bankGatewayProxyService.queryFundOrderInfo(QueryFundOrderInfoReq.builder().orderNo(stageOrder.getOrderNo()).fund(stageOrder.getBank()).build());
                    if (CollectionUtils.isEmpty(fundOrderInfoList)) {
                        log.info("【HQL数据抽取有误,银行订单不存在】" + JSON.toJSONString(metaRebuildFailOrder));
                        iterator.remove();
                    } else if ((!(Constants.BANK_ORDER_LENDING_STATUS.equals(fundOrderInfoList.get(0).getLendStatus()) && Constants.LOAN_ORDER_STATUSList.contains(stageOrder.getStatus()))) || existFailOrderRebuild(metaRebuildFailOrder.getOrderNo())) {
                        log.info("【HQL数据抽取有误】" + JSON.toJSONString(metaRebuildFailOrder));
                        iterator.remove();
                    }
                } catch (Exception e) {
                    iterator.remove();
                    log.error("【重建失败订单数据有误】" + JSON.toJSONString(metaRebuildFailOrder), e);
                }

            }

        }

    }

    private boolean existFailOrderRebuild(String orderNo) {
        WorkOrderRebuildFailOrderExample example = new WorkOrderRebuildFailOrderExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo);
        return workOrderRebuildFailOrderMapper.countByExample(example) > 0;
    }

    private List<MetaRebuildFailOrder> fetchData(Date fetchDate, Integer size, Integer cursor) {
        MetaRebuildFailOrderExample example = new MetaRebuildFailOrderExample();
        example.createCriteria()
                .andDayEqualTo(fetchDate)
                .andIdGreaterThanOrEqualTo(cursor);
        example.setOrderByClause("id limit " + size);
        List<MetaRebuildFailOrder> metaRebuildFailOrders = metaRebuildFailOrderMapper.selectByExample(example);
        return metaRebuildFailOrders;
    }

    public List<RebuildFailOrderResp> getFailRebuildOrder(String workOrderNo) {
        WorkOrderRebuildFailOrderExample example = new WorkOrderRebuildFailOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<WorkOrderRebuildFailOrder> failOrderList = workOrderRebuildFailOrderMapper.selectByExample(example);
        return failOrderList.stream().map(input -> {
            RebuildFailOrderResp rebuildFailOrderResp = new RebuildFailOrderResp();
            BeanUtils.copyProperties(input, rebuildFailOrderResp);
            return rebuildFailOrderResp;
        }).collect(Collectors.toList());
    }

    public void auditRebuildWorkOrder(RebuildAuditReq auditReq) {
        WorkOrderRebuildFailOrderExample example = new WorkOrderRebuildFailOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(auditReq.getWorkOrderNo());
        WorkOrderRebuildFailOrder rebuildFailOrder = new WorkOrderRebuildFailOrder();
        rebuildFailOrder.setAuditStatus(auditReq.getRebuildAuditStatus().toString());
        BeanUtils.copyProperties(auditReq, rebuildFailOrder);
        workOrderRebuildFailOrderMapper.updateByExampleSelective(rebuildFailOrder, example);
        flowplusFeignDelegator.completeTask(auditReq.getTaskId(), Maps.newHashMap());
    }

    public void updateAdjustStatus(String stageOrderNo, RebuildAuditStatusEnum adjustSuccess) {
        WorkOrderRebuildFailOrder updateFailOrder = new WorkOrderRebuildFailOrder();
        updateFailOrder.setAuditStatus(adjustSuccess.toString());
        WorkOrderRebuildFailOrderExample example = new WorkOrderRebuildFailOrderExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo);
        workOrderRebuildFailOrderMapper.updateByExampleSelective(updateFailOrder, example);
    }
}
