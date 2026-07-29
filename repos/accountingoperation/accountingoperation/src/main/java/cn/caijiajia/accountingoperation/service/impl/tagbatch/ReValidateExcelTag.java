package cn.caijiajia.accountingoperation.service.impl.tagbatch;

import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.bo.tag.TagDataRecordBo;
import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.caijiajia.accountingoperation.mapper.TagDataRecordMapper;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.tag.AbstractMarkTag;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.tag.TagGroupFactory;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.*;

/**
 * <pre>
 * 错误记录重新验证接口
 * </pre>
 * Created by maxinyu on 2022-05-10.
 */
@Slf4j
public class ReValidateExcelTag implements Runnable{

    private String batchNo;

    private String tagTypeDetail;

    private List<TagDataRecord> failList;

    private TagGroupFactory tagGroupFactory;

    private TagDataRecordMapper tagDataRecordMapper;

    private DistributedLock distributedLock;

    private TagProcessService tagProcessService;

    public ReValidateExcelTag(String batchNo, String tagTypeDetail, List<TagDataRecord> failList, TagGroupFactory tagGroupFactory, TagDataRecordMapper tagDataRecordMapper, DistributedLock distributedLock, TagProcessService tagProcessService) {
        this.batchNo = batchNo;
        this.tagTypeDetail = tagTypeDetail;
        this.failList = failList;
        this.tagGroupFactory = tagGroupFactory;
        this.tagDataRecordMapper = tagDataRecordMapper;
        this.distributedLock = distributedLock;
        this.tagProcessService = tagProcessService;
    }

    @Override
    public void run() {
        boolean tryLock = distributedLock.tryLock(batchNo);
        if (!tryLock) {
            return;
        }
        try {
            distributedLock.lock(batchNo);
            List<TagDataRecord> concurrentList = new ArrayList<>();
            for (TagDataRecord record : failList) {
                AbstractMarkTag markTag = tagGroupFactory.getTagGroupClass(record.getTagGroup());
                TagDataRecordBo recordBo = this.buildTagDataRecordBo(record);
                List<TagDataRecord> tagDataRecords = markTag.validTagRecordList(recordBo, tagTypeDetail, true);
                concurrentList.addAll(tagDataRecords);
                this.validateDuplicate(concurrentList);
            }
            if (!CollectionUtils.isEmpty(concurrentList)) {
                Date nowDate = new Date();
                concurrentList.forEach(tagDataRecord -> {
                    tagDataRecord.setUpdatedAt(nowDate);
                });
                tagDataRecordMapper.batchUpdateTagRecord(concurrentList);
            }
        } catch (Exception e) {
            log.warn("{}打标记录重新校验异常:{}", batchNo, e);
        } finally {
            distributedLock.unlock(batchNo);
        }
    }

    /**
     * 构建bo对象
     * @param record
     * @return
     */
    private TagDataRecordBo buildTagDataRecordBo(TagDataRecord record) {
        TagDataRecordBo recordBo = new TagDataRecordBo();
        recordBo.setId(record.getId());
        recordBo.setAssetId(record.getAssetId());
        recordBo.setOrderNo(record.getOrderNo());
        recordBo.setTagType(record.getTagType());
        recordBo.setTagDate(record.getTagDate());
        recordBo.setBatchNo(record.getBatchNo());
        recordBo.setTagGroup(record.getTagGroup());
        recordBo.setStagePlan(record.getStagePlan());
        recordBo.setStagePlanNo(record.getStagePlanNo());
        recordBo.setTagExtend(record.getTagExtend());
        TagContentData tagContentData = JSON.parseObject(record.getTagExtend(), TagContentData.class);
        if(tagContentData != null) {
            recordBo.setTransAmountObj(tagContentData.getTransAmountObj());
            recordBo.setConsiderationRate(tagContentData.getConsiderationRate());
            recordBo.setLitigationCompany(tagContentData.getLitigationCompany());
        }
        return recordBo;
    }

    /**
     * 数据状态更新
     * @param concurrentList
     */
    public void validateDuplicate(List<TagDataRecord> concurrentList){
        for(int i = 0;i < concurrentList.size(); i++){
            TagDataRecord record = concurrentList.get(i);
            //撤回标需要校验是否有原始标
            tagProcessService.validateOriginTag(record);
        }
    }

}
