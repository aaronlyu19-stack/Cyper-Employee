package cn.caijiajia.repayengine.service.job;

import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.repository.master.dto.*;
import cn.caijiajia.repayengine.repository.master.mapper.*;
import cn.caijiajia.repayengine.repository.slaver.dto.TRepayApplySlaver;
import cn.caijiajia.repayengine.repository.slaver.dto.TRepaymentBillSlaver;
import cn.caijiajia.repayengine.repository.slaver.dto.TRepaymentBillSlaverExample;
import cn.caijiajia.repayengine.repository.slaver.mapper.TRepayApplySlaverMapper;
import cn.caijiajia.repayengine.repository.slaver.mapper.TRepaymentBillSlaverMapper;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 还款已归档数据删除job
 * @author: wuqingwu
 * @create: 2023/07/17 14:55
 */
@Slf4j
@JobInfo(jobName = "repayArchDataDeleteJob")
//@RestController
//@RequestMapping("/jobTest")
public class RepayArchDataDeleteJob extends JobExecutor {


    public static final String SELECT_REDIS_KEY = "REPAY_ARCH_DATA_DELETE_REDIS_KEY_";

    @Autowired
    private TRepayApplySlaverMapper repayApplySlaverMapper;
    @Autowired
    private TRepaymentBillSlaverMapper repaymentBillSlaverMapper;

    @Autowired
    private TRepayArchUserMasterMapper repayArchUserMapper;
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
    private TRepaymentPayItemMasterMapper repaymentPayItemMapper;
    @Autowired
    private TRepaymentStagePlanItemMasterMapper repaymentStagePlanItemMapper;


    @Autowired
    private RedisService redisService;
    @Autowired
    private Configs configs;
    @Autowired
    private HBaseService hBaseService;



//    @RequestMapping("/repayArchDataDeleteJob")
//    public void dojob(@RequestBody SelectJobParams eventJobParams){
//        dealData(eventJobParams);
//    }


    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        RepayArchDataDeleteJob.SelectJobParams selectJobParams = StringUtils.isNotBlank(externalData) ?
                JSON.parseObject(externalData, RepayArchDataDeleteJob.SelectJobParams.class) : new RepayArchDataDeleteJob.SelectJobParams();
        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        selectJobParams.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        selectJobParams.setShardingItem(shardingItem == null ? 0 : shardingItem);
        dealData(selectJobParams);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void dealData(SelectJobParams selectJobParams) {
        if (selectJobParams.getSize() == null || selectJobParams.getSize() == 0 || selectJobParams.getDaysNum() == null || selectJobParams.getDaysNum() == 0) {
            log.warn("=========repayArchDataDeleteJob,参数数据异常:{}",JSON.toJSON(selectJobParams));
            return;
        }
        String redisKey = SELECT_REDIS_KEY + selectJobParams.getShardingItem();
        String startDateStr = getStartDate(redisKey, selectJobParams.getStartDate());
        if(StringUtils.isBlank(startDateStr)){
            log.warn("=========repayArchDataDeleteJob,获取开始时间异常:{}",startDateStr);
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
                RepayArchInfo oRepayArchInfo = hBaseService.getByRowKey(repayApply.getRepayApplyNo(), RepayArchInfo.class);
                if(oRepayArchInfo != null){
                    try {
                        //因无事务，优先保存uid,即使后续删除失败了也无影响
                        saveArchUid(repayApply.getUid());

                        //查询还款单编号
                        TRepaymentBillSlaverExample example = new TRepaymentBillSlaverExample();
                        example.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
                        List<TRepaymentBillSlaver> tRepaymentBillList = repaymentBillSlaverMapper.selectByExample(example);

                        //删除已归档数据
                        archDataDelete(repayApply.getRepayApplyNo(),CollectionUtils.isEmpty(tRepaymentBillList) ?
                                null : tRepaymentBillList.stream().map(TRepaymentBillSlaver::getRepaymentBillNo).collect(Collectors.toList()));
                    } catch (Exception e){
                        redisService.setString(redisKey,DateUtil.toLongDateString(repayApply.getCreateAt()),configs.getRepayDataArchRedisDaysOut() * 24);
                        throw e;
                    }
                }
            });
            Date startDate = repayApplyList.stream().max(Comparator.comparing(TRepayApplySlaver::getCreateAt)).get().getCreateAt();
            redisService.setString(redisKey,DateUtil.toLongDateString(startDate),configs.getRepayDataArchRedisDaysOut() * 24);
        } catch (Exception e){
            log.error("repayArchDataDeleteJob,执行error", e);
            throw new CjjServerException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("arepayArchDataDeleteJob删除数据job异常,startDateStr:%s", startDateStr));
        }

    }

    private void archDataDelete(String repayApplyNo,List<String> repaymentBillNoList) {
        TRepayApplyMasterExample repayApplyExample = new TRepayApplyMasterExample();
        repayApplyExample.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        repayApplyMapper.deleteByExample(repayApplyExample);

        TRepayApplyPayItemMasterExample repayApplyPayItemExample = new TRepayApplyPayItemMasterExample();
        repayApplyPayItemExample.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        repayApplyPayItemMapper.deleteByExample(repayApplyPayItemExample);

        TRepayApplyStagePlanItemMasterExample repayApplyStagePlanItemExample = new TRepayApplyStagePlanItemMasterExample();
        repayApplyStagePlanItemExample.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        repayApplyStagePlanItemMapper.deleteByExample(repayApplyStagePlanItemExample);

        TDeductBillMasterExample deductBillExample = new TDeductBillMasterExample();
        deductBillExample.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        deductBillMapper.deleteByExample(deductBillExample);

        if(CollectionUtils.isNotEmpty(repaymentBillNoList)){
            TRepaymentBillMasterExample repaymentBillExample = new TRepaymentBillMasterExample();
            repaymentBillExample.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
            repaymentBillMapper.deleteByExample(repaymentBillExample);

            TRepaymentPayItemMasterExample repaymentPayItemExample = new TRepaymentPayItemMasterExample();
            repaymentPayItemExample.createCriteria().andRepaymentBillNoIn(repaymentBillNoList);
            repaymentPayItemMapper.deleteByExample(repaymentPayItemExample);

            TRepaymentStagePlanItemMasterExample repaymentStagePlanItemExample = new TRepaymentStagePlanItemMasterExample();
            repaymentStagePlanItemExample.createCriteria().andRepaymentBillNoIn(repaymentBillNoList);
            repaymentStagePlanItemMapper.deleteByExample(repaymentStagePlanItemExample);
        }


    }

    private void saveArchUid(String uid) {
        TRepayArchUserMasterExample archUserMasterExample = new TRepayArchUserMasterExample();
        archUserMasterExample.createCriteria().andUidEqualTo(uid);
        List<TRepayArchUserMaster> archUserList = repayArchUserMapper.selectByExample(archUserMasterExample);
        if(CollectionUtils.isEmpty(archUserList)){
            TRepayArchUserMaster repayArchUserMaster = new TRepayArchUserMaster();
            repayArchUserMaster.setUid(uid);
            repayArchUserMapper.insertSelective(repayArchUserMaster);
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
        // 总分片数
        private Integer shardingTotal;
        // 当前分片
        private Integer shardingItem;
    }
}
