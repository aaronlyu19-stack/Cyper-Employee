package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.tag.TagDetailReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagWorkOrderApproverReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagWorkOrderStartReq;
import cn.caijiajia.accountingoperation.common.resp.tag.TagDetailResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.delegator.OaPlusFeignDelegator;
import cn.caijiajia.accountingoperation.domain.TTagWorkOrder;
import cn.caijiajia.accountingoperation.domain.TagBatch;
import cn.caijiajia.accountingoperation.mapper.TagBatchMapper;
import cn.caijiajia.accountingoperation.proxy.TagWorkOrderProxy;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.accountingoperation.util.BpmUtil.isOprSystem;

/**
 * date 2019/12/17
 * time 上午11:49
 *
 * @author lilongsheng
 */
@Service
@Slf4j
public class TagWorkOrderService {

    @Autowired
    private Configs configs;

    @Autowired
    private FlowplusRpcService flowplusRpcService;

    @Autowired
    private TagWorkOrderProxy tagWorkOrderProxy;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private TagBatchMapper tagBatchMapper;

    @Autowired
    private OaPlusFeignDelegator oaPlusFeignDelegator;

    public void startWorkOrder(TagWorkOrderStartReq tagWorkOrderStartReq) {
        ProcessInstanceResp processInstanceResp;
        try {
            List<TagBatch> tagBatches = tagWorkOrderProxy.selectTagBatchByBatchNo(tagWorkOrderStartReq.getBatchNo());
            if (CollectionUtils.isEmpty(tagBatches)) {
                throw new CjjClientException(12001, "校验未完成，请稍后发单");
            }
            processInstanceResp = flowplusRpcService.startTagProcess(tagWorkOrderStartReq);
        } catch (Exception e) {
            throw new CjjClientException(12001, "资产标签工单发起失败，请稍后再试");
        }
        String workOrderNo = processInstanceResp.getOrderNo();
        tagWorkOrderProxy.initTagWorkOrder(tagWorkOrderStartReq, workOrderNo);
    }

    public void approveWorkOrder(TagWorkOrderApproverReq tagWorkOrderApproverReq) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("message", "yes");
        try {
            if (isOprSystem()) {
                this.callOaPlus(tagWorkOrderApproverReq);
            } else {
                flowplusRpcService.completeTask(tagWorkOrderApproverReq.getTaskId(), variables);
            }
        } catch (Exception e) {
            throw new CjjClientException(12001, "「资产标签工单审核异常」请稍后重试", e);
        }
    }

    /**
     * 调用oaplus发起工单
     * @param tagWorkOrderApproverReq
     */
    private void callOaPlus(TagWorkOrderApproverReq tagWorkOrderApproverReq) {
        Map<String, String> params = Maps.newHashMap();
        params.put("commentMsg", tagWorkOrderApproverReq.getRejectReason());
        params.put("processInstId", tagWorkOrderApproverReq.getProcessInstId());
        params.put("processKey", configs.getTagConfig().get("processKeyNew").toString());
        params.put("taskInstId", tagWorkOrderApproverReq.getTaskId());
        params.put("submitUid", ParameterThreadLocal.getUid());
        params.put("actionName", tagWorkOrderApproverReq.getActionName());
        oaPlusFeignDelegator.completeTask(params);
    }

    public void rejectWorkOrder(TagWorkOrderApproverReq tagWorkOrderApproverReq) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("message", "no");
        variables.put("rejectReason", tagWorkOrderApproverReq.getRejectReason());
        try {
            if (isOprSystem()) {
                this.callOaPlus(tagWorkOrderApproverReq);
            } else {
                flowplusRpcService.rejectWorkOrder(tagWorkOrderApproverReq.getTaskId(), variables);
            }
        } catch (Exception e) {
            throw new CjjClientException(12001, "「资产标签工单踢退异常」请稍后重试", e);
        }
    }

    public Object getPullValue() {
        JSONObject tagGroupJson = new JSONObject();
        for (TagGroupEnum tagGroupEnum : TagGroupEnum.values()) {
            switch (tagGroupEnum) {
                case BELONG:
                    break;
                default:
                    tagGroupJson.put(tagGroupEnum.name(), tagGroupEnum.getDesc());
            }
        }
        return tagGroupJson;
    }

    public TagDetailResp getDagDetail(TagDetailReq tagDetailReq) {
        return tagWorkOrderProxy.selectTagBatchDetailWithTagDetailReq(tagDetailReq);


    }

    public void onReceiveFlowPlusMessage(FlowplusWorkOrderMsg message) {
        WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(message.getStatus());
        String taskNo = message.getOrderNo();
        distributedLock.lock(Constants.ORDER_TAG_LOCK_PRE + taskNo);
        try {
            List<TTagWorkOrder> tTagWorkOrders = tagWorkOrderProxy.selectWorkOrderRecordByTaskNo(Lists.newArrayList(taskNo));
            if (CollectionUtils.isEmpty(tTagWorkOrders)) {
                log.warn("该资产标签工单记录不存在，taskNo:{}", taskNo);
                return;
            }
            TTagWorkOrder tTagWorkOrder = tTagWorkOrders.get(0);
            if (!Constants.NOT_FINISHED_WORK_ORDER_STATUS.contains(tTagWorkOrder.getStatus())) {
                log.info("资产标签工单状态已经是入账结束状态，工单号:{}，状态:{}", taskNo, tTagWorkOrder.getStatus());
                return;
            }

            String operator = workOrderCommonService.getCorrectName(message.getOperator());
            switch (workOrderStatusEnum) {
                case EXPIRED:
                    tagWorkOrderProxy.expiredWorkOrder(taskNo, WorkOrderStatusEnum.EXPIRED, null);
                    log.info("该资产标签工单过期结案，工单号:{}", taskNo);
                    break;
                case REJECTED:
                    tagWorkOrderProxy.rejectedWorkOrder(taskNo, WorkOrderStatusEnum.REJECTED, operator, message.getRejectReason());
                    log.info("该资产标签工单踢退结案，工单号:{}", taskNo);
                    break;
                case SUCCESS:
                    tagWorkOrderProxy.successWorkOrder(taskNo, WorkOrderStatusEnum.SUCCESS, operator);
                    log.info("该资产标签工单审核结案，工单号:{}", taskNo);
                    ruleCheckManage(taskNo);
                default:
                    break;
            }
        } finally {
            distributedLock.unlock(Constants.ORDER_TAG_LOCK_PRE + taskNo);
        }
    }

    public void ruleCheckManage(String taskNo) {
        List<TTagWorkOrder> tTagWorkOrders = tagWorkOrderProxy.selectWorkOrderRecordByTaskNo(Lists.newArrayList(taskNo));
        if (CollectionUtils.isEmpty(tTagWorkOrders)) {
            log.warn("「资产标签管理工单」该工单号{}不存在", taskNo);
        }
        TTagWorkOrder tTagWorkOrder = tTagWorkOrders.get(0);
        String batchNo = tTagWorkOrder.getBatchNo();
        List<TagBatch> tagBatches = tagWorkOrderProxy.selectTagBatchByBatchNo(batchNo);
        if (CollectionUtils.isEmpty(tagBatches)) {
            log.warn("「资产标签管理工单」该工单号{}不存在", taskNo);
        }
        tagWorkOrderProxy.asyncThreadUpdate(taskNo,tagBatches.get(0));
    }

    public TagBatch getTagBatchInfo(String batchNo) {
        return tagBatchMapper.selectByBatchNo(batchNo);
    }
}
