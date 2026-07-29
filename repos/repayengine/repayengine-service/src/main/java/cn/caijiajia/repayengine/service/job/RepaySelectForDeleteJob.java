package cn.caijiajia.repayengine.service.job;

import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.repository.master.dto.*;
import cn.caijiajia.repayengine.repository.master.mapper.*;
import cn.caijiajia.repayengine.repository.slaver.dto.TRepayApplySlaver;
import cn.caijiajia.repayengine.repository.slaver.dto.TRepaymentBillSlaver;
import cn.caijiajia.repayengine.repository.slaver.dto.TRepaymentBillSlaverExample;
import cn.caijiajia.repayengine.repository.slaver.mapper.TRepayApplySlaverMapper;
import cn.caijiajia.repayengine.repository.slaver.mapper.TRepaymentBillSlaverMapper;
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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @description: 数据清理
 * @author: wuqingwu
 * @create: 2020年12月30日13:47:29
 */
@Slf4j
@JobInfo(jobName = "tableNormalClearDataJob")
//@RestController
//@RequestMapping("/repay")
public class RepaySelectForDeleteJob extends JobExecutor {

    @Autowired
    private TRepayApplySlaverMapper repayApplySlaverMapper;
    @Autowired
    private TRepayApplyMasterMapper repayApplyMapper;
    @Autowired
    private TRepayApplyPayItemMasterMapper repayApplyPayItemMapper;
    @Autowired
    private TRepayApplyStagePlanItemMasterMapper repayApplyStagePlanItemMapper;
    @Autowired
    private TDeductBillMasterMapper deductBillMapper;
    @Autowired
    private TRepaymentBillMasterMapper repaymentBillMapper;
    @Autowired
    private TRepaymentBillSlaverMapper repaymentBillSlaverMapper;
    @Autowired
    private TRepaymentPayItemMasterMapper repaymentPayItemMapper;
    @Autowired
    private TRepaymentStagePlanItemMasterMapper repaymentStagePlanItemMapper;
    @Autowired
    private RedisService redisService;
    @Autowired
    private GrayApiConfigs grayApiConfigs;

    public static final String SELECT_REDIS_KEY = "REPAY_NORMAL_CLEAR_JOB_REDIS_KEY_";
    public final static String LOG_SWITCH = "open";


    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        RepaySelectForDeleteJob.SelectJobParams selectJobParams = StringUtils.isNotBlank(externalData) ?
                JSON.parseObject(externalData, RepaySelectForDeleteJob.SelectJobParams.class) : new RepaySelectForDeleteJob.SelectJobParams();
        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        selectJobParams.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        selectJobParams.setShardingItem(shardingItem == null ? 0 : shardingItem);
        dealData(selectJobParams);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
//    @RequestMapping("/dojob")
//    public void dojob(@RequestBody SelectJobParams eventJobParams){
//        dealData(eventJobParams);
//    }

    private void dealData(SelectJobParams selectJobParams) {
        if (selectJobParams.getSize() == null || selectJobParams.getSize() == 0 || selectJobParams.getDaysNum() == null || selectJobParams.getDaysNum() == 0
            || CollectionUtils.isEmpty(selectJobParams.getRepayWayList()) || CollectionUtils.isEmpty(selectJobParams.getRepayStatusList())) {
            log.warn("=========tableNormalClearDataJob，参数数据异常:{}",JSON.toJSON(selectJobParams));
            return;
        }
        String redisKey = SELECT_REDIS_KEY + selectJobParams.getShardingItem();
        String startDateStr = getStartDate(redisKey, selectJobParams.getStartDate());
        if(StringUtils.isBlank(startDateStr)){
            log.warn("=========tableNormalClearDataJob，获取开始时间异常:{}",startDateStr);
            return;
        }
        String endDate = DateUtil.toLongDateString(DateUtil.addMinutes(DateUtil.toDate(LocalDateTime.now()), -selectJobParams.getDaysNum() * 24 * 60));
        List<TRepayApplySlaver> list = repayApplySlaverMapper.selectForDelete(startDateStr,endDate,selectJobParams.getShardingItem(),selectJobParams.getShardingTotal(),selectJobParams.getSize(),
                selectJobParams.getRepayStatusList(),selectJobParams.getRepayWayList());
        if (CollectionUtils.isEmpty(list)){
            redisService.setString(redisKey,startDateStr,grayApiConfigs.getRepayClearSelectRedisDaysOut() * 24);
            if(LOG_SWITCH.equals(grayApiConfigs.getRepayTableClearLogSwitch())){
                log.info("=========tableNormalClearDataJob，未查询到数据，当前分片{}，startDate,{},endDate:{},查询条数：{}",selectJobParams.getShardingItem(),startDateStr,endDate,selectJobParams.getSize());
            }
            return;
        }
        try{
            AtomicInteger limitSize = new AtomicInteger(0);
            int limitNum = grayApiConfigs.getRepayengineDeleteLimitNum();
            while (limitSize.intValue() < list.size()){
                List<TRepayApplySlaver> collect = list.stream().skip(limitSize.longValue()).limit(limitNum).collect(Collectors.toList());
                List<String> repayApplyNos = collect.stream().map(TRepayApplySlaver::getRepayApplyNo).collect(Collectors.toList());
                TRepaymentBillSlaverExample example1 = new TRepaymentBillSlaverExample();
                example1.createCriteria().andRepayApplyNoIn(repayApplyNos);
                List<TRepaymentBillSlaver> tRepaymentBills = repaymentBillSlaverMapper.selectByExample(example1);
                deleteData(repayApplyNos,tRepaymentBills);
                limitSize.addAndGet(limitNum);
            }
            Date startDate = list.stream().max(Comparator.comparing(TRepayApplySlaver::getCreateAt)).get().getCreateAt();
            redisService.setString(redisKey,DateUtil.toLongDateString(startDate),grayApiConfigs.getRepayClearSelectRedisDaysOut() * 24);
            if(LOG_SWITCH.equals(grayApiConfigs.getRepayTableClearLogSwitch())){
                log.info("=========tableNormalClearDataJob，删除条数：{}，当前分片{}",list.size(),selectJobParams.getShardingItem());
            }
        }catch (Exception e){
            log.error("=======tableNormalClearDataJob，插入数据异常:{}",e.getMessage());
        }

    }

    public void deleteData(List<String> repayApplyNos, List<TRepaymentBillSlaver> tRepaymentBills) {
        if(CollectionUtils.isNotEmpty(repayApplyNos)){
            TRepayApplyMasterExample repayApplyExample = new TRepayApplyMasterExample();
            repayApplyExample.createCriteria().andRepayApplyNoIn(repayApplyNos);
            repayApplyMapper.deleteByExample(repayApplyExample);

            TRepayApplyPayItemMasterExample repayApplyPayItemExample = new TRepayApplyPayItemMasterExample();
            repayApplyPayItemExample.createCriteria().andRepayApplyNoIn(repayApplyNos);
            repayApplyPayItemMapper.deleteByExample(repayApplyPayItemExample);

            TRepayApplyStagePlanItemMasterExample repayApplyStagePlanItemExample = new TRepayApplyStagePlanItemMasterExample();
            repayApplyStagePlanItemExample.createCriteria().andRepayApplyNoIn(repayApplyNos);
            repayApplyStagePlanItemMapper.deleteByExample(repayApplyStagePlanItemExample);

            TDeductBillMasterExample deductBillExample = new TDeductBillMasterExample();
            deductBillExample.createCriteria().andRepayApplyNoIn(repayApplyNos);
            deductBillMapper.deleteByExample(deductBillExample);

            TRepaymentBillMasterExample repaymentBillExample = new TRepaymentBillMasterExample();
            repaymentBillExample.createCriteria().andRepayApplyNoIn(repayApplyNos);
            repaymentBillMapper.deleteByExample(repaymentBillExample);
        }

        if(CollectionUtils.isNotEmpty(tRepaymentBills) && CollectionUtils.isNotEmpty(tRepaymentBills.stream().map(TRepaymentBillSlaver::getRepaymentBillNo).collect(Collectors.toList()))){
            List<String> repaymentBillNos = tRepaymentBills.stream().map(TRepaymentBillSlaver::getRepaymentBillNo).collect(Collectors.toList());

            TRepaymentPayItemMasterExample repaymentPayItemExample = new TRepaymentPayItemMasterExample();
            repaymentPayItemExample.createCriteria().andRepaymentBillNoIn(repaymentBillNos);
            repaymentPayItemMapper.deleteByExample(repaymentPayItemExample);

            TRepaymentStagePlanItemMasterExample repaymentStagePlanItemExample = new TRepaymentStagePlanItemMasterExample();
            repaymentStagePlanItemExample.createCriteria().andRepaymentBillNoIn(repaymentBillNos);
            repaymentStagePlanItemMapper.deleteByExample(repaymentStagePlanItemExample);
        }
    }


    private String getStartDate(String redisKey, String startDate) {
        return StringUtils.isNotEmpty(redisService.getString(redisKey)) ? redisService.getString(redisKey) : startDate;
    }




    @Data
    protected static class SelectJobParams {
        private String startDate;//数据查询开始时间，入redis有值则以redis为准
        private Integer daysNum;//保留数据天数，即保留daysNum天数据不进行删除
        private Integer size;//每次执行job查询的数据量  limit size
        private List<String> repayWayList;//待删除的支付方式列表
        private List<String> repayStatusList;//待删除的还款状态列表
        // 总分片数
        private Integer shardingTotal;
        // 当前分片
        private Integer shardingItem;
    }
}
