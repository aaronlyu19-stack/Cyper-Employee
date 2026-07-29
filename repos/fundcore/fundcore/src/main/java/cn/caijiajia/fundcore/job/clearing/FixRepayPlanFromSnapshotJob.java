package cn.caijiajia.fundcore.job.clearing;

import cn.caijiajia.bankgateway.common.req.FindRepayPlanReq;
import cn.caijiajia.bankgateway.common.req.FixRepayPlanReq;
import cn.caijiajia.bankgateway.common.resp.FindRepayPlanResp;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanSnapshotBo;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingDataFixService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.clearing.query.ClearingRepayQueryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 修复repay_plan数据从snapeshot表取版本的倒数第二条
 */
@Slf4j
@JobInfo(jobName = "fixRepayPlanFromSnapshotJob")
public class FixRepayPlanFromSnapshotJob extends JobExecutor {

    @Autowired
    private RepayPlanSnapshotService repayPlanSnapshotService;

    @Autowired
    private ClearingRepayQueryService clearingRepayQueryService;

    @Autowired
    private ClearingDataFixService clearingDataFixService;

    @Override
    public JobResult execute(String externalData) {
        try {
            Map map = JSON.parseObject(externalData, Map.class);
            String bank = map.get("bank").toString();
            List<String> data = JSON.parseArray(map.get("data").toString(), String.class);
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            log.info("需要通过snapeshot更新repay_plan的数据为：{}", data);
            data.stream().forEach(str -> {
                String[] orderNoAndStageNo = str.split("#");
                fixRepayPlanData(bank, orderNoAndStageNo[0], Integer.parseInt(orderNoAndStageNo[1]));
            });
        } catch (Exception e) {
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void fixRepayPlanData(String bank, String stageOrderNo, Integer stageNo) {
        try {
            List<RepayPlanSnapshotBo> repayPlanSnapshotBos = repayPlanSnapshotService.listByOrderNo(stageOrderNo, stageNo, bank);
            if (CollectionUtils.isEmpty(repayPlanSnapshotBos)) {
                return;
            }

            FindRepayPlanReq findRepayPlanReq = new FindRepayPlanReq();
            findRepayPlanReq.setBank(bank);
            findRepayPlanReq.setStageOrderNo(stageOrderNo);
            findRepayPlanReq.setStageNo(stageNo);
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

            List<RepayPlanSnapshotBo> snapshotBos = repayPlanSnapshotBos.stream().filter(repayPlanSnapshotBo -> ClearingChangeSceneEnum.SETTLEMENT.name().equals(repayPlanSnapshotBo.getScene()))
                    .sorted(Comparator.comparing(RepayPlanSnapshotBo::getVersion, Comparator.reverseOrder()))
                    .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(snapshotBos) || snapshotBos.size() < 2) {
                log.info("fixRepayPlanFromSnapshotJobSnapeshot没有符合数据的版本号，bank:{}, stageOrderNo:{}, stageNo:{}", bank, stageOrderNo, stageNo);
                return;
            }

            RepayPlanSnapshotBo snapshotBo = snapshotBos.get(1);

            fixRepayPlanReq.setActualRepaidPrincipal(snapshotBo.getActualRepaidPrincipal());
            fixRepayPlanReq.setActualRepaidInterest(snapshotBo.getActualRepaidInterest());
            fixRepayPlanReq.setActualRepaidPenalty(snapshotBo.getActualRepaidPenalty());
            fixRepayPlanReq.setFundRepaidTime(DateUtils.convertDate(snapshotBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD_HH_MM_SS.getValue()));

            fixRepayPlanReq.setDuePrincipal(snapshotBo.getDuePrincipal());
            fixRepayPlanReq.setDueInterest(snapshotBo.getDueInterest());
            fixRepayPlanReq.setDuePenalty(snapshotBo.getDuePenalty());

            clearingDataFixService.fixRepayPlan(fixRepayPlanReq);
        } catch (Exception e) {
            log.warn("fixRepayPlanFromSnapshotJobSnapeshot错误，bank:{}, stageOrderNo:{}, stageNo:{}", bank, stageOrderNo, stageNo, e);
        }

    }
}
