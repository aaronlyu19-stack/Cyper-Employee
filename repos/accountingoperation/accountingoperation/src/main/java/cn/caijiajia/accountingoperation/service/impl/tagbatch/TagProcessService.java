package cn.caijiajia.accountingoperation.service.impl.tagbatch;

import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.resp.tag.TagApplyResult;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.caijiajia.accountingoperation.domain.TagDataRecordExample;
import cn.caijiajia.accountingoperation.mapper.TagDataRecordMapper;
import cn.caijiajia.accountingoperation.service.CacheService;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.tag.AbstractMarkTag;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.tag.TagGroupFactory;
import cn.caijiajia.accountingoperation.util.ExcelToolUtil;
import cn.caijiajia.standingbook.common.req.assetlabel.QueryAssetLabelListReq;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.caijiajia.standingbook.feignclient.AssetLabelFeignClient;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/13 16:57
 */
@Service
@Slf4j
public class TagProcessService {

    @Autowired
    private TaskExecutor taskExecutor;

    @Autowired
    private TagDataRecordMapper tagDataRecordMapper;

    @Autowired
    private TagGroupFactory tagGroupFactory;

    @Autowired
    private AssetLabelFeignClient assetLabelFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private CacheService cacheService;

    public void parseUploadTagDatas(Sheet sheet, String tagGroup, String batchNo, String tagTypeDetail) {
        // 一共有多少行
        int totalRowNum = sheet.getPhysicalNumberOfRows();
        List<List<Row>> unitBag = ExcelToolUtil.spiltToSmallBag(sheet, totalRowNum, 500);
        //分批执行
        if (CollectionUtils.isEmpty(unitBag)) {
            return;
        }
        unitBag.forEach(item -> {
            List<Row> datas = item;
            CopyOnWriteArrayList<TagDataRecord> concurrentList = new CopyOnWriteArrayList<>();

            CountDownLatch latch = new CountDownLatch(datas.size());
            for (Row row : datas) {
                FetchRecordDetail fetchAccountDetail = new FetchRecordDetail(concurrentList, row, latch, tagGroup, batchNo, tagTypeDetail);
                taskExecutor.execute(fetchAccountDetail);
            }
            try {
                latch.await();
                if (!CollectionUtils.isEmpty(concurrentList)) {
                    //插入数据
                    validateDuplicate(concurrentList);
                    tagDataRecordMapper.batchInsertTagRecord(concurrentList);
                }
            } catch (Exception e) {
                log.warn("batchNo = {}, 解析Excel 异常", batchNo, e);
            }
        });
        //处理完成，保存完成标示
        cacheService.set(this.getTagOverKey(batchNo), Constants.TAG_UPLOAD_PROCESS, 7, TimeUnit.DAYS);
    }

    /**
     * 数据状态更新
     * @param concurrentList
     */
    public void validateDuplicate(CopyOnWriteArrayList<TagDataRecord> concurrentList){
        concurrentList.forEach(it->{
            //订单维度的设置为""防止空指针
            if(StringUtils.isBlank(it.getStagePlanNo())){
                it.setStagePlanNo("");
            }
        });

        TagDataRecord tagDataRecord = concurrentList.get(0);
        boolean isCache = getCacheFlag(tagDataRecord);
        for(int i=0;i<concurrentList.size();i++){
            TagDataRecord record = concurrentList.get(i);
            boolean existed = concurrentList.subList(0,i).stream().anyMatch(it-> !it.equals(record)
                    && it.getOrderNo().equals(record.getOrderNo())
                    && it.getStagePlanNo().equals(record.getStagePlanNo()));
            if(existed){
                record.setHandleDesc(nullToEmpty(record.getHandleDesc())+Constants.DUPLICATE_TAG);
                record.setHandleStatus(Constants.TAG_APPLY_FAILURE);
            }else{
                TagDataRecordExample example = new TagDataRecordExample();
                example.createCriteria().andBatchNoEqualTo(record.getBatchNo())
                        .andOrderNoEqualTo(record.getOrderNo())
                        .andStagePlanNoEqualTo(record.getStagePlanNo());
                List<TagDataRecord> tagDataRecords = tagDataRecordMapper.selectByExample(example);
                if(CollectionUtils.isNotEmpty(tagDataRecords)){
                    record.setHandleDesc(nullToEmpty(record.getHandleDesc())+Constants.DUPLICATE_TAG);
                    record.setHandleStatus(Constants.TAG_APPLY_FAILURE);
                }
                this.validateOriginTag(record);
            }

            //按资方统计订单金额
            if(isCache) {
                //查询缓存
                Map<String, String> bankAmountMap = this.getCacheInfo(this.getTagBankKey(tagDataRecord.getBatchNo()));
                TagContentData data = JSONObject.parseObject(record.getTagExtend(), TagContentData.class);
                Gson gson = new Gson();
                TagApplyResult result = gson.fromJson(bankAmountMap.get(data.getOwnedLabel()), TagApplyResult.class);
                if(data != null && StringUtils.isNotEmpty(data.getOwnedLabel())) {
                    if(result != null) {
                        result.setLeftPrincipal(result.getLeftPrincipal() + data.getLeftPrincipal());
                        result.setLeftFee(result.getLeftFee() + data.getLeftFee());
                        result.setLeftWarrantyFee(result.getLeftWarrantyFee() + data.getLeftWarrantyFee());
                        result.setLeftInterest(result.getLeftInterest() + data.getLeftInterest());
                        result.setLeftLateFee(result.getLeftLateFee() + data.getLeftLateFee());
                        bankAmountMap.put(data.getOwnedLabel(), JSON.toJSONString(result));
                    } else {
                        result = new TagApplyResult();
                        result.setLeftPrincipal(data.getLeftPrincipal());
                        result.setLeftFee(data.getLeftFee());
                        result.setLeftWarrantyFee(data.getLeftWarrantyFee());
                        result.setLeftInterest(data.getLeftInterest());
                        result.setLeftLateFee(data.getLeftLateFee());
                        bankAmountMap.put(data.getOwnedLabel(), JSON.toJSONString(result));
                    }
                    //更新缓存
                    if(configs.getTagSubmitResultConfig().isCachelog()) {
                        log.info("[保存]batchNo:{},按归属方统计金额缓存数据:{}", tagDataRecord.getBatchNo(), bankAmountMap);
                    }
                    cacheService.set(this.getTagBankKey(tagDataRecord.getBatchNo()), JSON.toJSONString(bankAmountMap), 7, TimeUnit.DAYS);
                }
            }
        }
    }

    /**
     * 获取缓存标示
     * @param tagDataRecord
     * @return
     */
    private boolean getCacheFlag(TagDataRecord tagDataRecord) {
        Map<String, List<String>> showBankMap = configs.getTagSubmitResultConfig().getShowBanksMap();
        String tagGroup = tagDataRecord.getTagGroup();
        String tagType = tagDataRecord.getTagType();
        for(Map.Entry<String, List<String>> entry : showBankMap.entrySet()) {
            if(entry.getKey().equals(tagGroup) && entry.getValue().contains(tagType)){
                return true;
            }
        }
        return false;
    }

    /**
     * 获取缓存信息
     * @param key
     * @return
     */
    private Map<String, String> getCacheInfo(String key) {
        Map<String, String> bankAmountMap = new HashMap<>();
        String cache = cacheService.get(key);
        if(configs.getTagSubmitResultConfig().isCachelog()) {
            log.info("batchNo:{},按归属方统计金额缓存数据:{}", key, cache);
        }
        if(StringUtils.isEmpty(cache)) {
            //excel数据按照归属方缓存,缓存七天
            cacheService.set(key, JSON.toJSONString(bankAmountMap), 7, TimeUnit.DAYS);
        } else {
            Gson gson = new Gson();
            bankAmountMap = gson.fromJson(cache, Map.class);
        }
        return bankAmountMap;
    }

    /**
     * 标签上传，按归属方统计金额缓存key
     * @param batchNo
     * @return
     */
    public String getTagBankKey(String batchNo) {
        return batchNo + "_" + Constants.TAG_UP_BANK;
    }

    /**
     * 标签上传，文件是否解析完成标示
     * @param batchNo
     * @return
     */
    public String getTagOverKey(String batchNo) {
        return batchNo + "_" + Constants.TAG_UP_OVER;
    }

    /**
     * 回购标签类型
     * @param batchNo
     * @return
     */
    public String getTagBuyBackKey(String batchNo) {
        return batchNo + "_" + Constants.BUY_BACK_TYPE;
    }

    /**
     * 撤回标需要校验原始标是否存在
     * @param record
     */
    public void validateOriginTag(TagDataRecord record) {
        //撤回标需要校验是否有原始标
        if(TagTypeEnum.getRevertEnumList().contains(record.getTagType())) {
            QueryAssetLabelListReq assetLabelListReq = new QueryAssetLabelListReq();
            assetLabelListReq.setOrderNo(record.getOrderNo());
            assetLabelListReq.setPageSize(Integer.MAX_VALUE);
            PagingResult<AssetLabelDTO> result = assetLabelFeignClient.queryAssetLabelList(assetLabelListReq);
            validateOriginTag(result, record);
        }
    }
    /**
     * 撤回标需要校验原始标是否存在
     * @param result
     * @param record
     */
    private void validateOriginTag(PagingResult<AssetLabelDTO> result, TagDataRecord record) {
        if(CollectionUtils.isEmpty(result.getRecords())){
            record.setHandleDesc(nullToEmpty(record.getHandleDesc())+Constants.ORIGIN_TAG_NULL);
            record.setHandleStatus(Constants.TAG_APPLY_FAILURE);
            return;
        }

        AssetLabelDTO assetLabelDTO = result.getRecords().stream().filter(f->record.getStagePlan() != null && f.getStageNo().equals(record.getStagePlan())).findFirst().orElse(new AssetLabelDTO());
        if(TagGroupEnum.PROCESS.getTagTypes().contains(TagTypeEnum.valueOf(record.getTagType()))) {
            if(StringUtils.isEmpty(assetLabelDTO.getProcessingLabel())
                    || !Objects.equals(assetLabelDTO.getProcessingLabel(), TagTypeEnum.valueOf(record.getTagType()).getOriginTag().name())) {
                record.setHandleDesc(nullToEmpty(record.getHandleDesc())+Constants.ORIGIN_TAG_NULL);
                record.setHandleStatus(Constants.TAG_APPLY_FAILURE);
            }
        } else if(TagGroupEnum.HANDLE.getTagTypes().contains(TagTypeEnum.valueOf(record.getTagType()))) {
            if(StringUtils.isEmpty(assetLabelDTO.getHandledLabel())
                    || !Objects.equals(assetLabelDTO.getHandledLabel(), TagTypeEnum.valueOf(record.getTagType()).getOriginTag().name())) {
                record.setHandleDesc(nullToEmpty(record.getHandleDesc())+Constants.ORIGIN_TAG_NULL);
                record.setHandleStatus(Constants.TAG_APPLY_FAILURE);
            }
        } else if(TagGroupEnum.OBTAIN.getTagTypes().contains(TagTypeEnum.valueOf(record.getTagType()))) {
            if(StringUtils.isEmpty(assetLabelDTO.getObtainedLabel())
                    || !Objects.equals(assetLabelDTO.getObtainedLabel(), TagTypeEnum.valueOf(record.getTagType()).getOriginTag().name())) {
                record.setHandleDesc(nullToEmpty(record.getHandleDesc())+Constants.ORIGIN_TAG_NULL);
                record.setHandleStatus(Constants.TAG_APPLY_FAILURE);
            }
        } else if(TagGroupEnum.OUT_TABLE.getTagTypes().contains(TagTypeEnum.valueOf(record.getTagType()))) {
            if(StringUtils.isEmpty(assetLabelDTO.getWriteOffLabel())
                    || !Objects.equals(assetLabelDTO.getWriteOffLabel(), TagTypeEnum.valueOf(record.getTagType()).getOriginTag().name())) {
                record.setHandleDesc(nullToEmpty(record.getHandleDesc())+Constants.ORIGIN_TAG_NULL);
                record.setHandleStatus(Constants.TAG_APPLY_FAILURE);
            }
        } else if(TagGroupEnum.BELONG.getTagTypes().contains(TagTypeEnum.valueOf(record.getTagType()))) {
            if(StringUtils.isEmpty(assetLabelDTO.getOwnedLabel())
                    || !Objects.equals(assetLabelDTO.getOwnedLabel(), TagTypeEnum.valueOf(record.getTagType()).getOriginTag().name())) {
                record.setHandleDesc(nullToEmpty(record.getHandleDesc())+Constants.ORIGIN_TAG_NULL);
                record.setHandleStatus(Constants.TAG_APPLY_FAILURE);
            }
        } else {
            record.setHandleDesc(nullToEmpty(record.getHandleDesc())+Constants.TAG_GROUP_ERROR);
            record.setHandleStatus(Constants.TAG_APPLY_FAILURE);
        }
    }

    private String nullToEmpty(String desc){
        return desc == null ? "" : desc;
    }

    private class FetchRecordDetail implements Runnable {
        private CopyOnWriteArrayList<TagDataRecord> infoList;
        private Row row;
        private CountDownLatch latch;
        private String tagGroup;
        private String batchNo;
        private String tagTypeDetail;

        public FetchRecordDetail(CopyOnWriteArrayList<TagDataRecord> infoList, Row row, CountDownLatch latch, String tagGroup, String batchNo, String tagTypeDetail) {
            this.row = row;
            this.infoList = infoList;
            this.latch = latch;
            this.tagGroup = tagGroup;
            this.batchNo = batchNo;
            this.tagTypeDetail = tagTypeDetail;
        }

        @Override
        public void run() {
            try {
                AbstractMarkTag markTag = tagGroupFactory.getTagGroupClass(tagGroup);
                List<TagDataRecord> tagDataRecordList = markTag.getUploadRecordList(row, batchNo, tagTypeDetail);
                infoList.addAll(tagDataRecordList);
            } catch (Exception e) {
                log.warn("batchNo = {}, loan客户交易查询异常", batchNo, e);
            } finally {
                latch.countDown();
            }
        }
    }

}
