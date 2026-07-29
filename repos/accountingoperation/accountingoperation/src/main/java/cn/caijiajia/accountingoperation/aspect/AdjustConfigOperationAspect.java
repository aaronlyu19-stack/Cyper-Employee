package cn.caijiajia.accountingoperation.aspect;

import cn.caijiajia.accountingoperation.aspect.annotation.AdjustConfigOperationAnnotation;
import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationModuleEnum;
import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationTypeEnum;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonGroupBo;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleStatusUpdateReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveReasonReq;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.AdjustConfigOperationLog;
import cn.caijiajia.accountingoperation.domain.AdjustReason;
import cn.caijiajia.accountingoperation.domain.AdjustReasonGroupWithBLOBs;
import cn.caijiajia.accountingoperation.domain.AdjustRuleWithBLOBs;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.service.accountadjust.AdjustConfigOperationService;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustRuleService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.innersso.vo.Org;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * 调账规则配置日志切面
 * create by fuxiaofei
 * at 2021/9/10 10:51 上午
 */
@Aspect
@Component
@Slf4j
public class AdjustConfigOperationAspect {

    private static final String DETAIL_UPDATE_TEMPLATE = "%s修改前：\"%s\",修改后：\"%s\"";

    @Autowired
    private AdjustConfigOperationService adjustConfigOperationService;

    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;

    @Autowired
    private AdjustRuleService adjustRuleService;

    // 日志切面
    @Pointcut("@annotation(cn.caijiajia.accountingoperation.aspect.annotation.AdjustConfigOperationAnnotation)")
    public void pointcut(){
    }

    /**
     * 调账规则配置日志切面处理逻辑
     * @param pjp       切点
     */
    @Around("pointcut()")
    public Object around(ProceedingJoinPoint pjp) {
        // 1. 获取方法、参数及注解
        MethodSignature method = (MethodSignature) pjp.getSignature();
        AdjustConfigOperationAnnotation annotation = method.getMethod().getAnnotation(AdjustConfigOperationAnnotation.class);
        Object[] args = pjp.getArgs();
        // 2. 执行方法，获取结果
        Object result;
        try {
            result = pjp.proceed(args);
        } catch (Throwable e) {
            log.error("【调账规则配置日志切面处理】方法执行报错，方法：{}，参数：{}", method.getMethod().getName(), args, e);
            throw new RuntimeException(e);
        }
        // 3. 根据结果及参数拼装detail,并构建操作日志
        AdjustConfigOperationLog logDO = new AdjustConfigOperationLog();
        logDO.setOperationUid(ParameterThreadLocal.getUid());
        logDO.setOperationUser(ParameterThreadLocal.getName());
        Org org = innerssoVoFeignClientProxy.getUserDepartment(ParameterThreadLocal.getUid());
        logDO.setOperationDepartment(org.getOrgName());
        logDO.setOperationModule(annotation.module().getDes());
        parseDetailAndBuildLog(args, result, logDO, annotation);
        // 4. 保存操作日志
        adjustConfigOperationService.save(logDO);
        // 5. 返回执行结果
        return result;
    }

    /**
     * 解析操作详情，并构建操作日志
     * @param args              参数
     * @param result            结果
     * @param logDO             日志
     * @param annotation        方法注解
     */
    private void parseDetailAndBuildLog(Object[] args,
                                        Object result,
                                        AdjustConfigOperationLog logDO,
                                        AdjustConfigOperationAnnotation annotation) {
        // 1. 判断模块,根据模块进行适配的解析方法
        AdjustConfigOperationModuleEnum module = annotation.module();
        switch (module) {
            case RULE: parseDetailAndBuildLogRule(args, result, logDO, annotation);break;
            case GROUP: parseDetailAndBuildLogGroup(args, result, logDO, annotation);break;
            case REASON: parseDetailAndBuildLogReason(args, result, logDO, annotation);break;
        }
        logDO.setOperationTime(new Date());
    }

    /**
     * 解析操作详情，并构建操作日志(调账原因)
     */
    private void parseDetailAndBuildLogReason(Object[] args,
                                              Object result,
                                              AdjustConfigOperationLog logDO,
                                              AdjustConfigOperationAnnotation annotation) {
        // 调账原因：目前只有新增和禁用、启用
        if (AdjustConfigOperationTypeEnum.UPDATE_OR_CREATE.equals(annotation.type())) {
            // 获取结果，判断是修改还是新增
            Pair<Boolean, AdjustReason> pair = (Pair<Boolean, AdjustReason>) result;
            AdjustReason reason = pair.getValue();
            if (pair.getKey()) {
                // 新增
                logDO.setOperationType(AdjustConfigOperationTypeEnum.INSERT.getDes());
                logDO.setOperationDetail(reason.getAdjustReasonName());
            } else {
                ReserveReasonReq reasonReqs = (ReserveReasonReq) args[0];
                // 修改分为禁用、启用；之后可能会出现修改
                if ("DISABLE".equals(reasonReqs.getStatus())) {
                    // 禁用
                    logDO.setOperationType(AdjustConfigOperationTypeEnum.DISABLE.getDes());
                    logDO.setOperationDetail(reasonReqs.getAdjustReasonName());
                } else if ("ENABLE".equals(reasonReqs.getStatus())) {
                    // 启用
                    logDO.setOperationType(AdjustConfigOperationTypeEnum.ENABLE.getDes());
                    logDO.setOperationDetail(reasonReqs.getAdjustReasonName());
                }
            }
        }
    }

    /**
     * 解析操作详情，并构建操作日志(调账分类)
     */
    private void parseDetailAndBuildLogGroup(Object[] args,
                                              Object result,
                                              AdjustConfigOperationLog logDO,
                                              AdjustConfigOperationAnnotation annotation) {
        // 调账原因：目前只有新增和编辑
        if (AdjustConfigOperationTypeEnum.UPDATE_OR_CREATE.equals(annotation.type())) {
            // 获取结果，判断是修改还是新增
            Pair<Boolean, AdjustReasonGroupWithBLOBs> pair = (Pair<Boolean, AdjustReasonGroupWithBLOBs>) result;
            AdjustReasonGroupWithBLOBs group = pair.getValue();
            if (pair.getKey()) {
                // 新增
                logDO.setOperationType(AdjustConfigOperationTypeEnum.INSERT.getDes());
                logDO.setOperationDetail(group.getAdjustGroupName());
            } else {
                // 修改
                logDO.setOperationType(AdjustConfigOperationTypeEnum.UPDATE.getDes());
                RepayReverseAdjustReasonGroupBo newGroup = (RepayReverseAdjustReasonGroupBo) args[0];
                List<String> reasonList = newGroup.getReasonBoList().stream().map(RepayReverseAdjustReasonBo::getAdjustReasonName).collect(Collectors.toList());
                StringBuilder oldReasons = new StringBuilder();
                if (StringUtils.isNotBlank(group.getAdjustReason())) {
                    JSONArray adjustReasons = JSON.parseArray(group.getAdjustReason());
                    for (int i = 0; i < adjustReasons.size(); i++) {
                        JSONObject jsonObject = adjustReasons.getJSONObject(i);
                        oldReasons.append(jsonObject.get("adjustReasonName")).append(",");
                    }
                }
                String detail = String.format(DETAIL_UPDATE_TEMPLATE,
                        Constants.EMPTY, oldReasons.substring(0, oldReasons.length() - 1),
                        Arrays.toString(reasonList.toArray()));
                logDO.setOperationDetail(detail);
            }
        }
    }

    /**
     * 解析操作详情，并构建操作日志(调账规则)
     */
    private void parseDetailAndBuildLogRule(Object[] args,
                                              Object result,
                                              AdjustConfigOperationLog logDO,
                                              AdjustConfigOperationAnnotation annotation) {
//        const otherRule = `罚息：${INTEREST || 0}% | 违约金：${LATE_FEE || 0}% | 担保费：${WARRANTY_FEE || 0}% | 利息：${FEE || 0}%`;
//                const m0Rule = `担保费：${NOT_WARRANTY_FEE || 0}% | 利息：${NOT_FEE || 0}%`;
//        {"m0Rules":[{"component":"INTEREST","percent":100},{"component":"LATE_FEE","percent":100}],
//        "otherRules":[{"component":"INTEREST","percent":100},{"component":"FEE","percent":100},
//        {"component":"WARRANTY_FEE","percent":100},{"component":"LATE_FEE","percent":100}],
//        "overdueBeginDay":0,"overdueEndDay":0}
        AdjustConfigOperationTypeEnum type = annotation.type();
        if (AdjustConfigOperationTypeEnum.INSERT.equals(type)) {
            // 新增调账规则
            AdjustRuleWithBLOBs adjustRule = (AdjustRuleWithBLOBs) result;
            StringBuilder detail = getDetail(adjustRule);
            logDO.setOperationDetail(detail.toString());
            logDO.setOperationType(AdjustConfigOperationTypeEnum.INSERT.getDes());
        } else if (AdjustConfigOperationTypeEnum.UPDATE.equals(type)) {
            // 修改调账规则
            Pair<AdjustRuleWithBLOBs, AdjustRuleWithBLOBs> pair = (Pair<AdjustRuleWithBLOBs, AdjustRuleWithBLOBs>) result;
            AdjustRuleWithBLOBs oldRule = pair.getKey();
            StringBuilder detail = new StringBuilder();
            detail.append("\"").append(oldRule.getAdjustReasonGroup())
                    .append("\"\"").append(oldRule.getOverdueBeginDay()).append("至")
                    .append("\"\"").append(oldRule.getOverdueEndDay()).append("天")
                    .append("\"\"").append(oldRule.getDepartmentName()).append("\"");
            detail.append("\n");
            // 修改前
            String oldRuleDes = getRuleDes(pair.getValue().getAdjustRule());
            detail.append("修改前：").append("\"").append(oldRuleDes).append("\"").append("\n");
            // 修改后
            String ruleDes = getRuleDes(oldRule.getAdjustRule());
            detail.append("修改后：").append("\"").append(oldRuleDes).append("\"");

            logDO.setOperationDetail(detail.toString());
            logDO.setOperationType(AdjustConfigOperationTypeEnum.UPDATE.getDes());
        } else if (AdjustConfigOperationTypeEnum.ENABLE_OR_DISABLE.equals(type)) {
            // 启用或禁用调账规则
            AdjustRuleWithBLOBs adjustRule = (AdjustRuleWithBLOBs) result;
            ReserveAdjustRuleStatusUpdateReq req = (ReserveAdjustRuleStatusUpdateReq) args[0];
            String status = req.getStatus();
            StringBuilder detail = getDetail(adjustRule);
            if ("DISABLE".equals(status)) {
                // 禁用调账规则
                logDO.setOperationType(AdjustConfigOperationTypeEnum.DISABLE.getDes());
            } else {
                // 启用调账规则
                logDO.setOperationType(AdjustConfigOperationTypeEnum.ENABLE.getDes());
            }
            logDO.setOperationDetail(detail.toString());
        }
    }

    /**
     * 获取规则描述详情
     * @param adjustRule        规则
     * @return  描述
     */
    private StringBuilder getDetail(AdjustRuleWithBLOBs adjustRule) {
        StringBuilder detail = new StringBuilder();
        detail.append("\"").append(adjustRule.getAdjustReasonGroup())
                .append("\"\"").append(adjustRule.getOverdueBeginDay()).append("至")
                .append("\"\"").append(adjustRule.getOverdueEndDay()).append("天")
                .append("\"\"").append(adjustRule.getDepartmentName()).append("\"");
        String ruleDes = getRuleDes(adjustRule.getAdjustRule());
        detail.append("\"").append(ruleDes).append("\"");
        return detail;
    }

    /**
     * 获取调账规则描述
     * @param adjustRule      规则
     * @return  规则描述
     */
    public String getRuleDes(String adjustRule) {
        if (StringUtils.isBlank(adjustRule)) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        // 解析规则
//       const otherRule = `罚息：${INTEREST || 0}% | 违约金：${LATE_FEE || 0}% | 担保费：${WARRANTY_FEE || 0}% | 利息：${FEE || 0}%`;
//       const m0Rule = `担保费：${NOT_WARRANTY_FEE || 0}% | 利息：${NOT_FEE || 0}%`;
//        {"m0Rules":[{"component":"INTEREST","percent":100},{"component":"LATE_FEE","percent":100}],
//        "otherRules":[{"component":"INTEREST","percent":100},{"component":"FEE","percent":100},
//        {"component":"WARRANTY_FEE","percent":100},{"component":"LATE_FEE","percent":100}],
//        "overdueBeginDay":0,"overdueEndDay":0}
        JSONObject jsonObject = JSON.parseObject(adjustRule);
        JSONArray m0Rules = jsonObject.getJSONArray("m0Rules");
        if (m0Rules != null && m0Rules.size() > 0) {
            sb.append("未逾期分期：");
            Properties properties = new Properties();
            for (int i = 0; i < m0Rules.size(); i++) {
                JSONObject m0RulesJSONObject = m0Rules.getJSONObject(i);
                properties.put(m0RulesJSONObject.getString("component"), m0RulesJSONObject.get("percent"));
            }
            sb.append("担保费：").append(properties.get("WARRANTY_FEE") != null ? properties.get("WARRANTY_FEE") : 0).append("%|");
            sb.append("利息：").append(properties.get("FEE") != null ? properties.get("FEE") : 0).append("%");
        }
        JSONArray otherRules = jsonObject.getJSONArray("otherRules");
        if (otherRules != null && otherRules.size() > 0) {
            sb.append("，").append("逾期分期：");
            Properties properties = new Properties();
            for (int i = 0; i < otherRules.size(); i++) {
                JSONObject m0RulesJSONObject = otherRules.getJSONObject(i);
                properties.put(m0RulesJSONObject.getString("component"), m0RulesJSONObject.get("percent"));
            }
            sb.append("罚息：").append(properties.get("INTEREST") != null ? properties.get("INTEREST") : 0).append("%|");
            sb.append("违约金：").append(properties.get("LATE_FEE") != null ? properties.get("LATE_FEE") : 0).append("%|");
            sb.append("担保费：").append(properties.get("WARRANTY_FEE") != null ? properties.get("WARRANTY_FEE") : 0).append("%|");
            sb.append("利息：").append(properties.get("FEE") != null ? properties.get("FEE") : 0).append("%");
        }
        return sb.toString();
    }

}
