package cn.caijiajia.accountingoperation.job.manualdeduct;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductDataRecordManage;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoySubmitReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionSubmitResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecord;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : wangzhicheng
 * @create 2023/2/22 12:12 PM
 */
@Slf4j
@JobInfo(jobName = "multipleBillDeductJob")
public class MultipleBillDeductJob extends JobExecutor {

    @Autowired
    private ManualDeductDataRecordManage manualDeductDataRecordManage;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private EnjoyService enjoyService;

    @Override
    public JobResult execute(String externalData) {
        log.info("multipleBillDeductJob start");
        //拉取record记录
        List<ManualDeductDataRecord> manualDeductDataRecords =
                manualDeductDataRecordManage.queryManualDeductDataRecords(null, ManualDeductEntranceEnum.Ares.name(), TradeTypeEnum.STMT.name(), DateUtil.getYesterdayZero(), DateUtil.getEndOfToday());

        if (CollectionUtils.isEmpty(manualDeductDataRecords)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        Map<String, List<ManualDeductDataRecord>> billRecords = manualDeductDataRecords.stream().collect(Collectors.groupingBy(ManualDeductDataRecord::getUid));
        billRecords.forEach((k,v)->{
            Map<String, List<ManualDeductDataRecord>> collect = v.stream().collect(Collectors.groupingBy(ManualDeductDataRecord::getDeductNo));
            collect.forEach((k2, v2)->{
                String handleStatus;
                v2 = v2.stream().sorted(Comparator.comparing(ManualDeductDataRecord::getStmtInfo).thenComparing(ManualDeductDataRecord::getCreatedAt, Comparator.reverseOrder())).collect(Collectors.toList());
                for (ManualDeductDataRecord deductDataRecord : v2) {
                    handleStatus = deductDataRecord.getHandleStatus();
                    if(Constants.INIT.equals(handleStatus)){
                        //发起扣款
                        EnjoySubmitReq submitReq = manualDeductCommonService.convertDeductEnjoySubmitReq(deductDataRecord);
                        try {
                            enjoyService.enjoySubmit(submitReq);
                        }catch (CjjException ex){
                            deductDataRecord.setStatusDesc(StringUtils.left(ex.getMessage(), 120));
                            deductDataRecord.setHandleStatus(ManualDeductResultEnum.FAILURE.name());
                            manualDeductDataRecordManage.updateManualDeductDataRecordById(deductDataRecord);
                        }catch (Exception ex){
                            deductDataRecord.setStatusDesc(Constants.ERRORMESSAGE);
                            log.warn("MultipleBillDeductJob enjoySubmit error:{}", ex.getMessage());
                            deductDataRecord.setHandleStatus(ManualDeductResultEnum.FAILURE.name());
                            manualDeductDataRecordManage.updateManualDeductDataRecordById(deductDataRecord);
                        }
                        break;
                    }else if (ManualDeductResultEnum.PART_SUCCESS.name().equals(handleStatus) || ManualDeductResultEnum.FAILURE.name().equals(handleStatus)){
                        //更新剩余账单状态
                        List<ManualDeductDataRecord> records = manualDeductDataRecordManage.queryManualDeductDataRecords(deductDataRecord.getDeductNo(), Constants.INIT);
                        for (ManualDeductDataRecord record : records) {
                            record.setHandleStatus(Constants.ABORT);
                            manualDeductDataRecordManage.updateManualDeductDataRecordById(record);
                        }
                        break;
                    }else if(ManualDeductResultEnum.HANDLING.name().equals(handleStatus) || Constants.ABORT.equals(handleStatus)){
                        break;
                    }
                }
            });
        });
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
