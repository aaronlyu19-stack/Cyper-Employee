package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountentry.common.util.JsonUtil;
import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationModuleEnum;
import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationTypeEnum;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonGroupBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleStatusUpdateReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleUpdateReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveReasonReq;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.proxy.AccountAdjustConfigProxy;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustRuleService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.WorkOrderNoProduceUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AccountAdjustConfigService {

    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Autowired
    private AccountAdjustConfigProxy configProxy;
    @Autowired
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;
    @Autowired
    private AdjustRuleService adjustRuleService;
    @Autowired
    private WorkOrderCommonService workOrderCommonService;
    @Autowired
    private DistributedLock distributedLock;

    private static final String RULE_NAME = "【规则名称】：";
    private static final String ADJUST_REASON_GROUP = "【调账原因分类】：";
    private static final String OVER_DAY = "【客户逾期天数】：";
    private static final String ADJUST_DEPARTMENT = "【所属部门】：";
    private static final String ADJUST_OVERDUE = "【逾期分期-调账比例】：";
    private static final String ADJUST_UNDUE = "【未逾期分期-调账比例】：";
    private static final String ADJUST_STATUS = "【状态】：";
    private static final String ADJUST_GROUP = "【调账分类】：";
    private static final String ADJUST_REASON = "【调账原因】：";
    private static final String ADJUST_DIRECTION = "【调账方向】：";


    /**
     * 接受工单系统消息
     *
     * @param message 消息体内容
     */
    public void onReceiveFlowPlusMessage(FlowplusWorkOrderMsg message) {
        CallbackFlowplusReq req = workOrderCommonService.transToCallbackFlowplusReq(message);
        callback(req);
    }

    public void callback(CallbackFlowplusReq callbackFlowplusReq){
        log.info("调账配置工单入参：{}", JsonUtil.toJSONString(callbackFlowplusReq));
        WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(callbackFlowplusReq.getStatus());
        String workOrderNo = callbackFlowplusReq.getWorkOrderNo();
        distributedLock.lock(Constants.ACCOUNT_ADJUST_CONFIG_LOCK_PRE + workOrderNo);
        try{
            AdjustRuleWorkOrder adjustRuleWorkOrder = configProxy.findByWorkOrderNo(workOrderNo);
            if(Objects.isNull(adjustRuleWorkOrder)){
                log.warn("调账配置工单记录不存在，workOrderNo:{}", workOrderNo);
                return;
            }
            if(!Constants.NOT_FINISHED_WORK_ORDER_STATUS.contains(adjustRuleWorkOrder.getStatus())){
                log.info("调账配置工单状态已经是入账结束状态，请核对");
                return;
            }
            switch (workOrderStatusEnum){
                case EXPIRED:
                    log.info("调账工单过期结案，工单号:{}", workOrderNo);
                    configProxy.updateWorkOrderRecord(callbackFlowplusReq);
                    break;
                case REJECTED:
                    log.info("调账工单踢退结案，工单号:{}", workOrderNo);
                    configProxy.updateWorkOrderRecord(callbackFlowplusReq);
                    break;
                case SUCCESS:
                    log.info("调账工单审批通过，工单号:{}", workOrderNo);
                    configProxy.updateWorkOrderRecord(callbackFlowplusReq);
                    configProxy.updateConfig(callbackFlowplusReq);
                    configProxy.updateLogStatus(workOrderNo);
                    break;
                default:
                    break;
            }
        }finally {
            distributedLock.unlock(Constants.ACCOUNT_ADJUST_CONFIG_LOCK_PRE + workOrderNo);
        }
    }

    public AdjustConfigOperationLog parseDetailAndBuildLog(Object object,
                                                           String workOrderNo,
                                                           AdjustConfigOperationModuleEnum module,
                                                           AdjustConfigOperationTypeEnum typeEnum){
        String type = typeEnum.name();
        switch (module) {
            case RULE:
                return parseDetailAndBuildLogRule(object, type, workOrderNo);
            case GROUP:
                return parseDetailAndBuildLogGroup(object, type, workOrderNo);
            case REASON:
                return parseDetailAndBuildLogReason(object, type, workOrderNo);
        }
        return null;
    }

    public AdjustConfigOperationLog parseDetailAndBuildLogRule(Object req, String type, String workOrderNo){
        AdjustConfigOperationLog logDO = new AdjustConfigOperationLog();
        logDO.setOperationModule(AdjustConfigOperationModuleEnum.RULE.getDes());
        logDO.setOperationUid(ParameterThreadLocal.getUid());
        logDO.setOperationUser(ParameterThreadLocal.getName());
        Org org = innerssoVoFeignClientProxy.getUserDepartment(ParameterThreadLocal.getUid());
        logDO.setOperationDepartment(org.getOrgName());
        Date date = new Date();
        logDO.setOperationTime(date);
        logDO.setCreateAt(date);
        String json = JSON.toJSONString(req);
        logDO.setReqInfo(json);
        logDO.setWorkOrderNo(workOrderNo);
        logDO.setStatus(AdjustConfigOperationTypeEnum.DISABLE.name());

        if (AdjustConfigOperationTypeEnum.INSERT.name().equals(type)) {
            AdjustRuleWithBLOBs adjustBLOBS = new AdjustRuleWithBLOBs();
            ReserveAdjustRuleReq adjustRuleReq = JSON.parseObject(json, ReserveAdjustRuleReq.class);
            adjustBLOBS.setRuleName(adjustRuleReq.getRuleName());
            adjustBLOBS.setAdjustReasonGroup(adjustRuleReq.getAdjustGroupName());
            adjustBLOBS.setOverdueBeginDay(adjustRuleReq.getOverdueBeginDay());
            adjustBLOBS.setOverdueEndDay(adjustRuleReq.getOverdueEndDay());

            StringBuilder detail = parseDetail(adjustBLOBS);
            detail.append(getRuleDepartmentName(adjustRuleReq.getDepartmentCode())).append(Constants.LINE_FEED);
            String adjustRule = JSON.toJSONString(adjustRuleService.buildRuleBo(adjustRuleReq.getM0Rules(), adjustRuleReq.getOtherRules()));
            detail.append(getRuleDes(adjustRule)).append(Constants.LINE_FEED);
            detail.append(ADJUST_STATUS).append(AdjustConfigOperationTypeEnum.ENABLE.getDes());

            logDO.setOperationType(AdjustConfigOperationTypeEnum.INSERT.getDes());
            logDO.setPreValue("-");
            logDO.setPostValue(detail.toString());
        } else if (AdjustConfigOperationTypeEnum.UPDATE.name().equals(type)){
            ReserveAdjustRuleUpdateReq adjustRuleUpdateReq = JSON.parseObject(json, ReserveAdjustRuleUpdateReq.class);
            AdjustRuleWithBLOBs adjustBLOBS = configProxy.findByRuleNo(adjustRuleUpdateReq.getRuleNo());
            List<AdjustRuleDepartmentMapping> mappingList = configProxy.findDepartmentByRuleNo(adjustRuleUpdateReq.getRuleNo());
//            Checker.checkArgument(CollectionUtils.isNotEmpty(mappingList), "不存在与该规则匹配的部门");

            List<String> oldDepartmentCodeList = mappingList.stream().map(AdjustRuleDepartmentMapping::getDepartmentCode).collect(Collectors.toList());
            StringBuilder oldDetail = parseDetail(adjustBLOBS);
            oldDetail.append(getRuleDepartmentName(oldDepartmentCodeList)).append(Constants.LINE_FEED);
            oldDetail.append(getRuleDes(adjustBLOBS.getAdjustRule())).append(Constants.LINE_FEED);
            oldDetail.append(ADJUST_STATUS).append(AdjustConfigOperationTypeEnum.ENABLE.getDes());

            StringBuilder newDetail = parseDetail(adjustBLOBS);
            newDetail.append(getRuleDepartmentName(adjustRuleUpdateReq.getDepartmentCode())).append(Constants.LINE_FEED);
            String adjustRule = JSON.toJSONString(adjustRuleService.buildRuleBo(adjustRuleUpdateReq.getM0Rules(), adjustRuleUpdateReq.getOtherRules()));
            newDetail.append(getRuleDes(adjustRule)).append(Constants.LINE_FEED);
            newDetail.append(ADJUST_STATUS).append(AdjustConfigOperationTypeEnum.ENABLE.getDes());

            logDO.setOperationType(AdjustConfigOperationTypeEnum.UPDATE.getDes());
            logDO.setPreValue(oldDetail.toString());
            logDO.setPostValue(newDetail.toString());
        }else if(AdjustConfigOperationTypeEnum.ENABLE_OR_DISABLE.name().equals(type)){
            ReserveAdjustRuleStatusUpdateReq statusUpdateReq = JSON.parseObject(json, ReserveAdjustRuleStatusUpdateReq.class);
            AdjustRuleWithBLOBs adjustBLOBS = configProxy.findByRuleNo(statusUpdateReq.getRuleNo());
            List<AdjustRuleDepartmentMapping> departmentMappingList = configProxy.findDepartmentByRuleNo(statusUpdateReq.getRuleNo());
            List<String> departmentCode = departmentMappingList.stream().map(AdjustRuleDepartmentMapping::getDepartmentCode).collect(Collectors.toList());
            StringBuilder oldDetail = parseDetail(adjustBLOBS);
            oldDetail.append(getRuleDepartmentName(departmentCode)).append(Constants.LINE_FEED);
            oldDetail.append(getRuleDes(adjustBLOBS.getAdjustRule())).append(Constants.LINE_FEED);
            oldDetail.append(ADJUST_STATUS).append(AdjustConfigOperationTypeEnum.valueOf(adjustBLOBS.getStatus()).getDes());

            StringBuilder newDetail = parseDetail(adjustBLOBS);
            newDetail.append(getRuleDepartmentName(departmentCode)).append(Constants.LINE_FEED);
            newDetail.append(getRuleDes(adjustBLOBS.getAdjustRule())).append(Constants.LINE_FEED);
            newDetail.append(ADJUST_STATUS).append(AdjustConfigOperationTypeEnum.valueOf(statusUpdateReq.getStatus()).getDes());

            logDO.setOperationType(AdjustConfigOperationTypeEnum.valueOf(statusUpdateReq.getStatus()).getDes());
            logDO.setPreValue(oldDetail.toString());
            logDO.setPostValue(newDetail.toString());
        }
        return logDO;
    }

    public AdjustConfigOperationLog parseDetailAndBuildLogReason(Object req, String type, String workOrderNo){
        AdjustConfigOperationLog logDO = new AdjustConfigOperationLog();
        logDO.setOperationModule(AdjustConfigOperationModuleEnum.REASON.getDes());
        logDO.setOperationUid(ParameterThreadLocal.getUid());
        logDO.setOperationUser(ParameterThreadLocal.getName());
        Org org = innerssoVoFeignClientProxy.getUserDepartment(ParameterThreadLocal.getUid());
        logDO.setOperationDepartment(org.getOrgName());
        Date date = new Date();
        logDO.setOperationTime(date);
        logDO.setCreateAt(date);
        String json = JSON.toJSONString(req);
        logDO.setReqInfo(json);
        logDO.setWorkOrderNo(workOrderNo);
        logDO.setStatus(AdjustConfigOperationTypeEnum.DISABLE.name());
        ReserveReasonReq reserveReasonReq = JSON.parseObject(json, ReserveReasonReq.class);

        if(AdjustConfigOperationTypeEnum.INSERT.name().equals(type)){
            logDO.setPreValue("-");
            logDO.setPostValue(ADJUST_REASON.concat(reserveReasonReq.getAdjustReasonName()));
            logDO.setOperationType(AdjustConfigOperationTypeEnum.INSERT.getDes());
        }else if(AdjustConfigOperationTypeEnum.UPDATE.name().equals(type)){
            StringBuilder oldDetail = new StringBuilder();
            StringBuilder newDetail = new StringBuilder();
            AdjustReason reason = configProxy.findReason(reserveReasonReq.getAdjustReasonName());
            oldDetail.append(ADJUST_REASON).append(reason.getAdjustReasonName()).append(Constants.LINE_FEED)
                    .append(ADJUST_STATUS).append(AdjustConfigOperationTypeEnum.valueOf(reason.getStatus()).getDes());
            newDetail.append(ADJUST_REASON).append(reserveReasonReq.getAdjustReasonName()).append(Constants.LINE_FEED)
                    .append(ADJUST_STATUS).append(AdjustConfigOperationTypeEnum.valueOf(reserveReasonReq.getStatus()).getDes());
            logDO.setPreValue(oldDetail.toString());
            logDO.setPostValue(newDetail.toString());
            logDO.setOperationType(AdjustConfigOperationTypeEnum.valueOf(reserveReasonReq.getStatus()).getDes());
        }
        return logDO;
    }

    public AdjustConfigOperationLog parseDetailAndBuildLogGroup(Object bo,String type, String workOrderNo){
        AdjustConfigOperationLog logDO = new AdjustConfigOperationLog();
        logDO.setOperationModule(AdjustConfigOperationModuleEnum.GROUP.getDes());
        logDO.setOperationUid(ParameterThreadLocal.getUid());
        logDO.setOperationUser(ParameterThreadLocal.getName());
        Org org = innerssoVoFeignClientProxy.getUserDepartment(ParameterThreadLocal.getUid());
        logDO.setOperationDepartment(org.getOrgName());
        Date date = new Date();
        logDO.setOperationTime(date);
        logDO.setCreateAt(date);
        String json = JSON.toJSONString(bo);
        logDO.setReqInfo(json);
        logDO.setWorkOrderNo(workOrderNo);
        logDO.setStatus(AdjustConfigOperationTypeEnum.DISABLE.name());
        RepayReverseAdjustReasonGroupBo adjustReasonGroupBo = JSON.parseObject(json, RepayReverseAdjustReasonGroupBo.class);

        if(AdjustConfigOperationTypeEnum.INSERT.name().equals(type)){
            StringBuilder detail = parseGroupDetail(adjustReasonGroupBo);
            logDO.setPreValue("-");
            logDO.setPostValue(detail.toString());
        }else if(AdjustConfigOperationTypeEnum.UPDATE.name().equals(type)){
            AdjustReasonGroupWithBLOBs oldReasonGroup = configProxy.findReasonGroup(adjustReasonGroupBo.getAdjustGroupCode());
            RepayReverseAdjustReasonGroupBo oldResonGroupBo = new RepayReverseAdjustReasonGroupBo();
            oldResonGroupBo.setAdjustGroupName(oldReasonGroup.getAdjustGroupName());
            oldResonGroupBo.setAdjustDirection(oldReasonGroup.getAdjustDirection());
            oldResonGroupBo.setReasonBoList(JSON.parseArray(oldReasonGroup.getAdjustReason(), RepayReverseAdjustReasonBo.class));

            StringBuilder oldDetail = parseGroupDetail(oldResonGroupBo);
            StringBuilder newDetail = parseGroupDetail(adjustReasonGroupBo);
            logDO.setPreValue(oldDetail.toString());
            logDO.setPostValue(newDetail.toString());
        }
        logDO.setOperationType(AdjustConfigOperationTypeEnum.valueOf(type).getDes());
        return logDO;
    }

    public StringBuilder parseDetail(AdjustRuleWithBLOBs adjustRule) {
        StringBuilder detail = new StringBuilder();
        detail.append(RULE_NAME).append(adjustRule.getRuleName()).append(Constants.LINE_FEED)
                .append(ADJUST_REASON_GROUP).append(adjustRule.getAdjustReasonGroup()).append(Constants.LINE_FEED)
                .append(OVER_DAY).append(adjustRule.getOverdueBeginDay()).append("至")
                .append(adjustRule.getOverdueEndDay()).append("天").append(Constants.LINE_FEED);
        return detail;
    }

    public StringBuilder parseGroupDetail(RepayReverseAdjustReasonGroupBo adjustReasonGroupBo){
        StringBuilder detail = new StringBuilder();
        detail.append(ADJUST_GROUP).append(adjustReasonGroupBo.getAdjustGroupName()).append(Constants.LINE_FEED)
                .append(ADJUST_REASON).append(getReasonList(adjustReasonGroupBo.getReasonBoList())).append(Constants.LINE_FEED)
                .append(ADJUST_DIRECTION).append(adjustReasonGroupBo.getAdjustDirection());
        return detail;
    }

    public String getReasonList(List<RepayReverseAdjustReasonBo> reasonBoList){
        StringBuilder stringBuilder = new StringBuilder();
        for(RepayReverseAdjustReasonBo bo : reasonBoList){
            stringBuilder.append(bo.getAdjustReasonName()).append(" ");
        }
        return stringBuilder.toString();
    }
    public String getRuleDepartmentName(List<String> departmentCode){
        if (CollectionUtils.isEmpty(departmentCode)){
            return ADJUST_DEPARTMENT;
        }
        List<Org> orgs = innerssoVoFeignClientProxy.findOrgsById(departmentCode);
        StringBuilder sb = new StringBuilder();
        sb.append(ADJUST_DEPARTMENT);
        for(Org org : orgs){
            sb.append(org.getOrgName()).append(" ");
        }
        return sb.toString();
    }

    public String getRuleDes(String adjustRule) {
        if (org.apache.commons.lang3.StringUtils.isBlank(adjustRule)) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        JSONObject jsonObject = JSON.parseObject(adjustRule);
        JSONArray m0Rules = jsonObject.getJSONArray("m0Rules");
        if (m0Rules != null && m0Rules.size() > 0) {
            sb.append(ADJUST_UNDUE);
            Properties properties = new Properties();
            for (int i = 0; i < m0Rules.size(); i++) {
                JSONObject m0RulesJSONObject = m0Rules.getJSONObject(i);
                properties.put(m0RulesJSONObject.getString("component"), m0RulesJSONObject.get("percent"));
            }
            sb.append("利息：").append(properties.get("FEE") != null ? properties.get("FEE") : 0).append("%|");
            sb.append("担保费：").append(properties.get("WARRANTY_FEE") != null ? properties.get("WARRANTY_FEE") : 0).append("%|");
            sb.append("资产咨询顾问服务费：").append(properties.get("AMC_FEE") != null ? properties.get("AMC_FEE") : 0).append("%|");
            sb.append("提前结清手续费：").append(properties.get("EARLY_SETTLE_FEE") != null ? properties.get("EARLY_SETTLE_FEE") : 0).append("%");
        }
        JSONArray otherRules = jsonObject.getJSONArray("otherRules");
        if (otherRules != null && otherRules.size() > 0) {
            sb.append(Constants.LINE_FEED).append(ADJUST_OVERDUE);
            Properties properties = new Properties();
            for (int i = 0; i < otherRules.size(); i++) {
                JSONObject m0RulesJSONObject = otherRules.getJSONObject(i);
                properties.put(m0RulesJSONObject.getString("component"), m0RulesJSONObject.get("percent"));
            }
            sb.append("利息：").append(properties.get("FEE") != null ? properties.get("FEE") : 0).append("%|");
            sb.append("罚息：").append(properties.get("INTEREST") != null ? properties.get("INTEREST") : 0).append("%|");
            sb.append("违约金：").append(properties.get("LATE_FEE") != null ? properties.get("LATE_FEE") : 0).append("%|");
            sb.append("担保费：").append(properties.get("WARRANTY_FEE") != null ? properties.get("WARRANTY_FEE") : 0).append("%|");
            sb.append("资产咨询顾问服务费：").append(properties.get("AMC_FEE") != null ? properties.get("AMC_FEE") : 0).append("%|");
            sb.append("提前结清手续费：").append(properties.get("EARLY_SETTLE_FEE") != null ? properties.get("EARLY_SETTLE_FEE") : 0).append("%");
        }
        return sb.toString();
    }

    public AdjustRuleWorkOrder buildAdjustRuleWorkOrder(String code, String remark, List<String> annexPaths){
        AdjustRuleWorkOrder adjustRuleWorkOrder = new AdjustRuleWorkOrder();
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.ACCOUNT_ADJUST_CONFIG);
        adjustRuleWorkOrder.setWorkOrderNo(workOrderNo);
        adjustRuleWorkOrder.setWorkOrderNoType(AdjustConfigOperationModuleEnum.RULE.name());
        adjustRuleWorkOrder.setCode(code);
        adjustRuleWorkOrder.setStatus(WorkOrderStatusEnum.PENDING.name());
        adjustRuleWorkOrder.setOrderReason(remark);
        adjustRuleWorkOrder.setCreatedBy(ParameterThreadLocal.getName());
        adjustRuleWorkOrder.setUpdateBy(ParameterThreadLocal.getName());
        if(CollectionUtils.isNotEmpty(annexPaths)){
            JSONObject extend = new JSONObject();
            extend.put(cn.caijiajia.accountingoperation.common.constants.Constants.ANNEX_PATH, getAppendPath(annexPaths).toString());
            adjustRuleWorkOrder.setExtend(extend.toJSONString());
        }
        return adjustRuleWorkOrder;
    }

    public AdjustRuleWorkOrder buildAdjustGroupReasonWorkOrder(String code, AdjustConfigOperationModuleEnum moduleEnum){
        AdjustRuleWorkOrder adjustRuleWorkOrder = new AdjustRuleWorkOrder();
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.ACCOUNT_ADJUST_CONFIG);
        adjustRuleWorkOrder.setWorkOrderNo(workOrderNo);
        adjustRuleWorkOrder.setWorkOrderNoType(moduleEnum.name());
        adjustRuleWorkOrder.setCode(code);
        adjustRuleWorkOrder.setStatus(WorkOrderStatusEnum.PENDING.name());
        adjustRuleWorkOrder.setCreatedBy(ParameterThreadLocal.getName());
        adjustRuleWorkOrder.setUpdateBy(ParameterThreadLocal.getName());
        return adjustRuleWorkOrder;
    }
    public StringBuilder getAppendPath(List<String> annexPaths) {
        StringBuilder stringBuilder = new StringBuilder();
        if (CollectionUtils.isNotEmpty(annexPaths)) {
            for (int i = 0; i < annexPaths.size(); i++) {
                stringBuilder.append(annexPaths.get(i));
                if (i != annexPaths.size() - 1) {
                    stringBuilder.append(",");
                }
            }
        }
        return stringBuilder;
    }
}
