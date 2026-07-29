package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationModuleEnum;
import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationTypeEnum;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonGroupBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleStatusUpdateReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleUpdateReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveReasonReq;
import cn.caijiajia.accountingoperation.constant.AdjustGroupStatusEnum;
import cn.caijiajia.accountingoperation.constant.AdjustRuleStatusEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.mapper.*;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustConfigService;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustReasonService;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustRuleService;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class AccountAdjustConfigProxy {

    @Autowired
    private AdjustRuleMapper adjustRuleMapper;
    @Autowired
    private AdjustReasonMapper adjustReasonMapper;
    @Autowired
    private AdjustReasonGroupMapper adjustReasonGroupMapper;
    @Autowired
    private AdjustRuleDepartmentMappingMapper mappingMapper;
    @Autowired
    private AdjustRuleWorkOrderMapper adjustRuleWorkOrderMapper;
    @Autowired
    private AdjustConfigOperationLogMapper configOperationLogMapper;
    @Autowired
    private AdjustReasonService adjustReasonService;
    @Autowired
    private AccountAdjustConfigService adjustConfigService;
    @Autowired
    private AdjustRuleService adjustRuleService;
    @Autowired
    private WorkOrderCommonService workOrderCommonService;


    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateWorkOrder(String taskNo, String workOrderNo, WorkOrderStatusEnum workOrderStatusEnum){
        AdjustRuleWorkOrder adjustRuleWorkOrder = new AdjustRuleWorkOrder();
        if(StringUtils.isNotBlank(taskNo)){
            adjustRuleWorkOrder.setTaskNo(taskNo);
        }
        adjustRuleWorkOrder.setWorkOrderNo(workOrderNo);
        adjustRuleWorkOrder.setStatus(workOrderStatusEnum.name());
        AdjustRuleWorkOrderExample example = new AdjustRuleWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(adjustRuleWorkOrder.getWorkOrderNo());
        int flag = adjustRuleWorkOrderMapper.updateByExampleSelective(adjustRuleWorkOrder, example);
        log.info("更新 adjust_rule_work_order 表数量 ： {}" , flag);
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateWorkOrderRecord(CallbackFlowplusReq callbackFlowplusReq){
        AdjustRuleWorkOrder adjustRuleWorkOrder = new AdjustRuleWorkOrder();
        if(StringUtils.isNotBlank(callbackFlowplusReq.getRejectReason())){
            adjustRuleWorkOrder.setRejectReason(callbackFlowplusReq.getRejectReason());
        }
        adjustRuleWorkOrder.setStatus(workOrderCommonService.transToWorkOrderStatus(callbackFlowplusReq.getStatus()).name());
        AdjustRuleWorkOrderExample example = new AdjustRuleWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(callbackFlowplusReq.getWorkOrderNo());
        int flag = adjustRuleWorkOrderMapper.updateByExampleSelective(adjustRuleWorkOrder, example);
        log.info("更新 adjust_rule_work_order 表数量 ： {}" , flag);
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateConfig(CallbackFlowplusReq callbackFlowplusReq){
        AdjustConfigOperationLog configOperationLog = findLogByWorkOrderNo(callbackFlowplusReq.getWorkOrderNo());
        Checker.checkArgument(!Objects.isNull(configOperationLog), "未查到日志记录");
        AdjustRuleWorkOrder workOrder = findByWorkOrderNo(callbackFlowplusReq.getWorkOrderNo());
        Checker.checkArgument(!Objects.isNull(workOrder), "未查到工单记录");
        String name = workOrder.getCreatedBy();
        AdjustConfigOperationModuleEnum moduleEnum = convertDesEnum(configOperationLog.getOperationModule());
        switch (moduleEnum){
            case RULE:
                if(StringUtils.equals(configOperationLog.getOperationType(), AdjustConfigOperationTypeEnum.INSERT.getDes())){
                    ReserveAdjustRuleReq adjustRuleReq = JSON.parseObject(configOperationLog.getReqInfo(), ReserveAdjustRuleReq.class);
                    saveAdjustRule(adjustRuleReq, workOrder);
                }else if(StringUtils.equals(configOperationLog.getOperationType(), AdjustConfigOperationTypeEnum.UPDATE.getDes())){
                    ReserveAdjustRuleUpdateReq updateReq = JSON.parseObject(configOperationLog.getReqInfo(), ReserveAdjustRuleUpdateReq.class);
                    saveUpdateAdjustRule(updateReq, name);
                }else if(StringUtils.equals(configOperationLog.getOperationType(), AdjustConfigOperationTypeEnum.ENABLE.getDes()) ||
                        StringUtils.equals(configOperationLog.getOperationType(), AdjustConfigOperationTypeEnum.DISABLE.getDes())){
                    ReserveAdjustRuleStatusUpdateReq statusUpdateReq = JSON.parseObject(configOperationLog.getReqInfo(), ReserveAdjustRuleStatusUpdateReq.class);
                    updateAdjustRuleStatus(statusUpdateReq.getRuleNo(), statusUpdateReq.getStatus(), name);
                }
                break;
            case GROUP:
                RepayReverseAdjustReasonGroupBo groupBo = JSON.parseObject(configOperationLog.getReqInfo(), RepayReverseAdjustReasonGroupBo.class);
                saveAdjustReasonGroup(groupBo, name);
                break;
            case REASON:
                ReserveReasonReq reserveReasonReq = JSON.parseObject(configOperationLog.getReqInfo(), ReserveReasonReq.class);
                saveAdjustReason(reserveReasonReq.getAdjustReasonName(), reserveReasonReq.getStatus(), name);
                break;
        }
    }

    public AdjustConfigOperationModuleEnum convertDesEnum(String des){
        if (StringUtils.equals(AdjustConfigOperationModuleEnum.RULE.getDes(), des)){
            return AdjustConfigOperationModuleEnum.RULE;
        }else if (StringUtils.equals(AdjustConfigOperationModuleEnum.GROUP.getDes(), des)){
            return AdjustConfigOperationModuleEnum.GROUP;
        }else {
            return AdjustConfigOperationModuleEnum.REASON;
        }
    }

    public void saveAdjustReasonGroup(RepayReverseAdjustReasonGroupBo groupBo, String name){
        AdjustReasonGroupWithBLOBs group = adjustReasonService.findGroup(groupBo.getAdjustGroupCode());
        if (group == null) {
          group = new AdjustReasonGroupWithBLOBs();
          group.setAdjustGroupCode(groupBo.getAdjustGroupCode());
          group.setAdjustGroupName(groupBo.getAdjustGroupName());
          group.setAdjustDirection(groupBo.getAdjustDirection());
          group.setAdjustReason(JSON.toJSONString(groupBo.getReasonBoList()));
          group.setCreatedBy(name);
          group.setUpdateBy(name);
          group.setStatus(AdjustGroupStatusEnum.ENABLE.name());
          adjustReasonGroupMapper.insertSelective(group);
        } else {
          AdjustReasonGroupWithBLOBs result = new AdjustReasonGroupWithBLOBs();
          BeanCopyUtil.copy(group, result);
          result.setAdjustReason(JSON.toJSONString(groupBo.getReasonBoList()));
          result.setUpdateBy(name);
          adjustReasonGroupMapper.updateByPrimaryKeySelective(result);
        }
        log.info("调账分组更新成功");
    }

    public void saveAdjustReason(String adjustReasonName, String status, String name){
        AdjustReason adjustReason = adjustReasonService.findReason(adjustReasonName);
        if (adjustReason == null) {
          adjustReason = new AdjustReason();
          adjustReason.setAdjustReasonCode(adjustReasonName);
          adjustReason.setAdjustReasonName(adjustReasonName);
          adjustReason.setCreatedBy(name);
          adjustReason.setUpdateBy(name);
          adjustReason.setStatus(status);
          adjustReasonMapper.insertSelective(adjustReason);
        } else {
          AdjustReason result = new AdjustReason();
          BeanCopyUtil.copy(adjustReason, result);
          result.setAdjustReasonCode(adjustReasonName);
          result.setAdjustReasonName(adjustReasonName);
          result.setStatus(status);
          result.setUpdateBy(name);
          adjustReasonMapper.updateByPrimaryKeySelective(result);
        }
        log.info("调账原因更新成功");
    }

    public void updateAdjustRuleStatus(String ruleNo, String status, String name){
        AdjustRuleExample example = new AdjustRuleExample();
        example.createCriteria().andRuleNoEqualTo(ruleNo);
        AdjustRuleWithBLOBs adjustRule = new AdjustRuleWithBLOBs();
        adjustRule.setStatus(status);
        adjustRule.setUpdateBy(name);
        int flag = adjustRuleMapper.updateByExampleSelective(adjustRule, example);
        if (flag == 1){
            log.info("更新规则号：{}成功", ruleNo);
        }
    }

    public void updateLogStatus(String workOrderNo){
        AdjustConfigOperationLogExample example = new AdjustConfigOperationLogExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        AdjustConfigOperationLog operationLog = new AdjustConfigOperationLog();
        operationLog.setStatus(AdjustConfigOperationTypeEnum.ENABLE.name());
        int flag = configOperationLogMapper.updateByExampleSelective(operationLog, example);
        if(flag == 1){
            log.info("更新工单：{}状态成功" , workOrderNo);
        }
    }

    public AdjustConfigOperationModuleEnum transToModuleEnum(String module){
        AdjustConfigOperationModuleEnum moduleEnum = null;
        if (StringUtils.equals(AdjustConfigOperationModuleEnum.RULE.name(), module)) {
            moduleEnum = AdjustConfigOperationModuleEnum.RULE;
        }
        if (StringUtils.equals(AdjustConfigOperationModuleEnum.GROUP.name(), module)) {
            moduleEnum = AdjustConfigOperationModuleEnum.GROUP;
        }
        if (StringUtils.equals(AdjustConfigOperationModuleEnum.REASON.name(), module)) {
            moduleEnum = AdjustConfigOperationModuleEnum.REASON;
        }
        return moduleEnum;
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void saveConfigLog(AdjustConfigOperationLog operationLog){
        int flag = configOperationLogMapper.insertSelective(operationLog);
        log.info("插入 adjust_config_operation_log 表数据 ： {}" , flag);
    }

    public AdjustRuleWithBLOBs findByRuleNo(String ruleNo) {
        AdjustRuleExample example = new AdjustRuleExample();
        example.createCriteria().andRuleNoEqualTo(ruleNo);
        List<AdjustRuleWithBLOBs> adjustRuleWithBLOBs = adjustRuleMapper.selectByExampleWithBLOBs(example);
        Checker.checkArgument(CollectionUtils.size(adjustRuleWithBLOBs) == 1, "调账规则不存在");
        return adjustRuleWithBLOBs.get(0);
    }

    public List<AdjustRuleDepartmentMapping> findDepartmentByRuleNo(String ruleNo){
        AdjustRuleDepartmentMappingExample example = new AdjustRuleDepartmentMappingExample();
        example.createCriteria().andRuleNoEqualTo(ruleNo);
        return mappingMapper.selectByExample(example);
    }

    public AdjustRuleWorkOrder findByWorkOrderNo(String workOrderNo){
        AdjustRuleWorkOrderExample example = new AdjustRuleWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<AdjustRuleWorkOrder> workOrderList = adjustRuleWorkOrderMapper.selectByExample(example);
        return CollectionUtils.isEmpty(workOrderList) ? null : workOrderList.get(0);

    }
    public AdjustConfigOperationLog findLogByWorkOrderNo(String workOrderNo){
        AdjustConfigOperationLogExample example = new AdjustConfigOperationLogExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<AdjustConfigOperationLog> configOperationLogList = configOperationLogMapper.selectByExample(example);
        return CollectionUtils.isEmpty(configOperationLogList) ? null : configOperationLogList.get(0);
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void saveAdjustRule(ReserveAdjustRuleReq adjustRuleReq, AdjustRuleWorkOrder workOrder){
        adjustRuleService.checkExistRuleName(adjustRuleReq.getRuleName());
        AdjustRuleWithBLOBs adjustRule = new AdjustRuleWithBLOBs();
        adjustRule.setRuleNo(workOrder.getCode());
        adjustRule.setRuleName(adjustRuleReq.getRuleName());
        adjustRule.setAdjustReasonGroup(adjustRuleReq.getAdjustGroupName());
        adjustRule.setOverdueBeginDay(adjustRuleReq.getOverdueBeginDay());
        adjustRule.setOverdueEndDay(adjustRuleReq.getOverdueEndDay());
        adjustRule.setStatus(AdjustRuleStatusEnum.ENABLE.name());
        adjustRule.setAdjustRule(JSON.toJSONString(adjustRuleService.buildRuleBo(adjustRuleReq.getM0Rules(), adjustRuleReq.getOtherRules())));
        adjustRule.setCreatedBy(workOrder.getCreatedBy());
        adjustRule.setUpdateBy(workOrder.getUpdateBy());
        adjustRuleMapper.insertSelective(adjustRule);

        AdjustRuleDepartmentMapping ruleMapping;
        for (String departmentCode : adjustRuleReq.getDepartmentCode()) {
            ruleMapping = new AdjustRuleDepartmentMapping();
            ruleMapping.setRuleNo(workOrder.getCode());
            ruleMapping.setDepartmentCode(departmentCode);
            ruleMapping.setCreatedBy(workOrder.getCreatedBy());
            ruleMapping.setUpdateBy(workOrder.getUpdateBy());
            mappingMapper.insertSelective(ruleMapping);
        }
        log.info("新增规则名称：{}成功", adjustRuleReq.getRuleName());
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void saveUpdateAdjustRule(ReserveAdjustRuleUpdateReq adjustRuleUpdateReq, String name){
        AdjustRuleExample ruleExample = new AdjustRuleExample();
        ruleExample.createCriteria().andRuleNoEqualTo(adjustRuleUpdateReq.getRuleNo());
        AdjustRuleWithBLOBs adjustRule = new AdjustRuleWithBLOBs();
        adjustRule.setAdjustRule(JSON.toJSONString(adjustRuleService.buildRuleBo(adjustRuleUpdateReq.getM0Rules(), adjustRuleUpdateReq.getOtherRules())));
        adjustRule.setUpdateBy(name);
        adjustRuleMapper.updateByExampleSelective(adjustRule, ruleExample);

        AdjustRuleDepartmentMapping ruleMapping;
        AdjustRuleDepartmentMappingExample mappingExample = new AdjustRuleDepartmentMappingExample();
        mappingExample.createCriteria().andRuleNoEqualTo(adjustRuleUpdateReq.getRuleNo());
        mappingMapper.deleteByExample(mappingExample);

        for (String departmentCode : adjustRuleUpdateReq.getDepartmentCode()) {
            ruleMapping = new AdjustRuleDepartmentMapping();
            ruleMapping.setRuleNo(adjustRuleUpdateReq.getRuleNo());
            ruleMapping.setDepartmentCode(departmentCode);
            ruleMapping.setCreatedBy(name);
            ruleMapping.setUpdateBy(name);
            mappingMapper.insertSelective(ruleMapping);
        }
        log.info("更新规则号：{}成功", adjustRuleUpdateReq.getRuleNo());
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public AdjustRuleWorkOrder saveCreateRuleWorkOrderAndLog(ReserveAdjustRuleReq adjustRuleReq){
        //插入工单表
        AdjustRuleWorkOrder workOrder = adjustConfigService.buildAdjustRuleWorkOrder(IDUtils.genUUID(), adjustRuleReq.getRemark(), adjustRuleReq.getAnnexPaths());
        adjustRuleWorkOrderMapper.insertSelective(workOrder);
        String workOrderNo = workOrder.getWorkOrderNo();
        //插入日志表
        AdjustConfigOperationLog operationLog = adjustConfigService.parseDetailAndBuildLog(adjustRuleReq, workOrderNo,
                AdjustConfigOperationModuleEnum.RULE, AdjustConfigOperationTypeEnum.INSERT);
        saveConfigLog(operationLog);
        return workOrder;
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public AdjustRuleWorkOrder saveUpdateRuleWorkOrderAndLog(ReserveAdjustRuleUpdateReq updateReq){
        //插入工单表
        AdjustRuleWorkOrder workOrder = adjustConfigService.buildAdjustRuleWorkOrder(updateReq.getRuleNo(), updateReq.getRemark(), updateReq.getAnnexPaths());
        adjustRuleWorkOrderMapper.insertSelective(workOrder);
        String workOrderNo = workOrder.getWorkOrderNo();
        //插入日志表
        AdjustConfigOperationLog operationLog = adjustConfigService.parseDetailAndBuildLog(updateReq, workOrderNo,
                AdjustConfigOperationModuleEnum.RULE, AdjustConfigOperationTypeEnum.UPDATE);
        saveConfigLog(operationLog);
        return workOrder;
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public AdjustRuleWorkOrder saveStatusWorkOrderAndLog(ReserveAdjustRuleStatusUpdateReq statusUpdateReq){
        //插入工单表
        AdjustRuleWorkOrder workOrder = adjustConfigService.buildAdjustRuleWorkOrder(statusUpdateReq.getRuleNo(), statusUpdateReq.getStatus(), null);
        adjustRuleWorkOrderMapper.insertSelective(workOrder);
        String workOrderNo = workOrder.getWorkOrderNo();
        //插入日志表
        AdjustConfigOperationLog operationLog = adjustConfigService.parseDetailAndBuildLog(statusUpdateReq, workOrderNo,
                AdjustConfigOperationModuleEnum.RULE, AdjustConfigOperationTypeEnum.ENABLE_OR_DISABLE);
        saveConfigLog(operationLog);
        return workOrder;
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public AdjustRuleWorkOrder saveGroupWorkOrderAndLog(RepayReverseAdjustReasonGroupBo groupBo, AdjustConfigOperationTypeEnum type){
        //插入工单表
        AdjustRuleWorkOrder workOrder = adjustConfigService.buildAdjustGroupReasonWorkOrder(groupBo.getAdjustGroupCode(), AdjustConfigOperationModuleEnum.GROUP);
        adjustRuleWorkOrderMapper.insertSelective(workOrder);
        String workOrderNo = workOrder.getWorkOrderNo();
        //插入日志表
        AdjustConfigOperationLog operationLog = adjustConfigService.parseDetailAndBuildLog(groupBo, workOrderNo,
                AdjustConfigOperationModuleEnum.GROUP, type);
        saveConfigLog(operationLog);
        return workOrder;
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public AdjustRuleWorkOrder saveReasonWorkOrderAndLog(ReserveReasonReq reason, AdjustConfigOperationTypeEnum type){
        AdjustRuleWorkOrder workOrder = adjustConfigService.buildAdjustGroupReasonWorkOrder(reason.getAdjustReasonName(), AdjustConfigOperationModuleEnum.REASON);
        adjustRuleWorkOrderMapper.insertSelective(workOrder);
        String workOrderNo = workOrder.getWorkOrderNo();
        log.info("调账工单创建成功！开始发起审批流！workOrderNo{}", workOrderNo);
        //插入日志表
        AdjustConfigOperationLog operationLog = adjustConfigService.parseDetailAndBuildLog(reason, workOrderNo,
                AdjustConfigOperationModuleEnum.REASON, type);
        saveConfigLog(operationLog);
        return workOrder;
    }

    public AdjustReasonGroupWithBLOBs findReasonGroup(String adjustGroupCode){
        AdjustReasonGroupExample example = new AdjustReasonGroupExample();
        example.createCriteria().andAdjustGroupCodeEqualTo(adjustGroupCode);
        List<AdjustReasonGroupWithBLOBs> reasonGroupList = adjustReasonGroupMapper.selectByExampleWithBLOBs(example);
        return CollectionUtils.isEmpty(reasonGroupList) ? null : reasonGroupList.get(0);
    }

    public AdjustReason findReason(String adjustReasonCode){
        AdjustReasonExample example = new AdjustReasonExample();
        example.createCriteria().andAdjustReasonCodeEqualTo(adjustReasonCode);
        List<AdjustReason> reasonList = adjustReasonMapper.selectByExample(example);
        return CollectionUtils.isEmpty(reasonList) ? null : reasonList.get(0);
    }

    public List<AdjustRuleDepartmentMapping> findRuleDepartmentMapping(String ruleNo, String departmentCode){
        AdjustRuleDepartmentMappingExample example = new AdjustRuleDepartmentMappingExample();
        AdjustRuleDepartmentMappingExample.Criteria criteria = example.createCriteria();
        if(StringUtils.isNotBlank(ruleNo)){
            criteria.andRuleNoEqualTo(ruleNo);
        }
        if(StringUtils.isNotBlank(departmentCode)){
            criteria.andDepartmentCodeEqualTo(departmentCode);
        }
        return mappingMapper.selectByExample(example);
    }

    public List<AdjustRuleDepartmentMapping> findRuleDeaprtmentMappingV2(List<String> departmentCodeList){
        AdjustRuleDepartmentMappingExample example = new AdjustRuleDepartmentMappingExample();
        example.createCriteria().andDepartmentCodeIn(departmentCodeList);
        return mappingMapper.selectByExample(example);
    }
}
