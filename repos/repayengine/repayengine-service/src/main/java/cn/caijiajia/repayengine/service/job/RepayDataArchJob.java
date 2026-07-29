package cn.caijiajia.repayengine.service.job;

import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.repository.slaver.dto.*;
import cn.caijiajia.repayengine.repository.slaver.mapper.*;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.hbase.HBaseService;
import cn.caijiajia.repayengine.service.hbase.table.RepayArchInfo;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Date;
import java.util.List;


/**
 * @description: 数据归档job
 * @author: wuqingwu
 * @create: 2023/07/12 14:04
 */
@Slf4j
@JobInfo(jobName = "repayDataArchJob")
//@RestController
//@RequestMapping("/jobTest")
public class RepayDataArchJob extends JobExecutor {


    @Autowired
    private TRepayApplySlaverMapper repayApplySlaverMapper;
    @Autowired
    private TRepayApplyPayItemSlaverMapper repayApplyPayItemSlaverMapper;
    @Autowired
    private TRepayApplyStagePlanItemSlaverMapper repayApplyStagePlanItemSlaverMapper;
    @Autowired
    private TDeductBillSlaverMapper deductBillSlaverMapper;
    @Autowired
    private TRepaymentBillSlaverMapper repaymentBillSlaverMapper;
    @Autowired
    private TRepaymentPayItemSlaverMapper repaymentPayItemSlaverMapper;
    @Autowired
    private TRepaymentStagePlanItemSlaverMapper repaymentStagePlanItemSlaverMapper;

    @Autowired
    private Configs configs;
    @Autowired
    private RedisService redisService;
    @Autowired
    private HBaseService hBaseService;

    public static final String SELECT_REDIS_KEY = "REPAY_DATA_ARCH_REDIS_KEY_";

//    @RequestMapping("/dojob")
//    public void dojob(@RequestBody SelectJobParams eventJobParams){
//        dealData(eventJobParams);
//    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        RepayDataArchJob.SelectJobParams selectJobParams = StringUtils.isNotBlank(externalData) ?
                JSON.parseObject(externalData, RepayDataArchJob.SelectJobParams.class) : new RepayDataArchJob.SelectJobParams();
        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        selectJobParams.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        selectJobParams.setShardingItem(shardingItem == null ? 0 : shardingItem);
        dealData(selectJobParams);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void dealData(SelectJobParams selectJobParams) {
        if (selectJobParams.getSize() == null || selectJobParams.getSize() == 0 || selectJobParams.getDaysNum() == null || selectJobParams.getDaysNum() == 0) {
            log.warn("=========repayDataArchJob,参数数据异常:{}",JSON.toJSON(selectJobParams));
            return;
        }
        String redisKey = SELECT_REDIS_KEY + selectJobParams.getShardingItem();
        String startDateStr = getStartDate(redisKey, selectJobParams.getStartDate());
        if(StringUtils.isBlank(startDateStr)){
            log.warn("=========repayDataArchJob,获取开始时间异常:{}",startDateStr);
            return;
        }
        String endDate = DateUtil.toLongDateString(DateUtil.addMinutes(DateUtil.toDate(LocalDateTime.now()), -selectJobParams.getDaysNum() * 24 * 60));
        List<TRepayApplySlaver> repayApplyList = repayApplySlaverMapper.selectForArch(startDateStr,endDate,selectJobParams.getShardingItem(),
                selectJobParams.getShardingTotal(),selectJobParams.getSize());
        if (CollectionUtils.isEmpty(repayApplyList)){
            redisService.setString(redisKey,startDateStr,configs.getRepayDataArchRedisDaysOut() * 24);
            return;
        }
        try {
            repayApplyList.forEach(repayApply -> {
                //查询HBase是否已存在
                RepayArchInfo oRepayArchInfo = hBaseService.getByRowKey(repayApply.getRepayApplyNo(), RepayArchInfo.class);
                if(oRepayArchInfo == null){
                    //构建归档数据
                    RepayArchInfo repayArchInfo = buildRepayArchInfo(repayApply);
                    //存入HBase
                    try {
                        hBaseService.saveByRowKey(repayArchInfo.getRepayApplyNo(),repayArchInfo);
                    } catch (Exception e) {
                        log.error("archData save hbase error", e);
                        redisService.setString(redisKey,DateUtil.toLongDateString(repayApply.getCreateAt()),configs.getRepayDataArchRedisDaysOut() * 24);
                        throw new CjjServerException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                                String.format("还款记录归档至HBase异常,repayApplyNo:%s", repayApply.getRepayApplyNo()));
                    }
                }
            });
            Date startDate = repayApplyList.stream().max(Comparator.comparing(TRepayApplySlaver::getCreateAt)).get().getCreateAt();
            redisService.setString(redisKey,DateUtil.toLongDateString(startDate),configs.getRepayDataArchRedisDaysOut() * 24);
        } catch (Exception e){
            log.error("archData save hbase error", e);
            throw new CjjServerException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("还款记录归档至HBase异常,startDate:%s", startDateStr));
        }

    }

    /**
     * 构建归档数据
     * @param repayApply
     * @return
     */
    private RepayArchInfo buildRepayArchInfo(TRepayApplySlaver repayApply) {

        RepayArchInfo repayArchInfo = new RepayArchInfo();

        repayArchInfo.setRepayApplyNo(repayApply.getRepayApplyNo());
        repayArchInfo.setUid(repayApply.getUid());
        repayArchInfo.setId(repayApply.getId());
        repayArchInfo.setCreateAt(repayArchInfo.getCreateAt());
        //还款申请记录表
        repayArchInfo.setRepayApply(repayApply);

        //还款支付方式表
        TRepayApplyPayItemSlaverExample repayApplyPayItemExample = new TRepayApplyPayItemSlaverExample();
        repayApplyPayItemExample.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
        List<TRepayApplyPayItemSlaver> payItemList = repayApplyPayItemSlaverMapper.selectByExample(repayApplyPayItemExample);
        repayArchInfo.setRepayApplyPayItemList(payItemList);

        //还款订单信息表
        TRepayApplyStagePlanItemSlaverExample repayApplyStagePlanItemExample = new TRepayApplyStagePlanItemSlaverExample();
        repayApplyStagePlanItemExample.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
        List<TRepayApplyStagePlanItemSlaver> applyStagePlanItemList = repayApplyStagePlanItemSlaverMapper.selectByExample(repayApplyStagePlanItemExample);
        repayArchInfo.setRepayApplyStagePlanItemList(applyStagePlanItemList);

        //扣款单表
        TDeductBillSlaverExample deductBillExample = new TDeductBillSlaverExample();
        deductBillExample.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
        List<TDeductBillSlaver> deductBillList = deductBillSlaverMapper.selectByExample(deductBillExample);
        repayArchInfo.setDeductBillList(deductBillList);

        //还款单表
        TRepaymentBillSlaverExample repaymentBillExample = new TRepaymentBillSlaverExample();
        repaymentBillExample.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
        List<TRepaymentBillSlaver> repaymentBillList = repaymentBillSlaverMapper.selectByExample(repaymentBillExample);
        repayArchInfo.setRepaymentBillList(repaymentBillList);

        if(CollectionUtils.isNotEmpty(repaymentBillList)){
            String repaymentBillNo = repaymentBillList.get(0).getRepaymentBillNo();

            //还款单支付方式表
            TRepaymentPayItemSlaverExample repaymentPayItemExample = new TRepaymentPayItemSlaverExample();
            repaymentPayItemExample.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
            List<TRepaymentPayItemSlaver> repaymentPayItemList = repaymentPayItemSlaverMapper.selectByExample(repaymentPayItemExample);
            repayArchInfo.setRepaymentPayItemList(repaymentPayItemList);

            //还款单订单信息表
            TRepaymentStagePlanItemSlaverExample repaymentStagePlanItemExample = new TRepaymentStagePlanItemSlaverExample();
            repaymentStagePlanItemExample.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
            List<TRepaymentStagePlanItemSlaver> repaymentStagePlanItemList = repaymentStagePlanItemSlaverMapper.selectByExample(repaymentStagePlanItemExample);
            repayArchInfo.setRepaymentStagePlanItemList(repaymentStagePlanItemList);
        }

        return repayArchInfo;
    }






    private String getStartDate(String redisKey, String startDate) {
        return StringUtils.isNotEmpty(redisService.getString(redisKey)) ? redisService.getString(redisKey) : startDate;
    }
    @Data
    protected static class SelectJobParams {
        private String startDate;//数据查询开始时间，入redis有值则以redis为准
        private Integer daysNum;//保留数据天数，即保留daysNum天数据不进行删除
        private Integer size;//每次执行job查询的数据量  limit size
        // 总分片数
        private Integer shardingTotal;
        // 当前分片
        private Integer shardingItem;
    }
}
