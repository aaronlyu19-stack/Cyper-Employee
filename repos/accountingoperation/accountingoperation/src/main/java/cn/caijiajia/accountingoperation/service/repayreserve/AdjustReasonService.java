package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationTypeEnum;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonGroupBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveReasonGroupGetReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveReasonReq;
import cn.caijiajia.accountingoperation.constant.AdjustGroupStatusEnum;
import cn.caijiajia.accountingoperation.constant.AdjustReasonStatusEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.AdjustReasonGroupMapper;
import cn.caijiajia.accountingoperation.mapper.AdjustReasonMapper;
import cn.caijiajia.accountingoperation.proxy.AccountAdjustConfigProxy;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AdjustReasonService {
    @Autowired
    private AdjustReasonGroupMapper reasonGroupMapper;
    @Autowired
    private AdjustReasonMapper adjustReasonMapper;
    @Autowired
    private FlowplusRpcService flowplusRpcService;
    @Autowired
    private AccountAdjustConfigProxy adjustConfigProxy;

    /**
     * 创建或更新组.
     *
     * @param groupBo
     */
    public void createOrUpdate(RepayReverseAdjustReasonGroupBo groupBo) {
        AdjustReasonGroupWithBLOBs group = findGroup(groupBo.getAdjustGroupCode());
        AdjustConfigOperationTypeEnum type = group == null ? AdjustConfigOperationTypeEnum.INSERT : AdjustConfigOperationTypeEnum.UPDATE;
        AdjustRuleWorkOrder workOrder = adjustConfigProxy.saveGroupWorkOrderAndLog(groupBo, type);
        String workOrderNo = workOrder.getWorkOrderNo();
        log.info("调账配置工单创建成功！开始发起审批流！workOrderNo{}", workOrderNo);

        //开始审批
        ProcessInstanceResp processInstanceResp;
        try {
            processInstanceResp = flowplusRpcService.startAccountAdjustGroupOrReasonProcess(workOrderNo);
            Checker.checkAndThrowException(processInstanceResp == null || org.apache.commons.lang3.StringUtils.isEmpty(processInstanceResp.getOrderNo()),
                    "BPM审批流返回值异常！");
        } catch (Exception e) {
            adjustConfigProxy.updateWorkOrder(null, workOrderNo, WorkOrderStatusEnum.EXCEPTION);
            log.error("调用BPM审批流异常!", e);
            throw new CjjClientException(12001, "调用BPM审批流异常！", e);
        }
        adjustConfigProxy.updateWorkOrder(processInstanceResp.getOrderNo(), workOrderNo, WorkOrderStatusEnum.APPROVING);
        log.info("调账工单发单成功！workOrderNo:{},taskNo:{}", workOrderNo, processInstanceResp.getOrderNo());
    }

    /**
     * 创建或更新原因.
     *
     * @param reason
     */
    public void createOrUpdateReason(ReserveReasonReq reason) {
        AdjustReason adjustReason = findReason(reason.getAdjustReasonName());
        AdjustConfigOperationTypeEnum type = adjustReason == null ? AdjustConfigOperationTypeEnum.INSERT : AdjustConfigOperationTypeEnum.UPDATE;
        AdjustRuleWorkOrder workOrder = adjustConfigProxy.saveReasonWorkOrderAndLog(reason, type);
        String workOrderNo = workOrder.getWorkOrderNo();
        log.info("调账配置工单创建成功！开始发起审批流！workOrderNo{}", workOrderNo);

        //开始审批
        ProcessInstanceResp processInstanceResp;
        try {
            processInstanceResp = flowplusRpcService.startAccountAdjustGroupOrReasonProcess(workOrderNo);
            Checker.checkAndThrowException(processInstanceResp == null || org.apache.commons.lang3.StringUtils.isEmpty(processInstanceResp.getOrderNo()),
                    "BPM审批流返回值异常！");
        } catch (Exception e) {
            adjustConfigProxy.updateWorkOrder(null, workOrderNo, WorkOrderStatusEnum.EXCEPTION);
            log.error("调用BPM审批流异常!", e);
            throw new CjjClientException(12001, "调用BPM审批流异常！", e);
        }
        adjustConfigProxy.updateWorkOrder(processInstanceResp.getOrderNo(), workOrderNo, WorkOrderStatusEnum.APPROVING);
        log.info("调账配置工单发单成功！workOrderNo:{},taskNo:{}", workOrderNo, processInstanceResp.getOrderNo());
    }

    /**
     * 查询所有的原因.
     */
    public List<RepayReverseAdjustReasonBo> findAllReason(AdjustReasonStatusEnum statusEnum) {
        List<AdjustReason> all = findReason(statusEnum);
        return all.stream().map(it -> {
            RepayReverseAdjustReasonBo reasonBo = new RepayReverseAdjustReasonBo();
            reasonBo.setAdjustReasonCode(it.getAdjustReasonCode());
            reasonBo.setAdjustReasonName(it.getAdjustReasonName());
            reasonBo.setUpdatedAt(it.getUpdatedAt());
            reasonBo.setUpdatedBy(it.getUpdateBy());
            reasonBo.setStatus(it.getStatus());
            return reasonBo;
        }).collect(Collectors.toList());
    }

    /**
     * 查询所有的分组.
     *
     * @return
     */
    public List<RepayReverseAdjustReasonGroupBo> findAllGroup(ReserveReasonGroupGetReq groupReq) {
        AdjustGroupStatusEnum statusEnum = AdjustGroupStatusEnum.instance(groupReq.getStatus()).orElse(null);
        String filterType = groupReq.getType();

        List<RepayReverseAdjustReasonBo> allReason = findAllReason(AdjustReasonStatusEnum.ENABLE);
        List<String> reasons = allReason.stream().map(RepayReverseAdjustReasonBo::getAdjustReasonCode).collect(Collectors.toList());
        List<AdjustReasonGroupWithBLOBs> all = findGroup(statusEnum);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(filterType)) {
            List<String> filterList = new java.util.ArrayList<>(Collections.singletonList("普通减免"));
            if (Constants.Y.equals(filterType)) {
                filterList.add("特殊减免");
            }
            all = all.stream().filter(o -> filterList.contains(o.getAdjustGroupCode())).collect(Collectors.toList());
        }
        if(org.apache.commons.collections4.CollectionUtils.isEmpty(all)){
            return null;
        }
        return all.stream().map(it -> {
            RepayReverseAdjustReasonGroupBo groupBo = new RepayReverseAdjustReasonGroupBo();
            groupBo.setAdjustGroupCode(it.getAdjustGroupCode());
            groupBo.setAdjustGroupName(it.getAdjustGroupName());
            groupBo.setAdjustDirection(it.getAdjustDirection());
            groupBo.setUpdatedAt(it.getUpdatedAt());
            groupBo.setUpdatedBy(it.getUpdateBy());
            groupBo.setStatus(it.getStatus());
            groupBo.setReasonBoList(Lists.newArrayList());
            if (StringUtils.isNotBlank(it.getAdjustReason())) {
                groupBo.setReasonBoList(JSON.parseArray(it.getAdjustReason(), RepayReverseAdjustReasonBo.class));
                groupBo.filterReason(reasons);
            }
            return groupBo;
        }).collect(Collectors.toList());
    }


    public AdjustReasonGroupWithBLOBs findGroup(String groupCode) {
        AdjustReasonGroupExample example = new AdjustReasonGroupExample();
        example.createCriteria().andAdjustGroupCodeEqualTo(groupCode);
        List<AdjustReasonGroupWithBLOBs> group = reasonGroupMapper.selectByExampleWithBLOBs(example);
        return CollectionUtils.isEmpty(group) ? null : group.get(0);
    }

    public AdjustReason findReason(String reasonCode) {
        AdjustReasonExample example = new AdjustReasonExample();
        example.createCriteria().andAdjustReasonCodeEqualTo(reasonCode);
        List<AdjustReason> group = adjustReasonMapper.selectByExampleWithBLOBs(example);
        return CollectionUtils.isEmpty(group) ? null : group.get(0);
    }

    public List<AdjustReasonGroupWithBLOBs> findGroup(AdjustGroupStatusEnum statusEnum) {
        AdjustReasonGroupExample example = new AdjustReasonGroupExample();
        if (statusEnum != null) {
            example.createCriteria().andStatusEqualTo(statusEnum.name());
        }
        List<AdjustReasonGroupWithBLOBs> group = reasonGroupMapper.selectByExampleWithBLOBs(example);
        Checker.checkArgument(CollectionUtils.isNotEmpty(group), "调账分组配置为空");
        return group;
    }

    public List<AdjustReason> findReason(AdjustReasonStatusEnum statusEnum) {
        AdjustReasonExample example = new AdjustReasonExample();
        if (statusEnum != null) {
            example.createCriteria().andStatusEqualTo(statusEnum.name());
        }
        List<AdjustReason> adjustReasons = adjustReasonMapper.selectByExampleWithBLOBs(example);
        Checker.checkArgument(CollectionUtils.isNotEmpty(adjustReasons), "调账原因配置为空");
        return adjustReasons;
    }

}
