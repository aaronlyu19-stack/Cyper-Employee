package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.bo.reserverepay.OfflineReserveProcessQueryBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineReserveQueryService;
import cn.caijiajia.accountingoperation.service.repayreserve.SendRepaySmsMsgService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * <pre>
 * 线下还款-短信通知/通知核心--暂时废弃无用
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/29
 */
@Slf4j
@JobInfo(jobName = "smsNoticeCoreOfflineReserveRepayInfoJob")
public class SmsOfflineReserveRepayInfoJob extends BaseJob<OfflineRepayReserveProcess> {

    @Autowired
    private SendRepaySmsMsgService sendRepaySmsMsgService;

    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;

    @Autowired
    @Setter
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;


    @Override
    protected List<OfflineRepayReserveProcess> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit) {
        // 查询
        List<String> status = ReserveStatusEnum.sendSmsStatus();
        OfflineReserveProcessQueryBo queryBo = OfflineReserveProcessQueryBo.builder()
                .reserveStatusList(status)
                .smsStatus("")
                .noticeStatus("")
                .limit(limit)
                .build();
        return offlineReserveQueryService.queryNeedHandleDataSendEmail(queryBo);
    }

    @Override
    protected String distributedLockKey(OfflineRepayReserveProcess bo) {
        return "AO:OR:smsNoticeCoreOfflineReserveRepayInfoJob:";
    }

    /**
     * 处理逻辑
     */
    @Override
    protected void process(OfflineRepayReserveProcess offlineRepayReserveProcess) {
        log.info("smsNoticeCoreOfflineReserveRepayInfoJob:{}", offlineRepayReserveProcess.getReserveNo());
        String smsStatus = offlineRepayReserveProcess.getSmsStatus();

        // 发送短信
        if (StringUtils.isBlank(smsStatus)) {
            try {
                // 查询核心预约信息
                OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(offlineRepayReserveProcess.getReserveNo())
                        .getOfflineRepayReserveInfoItem();
                // 发送短信
                sendRepaySmsMsgService.sendSms(offlineRepayReserveProcess, offlineRepayReserveInfoItem);
            } catch (Exception e) {
                e.printStackTrace();
                log.warn("处理发送短信异常");
            }
        }
    }

}
