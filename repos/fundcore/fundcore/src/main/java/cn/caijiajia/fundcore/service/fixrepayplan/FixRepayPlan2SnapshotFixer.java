package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.bankgateway.common.req.FindRepayPlanReq;
import cn.caijiajia.bankgateway.common.req.FixRepayPlanReq;
import cn.caijiajia.bankgateway.common.resp.FindRepayPlanResp;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanSnapshotBo;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingDataFixService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.clearing.query.ClearingRepayQueryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc ：修复 分期计划 根据分期快照
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixRepayPlan2SnapshotFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {


    @Autowired
    private RepayPlanSnapshotService repayPlanSnapshotService;

    @Autowired
    private ClearingRepayQueryService clearingRepayQueryService;

    @Autowired
    private ClearingDataFixService clearingDataFixService;


    @Override
    public void fix(FixRepayPlanContext<CommFixRepayPlanReq> context) {
        CommFixRepayPlanReq bizData = context.getBizData();
        String stageOrderNo = bizData.getStageOrderNo();
        int stageNo = Integer.parseInt(bizData.getStageNo());
        String bank = bizData.getBank();
        try {
            // 根据订单号、期数和银行查询还款计划快照
            List<RepayPlanSnapshotBo> repayPlanSnapshotBos = repayPlanSnapshotService.listByOrderNo(stageOrderNo, stageNo, bank);
            if (CollectionUtils.isEmpty(repayPlanSnapshotBos)) {
                return;
            }

            // 准备查询还款计划的请求参数
            FindRepayPlanReq findRepayPlanReq = new FindRepayPlanReq();
            findRepayPlanReq.setBank(bank);
            findRepayPlanReq.setStageOrderNo(stageOrderNo);
            findRepayPlanReq.setStageNo(stageNo);
            // 查询还款计划
            FindRepayPlanResp repayPlanResp = clearingRepayQueryService.findRepayPlan(findRepayPlanReq);
            List<FindRepayPlanResp.FindRepayPlanBo> findRepayPlanBoList = repayPlanResp.getFindRepayPlanBoList();
            if (CollectionUtils.isEmpty(findRepayPlanBoList)) {
                log.info("fixRepayPlanFromSnapshotJob findRepayPlan查询失败，bank:{}, stageOrderNo:{}, stageNo:{}", bank, stageOrderNo, stageNo);
                return;
            }
            FindRepayPlanResp.FindRepayPlanBo findRepayPlanBo = findRepayPlanBoList.get(0);
            FixRepayPlanReq fixRepayPlanReq = new FixRepayPlanReq();
            BeanUtils.copyProperties(findRepayPlanBo, fixRepayPlanReq);

            fixRepayPlanReq.setBank(bank);
            fixRepayPlanReq.setStageOrderNo(stageOrderNo);

            // 获取扩展参数
            String extendParams = bizData.getExtraParams();
            RepayPlanSnapshotBo snapshotBo = null;
            // 根据扩展参数
            if ("SETTLEMENT_BACK".equals(extendParams)) {
                // 取倒序版本的第二个
                List<RepayPlanSnapshotBo> snapshotBos = repayPlanSnapshotBos.stream().filter(repayPlanSnapshotBo -> ClearingChangeSceneEnum.SETTLEMENT.name().equals(repayPlanSnapshotBo.getScene()))
                        .sorted(Comparator.comparing(RepayPlanSnapshotBo::getVersion, Comparator.reverseOrder()))
                        .collect(Collectors.toList());

                if (CollectionUtils.isEmpty(snapshotBos) || snapshotBos.size() < 2) {
                    log.info("FixRepayPlan2SnapshotFixer,没有符合数据的版本号，bank:{}, stageOrderNo:{}, stageNo:{}", bank, stageOrderNo, stageNo);
                    return;
                }
                snapshotBo = snapshotBos.get(1);
            } else if (extendParams.contains("VERSION")) {
                // 取指定版本号的快照
                String[] split = extendParams.split("#");
                List<RepayPlanSnapshotBo> snapshotBos = repayPlanSnapshotBos.stream().filter(repayPlanSnapshotBo -> ClearingChangeSceneEnum.SETTLEMENT.name().equals(repayPlanSnapshotBo.getScene()))
                        .filter( a -> a.getVersion().equals(Integer.parseInt(split[1])))
                        .collect(Collectors.toList());
                if (CollectionUtils.isEmpty(snapshotBos) || snapshotBos.size() < 2) {
                    log.info("FixRepayPlan2SnapshotFixer,没有符合数据的版本号，bank:{}, stageOrderNo:{}, stageNo:{}", bank, stageOrderNo, stageNo);
                    return;
                }
                snapshotBo = snapshotBos.get(0);
            }
            if (snapshotBo == null) {
                log.info("FixRepayPlan2SnapshotFixer,没有符合数据的版本号，bank:{}, stageOrderNo:{}, stageNo:{}", bank, stageOrderNo, stageNo);
                return;
            }
            // 更新还款计划的详细信息
            fixRepayPlanReq.setActualRepaidPrincipal(snapshotBo.getActualRepaidPrincipal());
            fixRepayPlanReq.setActualRepaidInterest(snapshotBo.getActualRepaidInterest());
            fixRepayPlanReq.setActualRepaidPenalty(snapshotBo.getActualRepaidPenalty());
            fixRepayPlanReq.setFundRepaidTime(DateUtils.convertDate(snapshotBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD_HH_MM_SS.getValue()));

            fixRepayPlanReq.setDuePrincipal(snapshotBo.getDuePrincipal());
            fixRepayPlanReq.setDueInterest(snapshotBo.getDueInterest());
            fixRepayPlanReq.setDuePenalty(snapshotBo.getDuePenalty());
            fixRepayPlanReq.setActualLabel(snapshotBo.getActualLabel());

            clearingDataFixService.fixRepayPlan(fixRepayPlanReq);
        } catch (Exception e) {
            log.warn("FixRepayPlan2SnapshotFixer,异常,bizData:{}", JSONObject.toJSONString(bizData), e);
        }

    }

    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_PLAN_2_SNAPSHOT.equals(context.getFixRepayPlanScene());
    }
}
