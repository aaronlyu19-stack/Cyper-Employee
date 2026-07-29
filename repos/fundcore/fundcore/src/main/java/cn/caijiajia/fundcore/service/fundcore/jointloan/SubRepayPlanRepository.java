package cn.caijiajia.fundcore.service.fundcore.jointloan;

import cn.caijiajia.fundcore.bo.clearing.ClearingChangeSceneBo;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 联合贷子还款计划仓库类，负责处理子还款计划的保存和更新操作，同时记录操作快照。
 *
 * @author 黄士民
 * @date 2025/5/29 13:51
 */
@Service
public class SubRepayPlanRepository {

    @Autowired
    private SubRepayPlanService subRepayPlanService;
    @Autowired
    private SubRepayPlanSnapshotService subRepayPlanSnapshotService;

    private static final Integer DEF_VER = -1;

    /**
     * 批量保存子还款计划，并记录操作快照。
     * 该方法使用事务管理，若过程中出现异常则回滚事务。
     *
     * @param subRepayPlanItemBos 需要保存的子还款计划项列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveSubRepayPlan(List<SubRepayPlanItemBo> subRepayPlanItemBos) {
        // 构建清分变更场景对象，设置变更场景为放款
        // 调用子还款计划服务类的批量插入方法，将子还款计划项插入数据库
        subRepayPlanService.batchInsertSubRepayPlan(subRepayPlanItemBos);
        // 调用子还款计划快照服务类的记录快照方法，记录操作快照
        subRepayPlanSnapshotService.recordSnapshot(subRepayPlanItemBos, null, buildLend());
    }

    /**
     * DueAdjust事件
     * 批量更新子还款计划，并记录操作快照。
     * 该方法使用事务管理，若过程中出现异常则回滚事务。
     *
     * @param subRepayPlanItemBos 需要更新的子还款计划项列表
     * @param origRepayMap        原始子还款计划项映射，键为标识，值为子还款计划项
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSubRepayPlanDueAdjust(List<SubRepayPlanItemBo> subRepayPlanItemBos, Map<String, SubRepayPlanItemBo> origRepayMap) {
        // 构建清分变更场景对象，设置变更场景和禁用结算标志
        updateSubRepayPlanByScene(subRepayPlanItemBos, origRepayMap, buildDueAdjust(true));
    }

    /**
     * SETTLEMENT 事件
     *
     * @param subRepayPlanItemBos 需要更新的子还款计划项列表
     * @param origRepayMap        原始子还款计划项映射，键为标识，值为子还款计划项
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSubRepayPlanSettle(List<SubRepayPlanItemBo> subRepayPlanItemBos, Map<String, SubRepayPlanItemBo> origRepayMap) {
        // 构建清分变更场景对象，设置变更场景和禁用结算标志
        updateSubRepayPlanByScene(subRepayPlanItemBos, origRepayMap, buildSettlement());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateSubRepayPlanByScene(List<SubRepayPlanItemBo> subRepayPlanItemBos, Map<String, SubRepayPlanItemBo> origRepayMap, ClearingChangeSceneBo clearingChangeSceneBo) {
        subRepayPlanItemBos.stream().forEach(v -> v.setVersion(Optional.ofNullable(v.getVersion()).orElse(DEF_VER) + 1));
        // 调用子还款计划服务类的更新方法，更新子还款计划项
        subRepayPlanService.updateRepayPlan(subRepayPlanItemBos);
        // 调用子还款计划快照服务类的记录快照方法，记录操作快照
        subRepayPlanSnapshotService.recordSnapshot(subRepayPlanItemBos, origRepayMap, clearingChangeSceneBo);
    }

    private ClearingChangeSceneBo buildLend() {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.LEND).build();
    }

    private ClearingChangeSceneBo buildDueAdjust() {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.DUE_ADJUST).build();
    }

    private ClearingChangeSceneBo buildDueAdjust(boolean disableSettle) {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.DUE_ADJUST).disableSettle(disableSettle).build();
    }

    private ClearingChangeSceneBo buildSettlement() {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.SETTLEMENT).build();
    }

    private ClearingChangeSceneBo buildRepay() {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.REPAY).build();
    }

    private ClearingChangeSceneBo buildReFund() {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.RE_FUND).changeSceneTime(new Date()).build();
    }

    private ClearingChangeSceneBo buildReExchange() {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.RE_EXCHANGE).changeSceneTime(new Date()).build();
    }
}

