package cn.caijiajia.fundcore.job.flow.manual;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfExecution;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.OrderManualHandlerService;
import cn.caijiajia.fundcore.service.fundcore.common.BaseDbService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.transaction.Transactional;
import java.util.*;

/**
 * 还款未知状态人工处理
 *
 * @author zengxiaojie
 */
@Slf4j
@JobInfo(jobName = "repayUnknownManualHandlerJob")
public class RepayUnknownManualHandlerJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private BaseDbService baseDbService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private OrderManualHandlerService orderManualHandlerService;

    private static String DEFAULT_BANK = "DEFAULT";

    private static String REPAY_UNKNOWN_HOURS = "repay_unknown_hours";

    private static String PROCESS_LAST_QUERY_MINUTE = "process_last_query_minute";



    /**
     * 还款未知状态，超过一定时间自动置失败
     * 默认处理公共库的数据，如果非公共库，从外部传参，传入资方
     * <p>
     * 对于公共库的，重资产配一个job，轻资产配一个
     * 如果非公共库，需要单独配trigger,参数是资方
     *
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        //入参数配置三种模式 1.传入订单列表修复,支持同一资方的单个或多个订单 2.传入具体bank 3.不传，相当于当前应用下所有bank处理
        RepayUnknownRequest repayUnknownRequest= JSONObject.toJavaObject(JSONObject.parseObject(externalData), RepayUnknownRequest.class);
        if ("1".equals(repayUnknownRequest.getModel()) && repayUnknownRequest.getBank()!=null ) {
            repayUnknownRequest.getBizSerialNoList().forEach(e->handler(e, repayUnknownRequest.getBank()));
            //寻处理订单
        }
        if ("2".equals(repayUnknownRequest.getModel()) && repayUnknownRequest.getBank()!=null) {
            handler(null,repayUnknownRequest.getBank());
        }
        if ("3".equals(repayUnknownRequest.getModel())){
            List<String> commDBBanks = getCurrentApplicationBanks();
            commDBBanks.forEach(e->handler(null,e));
        }
        if("updateTransLog".equals(repayUnknownRequest.getModel()) && StringUtils.isNotEmpty(repayUnknownRequest.getBeforeSerialNo()) && StringUtils.isNotEmpty(repayUnknownRequest.getAfterSerialNo()) && StringUtils.isNotEmpty(repayUnknownRequest.getBank()) && StringUtils.isNotEmpty(repayUnknownRequest.getTranstype())){
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(repayUnknownRequest.getBank());
                updateTransLogAndFlow(repayUnknownRequest.getBeforeSerialNo(), repayUnknownRequest.getAfterSerialNo(),repayUnknownRequest.getTranstype());
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 1、业务流创建时间距离当前时间超过一定时间，可配置，没有按默认配置
     * 2、状态返回处理中
     * 3、在10分钟前还有执行过业务流查询
     * 4、资方在灰度配置中
     */
    private void handler(String bizSerialNo,String bank) {
        List<String> statusList= Arrays.asList(TransType.REPAY.name(),TransType.INCOME.name());
        if (StringUtils.isNotEmpty(bizSerialNo)) {
            //模式一的逻辑,处理指定订单
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                // 查询在一定时间还款未到终态的订单（资方置失败的时间，默认1天前，可根据资方去配置）
                TransLogExample transLogExample = new TransLogExample();
                transLogExample.createCriteria().andBankEqualTo(bank)
                        .andTransTypeIn(statusList)
                        .andBizSerialEqualTo(bizSerialNo)
                        .andResultEqualTo(TransResultStatus.UNKNOWN.name());
                transLogExample.setOrderByClause("created_at limit 1");
                List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
                if (CollectionUtils.isEmpty(transLogs)) {
                    return;
                }
                log.info("制定还款卡单数据处理卡单数据{}", bizSerialNo);
                orderManualHandlerService.setRepayResultFailed(bizSerialNo, "还款卡单手动设置失败");
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        } else {
            // 判断资方是否在置失败列表中
            if (configs.getOrderManualHandlerConfig() == null || !configs.getOrderManualHandlerConfig().containsKey(bank)) {
                return;
            }

            Map<String, String> manualHandlerConfig = configs.getOrderManualHandlerConfig().get(bank);
            if (!manualHandlerConfig.containsKey(REPAY_UNKNOWN_HOURS) || !manualHandlerConfig.containsKey(PROCESS_LAST_QUERY_MINUTE)) {
                manualHandlerConfig = configs.getOrderManualHandlerConfig().get(DEFAULT_BANK);
            }
            Integer unknownHours = Integer.parseInt(manualHandlerConfig.get(REPAY_UNKNOWN_HOURS));
            Integer lastQueryMinute = Integer.parseInt(manualHandlerConfig.get(PROCESS_LAST_QUERY_MINUTE));


            log.info("资方开始查询卡单数据{}, transLog卡单时间{}，业务流上次查询{}", bank, unknownHours, lastQueryMinute);
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);

                // 查询在一定时间还款未到终态的订单（资方置失败的时间，默认1天前，可根据资方去配置）
                TransLogExample transLogExample = new TransLogExample();
                transLogExample.createCriteria().andBankEqualTo(bank)
                        .andTransTypeEqualTo(TransType.REPAY.name())
                        .andResultEqualTo(TransResultStatus.UNKNOWN.name())
                        .andCreatedAtGreaterThanOrEqualTo(DateUtils.addHour(new Date(), unknownHours * 2))
                        .andCreatedAtLessThanOrEqualTo(DateUtils.addHour(new Date(), unknownHours));

                transLogExample.setOrderByClause("created_at limit 200");
                List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
                if (CollectionUtils.isEmpty(transLogs)) {
                    return;
                }

                log.info("资方开始查询卡单数据{}, transLog卡单时间{}，数据笔数{}", bank, unknownHours, transLogs.size());
                transLogs.stream().forEach(transLog -> setResult(transLog, lastQueryMinute));

            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        }
    }



    private void setResult(TransLog transLog, Integer lastQueryMinute) {
        // 查询业务流信息，创建时间、状态
        BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(transLog.getBizSerial(), BizFlowStatus.PAUSED);
        if (bfFlowInfo == null) {
            return;
        }
        // 10分钟前还有执行过查询
        List<BfProcessInfo> bfProcessInfos = bfFlowService.queryProcessList(bfFlowInfo.getBizSerial());
        BfExecution bfExecution = bfFlowService.queryBfExecutionByBizKeyAndSerial(bfFlowInfo.getBizKey(), bfFlowInfo.getBizSerial());
        if (CollectionUtils.isEmpty(bfProcessInfos) && bfExecution == null) {
            return;
        }

        // 判断还款业务流是否有还款结果
        RepayTransBo repayTransBo = JSON.parseObject(bfFlowInfo.getRequestParam(), RepayTransBo.class);

        String repayStatus = Optional.ofNullable(repayTransBo.getRepayResult()).map(RepayResult::getStatus).map(StatusEnum::name).orElse(null);
        if (!Strings.isNullOrEmpty(repayStatus) && !StatusEnum.UNKNOWN.name().equals(repayStatus)) {
            log.info("bizSerial已经有终态，不置结果{}", transLog.getBizSerial(), repayStatus);
            return;
        }

        // 最近10分钟没"bizSerial最近10分钟没查询，不置结果有过查询，可配置
        if (!new DateTime(bfFlowInfo.getUpdatedAt()).plusMinutes(lastQueryMinute).isAfterNow()) {
            log.info("bizSerial最近10分钟没查询，不置结果{}", transLog.getBizSerial());
            return;
        }

        if (!CollectionUtils.isEmpty(bfProcessInfos) && bfProcessInfos.get(0).getHandledTimes() != null && bfProcessInfos.get(0).getHandledTimes().compareTo(new Integer(100)) < 0) {
            log.info("bizSerial最近查询次数小于100，不置结果{}", transLog.getBizSerial());
            return;
        }

        // 置失败
        orderManualHandlerService.setRepayResultFailed(bfFlowInfo.getBizSerial(), null);
    }

    private List<String> getCurrentApplicationBanks() {
        return baseDbService.getCurrentApplicationCommonDBBanks();
    }

    @Transactional
    void updateTransLogAndFlow(String beforeSerialNo, String afterSerialNo,String transType) {
        // 更新TransLog
        TransLog updateTransLog = new TransLog();
        updateTransLog.setBizSerial(afterSerialNo);
        transLogService.upDateTransLogBizSerial(updateTransLog, beforeSerialNo,transType);
        // 更新BfFlowInfo的biz_serial
        BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(beforeSerialNo, null);
        bfFlowInfo.setBizSerial(afterSerialNo);
        bfFlowService.updateBfFlowInfoById(bfFlowInfo);
        // 更新BfExecution的biz_serial
        List<BfExecution> bfExecutionList = bfFlowService.queryBfExecutionBySerial(beforeSerialNo);
        bfExecutionList.forEach(bfExecution -> {
            bfExecution.setBizSerial(afterSerialNo);
            bfFlowService.updateBfExecutionById(bfExecution);
        });
    }
}
