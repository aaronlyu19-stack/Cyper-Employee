package cn.caijiajia.fundcore.service.fundcore.clearing;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.framework.exceptions.clearing.ClearingCheckException;
import cn.caijiajia.fundcore.bo.clearing.ClearingChangeSceneBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanSnapshotBo;
import cn.caijiajia.fundcore.domain.RepayPlanSnapshot;
import cn.caijiajia.fundcore.domain.RepayPlanSnapshotExample;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.mapper.RepayPlanSnapshotMapper;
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
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/9
 * @desc 还款计划快照表  统计原始应还、优惠、应还、已还/应结、未还/剩余、实结、减免
 **/
@Slf4j
@Service
public class RepayPlanSnapshotService {

    /**
     * 快照 上一次 存储前缀
     */
    private final static String PRE = "pre";

    @Autowired
    private RepayPlanSnapshotMapper repayPlanSnapshotMapper;
    @Autowired
    private ClearingCheckHelper clearingCheckHelper;

    /**
     * 记录快照
     *
     * @param changePlanItemList
     * @param origRepayMap
     */
    public void recordSnapshot(List<RepayPlanItemBo> changePlanItemList, Map<Integer, RepayPlanItemBo> origRepayMap, ClearingChangeSceneBo sceneBo) {

        try {
            List<RepayPlanSnapshot> repayPlanList = changePlanItemList.stream().map(repayPlanItem -> {
                RepayPlanSnapshot repayPlanSnapshot = itemBo2Plan(repayPlanItem);

                if (!CollectionUtils.isEmpty(origRepayMap)) {

                    RepayPlanItemBo origItem = origRepayMap.get(repayPlanItem.getStageNo());

                    // 复制上次数据元素到快照对象
                    copyAllPreValue(repayPlanSnapshot, origItem);

                    // 记录调整异常日志
                    recordErrorAdjustLog(origItem);
                }

                if (sceneBo != null) {
                    setClearingChangeScene(repayPlanSnapshot, sceneBo);
                }

                clearingCheckHelper.checkRepaySnapshot(repayPlanSnapshot);

                return repayPlanSnapshot;
            }).collect(Collectors.toList());

            repayPlanSnapshotMapper.batchInsert(repayPlanList);
        } catch (ClearingCheckException e) {
            recordClearingErrorLog(changePlanItemList, e.getMessage());
            log.warn("二清处理异常", e);
        } catch (Exception e) {
            log.warn("二清处理异常", e);
            throw e;
        }

    }

    private void setClearingChangeScene(RepayPlanSnapshot repayPlanSnapshot, ClearingChangeSceneBo bo) {
        repayPlanSnapshot.setRsv3(bo.getChangeSceneEnum().getCode());
        Date date = bo.getChangeSceneTime();
        if (ClearingChangeSceneEnum.REPAY.getCode().equals(repayPlanSnapshot.getRsv3())) {
            date = DateUtils.stringToDate(repayPlanSnapshot.getRsv2(), DateStyle.YYYY_MM_DD);
            if (ClearingRepayLabelEnum.COMPENSATORY.getCode().equals(repayPlanSnapshot.getDueLabel())) {
                repayPlanSnapshot.setRsv3(ClearingChangeSceneEnum.COMPENSATORY.getCode());
            }
            if (ClearingRepayLabelEnum.BUYBACK.getCode().equals(repayPlanSnapshot.getDueLabel())) {
                repayPlanSnapshot.setRsv3(ClearingChangeSceneEnum.BUYBACK.getCode());
            }
        }
        if (ClearingChangeSceneEnum.SETTLEMENT.getCode().equals(repayPlanSnapshot.getRsv3())) {
            date = repayPlanSnapshot.getFundRepaidTime();
        }
        if (!bo.isDisableSettle() && ClearingCompareHelper.dueAdjustEvent2SettleEvent(repayPlanSnapshot)) {
            repayPlanSnapshot.setRsv3(ClearingChangeSceneEnum.SETTLEMENT.getCode());
            date = repayPlanSnapshot.getFundRepaidTime();

        }
        repayPlanSnapshot.setRsv4(DateUtils.dateToString(Optional.ofNullable(date).orElse(new Date()), DateStyle.YYYY_MM_DD_HH_MM_SS));
    }

    /**
     * 记录快照
     *
     * @param changeRepayPlanItem
     * @param origRepayPlanItem
     */
    public void recordSnapshot(RepayPlanItemBo changeRepayPlanItem, RepayPlanItemBo origRepayPlanItem, ClearingChangeSceneBo sceneBo) {

        try {
            RepayPlanSnapshot repayPlanSnapshot = itemBo2Plan(changeRepayPlanItem);

            // 复制上次数据元素到快照对象
            copyAllPreValue(repayPlanSnapshot, origRepayPlanItem);

            if (sceneBo != null) {
                setClearingChangeScene(repayPlanSnapshot, sceneBo);
            }

            recordErrorAdjustLog(origRepayPlanItem);

            clearingCheckHelper.checkRepaySnapshot(repayPlanSnapshot);

            repayPlanSnapshotMapper.insertSelective(repayPlanSnapshot);
        } catch (ClearingCheckException e) {
            log.warn("二清检查异常", e);
            recordClearingErrorLog(changeRepayPlanItem, e.getMessage());
        } catch (Exception e) {
            log.warn("二清处理异常", e);
            throw e;
        }

    }

    /**
     * 反射 从origItem中获取并存储 到target中含有pre匹配的字段属性
     *
     *
     * @param target
     * @param origItem
     */
    private void copyAllPreValue(RepayPlanSnapshot target, RepayPlanItemBo origItem) {

        try {
            if (target == null || origItem == null) {
                return;
            }
            Field[] fields = target.getClass().getDeclaredFields();


            for (Field field : fields) {
                String fieldName = field.getName();
                if (!fieldName.startsWith(PRE)) {
                    continue;
                }

                // 获取pre开头的字段并截取 preDueBreachEarlySettle -> breachEarlySettle
                String preField = StringConvertUtils.firstLower(fieldName.replaceFirst(PRE, ""));

                // 通过反射获取对应字段值 并设置到目标对象target
                setValue(target, fieldName, origItem, preField);

            }
        } catch (Exception e) {
            log.warn("设置字段值异常,target:{},orig:{}", JSON.toJSONString(target), JSON.toJSONString(origItem), e);
            throw e;
        }
    }


    private void setValue(RepayPlanSnapshot target, String targetField, RepayPlanItemBo source, String sourceFiled) {
        if (source == null) {
            return;
        }
        Object sourceValue = ReflectUtil.getFieldValue(source, sourceFiled);
        if (sourceValue == null) {
            return;
        }
        ReflectUtil.invoke(target, new StringBuilder("set").append(StringConvertUtils.firstUpper(targetField)).toString(), sourceValue);
    }

    private RepayPlanSnapshot itemBo2Plan(RepayPlanItemBo itemBo) {
        RepayPlanSnapshot repayPlanSnapshot = new RepayPlanSnapshot();
        BeanUtils.copyProperties(itemBo, repayPlanSnapshot);
        repayPlanSnapshot.setRsv1(itemBo.getLastReconDate());
        repayPlanSnapshot.setRsv2(itemBo.getRepaidDate());
        return repayPlanSnapshot;
    }

    /**
     * 记录调整异常日志
     *
     * @param planItemBo
     */
    private void recordErrorAdjustLog(RepayPlanItemBo planItemBo) {
        try {
            boolean ifFundStatus = ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == planItemBo.getFundStatus();
            boolean ifHbStatus = ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == planItemBo.getHbStatus();
            boolean ifActualLabel = !StringUtils.isEmpty(planItemBo.getActualLabel());
            boolean ifDueLabel = !StringUtils.isEmpty(planItemBo.getDueLabel());
            boolean ifReconSuccess = ReconResultStatus.SUCCESS.name().equals(planItemBo.getReconState());
            if (ifFundStatus && ifHbStatus && ifActualLabel && ifDueLabel && ifReconSuccess) {
                log.warn("订单{}，已终态发生修改", planItemBo.getStageOrderNo());
                ClearingLogMonitor.recordLog(planItemBo.getFund(), planItemBo.getStageOrderNo(), planItemBo.getStageNo());
            }
        } catch (Exception e) {
            log.warn("记录日志异常", e);
        }
    }

    private void recordClearingErrorLog(RepayPlanItemBo planItemBo, String message) {
        try {
            if (StringUtils.isNotBlank(message)) {
                log.warn("二清异常订单变更,{},{}", JSON.toJSONString(planItemBo), message);
                ClearingLogMonitor.recordLog(planItemBo.getFund(), planItemBo.getStageOrderNo(), planItemBo.getStageNo());
            }
        } catch (Exception e) {
            log.warn("记录日志异常", e);
        }
    }

    private void recordClearingErrorLog(List<RepayPlanItemBo> planItemBoList, String message) {
        try {
            if (StringUtils.isNotBlank(message)) {
                RepayPlanItemBo planItemBo = planItemBoList.get(0);
                log.warn("二清异常订单变更,{},{}", JSON.toJSONString(planItemBoList), message);
                ClearingLogMonitor.recordLog(planItemBo.getFund(), planItemBo.getStageOrderNo(), planItemBo.getStageNo());
            }
        } catch (Exception e) {
            log.warn("记录日志异常", e);
        }
    }


    public List<RepayPlanSnapshotBo> listByOrderNo(String stageOrderNo, Integer stageNo, String fund) {
        RepayPlanSnapshotExample repayPlanSnapshotExample = new RepayPlanSnapshotExample();
        repayPlanSnapshotExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrderNo)
                .andStageNoEqualTo(stageNo)
                .andFundEqualTo(fund);
        List<RepayPlanSnapshot> repayPlanSnapshotList = repayPlanSnapshotMapper.selectByExampleWithBLOBs(repayPlanSnapshotExample);
        if (CollectionUtils.isEmpty(repayPlanSnapshotList)) {
            return null;
        }
        return repayPlanSnapshotList.stream().map(plan2Bo()).collect(Collectors.toList());
    }

    private Function<RepayPlanSnapshot, RepayPlanSnapshotBo> plan2Bo() {
        return (repayPlanSnapshot -> {
            RepayPlanSnapshotBo repayPlanSnapshotBo = new RepayPlanSnapshotBo();
            BeanUtils.copyProperties(repayPlanSnapshot, repayPlanSnapshotBo);
            repayPlanSnapshotBo.setLastReconDate(repayPlanSnapshot.getRsv1());
            repayPlanSnapshotBo.setRepaidDate(repayPlanSnapshot.getRsv2());
            repayPlanSnapshotBo.setScene(repayPlanSnapshot.getRsv3());
            repayPlanSnapshotBo.setSceneTime(repayPlanSnapshot.getRsv4());
            return repayPlanSnapshotBo;
        });
    }

    public void deletePlansByOrderNo(String stageOrderNo) {
        RepayPlanSnapshotExample repayPlanSnapshotExample = new RepayPlanSnapshotExample();
        repayPlanSnapshotExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrderNo);
        repayPlanSnapshotMapper.deleteByExample(repayPlanSnapshotExample);
    }
}
