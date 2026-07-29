package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.constants.TagBatchStatusEnum;
import cn.caijiajia.accountingoperation.domain.TagBatch;
import cn.caijiajia.accountingoperation.domain.TagBatchDetail;
import cn.caijiajia.accountingoperation.domain.TagBatchDetailExample;
import cn.caijiajia.accountingoperation.domain.TagBatchExample;
import cn.caijiajia.accountingoperation.mapper.TagBatchDetailMapper;
import cn.caijiajia.accountingoperation.mapper.TagBatchMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class SynchDockingFixService {

    @Autowired
    private TagBatchMapper tagBatchMapper;
    @Autowired
    private TagBatchDetailMapper tagBatchDetailMapper;

    @Transactional(transactionManager = "transactionManager0")
    public void synchDockingFix(String externalData) {
        if (StringUtils.isNotBlank(externalData)) {
            String[] tagBatchNo = externalData.split(",");
            for (String s : tagBatchNo) {
                updateTagBatchDetailStatus(s);
                updateTagBatchStatus(s);
            }
        } else {
            long tagBatchId = 0;
            while (true) {
                List<TagBatch> tagBatches = getTagBatchBySynch(tagBatchId);
                if (CollectionUtils.isEmpty(tagBatches)) {
                    break;
                }
                log.info("查询到了{}条批次的记录",tagBatches.size());
                tagBatchId = tagBatches.get(tagBatches.size() - 1).getId();
                for (TagBatch tagBatch : tagBatches) {
                    updateTagBatchDetailStatus(tagBatch.getBatchNo());
                    updateTagBatchStatus(tagBatch.getBatchNo());
                }
            }
        }
}
    public List<TagBatch> getTagBatchBySynch(long tagBatchId) {
        TagBatchExample tagBatchExample = new TagBatchExample();
        tagBatchExample.setOrderByClause("id");
        tagBatchExample.setLimit(1000);
        tagBatchExample.createCriteria().andIdGreaterThan(tagBatchId).andSyncDockingEqualTo(true)
                .andStatusEqualTo(TagBatchStatusEnum.DONE.name());
        return tagBatchMapper.selectByExample(tagBatchExample);
    }

    public int updateTagBatchStatus(String tagBatchNo) {
        TagBatch updateTagBatch = new TagBatch();
        updateTagBatch.setStatus(TagBatchStatusEnum.APRROVED.name());
        TagBatchExample tagBatchExample = new TagBatchExample();
        tagBatchExample.createCriteria().andBatchNoEqualTo(tagBatchNo).andStatusEqualTo(TagBatchStatusEnum.DONE.name());
        return tagBatchMapper.updateByExampleSelective(updateTagBatch, tagBatchExample);
    }

    public void updateTagBatchDetailStatus(String tagBatchNo) {
        TagBatchDetailExample selectExample = new TagBatchDetailExample();
        selectExample.setOrderByClause("id asc limit 1");
        selectExample.createCriteria().andBatchNoEqualTo(tagBatchNo).andStatusEqualTo(TagBatchStatusEnum.DONE.name());
        List<TagBatchDetail> details = tagBatchDetailMapper.selectByExample(selectExample);
        if (CollectionUtils.isNotEmpty(details)) {
            log.info("批次号:{},详情的订单号{}",tagBatchNo,details.get(0).getStageOrderNo());
            TagBatchDetail tagBatchDetail = new TagBatchDetail();
            tagBatchDetail.setStatus(TagBatchStatusEnum.INIT.name());
            TagBatchDetailExample detailExample = new TagBatchDetailExample();
            detailExample.createCriteria().andStageOrderNoEqualTo(details.get(0).getStageOrderNo()).andStatusEqualTo(TagBatchStatusEnum.DONE.name());
            tagBatchDetailMapper.updateByExampleSelective(tagBatchDetail, detailExample);
        }
    }
}
