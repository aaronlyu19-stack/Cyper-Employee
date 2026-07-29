package cn.caijiajia.fundcore.service.fundcore.clearing;

import cn.caijiajia.fundcore.bo.clearing.ClearingChangeSceneBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingSyncPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanSnapshotService;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ClearingRepayRepository {

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private SubRepayPlanService subRepayPlanService;


    @Autowired
    private RepayPlanSnapshotService repayPlanSnapshotService;

    @Autowired
    private SubRepayPlanSnapshotService subRepayPlanSnapshotService;

    private static final Integer DEF_VER = -1;

    /**
     * 回退对账更新
     *
     * @param accumRepayPlan
     * @param backRepayPlanItemBoList
     * @param origRepayPlan
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByBackRecon(List<RepayPlanItemBo> backRepayPlanItemBoList, RepayPlanItemBo accumRepayPlan, RepayPlanItemBo origRepayPlan) {

        accumRepayPlan.setVersion(Optional.ofNullable(accumRepayPlan.getVersion()).orElse(DEF_VER) + backRepayPlanItemBoList.size());

        // 更新还款计划应还
        repayPlanService.updateRepayPlan(accumRepayPlan);
        RepayPlanItemBo preRepayPlanItemBo = origRepayPlan;
        for (RepayPlanItemBo itemBo : backRepayPlanItemBoList) {
            itemBo.setVersion(Optional.ofNullable(itemBo.getVersion()).orElse(DEF_VER) + 1);
            // 更新还款计划应还
            repayPlanSnapshotService.recordSnapshot(itemBo, preRepayPlanItemBo, buildSettlement());
        }
    }

    /**
     * 对账更新
     *
     * @param changeRepayPlan
     * @param origRepayPlan
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByRecon(RepayPlanItemBo changeRepayPlan, RepayPlanItemBo origRepayPlan) {

        changeRepayPlan.setVersion(Optional.ofNullable(changeRepayPlan.getVersion()).orElse(DEF_VER) + 1);

        // 更新还款计划应还
        repayPlanService.updateRepayPlan(changeRepayPlan);

        // 更新还款计划应还
        repayPlanSnapshotService.recordSnapshot(changeRepayPlan, origRepayPlan, buildSettlement());
    }

    /**
     * 对账更新
     *
     * @param changeRepayPlan
     * @param origRepayPlanMap
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByRecon(SubRepayPlanItemBo changeRepayPlan, Map<Integer, SubRepayPlanItemBo> origRepayPlanMap) {

        changeRepayPlan.setVersion(Optional.ofNullable(changeRepayPlan.getVersion()).orElse(DEF_VER) + 1);

        // 更新还款计划
        subRepayPlanService.updateRepayPlan(Lists.newArrayList(changeRepayPlan));

        // 新增还款计划快照
        Map<String, SubRepayPlanItemBo> originSubRepayPlanMap = new HashMap<>();

        origRepayPlanMap.forEach((key, repayPlanItemBo) -> originSubRepayPlanMap.put(StringUtils.joinWith("_", repayPlanItemBo.getSubLoanReceiptNo(), key), repayPlanItemBo));

        if (changeRepayPlan.getDueLabel() == null) {
            subRepayPlanSnapshotService.recordSnapshot(Lists.newArrayList(changeRepayPlan), originSubRepayPlanMap, buildSettlement());
        } else {
            subRepayPlanSnapshotService.recordSnapshot(Lists.newArrayList(changeRepayPlan), originSubRepayPlanMap, buildRepay());
        }

    }

    /**
     * 更新还款计划
     *
     * @param changePlanItemList
     * @param originPlanItemMap
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanBySparklingRepay(List<RepayPlanItemBo> changePlanItemList, Map<Integer, RepayPlanItemBo> originPlanItemMap) {

        updateRepayPlanByScene(changePlanItemList, originPlanItemMap, buildRepay());
    }

    /**
     * 更新还款计划 - 债转转出
     *
     * @param changePlanItemList 变更还款计划
     * @param originPlanItemMap  原始还款计划
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByTransferOut(List<RepayPlanItemBo> changePlanItemList, Map<Integer, RepayPlanItemBo> originPlanItemMap) {
        updateRepayPlanByScene(changePlanItemList, originPlanItemMap, buildTransferOut());
    }

    /**
     * 更新还款计划 - 债转转入
     *
     * @param repayPlanItemList 变更还款计划
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveRepayPlanByTransferIn(List<RepayPlanItemBo> repayPlanItemList) {
        repayPlanItemList.forEach(v -> v.setVersion(Optional.ofNullable(v.getVersion()).orElse(DEF_VER) + 1));
        // 保存还款计划
        repayPlanService.initRepayPlan(repayPlanItemList);

        // 保存还款记录快照
        repayPlanSnapshotService.recordSnapshot(repayPlanItemList, null, buildTransferIn());
    }

    /**
     * 还款计划变更更新
     *
     * @param changePlanItemList
     * @param originPlanItemMap
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByDueAdjust(List<RepayPlanItemBo> changePlanItemList, Map<Integer, RepayPlanItemBo> originPlanItemMap) {

        updateRepayPlanByScene(changePlanItemList, originPlanItemMap, buildDueAdjust());
    }


    /**
     * 还款计划变更更新
     *
     * @param changePlanItemList
     */
    @Transactional(rollbackFor = Exception.class)
    public void fixRepayPlan(List<RepayPlanItemBo> changePlanItemList) {
        changePlanItemList.stream().forEach(v -> v.setVersion(Optional.ofNullable(v.getVersion()).orElse(DEF_VER) + 1));
        repayPlanService.updateRepayPlan(changePlanItemList);
    }

    /**
     * 还款计划变更更新
     *
     * @param changePlanItemList
     * @param originPlanItemMap
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByDueAdjustAndNotSettle(List<RepayPlanItemBo> changePlanItemList, Map<Integer, RepayPlanItemBo> originPlanItemMap) {

        updateRepayPlanByScene(changePlanItemList, originPlanItemMap, buildDueAdjust(true));
    }

//    /**
//     * 还款计划变更更新
//     *
//     * @param changePlanItemList
//     * @param originPlanItemMap
//     */
//    @Transactional(rollbackFor = Exception.class)
//    public void updateRepayPlanByDueAdjust(List<RepayPlanItemBo> changePlanItemList, Map<Integer, RepayPlanItemBo> originPlanItemMap) {
//        ClearingChangeSceneBo sceneBo = buildDueAdjust();
//        updateRepayPlanByScene(changePlanItemList, originPlanItemMap, sceneBo);
//    }


    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByDueAdjust(RepayPlanItemBo changeRepayPlan, RepayPlanItemBo origRepayPlan) {

        changeRepayPlan.setVersion(Optional.ofNullable(changeRepayPlan.getVersion()).orElse(DEF_VER) + 1);

        // 更新还款计划应还
        repayPlanService.updateRepayPlan(changeRepayPlan);
        // 更新还款计划应还
        repayPlanSnapshotService.recordSnapshot(changeRepayPlan, origRepayPlan, ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.DUE_ADJUST).build());
    }


    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByDueAdjust2NotSelective(RepayPlanItemBo changeRepayPlan, RepayPlanItemBo origRepayPlan) {
        changeRepayPlan.setVersion(Optional.ofNullable(changeRepayPlan.getVersion()).orElse(DEF_VER) + 1);
        // 更新还款计划应还
        repayPlanService.updateRepayPlanNotSelective(changeRepayPlan);
        // 更新还款计划应还
        repayPlanSnapshotService.recordSnapshot(changeRepayPlan, origRepayPlan, ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.DUE_ADJUST).build());
    }


    /**
     * 还款计划变更更新
     *
     * @param changePlanItemList
     * @param originPlanItemBoMap
     * @param sceneBo
     */
    private void updateRepayPlanByScene(List<RepayPlanItemBo> changePlanItemList, Map<Integer, RepayPlanItemBo> originPlanItemBoMap, ClearingChangeSceneBo sceneBo) {

        changePlanItemList.stream().forEach(v -> v.setVersion(Optional.ofNullable(v.getVersion()).orElse(DEF_VER) + 1));
        repayPlanService.updateRepayPlan(changePlanItemList);

        // 记录当前还款计划变更快照
        repayPlanSnapshotService.recordSnapshot(changePlanItemList, originPlanItemBoMap, sceneBo);
    }

    /**
     * 同步时，保存还款计划和快照
     *
     * @param repayPlanItemList
     * @param context
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveRepayPlanBySyncPlan(List<RepayPlanItemBo> repayPlanItemList, ClearingSyncPlanContext context) {

        repayPlanItemList.stream().forEach(v -> v.setVersion(Optional.ofNullable(v.getVersion()).orElse(DEF_VER) + 1));

        // 保存还款计划
        repayPlanService.initRepayPlan(repayPlanItemList);

        ClearingChangeSceneBo sceneBo = ClearingChangeSceneBo.builder()
                .changeSceneEnum(context.isIfLend() ? ClearingChangeSceneEnum.LEND : ClearingChangeSceneEnum.HIS_MIR)
                .changeSceneTime(Optional.ofNullable(context.getStageOrder().getBizDate()).orElse(new Date()))
                .build();

        if (context.isIfRepeat()) {
            sceneBo.setChangeSceneEnum(ClearingChangeSceneEnum.DUE_ADJUST);
        }
        // 保存还款记录快照
        repayPlanSnapshotService.recordSnapshot(repayPlanItemList, null, sceneBo);
    }

    /**
     * 历史数据重刷，保存还款计划和快照
     *
     * @param repayPlanItemList
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveRepayPlanByDataSync(List<RepayPlanItemBo> repayPlanItemList) {

        repayPlanItemList.stream().forEach(v -> v.setVersion(Optional.ofNullable(v.getVersion()).orElse(DEF_VER) + 1));
        // 保存还款计划
        repayPlanService.initRepayPlan(repayPlanItemList);

        ClearingChangeSceneBo sceneBo = ClearingChangeSceneBo.builder()
                .changeSceneEnum(ClearingChangeSceneEnum.HIS_MIR)
                .changeSceneTime(new Date())
                .build();


        // 保存还款记录快照
        repayPlanSnapshotService.recordSnapshot(repayPlanItemList, null, sceneBo);
    }


    /**
     * 历史数据重刷，保存还款计划和快照
     *
     * @param repayPlanItemList
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByDataSync(List<RepayPlanItemBo> repayPlanItemList) {

        repayPlanItemList.stream().forEach(v -> v.setVersion(Optional.ofNullable(v.getVersion()).orElse(DEF_VER) + 1));

        // 保存还款计划
        repayPlanService.updateRepayPlan(repayPlanItemList);

        ClearingChangeSceneBo sceneBo = ClearingChangeSceneBo.builder()
                .changeSceneEnum(ClearingChangeSceneEnum.HIS_MIR)
                .changeSceneTime(new Date())
                .build();


        // 保存还款记录快照
        repayPlanSnapshotService.recordSnapshot(repayPlanItemList, null, sceneBo);
    }

    @Transactional(rollbackFor = Exception.class)
    public void fixBackSnapshot2Record(RepayPlanItemBo changeRepayPlan, RepayPlanItemBo origFirst, RepayPlanItemBo origSecond) {
        changeRepayPlan.setVersion(Optional.ofNullable(changeRepayPlan.getVersion()).orElse(DEF_VER) + 2);
        origSecond.setVersion(Optional.ofNullable(origSecond.getVersion()).orElse(DEF_VER) + 1);
        // 更新还款计划应还
        repayPlanService.updateRepayPlan(changeRepayPlan);
        // 更新还款计划应还
        repayPlanSnapshotService.recordSnapshot(origSecond, origFirst, ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.DUE_ADJUST).build());
        // 更新还款计划应还
        repayPlanSnapshotService.recordSnapshot(changeRepayPlan, origSecond, ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.DUE_ADJUST).build());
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

    private ClearingChangeSceneBo buildTransferOut() {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.TRANSFER_OUT).build();
    }

    private ClearingChangeSceneBo buildTransferIn() {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.TRANSFER_IN).build();
    }

    private ClearingChangeSceneBo buildReFund() {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.RE_FUND).changeSceneTime(new Date()).build();
    }

    private ClearingChangeSceneBo buildReExchange() {
        return ClearingChangeSceneBo.builder().changeSceneEnum(ClearingChangeSceneEnum.RE_EXCHANGE).changeSceneTime(new Date()).build();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByReFund(List<RepayPlanItemBo> updateRepayPlanItemBos, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap) {
        updateRepayPlanByScene(updateRepayPlanItemBos, currRepayPlanItemBoMap, buildReFund());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateRepayPlanByReExchange(List<RepayPlanItemBo> updateRepayPlanItemBos, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap) {
        updateRepayPlanByScene(updateRepayPlanItemBos, currRepayPlanItemBoMap, buildReExchange());
    }
}
