package cn.caijiajia.fundcore.service.fundcore.jointloan;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.framework.exceptions.clearing.ClearingCheckException;
import cn.caijiajia.fundcore.bo.clearing.ClearingChangeSceneBo;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.domain.SubRepayPlanSnapshot;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.mapper.SubRepayPlanSnapshotMapper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.monitor.ClearingLogMonitor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.StringConvertUtils;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 子借据还款计划快照服务类，负责记录子借据还款计划的快照信息。
 *
 * @author 黄士民
 * @date 2025/5/29 15:38
 */
@Slf4j
@Service
public class SubRepayPlanSnapshotService {

    @Autowired
    private SubRepayPlanSnapshotMapper subRepayPlanSnapshotMapper;

    @Autowired
    private ClearingCheckHelper clearingCheckHelper;

    /**
     * 快照 上一次 存储前缀
     */
    private final static String PRE = "pre";

    /**
     * 记录子借据还款计划的快照信息
     *
     * @param subRepayPlanItemBos 子借据还款计划项列表
     * @param origRepayMap        原始还款计划项映射，键为分期期数
     * @param sceneBo             二清变更场景信息
     */
    public void recordSnapshot(List<SubRepayPlanItemBo> subRepayPlanItemBos, Map<String, SubRepayPlanItemBo> origRepayMap, ClearingChangeSceneBo sceneBo) {

        try {
            // 将子借据还款计划项列表转换为子借据还款计划快照列表
            List<SubRepayPlanSnapshot> repayPlanList = subRepayPlanItemBos.stream().map(repayPlanItem -> {
                // 将子借据还款计划项转换为子借据还款计划快照
                SubRepayPlanSnapshot repayPlanSnapshot = itemBo2PlanSnapshot(repayPlanItem);

                // 如果原始还款计划项映射不为空
                if (!CollectionUtils.isEmpty(origRepayMap)) {
                    // 获取对应分期期数的原始还款计划项
                    SubRepayPlanItemBo origItem = origRepayMap.get(repayPlanItem.getSubLoanReceiptNo() + "_" + repayPlanItem.getStageNo());

                    // 复制上次数据元素到快照对象
                    copyAllPreValue(repayPlanSnapshot, origItem);

                    // 记录调整异常日志
                    recordErrorAdjustLog(origItem);
                }

                // 如果二清变更场景信息不为空
                if (sceneBo != null) {
                    // 设置二清变更场景信息到快照对象
                    setClearingChangeScene(repayPlanSnapshot, sceneBo);
                }

                return repayPlanSnapshot;
            }).collect(Collectors.toList());

            // 批量插入子借据还款计划快照列表到数据库
            subRepayPlanSnapshotMapper.batchInsert(repayPlanList);
        } catch (ClearingCheckException e) {
            // 记录二清处理异常日志
            recordClearingErrorLog(subRepayPlanItemBos, e.getMessage());
            log.warn("二清处理异常", e);
        } catch (Exception e) {
            log.warn("二清处理异常", e);
            throw e;
        }

    }

    /**
     * 记录二清处理异常日志
     *
     * @param planItemBoList 子借据还款计划项列表
     * @param message        异常信息
     */
    private void recordClearingErrorLog(List<SubRepayPlanItemBo> planItemBoList, String message) {
        try {
            // 如果异常信息不为空
            if (StringUtils.isNotBlank(message)) {
                // 获取子借据还款计划项列表中的第一个元素
                SubRepayPlanItemBo planItemBo = planItemBoList.get(0);
                // 记录子分期二清异常订单变更日志
                log.warn("子分期二清异常订单变更,{},{}", JSON.toJSONString(planItemBoList), message);
                // 记录子分期二清日志
                ClearingLogMonitor.recordSubPlanLog(planItemBo.getFund(), planItemBo.getStageOrderNo(), planItemBo.getStageNo());
            }
        } catch (Exception e) {
            log.warn("子分期记录日志异常", e);
        }
    }


    /**
     * 设置二清变更场景信息到子借据还款计划快照对象
     *
     * @param repayPlanSnapshot 子借据还款计划快照对象
     * @param bo                二清变更场景信息
     */
    private void setClearingChangeScene(SubRepayPlanSnapshot repayPlanSnapshot, ClearingChangeSceneBo bo) {
        // 设置变更场景代码
        repayPlanSnapshot.setChangeScene(bo.getChangeSceneEnum().getCode());
        // 获取变更场景时间
        Date date = bo.getChangeSceneTime();
        // 如果变更场景为还款
        if (ClearingChangeSceneEnum.REPAY.getCode().equals(repayPlanSnapshot.getChangeScene())) {
            // 将应还款日期转换为日期对象
            date = DateUtils.stringToDate(repayPlanSnapshot.getDueRepaidDate(), DateStyle.YYYY_MM_DD);
            // 如果应还款标签为代偿
            if (ClearingRepayLabelEnum.COMPENSATORY.getCode().equals(repayPlanSnapshot.getDueLabel())) {
                // 将变更场景设置为代偿
                repayPlanSnapshot.setChangeScene(ClearingChangeSceneEnum.COMPENSATORY.getCode());
            }
            // 如果应还款标签为回购
            if (ClearingRepayLabelEnum.BUYBACK.getCode().equals(repayPlanSnapshot.getDueLabel())) {
                // 将变更场景设置为回购
                repayPlanSnapshot.setChangeScene(ClearingChangeSceneEnum.BUYBACK.getCode());
            }
        }
        // 如果变更场景为结清
        if (ClearingChangeSceneEnum.SETTLEMENT.getCode().equals(repayPlanSnapshot.getChangeScene())) {
            // 将资金还款时间设置为变更场景时间
            date = repayPlanSnapshot.getFundRepaidTime();
        }
        // 如果未禁用结清且满足子借据应还款调整事件转为结清事件的条件
        if (!bo.isDisableSettle() && ClearingCompareHelper.subDueAdjustEvent2SettleEvent(repayPlanSnapshot)) {
            // 将变更场景设置为结清
            repayPlanSnapshot.setChangeScene(ClearingChangeSceneEnum.SETTLEMENT.getCode());
            // 将资金还款时间设置为变更场景时间
            date = repayPlanSnapshot.getFundRepaidTime();
        }
        // 将变更场景时间转换为字符串并设置到快照对象中
        repayPlanSnapshot.setChangeSceneDate(DateUtils.dateToString(Optional.ofNullable(date).orElse(new Date()), DateStyle.YYYY_MM_DD_HH_MM_SS));
    }

    /**
     * 记录调整异常日志
     *
     * @param planItemBo 子借据还款计划项
     */
    private void recordErrorAdjustLog(SubRepayPlanItemBo planItemBo) {
        try {
            // 判断资金状态是否为全部还款
            boolean ifFundStatus = ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == planItemBo.getFundStatus();
            // 判断红包状态是否为全部还款
            boolean ifHbStatus = ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == planItemBo.getHbStatus();
            // 判断实际标签是否不为空
            boolean ifActualLabel = !StringUtils.isEmpty(planItemBo.getActualLabel());
            // 判断应还款标签是否不为空
            boolean ifDueLabel = !StringUtils.isEmpty(planItemBo.getDueLabel());
            // 判断对账状态是否为成功
            boolean ifReconSuccess = ReconResultStatus.SUCCESS.name().equals(planItemBo.getReconState());
            // 如果所有条件都满足
            if (ifFundStatus && ifHbStatus && ifActualLabel && ifDueLabel && ifReconSuccess) {
                // 记录订单已终态发生修改的日志
                log.warn("订单{}，已终态发生修改", planItemBo.getStageOrderNo());
                // 记录日志
                ClearingLogMonitor.recordLog(planItemBo.getFund(), planItemBo.getStageOrderNo(), planItemBo.getStageNo());
            }
        } catch (Exception e) {
            log.warn("记录日志异常", e);
        }
    }


    /**
     * 将子借据还款计划项 BO 转换为子借据还款计划快照 PO
     *
     * @param itemBo 分期计划 BO
     * @return 转换后的子借据还款计划快照 PO
     */
    private SubRepayPlanSnapshot itemBo2PlanSnapshot(SubRepayPlanItemBo itemBo) {
        SubRepayPlanSnapshot repayPlan = new SubRepayPlanSnapshot();
        BeanUtils.copyProperties(itemBo, repayPlan);
        return repayPlan;
    }

    /**
     * 反射从 origItem 中获取并存储到 target 中含有 pre 匹配的字段属性
     *
     * @param target   目标对象，子借据还款计划快照
     * @param origItem 原始对象，子借据还款计划项
     */
    private void copyAllPreValue(SubRepayPlanSnapshot target, SubRepayPlanItemBo origItem) {

        try {
            // 如果目标对象或原始对象为空，直接返回
            if (target == null || origItem == null) {
                return;
            }
            // 获取目标对象的所有声明字段
            Field[] fields = target.getClass().getDeclaredFields();

            // 遍历所有字段
            for (Field field : fields) {
                // 获取字段名
                String fieldName = field.getName();
                // 如果字段名不以 PRE 开头，跳过当前循环
                if (!fieldName.startsWith(PRE)) {
                    continue;
                }

                // 获取 pre 开头的字段并截取 preDueBreachEarlySettle -> breachEarlySettle
                String preField = StringConvertUtils.firstLower(fieldName.replaceFirst(PRE, ""));

                // 通过反射获取对应字段值并设置到目标对象 target
                setValue(target, fieldName, origItem, preField);

            }
        } catch (Exception e) {
            // 记录设置字段值异常日志
            log.warn("设置字段值异常,target:{},orig:{}", JSON.toJSONString(target), JSON.toJSONString(origItem), e);
            throw e;
        }
    }

    /**
     * 通过反射设置目标对象的字段值
     *
     * @param target      目标对象，子借据还款计划快照
     * @param targetField 目标字段名
     * @param source      源对象，子借据还款计划项
     * @param sourceFiled 源字段名
     */
    private void setValue(SubRepayPlanSnapshot target, String targetField, SubRepayPlanItemBo source, String sourceFiled) {
        // 如果源对象为空，直接返回
        if (source == null) {
            return;
        }
        // 通过反射获取源对象的字段值
        Object sourceValue = ReflectUtil.getFieldValue(source, sourceFiled);
        // 如果源字段值为空，直接返回
        if (sourceValue == null) {
            return;
        }
        // 通过反射调用目标对象的 setter 方法设置字段值
        ReflectUtil.invoke(target, new StringBuilder("set").append(StringConvertUtils.firstUpper(targetField)).toString(), sourceValue);
    }
}
