package cn.caijiajia.repayengine.service.job;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.repository.dto.*;
import cn.caijiajia.repayengine.repository.mapper.TDeductBillDtsAMapper;
import cn.caijiajia.repayengine.repository.mapper.TDeductBillMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyDtsAMapper;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.repay.IRepayDataCopyService;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @description: 同步小金额批扣成功的数据到元数据表job
 * @author: wuqingwu
 * @create: 2020/09/16 16:24
 */
@Slf4j
@JobInfo(jobName = "repayDataCopyJob")
//@RestController
//@RequestMapping("/repay")
public class RepayDataCopyJob extends JobExecutor {

    @Autowired
    private RedisService redisService;
    @Autowired
    private TDeductBillMapper deductBillMapper;
    @Autowired
    private TDeductBillDtsAMapper deductBillDtsAMapper;
    @Autowired
    private TRepayApplyDtsAMapper repayApplyDtsAMapper;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private IRepayDataCopyService repayDataCopyService;

    private static final String APPLY_REDIS_KEY = "repay_data_copy_job_apply_date";
    private static final String DEDUCT_REDIS_KEY = "repay_data_copy_job_deduct_date";

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * @param shardingContext
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        RepayDataCopyJob.EventJobParams eventJobParams = StringUtils.isNotBlank(externalData) ?
                JSON.parseObject(externalData, RepayDataCopyJob.EventJobParams.class) : new RepayDataCopyJob.EventJobParams();
        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        eventJobParams.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        eventJobParams.setShardingItem(shardingItem == null ? 0 : shardingItem);
        dealRepayApply(eventJobParams);
        dealDeductbill(eventJobParams);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
//    @RequestMapping("/dojob")
//    public void dojob(@RequestBody EventJobParams eventJobParams){
//        redisService.delete(APPLY_REDIS_KEY + eventJobParams.getShardingItem());
//        redisService.delete(DEDUCT_REDIS_KEY + eventJobParams.getShardingItem());
//        dealRepayApply(eventJobParams);
//        dealDeductbill(eventJobParams);
//    }


    private void dealRepayApply(EventJobParams eventJobParams) {
        if (eventJobParams.getSize() == null) {
            return;
        }
        String applyStartDate = getStartDate(APPLY_REDIS_KEY + eventJobParams.getShardingItem(), eventJobParams.getApplyStartDate());
        List<TRepayApplyDtsA> repayApplyDtsAS = getRepayApplyDtsList(eventJobParams, applyStartDate);
        if (CollectionUtils.isEmpty(repayApplyDtsAS)) {
            return;
        }
        Date endDate = changeDateType(applyStartDate);
        for (int i = 0; i < repayApplyDtsAS.size(); i++) {
            TRepayApply save = modelMapper.map(repayApplyDtsAS.get(i), TRepayApply.class);
            save.setId(null);
            try {
                repayDataCopyService.dealRepayApply(save);
                endDate = repayApplyDtsAS.get(i).getUpdateAt();
            } catch (Exception e) {
                if (e instanceof DuplicateKeyException) {
                    endDate = repayApplyDtsAS.get(i).getUpdateAt();
                }
                log.error("=======repayDataCopyJob插入数据异常，repayApplyNo:{},{}", save.getRepayApplyNo(), e.getMessage());
            }
        }
        redisService.setString(APPLY_REDIS_KEY + eventJobParams.getShardingItem(), sdf.format(endDate));
    }

    private List<TRepayApplyDtsA> getRepayApplyDtsList(EventJobParams eventJobParams, String applyStartDate) {
        if (eventJobParams.getLimitTime() != null && eventJobParams.getLimitTime() > 0) {
            TRepayApplyDtsAExample example = new TRepayApplyDtsAExample();
            example.createCriteria().andUpdateAtBetween(DateUtil.addMinutes(DateUtil.toDate(LocalDateTime.now()), -eventJobParams.getLimitTime()), DateUtil.toDate(LocalDateTime.now()))
                    .andRepayStatusIn(Lists.newArrayList(RepayStatus.SUCCESS.name(), RepayStatus.PART_SUCCESS.name()));
            example.setOrderByClause("update_at ASC");
            return repayApplyDtsAMapper.selectByExample(example);
        }
        return repayApplyDtsAMapper.queryForDataCopyJob(applyStartDate, eventJobParams.getSize(), eventJobParams.getShardingTotal(), eventJobParams.getShardingItem());
    }

    private void dealDeductbill(EventJobParams eventJobParams) {
        if (eventJobParams.getSize() == null) {
            return;
        }
        String deductStartDate = getStartDate(DEDUCT_REDIS_KEY + eventJobParams.getShardingItem(), eventJobParams.getDeductStartDate());
        List<TDeductBillDtsA> deductBillDtsAS = getDeductBillDtsList(eventJobParams, deductStartDate);
        if (CollectionUtils.isEmpty(deductBillDtsAS)) {
            return;
        }
        Date endDate = changeDateType(deductStartDate);
        for (int i = 0; i < deductBillDtsAS.size(); i++) {
            TDeductBill save = modelMapper.map(deductBillDtsAS.get(i), TDeductBill.class);
            save.setId(null);
            try {
                TDeductBillExample example = new TDeductBillExample();
                example.createCriteria().andDeductBillNoEqualTo(save.getDeductBillNo());
                List<TDeductBill> deductBills = deductBillMapper.selectByExample(example);
                if (CollectionUtils.isNotEmpty(deductBills)) {
                    endDate = deductBillDtsAS.get(i).getUpdateAt();
                    continue;
                }
                deductBillMapper.insertSelective(save);
                endDate = deductBillDtsAS.get(i).getUpdateAt();
            } catch (Exception e) {
                if (e instanceof DuplicateKeyException) {
                    endDate = deductBillDtsAS.get(i).getUpdateAt();
                }
                log.error("=======repayDataCopyJob插入数据异常，deductBillNo:{},{}", save.getDeductBillNo(), e.getMessage());
            }
        }
        redisService.setString(DEDUCT_REDIS_KEY + eventJobParams.getShardingItem(), sdf.format(endDate));
    }

    private List<TDeductBillDtsA> getDeductBillDtsList(EventJobParams eventJobParams, String deductStartDate) {
        if (eventJobParams.getLimitTime() != null && eventJobParams.getLimitTime() > 0) {
            TDeductBillDtsAExample example = new TDeductBillDtsAExample();
            example.createCriteria().andUpdateAtBetween(DateUtil.addMinutes(DateUtil.toDate(LocalDateTime.now()), -eventJobParams.getLimitTime()), DateUtil.toDate(LocalDateTime.now()))
                    .andDeductStatusEqualTo(DeductStatus.RECORD_SUCCESS.name());
            example.setOrderByClause("update_at ASC");
            return deductBillDtsAMapper.selectByExample(example);
        }
        return deductBillDtsAMapper.queryForDataCopyJob(deductStartDate, eventJobParams.getSize(), eventJobParams.getShardingTotal(), eventJobParams.getShardingItem());
    }

    private String getStartDate(String redisKey, String startDate) {
        return StringUtils.isNotEmpty(redisService.getString(redisKey)) ? redisService.getString(redisKey) : startDate;
    }

    private Date changeDateType(String startDate) {
        try {
            return sdf.parse(startDate);
        } catch (ParseException e) {
            log.error("=======repayDataCopyJob执行异常，时间格式错误，startDate:{},{}", startDate, e.getMessage());
            return null;
        }
    }


    @Data
    protected static class EventJobParams {
        private String applyStartDate;//大于此更新时间 的数据 yyyy-MM-dd HH:mm:ss
        private String deductStartDate;//大于此更新时间 的数据  yyyy-MM-dd HH:mm:ss
        private Integer size;
        private Integer limitTime;//异常时使用参数，单位分钟，查询多少分钟内的数据进行同步
        // 总分片数
        private Integer shardingTotal;
        // 当前分片
        private Integer shardingItem;
    }
}
