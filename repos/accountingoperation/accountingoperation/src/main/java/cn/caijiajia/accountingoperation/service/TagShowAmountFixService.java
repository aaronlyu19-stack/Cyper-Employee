package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.TagBatch;
import cn.caijiajia.accountingoperation.domain.TagBatchExample;
import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.caijiajia.accountingoperation.mapper.TagBatchMapper;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.ConvertService;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.MarkTagService;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class TagShowAmountFixService {

    @Autowired
    private ConvertService convertService;
    @Autowired
    private LoanFeignClient loanFeignClient;
    @Autowired
    private MarkTagService markTagService;
    @Autowired
    private TagBatchMapper tagBatchMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;


    public void tagShowAmountFix(String externalData) {
        log.info("标签金额恢复job开始！！externalData：{}", externalData);
        int successCount = 0;
        int failCount = 0;
        int totalCount = 0;
        int limit = (int) configs.getTagBatchConfig().get(Constants.TAG_QUERY_BATCH_SIZE);
        if (StringUtils.isNotBlank(externalData)) {
            List<String> batchNos = Arrays.asList(externalData.split(","));
            log.info("手动传入的批次号，总共{}条批次记录", totalCount=batchNos.size());
            for (String batchNo : batchNos) {
                try {
                    process(batchNo,limit);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    log.info("批次号为：{} 手动传入记录计算金额异常！！",batchNo);
                }
            }
        } else {
            TagBatchExample tagBatchExample = new TagBatchExample();
            tagBatchExample.createCriteria().andDetailToalCountGreaterThan(0);
            List<TagBatch> tagBatches = tagBatchMapper.selectByExample(tagBatchExample);
            log.info("自动按条件查询，总共查询到{}条批次记录", totalCount=tagBatches.size());
            if (CollectionUtils.isNotEmpty(tagBatches)) {
                for (TagBatch tagBatch : tagBatches) {
                    try {
                        process(tagBatch.getBatchNo(),limit);
                        successCount++;
                    } catch (Exception e) {
                        failCount++;
                        log.info("批次号为：{} 自动查询记录计算金额异常！！", tagBatch.getBatchNo());
                    }
                }
            }
        }
        log.info("本次标签金额恢复job执行结束！！总共{}条批次记录，成功{}条，失败{}条",totalCount, successCount, failCount);
    }

    private void process(String batchNo,int limit) {
        long lastId = 0L;
        int toalCount = 0;
        Long totalAmount = 0L;
        List<TagDataRecord> tagDataRecords = markTagService.batchRecordInfo(batchNo, lastId, limit);
        while (CollectionUtils.isNotEmpty(tagDataRecords)) {
            toalCount += tagDataRecords.size();
            lastId = tagDataRecords.get(tagDataRecords.size() - 1).getId();
            totalAmount += saveDetailRecord(tagDataRecords);
            tagDataRecords = markTagService.batchRecordInfo(batchNo, lastId, limit);
        }
        //更新batch记录
        TagBatch updateTagBatch = new TagBatch();
        updateTagBatch.setBatchTotalAmount(totalAmount);
        updateTagBatch.setDetailToalCount(toalCount);
        TagBatchExample example = new TagBatchExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        tagBatchMapper.updateByExampleSelective(updateTagBatch, example);
    }

    public int saveDetailRecord(List<TagDataRecord> records) {
        Set<String> tagTypeEnums = Sets.newHashSet(TagTypeEnum.BUYBACK.name(), TagTypeEnum.TRANSFER.name());
        int amount = 0;
        for(TagDataRecord record: records){
            if(convertService.generateAllPlan(record)){
                StageOrdersResp stageOrdersResp = loanFeignClientProxy.getOrdersInfo(null, null, Arrays.asList(record.getOrderNo()), null, true, false);
                List<OrdersInfo.PlanInfo> planInfoList = stageOrdersResp.getOrdersInfoList().get(0).getPlanInfoList();
                for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                    amount += Optional.ofNullable(planInfo.getLeftAmount()).orElse(0);
                }
            }else{
                //除了回购和受让根据上传的金额汇总，别的都取待还总金额
                amount = getAmount(tagTypeEnums, amount, record);
            }
        }
        return amount;
    }


    private int getAmount(Set<String> tagTypeEnums, int amount, TagDataRecord record) {
        if (tagTypeEnums.contains(record.getTagType())) {
            TagContentData tagContentData = JSONObject.parseObject(record.getTagExtend(), TagContentData.class);
            if (tagContentData != null) {
                amount += Optional.ofNullable(tagContentData.getBuyBackAmount()).orElse(0);
            }
        } else {
            StageOrdersResp stageOrdersResp = loanFeignClientProxy.getOrdersInfo(null, null, Arrays.asList(record.getOrderNo()), null, true, false);
            List<OrdersInfo.PlanInfo> planInfoList = stageOrdersResp.getOrdersInfoList().get(0).getPlanInfoList();
            for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                if (record.getStagePlanNo() != null) {
                    if (record.getStagePlanNo().equals(planInfo.getStagePlanNo())) {
                        amount += Optional.ofNullable(planInfo.getLeftAmount()).orElse(0);
                        break;
                    }
                } else {
                    if (record.getStagePlan().equals(planInfo.getStageNo())) {
                        amount += Optional.ofNullable(planInfo.getLeftAmount()).orElse(0);
                        break;
                    }
                }
            }
        }
        return amount;
    }
}
