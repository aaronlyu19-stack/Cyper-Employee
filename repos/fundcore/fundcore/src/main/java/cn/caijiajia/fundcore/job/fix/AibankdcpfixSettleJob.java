package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.aibankdcp.AibankdcpSyncRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * stageOrderNo,stageNo,repayTime
 */
@Slf4j
@JobInfo(jobName = "aibankdcpfixSettleJob")
public class AibankdcpfixSettleJob extends FundcoreJobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private AibankdcpSyncRepayService aibankdcpSyncRepayService;

    @Override
    protected void executeInternal(String externalData) {

        JSONObject fixDataMap = JSONObject.parseObject(configs.getBuybackList(), JSONObject.class);
        JSONArray data = fixDataMap.getJSONArray("data");
        if (null == data) {
            log.warn("aibankdcp 待修复的数据为空");
            return;
        }
        for (Object object : data) {
            log.info("aibankdcp 开始修复该笔数据：{}",data);
            String[] item = object.toString().split(",");
            boolean isUpdateFlag = "update".equals(item[2]);
            String [] stageNoArr = item[1].split("-");
            List<Integer> stageNoList = Arrays.stream(stageNoArr).map(num -> Integer.parseInt(num)).collect(Collectors.toList());

            StageOrder stageOrder = this.stageOrderService.getStageOrderByStageOrderNo(item[0]);
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(item[0], stageNoList);

            stagePlans.forEach(stagePlan -> {
                if (isUpdateFlag) {
                    StagePlan target = new StagePlan();
                    target.setId(stagePlan.getId());
                    target.setHbStatus(StagePlanStatus.PAY_OFF.name());
                    target.setHbRepaidTime(DateUtils.stringToDate(item[3],"yyyy-MM-dd HH:mm:ss"));

                    StagePlanExample sp = new StagePlanExample();
                    sp.createCriteria().andIdEqualTo(stagePlan.getId())
                            .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
                    this.stagePlanService.updateByExampleSelective(target,sp);

                    if (stagePlan.getStageNo().equals(stagePlan.getTotalStage())) {
                        StageOrder so = new StageOrder();
                        so.setId(stageOrder.getId());
                        so.setHbStatus(StagePlanStatus.PAY_OFF.name());
                        this.stageOrderService.updateByPrimaryKeySelective(so);
                    }
                }
            });

            Integer maxStage = stagePlans.stream().max(Comparator.comparing(StagePlan::getStageNo)).get().getStageNo();
            boolean isSettle = stageOrder.getTotalStage().equals(maxStage);
            String bizSerial = this.aibankdcpSyncRepayService.addTransLog(stagePlans, stageOrder);
            this.aibankdcpSyncRepayService.createRepayBizFlowTask(BankEnum.AIBANKDCP.name(), stagePlans,stageOrder,bizSerial,isSettle,null);
            log.info("aibankdcp 修复数据：{},bizSerial:{}",data,bizSerial);
        }
    }
}
