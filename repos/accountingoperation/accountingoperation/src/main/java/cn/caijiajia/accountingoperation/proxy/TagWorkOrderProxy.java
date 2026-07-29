package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.bo.tag.TagBatchRetryExternalData;
import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.bo.tag.TagDataBo;
import cn.caijiajia.accountingoperation.common.bo.tag.TagPropertyBo;
import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.TagBatchStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagApplyStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.req.tag.TagDetailReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagQueryResultReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagWorkOrderStartReq;
import cn.caijiajia.accountingoperation.common.resp.tag.TagDetailResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.TagConstants;
import cn.caijiajia.accountingoperation.constant.tag.TagTypeDetailEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.TTagWorkOrderMapper;
import cn.caijiajia.accountingoperation.mapper.TagBatchDetailMapper;
import cn.caijiajia.accountingoperation.mapper.TagBatchMapper;
import cn.caijiajia.accountingoperation.mapper.TagDataRecordMapper;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.ConvertService;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.tag.AbstractMarkTag;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.tag.TagGroupFactory;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.client.TradeFundProvider;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfig;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.collections4.SetUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * date 2019/12/18
 * time 下午6:41
 *
 * @author lilongsheng
 */
@Slf4j
@Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
@Repository
public class TagWorkOrderProxy {
    @Autowired
    private TTagWorkOrderMapper tTagWorkOrderMapper;

    @Autowired
    private TagBatchDetailMapper tagBatchDetailMapper;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private TagBatchMapper tagBatchMapper;

    @Autowired
    private TaskExecutor taskExecutor;

    @Autowired
    private Configs configs;

    @Autowired
    private TradeFundProvider tradeFundProvider;

    @Autowired
    private ConvertService convertService;

    @Autowired
    private TagGroupFactory tagGroupFactory;

    @Autowired
    private TagDataRecordMapper tagDataRecordMapper;

    public static final String FORMAT_DATE = "yyyy-MM-dd";

    public void initTagWorkOrder(TagWorkOrderStartReq tagWorkOrderStartReq, String workOrderNo) {
        String correctName = workOrderCommonService.getCorrectName(ParameterThreadLocal.getName());
        String batchNo = tagWorkOrderStartReq.getBatchNo();
        insertTagWorkOrder(tagWorkOrderStartReq, workOrderNo, correctName, batchNo);
        updateTagBatchStatusWorkNoWithBatchNo(workOrderNo, correctName, batchNo);
    }

    public void saveTagBatchAndDetails(TagBatch tagBatch, List<TagBatchDetail> tagBatchDetails) {
        tagBatchMapper.insertSelective(tagBatch);
        if (CollectionUtils.isNotEmpty(tagBatchDetails)) {
            tagBatchDetailMapper.insertList(tagBatchDetails);
        }
    }

    /**
     * 保存打标记录
     * @param tagBatch 标记批次
     * @param tagBatchDetails 明细
     * @param successList 成功记录
     * @param failList 失败记录
     */
    @Transactional(transactionManager = "transactionManager0")
    public void saveTagBatchDeatailAndUpdateRecord(TagBatch tagBatch, List<TagBatchDetail> tagBatchDetails, List<TagDataRecord> successList, List<TagDataRecord> failList) {
        // 更新请求状态
        updateTagDataRecordStatus(tagBatch.getBatchNo(), successList, TagApplyStatusEnum.INIT, TagApplyStatusEnum.PROCESSING);
        updateTagDataRecordStatus(tagBatch.getBatchNo(), failList, TagApplyStatusEnum.INIT, TagApplyStatusEnum.FAILURE);
        // 保存批次数据
        saveTagBatchAndDetails(tagBatch, tagBatchDetails);
    }

    private void updateTagDataRecordStatus(String batchNo, List<TagDataRecord> tagDataRecords, TagApplyStatusEnum sourceTagApplyStatusEnum, TagApplyStatusEnum targetTagApplyStatusEnum) {
        if (CollectionUtils.isEmpty(tagDataRecords)) {
           return;
        }
        List<String> orderNos = tagDataRecords.stream().map(TagDataRecord::getOrderNo).distinct().collect(Collectors.toList());
        if (targetTagApplyStatusEnum == TagApplyStatusEnum.FAILURE) {
            tagDataRecords.forEach(tagDataRecord -> updateTagDataRecordStatusByOrderNos(batchNo, Collections.singletonList(tagDataRecord.getOrderNo()), sourceTagApplyStatusEnum, targetTagApplyStatusEnum, tagDataRecord.getHandleDesc()));
        } else {
            updateTagDataRecordStatusByOrderNos(batchNo, orderNos, sourceTagApplyStatusEnum, targetTagApplyStatusEnum, targetTagApplyStatusEnum.getDesc());
        }

    }

    /**
     * 更新tagDataRecord状态
     * @param batchNo 标记批次号
     * @param orderNos 订单好
     * @param sourceTagApplyStatusEnum 原状态
     * @param targetTagApplyStatusEnum 目标状态
     * @param desc 描述
     */
    public void updateTagDataRecordStatusByOrderNos(String batchNo, List<String> orderNos, TagApplyStatusEnum sourceTagApplyStatusEnum, TagApplyStatusEnum targetTagApplyStatusEnum, String desc) {
        TagDataRecord tagDataRecord = new TagDataRecord();
        tagDataRecord.setHandleStatus(targetTagApplyStatusEnum.getValue());
        tagDataRecord.setHandleDesc(desc);
        TagDataRecordExample tagDataRecordExample = new TagDataRecordExample();
        TagDataRecordExample.Criteria criteria = tagDataRecordExample.createCriteria();
        criteria.andOrderNoIn(orderNos);
        criteria.andBatchNoEqualTo(batchNo);
        criteria.andHandleStatusEqualTo(sourceTagApplyStatusEnum.getValue());
        tagDataRecordMapper.updateByExampleSelective(tagDataRecord, tagDataRecordExample);
    }

    private void insertTagWorkOrder(TagWorkOrderStartReq tagWorkOrderStartReq, String workOrderNo, String correctName, String batchNo) {
        TTagWorkOrder tTagWorkOrder = new TTagWorkOrder();
        tTagWorkOrder.setWorkOrderNo(workOrderNo);
        tTagWorkOrder.setBatchNo(batchNo);
        tTagWorkOrder.setStatus(WorkOrderStatusEnum.APPROVING.name());
        tTagWorkOrder.setOperator(correctName);
        tTagWorkOrder.setOperateDate(new Date());
        tTagWorkOrder.setCertificate(JSON.toJSONString(tagWorkOrderStartReq.getCertificates()));
        tTagWorkOrder.setMessage(tagWorkOrderStartReq.getAbsr());
        tTagWorkOrderMapper.insertSelective(tTagWorkOrder);
    }

    private void updateTagBatchStatusWorkNoWithBatchNo(String workOrderNo, String correctName, String batchNo) {
        TagBatchExample tagBatchExample = new TagBatchExample();
        tagBatchExample.createCriteria().andBatchNoEqualTo(batchNo);
        TagBatch tagBatch = new TagBatch();
        tagBatch.setStatus(TagBatchStatusEnum.AUDIT.name());
        tagBatch.setWorkOrderNo(workOrderNo);
        tagBatch.setUpdateBy(correctName);
        tagBatchMapper.updateByExampleSelective(tagBatch, tagBatchExample);
    }

    public List<TTagWorkOrder> selectWorkOrderRecordByTaskNo(ArrayList<String> taskNos) {
        TTagWorkOrderExample example = new TTagWorkOrderExample();
        example.createCriteria().andWorkOrderNoIn(taskNos);
        return tTagWorkOrderMapper.selectByExample(example);
    }

    public void expiredWorkOrder(String taskNo, WorkOrderStatusEnum workOrderStatusEnum, String operator) {
        updateTagStatusWithTaskNo(taskNo, workOrderStatusEnum, operator, null);
    }

    private void updateTagStatusWithTaskNo(String taskNo, WorkOrderStatusEnum workOrderStatusEnum, String operator, String rejectReason) {
        TTagWorkOrderExample tTagWorkOrderExample = new TTagWorkOrderExample();
        tTagWorkOrderExample.createCriteria().andWorkOrderNoEqualTo(taskNo);
        List<TTagWorkOrder> tTagWorkOrders = tTagWorkOrderMapper.selectByExample(tTagWorkOrderExample);
        if (CollectionUtils.isEmpty(tTagWorkOrders)) {
            log.warn("「资产标签管理工单」该工单号{}不存在", taskNo);
        }
        TTagWorkOrder tTagWorkOrder = tTagWorkOrders.get(0);
        String batchNo = tTagWorkOrder.getBatchNo();

        TTagWorkOrder newRecord = new TTagWorkOrder();
        newRecord.setStatus(workOrderStatusEnum.name());
        if (StringUtils.isNotBlank(operator)) {
            newRecord.setAuditor(operator);
            newRecord.setAuditDate(new Date());
        }
        if (StringUtils.isNotBlank(rejectReason)) {
            newRecord.setRejectReason(rejectReason);
        }
        newRecord.setId(tTagWorkOrder.getId());
        tTagWorkOrderMapper.updateByPrimaryKeySelective(newRecord);

        TagBatchExample tagBatchExample = new TagBatchExample();
        tagBatchExample.createCriteria().andBatchNoEqualTo(batchNo);
        TagBatch tagBatch = new TagBatch();
        switch (workOrderStatusEnum) {
            case REJECTED:
                tagBatch.setStatus(TagBatchStatusEnum.REJECTED.name());
                tagBatch.setComment("踢退");
                break;
            case EXPIRED:
                tagBatch.setStatus(TagBatchStatusEnum.REJECTED.name());
                tagBatch.setComment("过期");
                break;
            case SUCCESS:
                tagBatch.setStatus(TagBatchStatusEnum.APRROVED.name());
                break;
             default:
                 break;
        }
        tagBatchMapper.updateByExampleSelective(tagBatch, tagBatchExample);

    }

    public void rejectedWorkOrder(String taskNo, WorkOrderStatusEnum workOrderStatusEnum, String operator, String rejectReason) {
        updateTagStatusWithTaskNo(taskNo, workOrderStatusEnum, operator, rejectReason);

    }

    public void successWorkOrder(String taskNo, WorkOrderStatusEnum workOrderStatusEnum, String operator) {
        updateTagStatusWithTaskNo(taskNo, workOrderStatusEnum, operator, null);

    }

    public List<TagBatchDetail> selectTabBatchRecordByBatchNo(String batchNo) {
        TagBatchDetailExample example = new TagBatchDetailExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);

        return tagBatchDetailMapper.selectByExampleWithBLOBs(example);
    }

    public void saveBelongTag(TagBatch batch,CopyOnWriteArrayList<TagBatchDetail> concurrenList){
        concurrenList.forEach(v -> {
            v.setId(null);
            v.setBatchNo(batch.getBatchNo());
            tagBatchDetailMapper.insertSelective(v);
        });
    }

    public void batchUpdateTag(CopyOnWriteArrayList<TagBatchDetail> concurrenList) {
        concurrenList.forEach(v -> {
            TagBatchDetail tagBatchDetail = new TagBatchDetail();
            tagBatchDetail.setId(v.getId());
            tagBatchDetail.setStatus(v.getStatus());
            tagBatchDetail.setMessage(v.getMessage());
            tagBatchDetailMapper.updateByPrimaryKeySelective(tagBatchDetail);
        });
    }

    public List<TagBatch> selectTagBatchByBatchNo(String batchNo) {
        TagBatchExample example = new TagBatchExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        return tagBatchMapper.selectByExample(example);
    }

    public List<TagBatchDetail> selectWithLimit(String batchNo, int updateLimit, int currentPage) {
        TagBatchDetailExample example = new TagBatchDetailExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        PageHelper.startPage(currentPage, updateLimit, false);
        return tagBatchDetailMapper.selectByExampleWithBLOBs(example);
    }

    public void asyncThreadUpdate(String taskNo,TagBatch tagBatch) {
        String tagGroup = tagBatch.getTagGroup();
        int currentPage = 1;
        TagBatch belong = belongTag(tagBatch);
        while (true) {
            int batchUpdateLimit = Integer.parseInt(configs.getTagConfig().get("batchUpdateLimit").toString());
            List<TagBatchDetail> batchDetails = selectWithLimit(tagBatch.getBatchNo(), batchUpdateLimit, currentPage);
            if(CollectionUtils.isEmpty(batchDetails)){
                break;
            }
            CopyOnWriteArrayList<TagBatchDetail> concurrenList = new CopyOnWriteArrayList<>();
            CopyOnWriteArrayList<TagBatchDetail> belongList = new CopyOnWriteArrayList<>();
            CountDownLatch countDownLatch = new CountDownLatch(batchDetails.size());
            batchDetails.forEach(k -> {
                FetchTagBatchDetail fetchTagBatchDetail = new FetchTagBatchDetail(concurrenList, countDownLatch, k, tagGroup,belongList, tagBatch.getTagTypeDetail());
                taskExecutor.execute(fetchTagBatchDetail);
            });

            try {
                countDownLatch.await();
                batchUpdateTag(concurrenList);
                if(belong != null){
                    saveBelongTag(belong,belongList);
                }

            } catch (InterruptedException e) {
                log.warn("「资产标签管理工单」，审核后更新失败", e);
            }
            batchDetails.clear();
            belongList.clear();
            currentPage++;
        }
        updateTagBatchStatus(tagBatch);
        updateTagWorkOrderStatus(taskNo);
    }


    private TagBatch belongTag(TagBatch tagBatch) {
        String tagTypeDetail = tagBatch.getTagTypeDetail();
        // 当选择结算标，且勾选“是否同步至docking”时，才生成归属标
        // 是否结算标
        boolean isBuyBackSettle = TagTypeDetailEnum.BUYBACK_SETTLE.matches(tagTypeDetail);
        // 是否同步至docking
        boolean syncDocking = tagBatch.getSyncDocking() == null ? false : tagBatch.getSyncDocking();
        if (tagBatch.getTagGroup().equals(TagGroupEnum.OBTAIN.name()) && isBuyBackSettle && syncDocking) {
            TagBatch belong = new TagBatch();
            belong.setBatchNo(tagBatch.getBatchNo()+"_"+TagGroupEnum.BELONG.name());
            belong.setBatchTime(new Date());
            belong.setTagGroup(TagGroupEnum.BELONG.name());
            belong.setStatus(TagBatchStatusEnum.APRROVED.name());
            belong.setCreatedAt(new Date());
            belong.setUpdateBy(tagBatch.getUpdateBy());
            belong.setComment(tagBatch.getComment());
            belong.setAuditComment(tagBatch.getAuditComment());
            tagBatchMapper.insertSelective(belong);
            return belong;
        }
        return null;
    }

    private void updateTagWorkOrderStatus(String taskNo) {
        TTagWorkOrderExample tTagWorkOrderExample = new TTagWorkOrderExample();
        tTagWorkOrderExample.createCriteria().andWorkOrderNoEqualTo(taskNo);
        TTagWorkOrder tTagWorkOrder = new TTagWorkOrder();
        tTagWorkOrder.setStatus(WorkOrderStatusEnum.FINISHED.name());
        tTagWorkOrderMapper.updateByExampleSelective(tTagWorkOrder, tTagWorkOrderExample);
    }

    private void updateTagBatchStatus(TagBatch batch) {
        TagBatch tagBatch = new TagBatch();
        tagBatch.setId(batch.getId());
        tagBatch.setStatus(TagBatchStatusEnum.APRROVED.name());
        tagBatchMapper.updateByPrimaryKeySelective(tagBatch);
    }

    public TagDetailResp selectTagBatchDetailWithTagDetailReq(TagDetailReq tagDetailReq) {
        String workOrderNo = tagDetailReq.getWorkOrderNo();
        TTagWorkOrderExample tTagWorkOrderExample = new TTagWorkOrderExample();
        tTagWorkOrderExample.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<TTagWorkOrder> tTagWorkOrders = tTagWorkOrderMapper.selectByExampleWithBLOBs(tTagWorkOrderExample);
        if (CollectionUtils.isEmpty(tTagWorkOrders)) {
            throw new CjjClientException(12001, String.format("工单号%s不存在，请重新发单", workOrderNo));
        }
        TTagWorkOrder tTagWorkOrder = tTagWorkOrders.get(0);
        String batchNo = tTagWorkOrder.getBatchNo();
        TagBatchExample tagBatchExample = new TagBatchExample();
        tagBatchExample.createCriteria().andBatchNoEqualTo(batchNo);
        List<TagBatch> tagBatches = tagBatchMapper.selectByExample(tagBatchExample);
        if (CollectionUtils.isEmpty(tagBatches)) {
            throw new CjjClientException(12001, String.format("工单号%s找不到对应批次记录，请重新发单", workOrderNo));
        }
        String tagGroup = tagBatches.get(0).getTagGroup();
        tagDetailReq.setTagGroup(tagGroup);
        List<TagBatchDetail> batchDetails = tagBatchDetails(batchNo,tagDetailReq);
        PageInfo<TagBatchDetail> pageInfo = new PageInfo<>(batchDetails);

        TagDetailResp tagDetailResp = new TagDetailResp();
        List<TagPropertyBo> tagPropertyBos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(pageInfo.getList())) {
            pageInfo.getList().forEach(v -> {
                TagPropertyBo tagPropertyBo = new TagPropertyBo();
                tagPropertyBo.setAssetId(v.getAssetId());
                tagPropertyBo.setOrderNo(v.getStageOrderNo());
                TagContentData contentData = JSONObject.parseObject(v.getTagContent(), TagContentData.class);
                if (!Objects.isNull(contentData)) {
                    tagPropertyBo.setSoldTo(contentData.getSoldTo());
                    tagPropertyBo.setProjectName(contentData.getProjectName());
                    tagPropertyBo.setBuyBackAmount(contentData.getBuyBackAmount());
                    tagPropertyBo.setConsiderationRatio(contentData.getConsiderationRatio());
                    tagPropertyBo.setOwnedLabel(contentData.getOwnedLabel());
                }
                tagPropertyBo.setFailReason(v.getMessage());
                tagPropertyBo.setTagType(v.getTagType());
                tagPropertyBo.setTagDate(v.getTagDate());
                tagPropertyBo.setStagePlan(v.getStagePlan());
                tagPropertyBos.add(tagPropertyBo);
            });
        }
        tagDetailResp.setTagPropertyBos(tagPropertyBos);
        tagDetailResp.setTotalSize(pageInfo.getTotal());
        String message = tTagWorkOrder.getMessage();
        tagDetailResp.setAbsr(message);
        tagDetailResp.setBatchNo(batchNo);
        tagDetailResp.setRejectReason(tTagWorkOrder.getRejectReason());
        tagDetailResp.setTagGroup(tagGroup);
        Date effectiveTime = tagBatches.get(0).getEffectiveTime();
        if (effectiveTime != null) {
            tagDetailResp.setEffectiveTime(DateUtil.convert2Str(effectiveTime,"yyyy-MM-dd HH:mm:ss"));
        }
        tagDetailResp.setSyncDocking(tagBatches.get(0).getSyncDocking() ? 1 : 0);
        return tagDetailResp;
    }

    public TagDetailResp queryTagBatchDetailByBatchNo(String batchNo, String message, String status){
        TagBatchExample tagBatchExample = new TagBatchExample();
        tagBatchExample.createCriteria().andBatchNoEqualTo(batchNo);
        List<TagBatch> tagBatches = tagBatchMapper.selectByExample(tagBatchExample);

        String tagGroup = tagBatches.get(0).getTagGroup();
        List<TagBatchDetail> batchDetails = tagBatchDetails(batchNo, tagGroup, status);

        TagDetailResp tagDetailResp = new TagDetailResp();
        List<TagPropertyBo> tagPropertyBos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(batchDetails)) {
            batchDetails.forEach(v -> {
                TagPropertyBo tagPropertyBo = new TagPropertyBo();
                tagPropertyBo.setAssetId(v.getAssetId());
                tagPropertyBo.setOrderNo(v.getStageOrderNo());
                TagContentData contentData = JSONObject.parseObject(v.getTagContent(), TagContentData.class);
                if (!Objects.isNull(contentData)) {
                    tagPropertyBo.setSoldTo(contentData.getSoldTo());
                    tagPropertyBo.setProjectName(contentData.getProjectName());
                    tagPropertyBo.setBuyBackAmount(contentData.getBuyBackAmount());
                    tagPropertyBo.setConsiderationRatio(contentData.getConsiderationRatio());
                    tagPropertyBo.setOwnedLabel(contentData.getOwnedLabel());
                }
                tagPropertyBo.setFailReason(v.getMessage());
                tagPropertyBo.setTagType(v.getTagType());
                tagPropertyBo.setTagDate(v.getTagDate());
                tagPropertyBo.setStagePlan(v.getStagePlan());
                tagPropertyBos.add(tagPropertyBo);
            });
        }
        tagDetailResp.setTagPropertyBos(tagPropertyBos);
        tagDetailResp.setAbsr(message);
        tagDetailResp.setBatchNo(batchNo);
        tagDetailResp.setTagGroup(tagGroup);
        Date effectiveTime = tagBatches.get(0).getEffectiveTime();
        if (effectiveTime != null) {
            tagDetailResp.setEffectiveTime(DateUtil.convert2Str(effectiveTime,"yyyy-MM-dd HH:mm:ss"));
        }
        tagDetailResp.setSyncDocking(tagBatches.get(0).getSyncDocking() ? 1 : 0);
        TagBatch tagBatch = tagBatchMapper.selectByBatchNo(batchNo);
        tagDetailResp.setDetailToalCount(tagBatch.getDetailToalCount());
        tagDetailResp.setBatchTotalAmount(tagBatch.getBatchTotalAmount());
        return tagDetailResp;
    }

    public List<TagBatchDetail> tagBatchDetails(String batchNo, TagDetailReq tagDetailReq) {
        PageHelper.startPage(tagDetailReq.getCurrentPage(), tagDetailReq.getPageSize());
        TagBatchDetailExample example = new TagBatchDetailExample();
        TagBatchDetailExample.Criteria criteria = example.createCriteria();
        criteria.andBatchNoEqualTo(batchNo);
        if (StringUtils.isNotBlank(tagDetailReq.getTagType())) {
            criteria.andTagTypeEqualTo(tagDetailReq.getTagType());
        }
        if (StringUtils.isNotBlank(tagDetailReq.getDetailStatus())) {
            criteria.andStatusEqualTo(tagDetailReq.getDetailStatus());
        }
        TagGroupEnum groupEnum = TagGroupEnum.valueOf(tagDetailReq.getTagGroup());
        if (TagConstants.orderLevelTagGroup(groupEnum)) {
            example.setDistinct(true);
            return tagBatchDetailMapper.selectOrderLevelData4Audit(example);
        }
        return tagBatchDetailMapper.selectByExampleWithBLOBs(example);
    }

    public List<TagBatchDetail> tagBatchDetails(String batchNo, String tagGroup, String status) {
        TagBatchDetailExample example = new TagBatchDetailExample();
        TagBatchDetailExample.Criteria criteria = example.createCriteria();
        criteria.andBatchNoEqualTo(batchNo);
        criteria.andStatusEqualTo(status);

        TagGroupEnum groupEnum = TagGroupEnum.valueOf(tagGroup);
        if (TagConstants.orderLevelTagGroup(groupEnum)) {
            example.setDistinct(true);
            return tagBatchDetailMapper.selectOrderLevelData4Audit(example);
        }
        return tagBatchDetailMapper.selectByExampleWithBLOBs(example);
    }

    public List<TagBatchDetail> queryTagBatchDetailWithTagDetailReq(TagBatchRetryExternalData tagBatchRetryExternalData) {
        TagBatchDetailExample example = new TagBatchDetailExample();
        TagBatchDetailExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(tagBatchRetryExternalData.getBatchNo()))
            criteria.andBatchNoEqualTo(tagBatchRetryExternalData.getBatchNo());
        if (CollectionUtils.isNotEmpty(tagBatchRetryExternalData.getBatchSerials()))
            criteria.andBatchSerialIn(tagBatchRetryExternalData.getBatchSerials());
        criteria.andStatusEqualTo(TagBatchDetailStatusEnum.FAILED.name());
        return tagBatchDetailMapper.selectByExampleWithBLOBs(example);

    }

    /**
     * 获取打标批次信息
     * @param tagQueryResultReq 批次查询请求
     * @return tagBatch
     */
    public TagBatch getTagBatch(TagQueryResultReq tagQueryResultReq) {
        TagBatchExample tagBatchExample = new TagBatchExample();
        TagBatchExample.Criteria criteria = tagBatchExample.createCriteria();
        if (StringUtils.isNotBlank(tagQueryResultReq.getRequestSerial())) {
            criteria.andBatchNoEqualTo(tagQueryResultReq.getRequestSerial());
        }
        if (StringUtils.isNotBlank(tagQueryResultReq.getBizSerial())) {
            criteria.andWorkOrderNoEqualTo(tagQueryResultReq.getBizSerial());
        }
        if (tagQueryResultReq.getTagSourceEnum() != null) {
            criteria.andTagSourceEqualTo(tagQueryResultReq.getTagSourceEnum().name());
        }
        List<TagBatch> tagBatches = tagBatchMapper.selectByExampleWithBLOBs(tagBatchExample);
        Checker.checkAndThrowException(CollectionUtils.size(tagBatches) > 1, "打标明细数量有误，请重新查询");
        return CollectionUtils.isEmpty(tagBatches) ? null : tagBatches.get(0);
    }

    /**
     * 获取打标批次明细
     * @param tagQueryResultReq 打标查询请求体
     * @return 打标明细
     */
    public List<TagBatchDetail> getTagBatchDetail(TagQueryResultReq tagQueryResultReq) {
        TagBatchDetailExample example = new TagBatchDetailExample();
        TagBatchDetailExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(tagQueryResultReq.getRequestSerial())) {
            criteria.andBatchNoEqualTo(tagQueryResultReq.getRequestSerial());
        }
        if (CollectionUtils.isNotEmpty(tagQueryResultReq.getOrderNos())) {
            criteria.andStageOrderNoIn(tagQueryResultReq.getOrderNos());
        }
        List<TagBatchDetail> tagBatchDetails = tagBatchDetailMapper.selectByExampleWithBLOBs(example);
        Checker.checkAndThrowException(CollectionUtils.isEmpty(tagBatchDetails), "打标明细不存在");
        return tagBatchDetails;
    }

    private class FetchTagBatchDetail implements Runnable {
        private CopyOnWriteArrayList<TagBatchDetail> copyOnWriteArrayList;
        private TagBatchDetail tagBatchDetail;
        private CountDownLatch countDownLatch;
        private String tagGroup;
        private CopyOnWriteArrayList<TagBatchDetail> belongList;
        private String tagTypeDetail;

        public FetchTagBatchDetail(CopyOnWriteArrayList<TagBatchDetail> concurrenList,
                                   CountDownLatch countDownLatch, TagBatchDetail tagBatchDetail,
                                   String tagGroup,
                                   CopyOnWriteArrayList<TagBatchDetail> belongList, String tagTypeDetail) {
            this.copyOnWriteArrayList = concurrenList;
            this.tagBatchDetail = tagBatchDetail;
            this.countDownLatch = countDownLatch;
            this.tagGroup = tagGroup;
            this.belongList = belongList;
            this.tagTypeDetail = tagTypeDetail;
        }

        @Override
        public void run() {
            try {
                AbstractMarkTag markTag = tagGroupFactory.getTagGroupClass(tagGroup);
                TagDataBo tagDataBo = markTag.checkTagBatchDetail(tagBatchDetail, tagTypeDetail, true);
                if (TagGroupEnum.OBTAIN.name().equals(tagGroup) && tagDataBo.isValidateTrue()) {
                    belongList.addAll(convertBelongList(tagDataBo, tagBatchDetail.getTagContent()));
                }

                buildTagBatchDetails(tagDataBo.getTagDataRecord(), copyOnWriteArrayList, tagBatchDetail);
            } catch (Exception e) {
                log.warn("「资产标签管理工单」审核通过后，校验失败{}", JSONObject.toJSONString(tagBatchDetail),e);
            } finally {
                countDownLatch.countDown();
            }
        }
    }

    /**
     * 转化为归属标
     * @param tagDataBo
     * @return
     */
    private List<TagBatchDetail> convertBelongList(TagDataBo tagDataBo, String recordTagExtend){
        TagDataRecord tagDataRecord = buildBelongRecord(tagDataBo.getTagDataRecord(), "",
                                                        tagDataBo.getLendFundCode(), recordTagExtend);
        return convertService.convertToTagBatchDetail(tagDataRecord);
    }

    private void buildTagBatchDetails(TagDataRecord tagDataRecord, CopyOnWriteArrayList<TagBatchDetail> copyOnWriteArrayList, TagBatchDetail tagBatchDetail) {
        TagBatchDetail newRecord = null;
        if (!Objects.isNull(tagDataRecord)) {
            if (StringUtils.equals(Constants.TAG_APPLY_FAILURE, tagDataRecord.getHandleStatus())) {
                newRecord = new TagBatchDetail();
                newRecord.setId(tagBatchDetail.getId());
                newRecord.setStatus(TagBatchDetailStatusEnum.FAILED.name());
                newRecord.setMessage(tagDataRecord.getHandleDesc());
            }
        }
        if (!Objects.isNull(newRecord)) {
            copyOnWriteArrayList.add(newRecord);
        }
    }


    public TagDataRecord buildBelongRecord(TagDataRecord tagDataRecord, String batchNo, String lendFundCode, String recordTagExtend) {
        TagDataRecord belongTagDataRecord = BeanCopyUtil.depthCopy(tagDataRecord, TagDataRecord.class);
        belongTagDataRecord.setTagGroup(TagGroupEnum.BELONG.name());
        belongTagDataRecord.setBatchNo(batchNo);
        belongTagDataRecord.setTagType(TagTypeEnum.BELONG.name());
        TagContentData tagContentData = JSONObject.parseObject(belongTagDataRecord.getTagExtend(), TagContentData.class);
        //兼容loan没有洗数据的情况
        String finalLendFundCode = lendFundCode == null ? tagDataRecord.getAssetId() : lendFundCode;
        String compensator = queryCompensator(tagDataRecord.getBank(), tagDataRecord.getAssetId(), finalLendFundCode);
        tagContentData.setOwnedLabel(compensator);
        //detail记录回购金额和record记录中的保持一致
        TagContentData recordExtendData = JSON.parseObject(recordTagExtend, TagContentData.class);
        tagContentData.setBuyBackAmount(recordExtendData.getBuyBackAmount());
        belongTagDataRecord.setTagExtend(JSON.toJSONString(tagContentData));

        return belongTagDataRecord;
    }

    private String queryCompensator(String bank, String assetId, String lendFundCode) {
        CalfeeConfig calfeeConfig = tradeFundProvider.getCalfeeConfig(bank, assetId, lendFundCode);
        log.info("bank = {}, assetId = {}, lendFundCode= {}, calfeeConfig = {}",
                bank, assetId, lendFundCode, JSON.toJSONString(calfeeConfig));
        return calfeeConfig == null ? null : calfeeConfig.getCompensator();
    }

    public TagBatch getTagBatchInfo(String batchNo) {
        return tagBatchMapper.selectByBatchNo(batchNo);
    }

    /**
     *
     * @param currentTagBatchDetails
     * @param batchSerial
     */
    public void updateTagBatchDetail(List<TagBatchDetail> currentTagBatchDetails, String batchSerial) {
        List<Long> ids = currentTagBatchDetails.stream().map(TagBatchDetail::getId).collect(Collectors.toList());
        TagBatchDetailExample tagBatchDetailExample = new TagBatchDetailExample();
        tagBatchDetailExample.createCriteria().andIdIn(ids);
        TagBatchDetail tagBatchDetail = new TagBatchDetail();
        tagBatchDetail.setBatchSerial(batchSerial);
        int count = tagBatchDetailMapper.updateByExampleSelective(tagBatchDetail, tagBatchDetailExample);
        currentTagBatchDetails.forEach(e -> e.setBatchSerial(batchSerial));
        log.info("updateTagBatchDetail，count = {},success = {},  batchSerial= {}", ids.size(), count, batchSerial);

    }
}
