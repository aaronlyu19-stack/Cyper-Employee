package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.mapper.LeBizFlowMapper;
import cn.caijiajia.lendengine.service.job.bo.BizFlowStatusFixDto;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @author limingliang
 */
@Slf4j
@JobInfo(jobName = "bizFlowStatusFixJob")
public class BizFlowStatusFixJob extends JobExecutor {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private LeBizFlowMapper leBizFlowMapper;

    @SneakyThrows(InterruptedException.class)
    @Override
    public JobResult execute(String externalData) {
        BizFlowStatusFixDto dto = calcBizFlowStatusFixDto(externalData);

        ZonedDateTime startTime = dto.getStartTime().minusSeconds(ThreadLocalRandom.current().nextInt(60));
        ZonedDateTime endTime = dto.getEndTime();
        int recordCountSum = 0;
        int fixedCountSum = 0;

        for (ZonedDateTime tagTime = startTime.plusHours(1);
             tagTime.isBefore(endTime);
             startTime = tagTime, tagTime = tagTime.plusHours(1)) {
            Thread.sleep(1000);
            List<TLendApply> list = leBizFlowMapper.selectBfErrorLendApplyList(
                    Date.from(startTime.toInstant()),
                    Date.from(tagTime.toInstant())
            );
            if (CollectionUtils.isEmpty(list)) {
                continue;
            }

            int recordCount = CollectionUtils.size(list);
            int fixedCount = 0;

            for (TLendApply tLendApply : list) {
                String bizSerial = tLendApply.getBizSerial();
                LELog.error(log, null, () -> LogPayLoad.of("bizFlow异常导致流程置为ERROR状态，准备修复", bizSerial));
                BfFlowInfo bfFlowInfo = new BfFlowInfo();
                bfFlowInfo.setExecStatus(BizFlowStatus.PAUSED.name());
                BfFlowInfoExample example = new BfFlowInfoExample();
                example.createCriteria()
                        .andBizSerialEqualTo(bizSerial)
                        .andExecStatusEqualTo(BizFlowStatus.ERROR.name());
                int count = bfFlowInfoMapper.updateByExampleSelective(bfFlowInfo, example);
                LELog.warn(log, null, () -> LogPayLoad.of("bizFlow异常导致流程置为ERROR状态，已修复", bizSerial, count));
                fixedCount += count;
            }
            recordCountSum += recordCount;
            fixedCountSum += fixedCount;
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE,
                "待修复:" + recordCountSum + ", 已修复:" + fixedCountSum);
    }

    private BizFlowStatusFixDto calcBizFlowStatusFixDto(String externalData) {
        BizFlowStatusFixDto dto = new BizFlowStatusFixDto();
        dto.setStartTime(dto.getEndTime().minusDays(dto.getIntervalDay()));
        if (StringUtils.isBlank(externalData)) {
            return dto;
        }
        String[] arr = StringUtils.split(externalData, ',');
        if (ArrayUtils.getLength(arr) > 1) {
            dto.setEndTime(LocalDate.parse(StringUtils.trim(arr[1]), FORMATTER).atStartOfDay().atZone(ZoneId.systemDefault()));
            dto.setIntervalDay(Integer.parseInt(StringUtils.trim(arr[0])));
            dto.setStartTime(dto.getEndTime().minusDays(dto.getIntervalDay()));
        }
        return dto;
    }
}
