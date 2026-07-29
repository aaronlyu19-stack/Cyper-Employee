package cn.caijiajia.accountingoperation.service.impl.tagbatch;

import cn.caijiajia.accountingoperation.bo.JobCommonBo;
import cn.caijiajia.accountingoperation.bo.tag.*;
import cn.caijiajia.accountingoperation.common.bo.TemplateFileBo;
import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.TagBatchStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.*;
import cn.caijiajia.accountingoperation.common.constants.tag.TagConstants;
import cn.caijiajia.accountingoperation.common.msg.TagQueryResultMsg;
import cn.caijiajia.accountingoperation.common.req.TagApplyByPageReq;
import cn.caijiajia.accountingoperation.common.req.TagApplyConfirmReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagOrderReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagQueryResultReq;
import cn.caijiajia.accountingoperation.common.resp.recreate.RecreateQueryAssetIdResp;
import cn.caijiajia.accountingoperation.common.resp.tag.TagQueryResultResponse;
import cn.caijiajia.accountingoperation.common.req.tag.TagWorkOrderStartReq;
import cn.caijiajia.accountingoperation.common.resp.*;
import cn.caijiajia.accountingoperation.common.resp.tag.TagApplyResult;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.tag.TagTypeDetailEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.TagBatchDetailMapper;
import cn.caijiajia.accountingoperation.mapper.TagBatchMapper;
import cn.caijiajia.accountingoperation.mapper.TagDataRecordMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.proxy.TagWorkOrderProxy;
import cn.caijiajia.accountingoperation.service.CacheService;
import cn.caijiajia.accountingoperation.service.TagWorkOrderService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.tag.AbstractMarkTag;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.tag.TagGroupFactory;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.accountsettlement.common.util.JsonUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfigV2;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.standingbook.common.req.assetlabel.QueryAssetLabelListReq;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.caijiajia.standingbook.feignclient.AssetLabelFeignClient;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.hutool.core.util.EnumUtil;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import io.github.burukeyou.dataframe.iframe.JDFrame;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/13 16:05
 */
@Service
@Slf4j
public class MarkTagService {

    @Autowired
    private TagProcessService tagProcessService;

    @Autowired
    private TaskExecutor taskExecutor;

    @Resource(name = "commonExecutor")
    private TaskExecutor commonExecutor;

    @Autowired
    private TagDataRecordMapper tagDataRecordMapper;

    @Autowired
    private AssetLabelFeignClient assetLabelFeignClient;

    @Autowired
    private TagBatchDetailMapper tagBatchDetailMapper;

    @Autowired
    private TagBatchMapper tagBatchMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private TagWorkOrderService tagWorkOrderService;

    @Autowired
    private ConvertService convertService;

    @Value("${aws.s3.bucketName.loan}")
    private String bucketName;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private TagGroupFactory tagGroupFactory;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;


    @Autowired
    private TagWorkOrderProxy tagWorkOrderProxy;

    @Autowired
    private AccountingOperationProducer accountingOperationProducer;

    public UploadAndSaveFileResp uploadAndSaveFile(MultipartFile multipartFile, String tagGroup, String tagTypeDetail) {
        if (multipartFile.isEmpty()) {
            return null;
        }
        String rad = new Random().nextInt(1000) + "";
        String batchNo = DateUtil.conver2Str(new Date()) + rad + "_" + tagGroup;
        String originalFilename = multipartFile.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf('.'));
        FileInputStream in = null;
        Sheet sheet = null;
        try {
            final File excelFile = File.createTempFile(getUuid(), suffix);
            FileUtils.copyInputStreamToFile(multipartFile.getInputStream(), excelFile);
            in = new FileInputStream(excelFile);
            Workbook wb = WorkbookFactory.create(in);
            sheet = wb.getSheetAt(0);
            deleteFile(excelFile);
        } catch (IOException e) {
            throw new CjjClientException(ChargeUpConstants.EXCEL_PARSE_ERROR_CODE, ChargeUpConstants.EXCEL_PARSE_ERROR_CODE_MESSAGE, e);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    log.error("IO closed Exception", e);
                }
            }
        }
        int totalRowNum = (sheet == null ? 0 : sheet.getPhysicalNumberOfRows());
        if (totalRowNum == 0) {
            throw new CjjClientException(ChargeUpConstants.CHARGE_UP_NOT_DATA_UPLOAD_CODE, ChargeUpConstants.CHARGE_UP_NOT_DATA_UPLOAD_MESSAGE);
        }
        if (totalRowNum > (int) configs.getTagBatchConfig().get(Constants.TAG_UPLOAD_SIZE)) {
            throw new CjjClientException(ChargeUpConstants.EXCEL_SIZE_GRATER_NEEDED_CODE, ChargeUpConstants.EXCEL_SIZE_GRATER_NEEDED_MESSAGE);
        }

        //设置回购标签类型
        cacheService.set(tagProcessService.getTagBuyBackKey(batchNo), tagTypeDetail);
        taskExecutor.execute(new AsynUploadAndValidateData(sheet, tagGroup, batchNo, tagTypeDetail));
        return UploadAndSaveFileResp.builder().bizSerial(batchNo).build();
    }

    public TagApplyConfirmResp confirmChargeUp(TagApplyConfirmReq tagApplyConfirmReq) {
        // 校验回购标签明细类型
        checkTagTypeDetail(tagApplyConfirmReq);

        //批次上传是否完结，excel上传接口存到缓存
        String process = cacheService.get(tagProcessService.getTagOverKey(tagApplyConfirmReq.getBatchNo()));
        if(configs.getTagSubmitResultConfig().isCachelog()) {
            log.info("batchNo:{},查询批次是否完结标示:{}", tagApplyConfirmReq.getBatchNo(), process);
        }
        if(StringUtils.isEmpty(process)) {
            throw new CjjClientException(ErrorResponseConstants.TAG_BATCH_UNDONE_CODE, ErrorResponseConstants.TAG_BATCH_UNDONE_MSG);
        }

        //对某些指定异常做SUCCESS通过处理
        if(tagApplyConfirmReq.getMarkTag() == 1) {
            List<TagDataRecord> tagDataRecords = tagDataRecordMapper.selectByExample(buildExample(tagApplyConfirmReq.getBatchNo(), true));
            String desc = configs.getTagSubmitResultConfig().getConfirmTagDesc();
            List<TagDataRecord> updateDataRecords = tagDataRecords.stream().filter(f->f.getHandleDesc().equals(desc)).map(source->{
                source.setHandleStatus(Constants.TAG_APPLY_SUCCESS);
                source.setHandleDesc(null);
                return source;
            }).collect(Collectors.toList());
            tagDataRecordMapper.batchUpdateTagRecord(updateDataRecords);
        }

        //数据抽取到 tag_batch/tag_batch_detail 表
        Long lastId = 0L;
        int limit = (int) configs.getTagBatchConfig().get(Constants.TAG_QUERY_BATCH_SIZE);
        List<TagDataRecord> tagDataRecords = batchRecordInfo(tagApplyConfirmReq.getBatchNo(), lastId, limit);
        if (CollectionUtils.isEmpty(tagDataRecords)) {
            throw new CjjClientException(ErrorResponseConstants.Tag_INFO_NOT_EXIST_CODE, ErrorResponseConstants.Tag_INFO_NOT_EXIST_MSG);
        }

        Integer batchNum = tagBatchMapper.countByExample(buildTagBatch(tagApplyConfirmReq.getBatchNo()));
        if(batchNum > 0){
            throw new CjjClientException(ErrorResponseConstants.TAG_BATCH_EXIST_CODE, ErrorResponseConstants.TAG_BATCH_EXIST_MSG);
        }
        //异步保存
        saveRecord(tagDataRecords, tagApplyConfirmReq, lastId, limit);

        tagWorkOrderService.startWorkOrder(buildTagWorkOrderStartReq(tagApplyConfirmReq));
        return TagApplyConfirmResp.builder().returnCode(ErrorResponseConstants.TAG_INFO_SUCCESS_CODE).returnMsg(ErrorResponseConstants.TAG_INFO_SUCCESS_MSG).build();
    }

    private TagWorkOrderStartReq buildTagWorkOrderStartReq(TagApplyConfirmReq tagApplyConfirmReq){
        TagWorkOrderStartReq tagWorkOrderStartReq = new TagWorkOrderStartReq();
        tagWorkOrderStartReq.setBatchNo(tagApplyConfirmReq.getBatchNo());
        tagWorkOrderStartReq.setAbsr(tagApplyConfirmReq.getApplyComment());
        return tagWorkOrderStartReq;
    }

    public void saveRecord(List<TagDataRecord> tagDataRecords, TagApplyConfirmReq tagApplyConfirmReq, Long lastId, int limit) {
        TagDataRecord tagDataRecordForBatch = tagDataRecords.get(0);
        int toalCount = 0;
        Long totalAmount = 0L;
        while (CollectionUtils.isNotEmpty(tagDataRecords)) {
            toalCount += tagDataRecords.size();
            lastId = tagDataRecords.get(tagDataRecords.size() - 1).getId();
            totalAmount += saveAndGetTotalAmount(tagDataRecords);
            tagDataRecords = batchRecordInfo(tagApplyConfirmReq.getBatchNo(), lastId, limit);
        }
        saveTagBatch(tagDataRecordForBatch, tagApplyConfirmReq,toalCount,totalAmount);
    }

    /**
     * 获取分期总金额
     * @param tagDataRecords
     * @return
     */
    private Long saveAndGetTotalAmount(List<TagDataRecord> tagDataRecords) {
        Long totalAmount = 0L;
        for (FutureTask<Long> futureTask: getPartionList(tagDataRecords)) {
            try {
                totalAmount += futureTask.get();
            } catch (InterruptedException e) {
                log.error("线程 InterruptedException ",e);
                Thread.currentThread().interrupt();
            } catch (ExecutionException e) {
                log.error("线程 ExecutionException", e);
            }
        }
        return totalAmount;
    }

    /**
     * list分为每50个一包放入线程池
     * @param tagDataRecords
     * @return
     */
    private List<FutureTask<Long>> getPartionList(List<TagDataRecord> tagDataRecords) {
        List<FutureTask<Long>> futureTaskList = Lists.newArrayList();
        List<List<TagDataRecord>> partitionList = Lists.partition(tagDataRecords, 50);

        for (List<TagDataRecord> recordList : partitionList) {
            FutureTask<Long> futureTask = new FutureTask<>(()-> saveDetailRecord(recordList));
            futureTaskList.add(futureTask);
            taskExecutor.execute(futureTask);
        }
        return futureTaskList;
    }

    public Long saveDetailRecord(List<TagDataRecord> records) {
        List<TagBatchDetail> tagBatchDetails = Lists.newArrayList();
        Long amount = getAmountAndTagBatchDetails(records, tagBatchDetails);
        tagBatchDetailMapper.insertList(tagBatchDetails);
        return amount;
    }

    /**
     * 将TagDataRecord转换成TagBatchDetail 并获取统计总金额
     * @param records
     * @param tagBatchDetails
     * @return
     */
    private Long getAmountAndTagBatchDetails(List<TagDataRecord> records, List<TagBatchDetail> tagBatchDetails) {
        Set<String> tagTypeEnums = Sets.newHashSet(TagTypeEnum.BUYBACK.name(), TagTypeEnum.TRANSFER.name());
        Long amount = 0L;
        for(TagDataRecord record: records){
            if(convertService.generateAllPlan(record)){
                StageOrdersResp stageOrdersResp = loanFeignClientProxy.getOrdersInfo(null, null, Arrays.asList(record.getOrderNo()), null, true, false);
                List<OrdersInfo.PlanInfo> planInfoList = stageOrdersResp.getOrdersInfoList().get(0).getPlanInfoList();
                for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                    //诉讼完成标需要订单结清才允许打
                    if(!TagTypeEnum.LITIGATION_FINISH.name().equals(record.getTagType()) && !TagTypeEnum.FPN_END.name().equals(record.getTagType())) {
                        //过滤结清分期
                        if(StageOrderStatusEnum.PAY_OFF.name().equals(planInfo.getLendStatus())){
                            continue;
                        }
                    }
                    TagBatchDetail tagBatchDetail = convertService.convertDetail(record);
                    tagBatchDetail.setStagePlanNo(planInfo.getStagePlanNo());
                    tagBatchDetail.setStagePlan(planInfo.getStageNo());
                    amount += Optional.ofNullable(planInfo.getLeftAmount()).orElse(0);
                    tagBatchDetails.add(tagBatchDetail);
                }
            }else{
                tagBatchDetails.add(convertService.convertDetail(record));
                //除了回购和受让根据上传的金额汇总，别的都取待还总金额
                amount = getAmount(tagTypeEnums, amount, record);
            }
        }
        return amount;

    }



    private Long getAmount(Set<String> tagTypeEnums, Long amount, TagDataRecord record) {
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
                    if (Objects.nonNull(record.getStagePlan()) && record.getStagePlan().equals(planInfo.getStageNo())) {
                        amount += Optional.ofNullable(planInfo.getLeftAmount()).orElse(0);
                        break;
                    }
                }
            }
        }
        return amount;
    }

    /**
     * 下载模板
     *
     * @return DownloadTemplateResp
     */
    public void downloadTemplate(HttpServletResponse response, String tagGroup) {
        Map<String, TemplateFileBo> templateFileBos = configs.getTagTemplateConfig();
        if (MapUtils.isNotEmpty(templateFileBos)) {
            TemplateFileBo templateFileBo = templateFileBos.get(tagGroup);
            workOrderCommonService.dealDownFile(response, templateFileBo, tagGroup);
        }
    }

    public void saveTagBatch(TagDataRecord tagDataRecord, TagApplyConfirmReq tagApplyConfirmReq,int toalCount,Long totalAmount) {
        String tagGroup = tagDataRecord.getTagGroup();
        TagBatch tagBatch = new TagBatch();
        tagBatch.setBatchNo(tagDataRecord.getBatchNo());
        tagBatch.setBatchTime(new Date());
        tagBatch.setTagGroup(tagGroup);
        tagBatch.setStatus(TagBatchStatusEnum.INIT.name());
        tagBatch.setComment(tagApplyConfirmReq.getApplyComment());
        if (StringUtils.isNotBlank(tagApplyConfirmReq.getEffectiveTime())) {
            tagBatch.setEffectiveTime(DateUtil.convert2Date(tagApplyConfirmReq.getEffectiveTime(),"yyyy-MM-dd HH:mm:ss"));
        }
        tagBatch.setDetailToalCount(toalCount);
        tagBatch.setBatchTotalAmount(totalAmount);
        tagBatch.setSyncDocking(tagApplyConfirmReq.getSyncDocking() == 0 ? false : true);
        tagBatch.setTagTypeDetail(tagApplyConfirmReq.getTagTypeDetail());
        TagBatchExtendBo extendBo = new TagBatchExtendBo();
        extendBo.setBankBatchNo(tagApplyConfirmReq.getBankBatchNo());
        extendBo.setBankBuybackAmount(tagApplyConfirmReq.getBankBuybackAmount());
        tagBatch.setExtend(JsonUtil.toJSONString(extendBo));
        tagBatchMapper.insertSelective(tagBatch);
    }

    public TagApplyByPageResp queryTagUploadRecord(TagApplyByPageReq tagApplyByPageReq) {
        TagApplyByPageResp tagApplyByPageResp = new TagApplyByPageResp();
        String batchNo = tagApplyByPageReq.getBatchNo();
        String tagTypeDetail = cacheService.get(tagProcessService.getTagBuyBackKey(batchNo));
        if(configs.getTagSubmitResultConfig().isCachelog()) {
            log.info("[查询]batchNo:{}获取回购标签类型:{}", batchNo, tagTypeDetail);
        }
        tagApplyByPageResp.setTagTypeDetail(tagTypeDetail);
        //统计成功失败的订单/分期数
        tagApplyByPageResp.setSuccOrderSize(0);
        tagApplyByPageResp.setSuccPlanSize(0);
        tagApplyByPageResp.setFailOrderSize(0);
        tagApplyByPageResp.setFailPlanSize(0);
        List<TagDataRecordCount> recordCounts = tagDataRecordMapper.selectResultCountByBatchNo(batchNo);
        recordCounts.forEach(record->{
            if(record.getHandleStatus().equals(Constants.TAG_APPLY_SUCCESS)) {
                tagApplyByPageResp.setSuccOrderSize(record.getOrderCount());
                tagApplyByPageResp.setSuccPlanSize(record.getStageCount());
            } else if(record.getHandleStatus().equals(Constants.TAG_APPLY_FAILURE)) {
                tagApplyByPageResp.setFailOrderSize(record.getOrderCount());
                tagApplyByPageResp.setFailPlanSize(record.getStageCount());
            }
        });

        //展示归属资方金额 |缓存获取，上传操作落缓存
        tagApplyByPageResp.setShowBank(1);
        String bankAmount = cacheService.get(tagProcessService.getTagBankKey(batchNo));
        if(configs.getTagSubmitResultConfig().isCachelog()) {
            log.info("[查询]batchNo:{},获取按归属方统计金额缓存数据:{}", tagApplyByPageReq.getBatchNo(), bankAmount);
        }
        if(StringUtils.isNotEmpty(bankAmount) && !Constants.TAG_EXTEND_NEMPTY.equals(bankAmount)) {
            List<TagApplyResult> results = new ArrayList<>();
            Gson gson = new Gson();
            Map<String, String> bankAmountMap = gson.fromJson(bankAmount, Map.class);
            for(Map.Entry<String, String> entry : bankAmountMap.entrySet()) {
                TagApplyResult result = JSON.parseObject(entry.getValue(), TagApplyResult.class);
                result.setBank(entry.getKey());
                results.add(result);
            }
            tagApplyByPageResp.setShowBank(0);
            tagApplyByPageResp.setApplyResults(results);
        }

        //获取总条数
        Integer totalSize = tagDataRecordMapper.countByExample(buildExample(batchNo, false));
        tagApplyByPageResp.setTotalSize(totalSize);

        //失败记录
        //复打标判断标示，查询失败条数解析
        tagApplyByPageResp.setConfirmFlag(1);
        List<TagDataRecord> tagDataRecords = tagDataRecordMapper.selectByExample(buildExample(batchNo, tagApplyByPageReq.isOnlyShowErrorFlag()));
        List<TagApplyRecordResp> tagApplyRecordRespList = null;
        if (CollectionUtils.isNotEmpty(tagDataRecords)) {
            //分页展示
            int fromIndex = (tagApplyByPageReq.getCurrentPage()-1)*tagApplyByPageReq.getPageSize();
            int toIndex = fromIndex + tagApplyByPageReq.getPageSize() > tagDataRecords.size() ? tagDataRecords.size():fromIndex + tagApplyByPageReq.getPageSize();
            if(fromIndex < toIndex) {
                tagApplyRecordRespList = BeanCopyUtil.listDepthCopy(tagDataRecords.subList(fromIndex,toIndex), TagApplyRecordResp.class);
                String tagGroup = tagApplyRecordRespList.get(0).getTagGroup();
                tagApplyByPageResp.setTypeGroup(tagGroup);
                if(TagGroupEnum.BELONG.name().equals(tagGroup)){
                    tagApplyByPageResp.setTypeGroup(TagGroupEnum.OBTAIN.name());
                }
            }

            List<TagDataRecord> confirmList = tagDataRecords.stream().filter(f->StringUtils.isNotEmpty(f.getHandleDesc())
                    && f.getHandleDesc().equals(configs.getTagSubmitResultConfig().getConfirmTagDesc()))
                    .collect(Collectors.toList());
            if(confirmList.size() > 0) {
                tagApplyByPageResp.setConfirmFlag(0);
            }
        }
        tagApplyByPageResp.setTagApplyRecordRespList(tagApplyRecordRespList);
        return tagApplyByPageResp;
    }

    public TagInfoEnumResp queryAssetBankList() {
        TagInfoEnumResp tagInfoEnumResp = new TagInfoEnumResp();
        tagInfoEnumResp.setAssetList(buildBankBaseInfo());
        tagInfoEnumResp.setObtainTagList(buildTagBaseInfo(TagGroupEnum.OBTAIN));
        tagInfoEnumResp.setBelongTagList(buildBelongBaseInfo());
        tagInfoEnumResp.setProcessTagList(buildTagBaseInfo(TagGroupEnum.PROCESS));
        tagInfoEnumResp.setOutTableTagList(buildTagBaseInfo(TagGroupEnum.OUT_TABLE));
        tagInfoEnumResp.setHandleTagList(buildTagBaseInfo(TagGroupEnum.HANDLE));
        tagInfoEnumResp.setTagGroupList(buildTagGroupInfo());
        return tagInfoEnumResp;
    }

    private TagBatchExample buildTagBatch(String batchNo){
        TagBatchExample example = new TagBatchExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        return example;
    }

    private List<TagInfoEnumResp.TagBase> buildTagGroupInfo() {
        List<TagInfoEnumResp.TagBase> list = new ArrayList<>();
        Arrays.asList(TagGroupEnum.values()).forEach(item -> {
            TagInfoEnumResp.TagBase tagBase = buildBasetagInfo(item.getDesc(), item.name());
            list.add(tagBase);
        });
        return list;
    }

    private TagInfoEnumResp.TagBase buildBasetagInfo(String desc, String name) {
        TagInfoEnumResp.TagBase tagBase = new TagInfoEnumResp.TagBase();
        tagBase.setName(desc);
        tagBase.setCode(name);
        return tagBase;
    }

    private List<TagInfoEnumResp.TagBase> buildTagBaseInfo(TagGroupEnum tagGroupEnum){
        List<TagInfoEnumResp.TagBase> list = new ArrayList<>();
        tagGroupEnum.getTagTypes().forEach(item -> {
            TagInfoEnumResp.TagBase tagBase = new TagInfoEnumResp.TagBase();
            tagBase.setName(item.getDesc());
            tagBase.setCode(item.name());
            list.add(tagBase);
        });
        return list;
    }

    private List<TagInfoEnumResp.TagBase> buildBankBaseInfo(){
        return workOrderCommonService.queryAssetIdList().getAssetList().stream().map(this::convertToTagBase).collect(Collectors.toList());

    }

    private TagInfoEnumResp.TagBase convertToTagBase(String assetId) {
        TagInfoEnumResp.TagBase tagBase = new TagInfoEnumResp.TagBase();
        tagBase.setName(assetId);
        tagBase.setCode(assetId);
        return tagBase;
    }

    private List<TagInfoEnumResp.TagBase> buildBelongBaseInfo(){
        List<TagInfoEnumResp.TagBase> list = new ArrayList<>();
        Arrays.asList(BelongTagEnum.values()).forEach(item -> {
            TagInfoEnumResp.TagBase tagBase = new TagInfoEnumResp.TagBase();
            tagBase.setName(item.getDescription());
            tagBase.setCode(item.name());
            list.add(tagBase);
        });
        list.addAll(buildBankBaseInfo());
        return list;
    }


    public TagInfoQueryResp queryTagInfoList(QueryAssetLabelListReq queryAssetLabelListReq){
        PagingResult<AssetLabelDTO> assetLabelDTOPagingResult = assetLabelFeignClient.queryAssetLabelList(queryAssetLabelListReq);

         Long totalBackTag = 0L;
         Long totalAmount = 0L;
        if(assetLabelDTOPagingResult != null && CollectionUtils.isNotEmpty(assetLabelDTOPagingResult.getRecords())){
            List<AssetLabelDTO> list = assetLabelDTOPagingResult.getRecords();
            for (AssetLabelDTO assetLabelDTO : list) {
                if (assetLabelDTO.getLabelAttribute() != null && assetLabelDTO.getLabelAttribute().getBuyBackAmount() != null) {
                    totalBackTag += assetLabelDTO.getLabelAttribute().getBuyBackAmount();
                }
                if (assetLabelDTO.getAmount() != null) {
                    totalAmount += assetLabelDTO.getAmount();
                }
            }
         }
        return TagInfoQueryResp.builder().assetLabelList(assetLabelDTOPagingResult)
                .totalBackTag(totalBackTag).totalAmount(totalAmount).build();
    }

    public List<TagDataRecord> batchRecordInfo(String batchNo, Long lastId, int limit){
        TagDataRecordExample example = new TagDataRecordExample();
        TagDataRecordExample.Criteria criteria = example.createCriteria();
        criteria.andBatchNoEqualTo(batchNo);
        criteria.andIdGreaterThan(lastId);
        criteria.andHandleStatusEqualTo(Constants.TAG_APPLY_SUCCESS);
        example.setOrderByClause("id asc limit " + limit);
        List<TagDataRecord> list = tagDataRecordMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }
        return list;

    }

    private int batchRecordErrorCount(String batchNo, boolean queryError){
        return tagDataRecordMapper.countByExample(buildExample(batchNo, queryError));
    }

    private TagDataRecordExample buildExample(String batchNo, boolean isOnlyShowErrorFlag){
        TagDataRecordExample example = new TagDataRecordExample();
        TagDataRecordExample.Criteria criteria = example.createCriteria();
        criteria.andBatchNoEqualTo(batchNo);
        if(isOnlyShowErrorFlag){
            criteria.andHandleStatusEqualTo(Constants.TAG_APPLY_FAILURE);
        }
        example.setOrderByClause(" `stage_plan` ");
        return example;
    }

    public String getUuid() {
        String uuid = UUID.randomUUID().toString();
        //去掉“-”符号
        return uuid.replaceAll("-", "");
    }

    private void deleteFile(File... files) throws IOException {
        for (File file : files) {
            Files.deleteIfExists(file.toPath());
        }
    }

    /**
     * 失败记录重新校验功能
     * @param batchNo
     */
    public void reValidateExcelTag(String batchNo) {
        TagDataRecordExample example = new TagDataRecordExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andHandleStatusEqualTo(Constants.TAG_APPLY_FAILURE);
        example.setOrderByClause("updated_at DESC limit " + configs.getTagSubmitResultConfig().getReValidateCount());
        List<TagDataRecord> failList = tagDataRecordMapper.selectByExample(example);
        String tagTypeDetail = cacheService.get(tagProcessService.getTagBuyBackKey(batchNo));
        if(configs.getTagSubmitResultConfig().isCachelog()) {
            log.info("[重校验]batchNo:{}获取回购标签类型:{}", batchNo, tagTypeDetail);
        }
        taskExecutor.execute(new ReValidateExcelTag(batchNo, tagTypeDetail, failList, tagGroupFactory, tagDataRecordMapper, distributedLock, tagProcessService));
    }


    /**
     * 资产标签打标
     * @param tagOrderReq 打标请求
     * @return 返回体
     */
    public BaseResponse tagOrder(TagOrderReq tagOrderReq) {
        // 参数校验
        checkTagOrderReq(tagOrderReq);
        // 转换业务对象
        BatchTagBo batchTagBo = convertToBatchTagBo(tagOrderReq);
        // 保存请求记录
        saveTagDataRecord(batchTagBo);
        // 批量打标处理
        return batchTagRequest(batchTagBo);
    }

    /**
     * 批量打标处理
     * @param batchTagBo batchTagBo
     * @return 结果
     */
    private BaseResponse batchTagRequest(BatchTagBo batchTagBo) {
        if (InterfaceTypeEnum.ASYNC == batchTagBo.getInterfaceTypeEnum()) {
            log.info("异步执行打标，批次号:{}", batchTagBo.getBatchNo());
            return BaseResponse.ok();
        } else {
            log.info("同步执行打标，批次号:{}", batchTagBo.getBatchNo());
            return handleTagOrder(batchTagBo);
        }
    }

    /**
     * 保存请求记录
     * @param batchTagBo batchTagBo
     */
    private void saveTagDataRecord(BatchTagBo batchTagBo) {
        log.info("保存打标数据，批次号:{}", batchTagBo.getBatchNo());
        List<TagDataRecord> tagDataRecords = batchTagBo.getOrderNos().stream().map(order -> buildTagDataRecord(order, batchTagBo)).collect(Collectors.toList());
        tagDataRecordMapper.batchInsertTagRecord(tagDataRecords);
        log.info("保存打标数据成功，批次号:{}", batchTagBo.getBatchNo());
    }

    /**
     * 转换业务对象
     * @param order order
     * @param batchTagBo batchTagBo
     * @return tagDataRecord
     */
    private TagDataRecord buildTagDataRecord(String order, BatchTagBo batchTagBo) {
        TagDataRecord tagDataRecord = new TagDataRecord();
        if (batchTagBo.getTagSourceEnum() != null) {
            tagDataRecord.setCreatedBy(batchTagBo.getTagSourceEnum().name());
        }
        tagDataRecord.setOrderNo(order);
        tagDataRecord.setTagGroup(batchTagBo.getTagGroupEnum().name());
        tagDataRecord.setTagType(batchTagBo.getTagType().name());
        String dealDate = DateUtil.convert2Str(batchTagBo.getTagDate(), DateUtil.DATE_FORMAT_WITH_HYPHEN);
        tagDataRecord.setTagDate(dealDate);
        tagDataRecord.setBatchNo(batchTagBo.getBatchNo());
        TagContentData tagContentData = new TagContentData();
        tagContentData.setLitigationCompany(batchTagBo.getLitigationCompany());
        tagContentData.setBizSerial(batchTagBo.getBizSerial());
        tagContentData.setTagSourceEnum(batchTagBo.getTagSourceEnum());
        tagContentData.setSoldTo(batchTagBo.getSoldTo());
        tagDataRecord.setTagExtend(JSON.toJSONString(tagContentData));
        tagDataRecord.setHandleStatus(TagApplyStatusEnum.INIT.name());
        tagDataRecord.setHandleDesc(TagApplyStatusEnum.INIT.getDesc());
        tagDataRecord.setRequestType(batchTagBo.getInterfaceTypeEnum().getTagRequestTypeEnum().getValue());
        return tagDataRecord;
    }

    /**
     * 批量打标处理
     *
     * @param batchTagBo 打标业务对象
     * @return 结果
     */
    private BaseResponse handleTagOrder(BatchTagBo batchTagBo) {
        String batchNo = batchTagBo.getBatchNo();
        // 校验数据
        List<TagDataRecord> tagDataRecords = checkTagOrder(batchTagBo);
        // 同步接口存在失败数据_直接报错
        checkAndThrowByInterfaceType(tagDataRecords, batchTagBo);
        List<String> orderList = tagDataRecords.stream().map(TagDataRecord::getOrderNo).distinct().collect(Collectors.toList());
        log.info("保存打标数据，批次号:{}, 打标订单：{}", batchNo, JSON.toJSONString(orderList));
        //数据抽取到 tag_batch/tag_batch_detail 表并更新tagDataRecords
        saveTagBatchAndDetail(batchTagBo, tagDataRecords);
        return BaseResponse.ok();
    }

    private List<TagDataRecord> checkTagOrder(BatchTagBo batchTagBo) {
        if (InterfaceTypeEnum.ASYNC == batchTagBo.getInterfaceTypeEnum()) {
            // 异步接口直接for循环执行
            return synCheckTagOrder(batchTagBo);
        } else {
            // 同步接口用线程池执行
            return asynCheckTagOrder(batchTagBo);
        }
    }

    private List<TagDataRecord> synCheckTagOrder(BatchTagBo batchTagBo) {
        TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(null, batchTagBo.getOrderNos(), RangeType.L);
        Map<String, LoanInfoNewItemFeignV2> orderInfoMap = byUidBillsV2.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
        return batchTagBo.getOrderNos().stream().map(orderNo -> syncTagOrder(batchTagBo, orderNo, orderInfoMap)).flatMap(Collection::stream).collect(Collectors.toList());

    }

    private void checkAndThrowByInterfaceType(List<TagDataRecord> tagDataRecords, BatchTagBo batchTagBo) {
        List<TagDataRecord> failList = tagDataRecords.stream().filter(tagDataRecord -> tagDataRecord.getHandleStatus().equals(Constants.TAG_APPLY_FAILURE)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(failList)) {
            log.warn("bizSerial[{}], batchNo[{}], 打标失败，,batchTagBo[{}], failList[{}]" , batchTagBo.getBizSerial(),  batchTagBo.getBatchNo(),  JSON.toJSONString(batchTagBo), JSON.toJSONString(failList));
            if (InterfaceTypeEnum.SYNC == batchTagBo.getInterfaceTypeEnum()) {
                // 同步接口只要有一个错误全部更新失败并且报错
                batchUpdateTagRecordByBatchNo(TagApplyStatusEnum.FAILURE,  batchTagBo.getBatchNo(), TagApplyStatusEnum.FAILURE.getDesc());
                Checker.throwClientException(Constants.TAG_REQUEST_SUBMIT_FAIL);
            }
        }
    }

    private List<TagDataRecord> asynCheckTagOrder(BatchTagBo batchTagBo) {
        TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(null, batchTagBo.getOrderNos(), RangeType.L);
        Map<String, LoanInfoNewItemFeignV2> orderInfoMap = byUidBillsV2.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
        List<TagDataRecord> tagDataRecords = new ArrayList<>();
        List<CompletableFuture<List<TagDataRecord>>> futures = new ArrayList<>();
        for (String orderNo : batchTagBo.getOrderNos()) {
            CompletableFuture<List<TagDataRecord>> future = CompletableFuture.supplyAsync(() -> syncTagOrder(batchTagBo, orderNo, orderInfoMap), commonExecutor);
            futures.add(future);
        }
        for (CompletableFuture<List<TagDataRecord>> future : futures) {
            tagDataRecords.addAll(future.join());
        }
        return tagDataRecords;
    }

    /**
     * 同步打标
     * @param batchTagBo 打标对象
     * @param orderNo 订单
     * @param orderInfoMap 订单信息
     * @return 打标记录
     */
    private List<TagDataRecord> syncTagOrder(BatchTagBo batchTagBo, String orderNo, Map<String, LoanInfoNewItemFeignV2> orderInfoMap) {
        TagDataRecordBo tagDataRecordBo = null;
        try {
            TagTypeEnum tagTypeEnum = batchTagBo.getTagType();
            Date tagDate = batchTagBo.getTagDate();
            TagGroupEnum tagGroupEnum = batchTagBo.getTagGroupEnum();
            String batchNo = batchTagBo.getBatchNo();
            // 路由打标服务
            AbstractMarkTag markTag = tagGroupFactory.getTagGroupClass(tagGroupEnum.name());
            tagDataRecordBo = markTag.buildBaseTagDataRecord(null, orderNo, tagTypeEnum.name(), DateUtil.convert2Str(tagDate, DateUtil.DATE_FORMAT_WITH_HYPHEN));
            //诉讼中-增加诉讼机构字段(必传)
            tagDataRecordBo.setLitigationCompany(batchTagBo.getLitigationCompany());
            tagDataRecordBo.setTagGroup(tagGroupEnum.name());
            tagDataRecordBo.setBatchNo(batchNo);
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = orderInfoMap.get(orderNo);
            Checker.checkAndThrowException(loanInfoNewItemFeignV2 == null, "打标失败：订单信息不存在");
            tagDataRecordBo.setAssetId(loanInfoNewItemFeignV2.getAssetId());
            tagDataRecordBo.setTagExtend(Optional.ofNullable(batchTagBo.getExtend()).map(JSONObject::toString).orElse(null));
            // 获取打标记录
            List<TagDataRecord> tagDataRecords = markTag.validTagRecordList(tagDataRecordBo, null, false);
            Checker.checkAndThrowException(CollectionUtils.isEmpty(tagDataRecords), "打标失败：没有可打标的分期");
            // 校验原始标
            this.validateDuplicate(tagDataRecords);
            // 校验数据
            Optional<TagDataRecord> failTagDataRecord = tagDataRecords.stream().filter(tagDataRecord -> tagDataRecord.getHandleStatus().equals(Constants.TAG_APPLY_FAILURE)).findFirst();
            failTagDataRecord.ifPresent(tagDataRecord -> Checker.throwClientException(tagDataRecord.getHandleDesc()));
            return tagDataRecords;
        } catch (Exception e) {
            TagDataRecord tagDataRecord = buildTagDataRecord(tagDataRecordBo, batchTagBo, Constants.TAG_APPLY_FAILURE, e.getMessage());
            log.info("订单[{}]打标异常，batchTagBo[{}]，tagDataRecord[{}]", orderNo, JSON.toJSONString(batchTagBo), JSON.toJSONString(tagDataRecord), e);
            return  Collections.singletonList(tagDataRecord);
        }
    }

    /**
     * 构建打标记录
     * @param record 记录
     * @param batchTagBo 打标对象
     * @param handleStatus 打标状态
     * @param message 消息
     * @return 打标记录
     */
    private TagDataRecord buildTagDataRecord(TagDataRecordBo record, BatchTagBo batchTagBo, String handleStatus, String message) {
        TagDataRecord dataRecord = new TagDataRecord();
        BeanUtils.copyProperties(record, dataRecord);
        //校验分期订单还款日、状态、金额
        dataRecord.setHandleDesc(message);
        dataRecord.setHandleStatus(handleStatus);
        return dataRecord;
    }

    /**
     * 转换业务对象
     * @param tagOrderReq 打标请求
     * @return 打标对象
     */
    private BatchTagBo convertToBatchTagBo(TagOrderReq tagOrderReq) {
        BatchTagBo batchTagBo = BeanCopyUtil.depthCopy(tagOrderReq, BatchTagBo.class);
        //诉讼中,诉讼机构不能为空
        if(TagTypeEnum.LITIGATION == tagOrderReq.getTagType()) {
            JSONObject jsonObject = tagOrderReq.getExtend();
            String litigationCompany = jsonObject.getString(TagConstants.LITIGATION_COMPANY);
            batchTagBo.setLitigationCompany(litigationCompany);
        }
        //诉讼中,诉讼机构不能为空
        if(TagTypeEnum.SOLD == tagOrderReq.getTagType()) {
            JSONObject jsonObject = tagOrderReq.getExtend();
            String soldTo = jsonObject.getString(TagConstants.SOLD_TO);
            batchTagBo.setSoldTo(soldTo);
        }
        if (CollectionUtils.isEmpty(batchTagBo.getOrderNos()) && Objects.nonNull(tagOrderReq.getOrderNo())) {
            batchTagBo.setOrderNos(Collections.singletonList(tagOrderReq.getOrderNo()));
        }
        if (Objects.isNull(batchTagBo.getTagDate())) {
            batchTagBo.setTagDate(new Date());
        }
        if (Objects.isNull(batchTagBo.getInterfaceTypeEnum())) {
            // 默认同步接口
            batchTagBo.setInterfaceTypeEnum(InterfaceTypeEnum.SYNC);
        }
        // 转换请求类型
        TagRequestTypeEnum tagRequestTypeEnum = batchTagBo.getInterfaceTypeEnum() == InterfaceTypeEnum.ASYNC ?
                TagRequestTypeEnum.INTERFACE_ASYNC : TagRequestTypeEnum.INTERFACE_SYNC;
        batchTagBo.setTagRequestTypeEnum(tagRequestTypeEnum);
        TagGroupEnum tagGroupEnum = TagGroupEnum.getTagGroupEnum(batchTagBo.getTagType());
        batchTagBo.setTagGroupEnum(tagGroupEnum);
        String batchNo = StringUtils.isNotBlank(tagOrderReq.getRequestSerial()) ? tagOrderReq.getRequestSerial() : createBatchNo(tagGroupEnum);
        batchTagBo.setBatchNo(batchNo);
        log.info("打标业务对象batchTagBo[{}], tagOrderReq[{}]", batchTagBo, tagOrderReq);
        return batchTagBo;
    }

    /**
     * 生成批次号
     * @param tagGroupEnum 打标组
     * @return 批次号
     */
    private String createBatchNo(TagGroupEnum tagGroupEnum) {
        String rad = new Random().nextInt(1000) + "";
        String batchNo = DateUtil.conver2Str(new Date()) + rad + "_" + tagGroupEnum.name();
        return batchNo;
    }

    /**
     * 校验请求参数
     * @param tagOrderReq 打标请求
     */
    public void checkTagOrderReq(TagOrderReq tagOrderReq) {
        // 1.非空检验
        TagTypeEnum tagTypeEnum = tagOrderReq.getTagType();
        TagGroupEnum tagGroupEnum = TagGroupEnum.getTagGroupEnum(tagTypeEnum);
        Checker.checkAndThrowException(Objects.isNull(tagGroupEnum), "打标类型错误");
        //诉讼中,诉讼机构不能为空
        if(TagTypeEnum.LITIGATION == tagTypeEnum) {
            JSONObject jsonObject = tagOrderReq.getExtend();
            Checker.checkAndThrowException(jsonObject == null || StringUtils.isBlank(jsonObject.getString(TagConstants.LITIGATION_COMPANY)), "诉讼中打标，诉讼机构不能为空");
        }

        //诉讼中,诉讼机构不能为空
        if(TagTypeEnum.SOLD == tagTypeEnum) {
            JSONObject jsonObject = tagOrderReq.getExtend();
            Checker.checkAndThrowException(jsonObject == null || StringUtils.isBlank(jsonObject.getString(TagConstants.SOLD_TO)), "出让打标，出让机构不能为空");
        }
        Checker.checkAndThrowException(CollectionUtils.isEmpty(tagOrderReq.getOrderNos()) && Objects.isNull(tagOrderReq.getOrderNo()), ErrorResponseConstants.ORDER_IS_NULL_MSG);
        // 2. 打标数量校验
        int batchTagSize = (int) configs.getTagBatchConfig().get(Constants.TAG_BATCH_TAG_SIZE);
        Checker.checkAndThrowException(CollectionUtils.isNotEmpty(tagOrderReq.getOrderNos()) && tagOrderReq.getOrderNos().size() > batchTagSize, "打标订单数量不能超过" + batchTagSize + "个");
        // 3. 幂等校验
        if (StringUtils.isNotBlank(tagOrderReq.getRequestSerial())) {
            int batchNum = tagBatchMapper.countByExample(buildTagBatch(tagOrderReq.getRequestSerial()));
            Integer totalSize = tagDataRecordMapper.countByExample(buildExample(tagOrderReq.getRequestSerial(), false));
            Checker.checkAndThrowException(batchNum > 0 || totalSize > 0,  ErrorResponseConstants.TAG_BATCH_EXIST_MSG);
        }
        // 校验订单是否
        tnqBillClientProxy.findByUidBillsV2(null, tagOrderReq.getOrderNos(), RangeType.L);
    }

    /**
     * 数据抽取到 tag_batch/tag_batch_detail 表
     * @param batchTagBo 打标对象
     * @param tagDataRecords 打标记录
     */

    private void saveTagBatchAndDetail(BatchTagBo batchTagBo, List<TagDataRecord> tagDataRecords) {
        // 打标明细统计表
        TagBatch tagBatch = getTagBatch(tagDataRecords, batchTagBo);
        // 过滤失败的记录
        List<TagDataRecord> failList = tagDataRecords.stream().filter(tagDataRecord -> tagDataRecord.getHandleStatus().equals(Constants.TAG_APPLY_FAILURE)).collect(Collectors.toList());
        // 过滤成功的记录
        List<TagDataRecord> successList = tagDataRecords.stream().filter(tagDataRecord -> tagDataRecord.getHandleStatus().equals(Constants.TAG_APPLY_SUCCESS)).collect(Collectors.toList());
        List<TagBatchDetail> tagBatchDetails = Lists.newArrayList();
        // 获取打标明细并且统计金额
        Long totalAmount = getAmountAndTagBatchDetails(successList, tagBatchDetails);
        tagBatch.setBatchTotalAmount(totalAmount);
        // 事务保存更新数据
        log.info("保存打标数据，batchTagBo[{}],批次号:{}, 打标记录：{}", JSON.toJSONString(batchTagBo), batchTagBo.getBatchNo(), JSON.toJSONString(tagBatchDetails));
        tagWorkOrderProxy.saveTagBatchDeatailAndUpdateRecord(tagBatch, tagBatchDetails, successList, failList);
        log.info("保存打标数据成功，batchTagBo[{}],批次号:{}", JSON.toJSONString(batchTagBo), batchTagBo.getBatchNo());
    }



    private TagBatch getTagBatch(List<TagDataRecord> tagDataRecords, BatchTagBo batchTagBo) {
        int toalCount = tagDataRecords.size();
        TagBatch tagBatch = new TagBatch();
        tagBatch.setBatchNo(batchTagBo.getBatchNo());
        tagBatch.setWorkOrderNo(batchTagBo.getBizSerial());
        tagBatch.setBatchTime(new Date());
        tagBatch.setTagGroup(batchTagBo.getTagGroupEnum().name());
        tagBatch.setStatus(TagBatchStatusEnum.APRROVED.name());
        tagBatch.setComment("接口打标");
        tagBatch.setDetailToalCount(toalCount);
        tagBatch.setSyncDocking(false);
        tagBatch.setTagTypeDetail(null);
        if (batchTagBo.getTagSourceEnum() != null) {
            tagBatch.setTagSource(batchTagBo.getTagSourceEnum().name());
        }
        TagBatchExtendBo extendBo = new TagBatchExtendBo();
        extendBo.setBankBatchNo(null);
        extendBo.setBankBuybackAmount(0);
        extendBo.setTagRequestTypeEnum(batchTagBo.getTagRequestTypeEnum());
        tagBatch.setExtend(JsonUtil.toJSONString(extendBo));
        return tagBatch;
    }

    /**
     * 资产打标查询
     * @param tagQueryResultReq 查询打标结果请求体
     * @return 查询打标结果
     */
    public TagQueryResultResponse queryTagResult(TagQueryResultReq tagQueryResultReq) {
        // 入参校验
        Checker.checkAndThrowException(StringUtils.isBlank(tagQueryResultReq.getRequestSerial()), ErrorResponseConstants.REQUEST_SERIAL_IS_NULL_MSG);
        // 获取打标记录
        List<TagDataRecord> tagDataRecordList = getTagRecord(tagQueryResultReq);
        // 返回查询结果
        return buildTagQueryResultResponse(tagDataRecordList);

    }

    /**
     *  构建打标结果-init状态
     * @param tagDataRecordList
     * @return
     */
    private TagQueryResultResponse buildTagQueryResultResponse(List<TagDataRecord> tagDataRecordList) {
        TagQueryResultResponse tagQueryResultResponse = new TagQueryResultResponse();
        List<TagQueryResultResponse.TagDetail> tagDetails = tagDataRecordList.stream().map(this::getTagDetail).collect(Collectors.toList());
        tagQueryResultResponse.setTagDetails(tagDetails);
        return tagQueryResultResponse;
    }

    private TagQueryResultResponse.TagDetail getTagDetail(TagDataRecord tagDataRecord) {
        TagBatchDetailStatusEnum tagBatchDetailStatusEnum = TagApplyStatusEnum.resolve(tagDataRecord.getHandleStatus()).transferToTagBatchDetailStatusEnum();
        return TagQueryResultResponse.TagDetail.builder()
                .orderNo(tagDataRecord.getOrderNo())
                .statusEnum(tagBatchDetailStatusEnum)
                .statusDesc(tagDataRecord.getHandleDesc())
                .build();
    }

    private TagQueryResultMsg.TagDetail getTagDetailMsg(TagDataRecord tagDataRecord) {
        TagBatchDetailStatusEnum tagBatchDetailStatusEnum = TagApplyStatusEnum.resolve(tagDataRecord.getHandleStatus()).transferToTagBatchDetailStatusEnum();
        return TagQueryResultMsg.TagDetail.builder()
                .orderNo(tagDataRecord.getOrderNo())
                .statusEnum(tagBatchDetailStatusEnum)
                .statusDesc(tagDataRecord.getHandleDesc())
                .build();
    }

    private List<TagDataRecord> getTagRecord(TagQueryResultReq tagQueryResultReq) {
        TagDataRecordExample example = new TagDataRecordExample();
        TagDataRecordExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(tagQueryResultReq.getRequestSerial())) {
            criteria.andBatchNoEqualTo(tagQueryResultReq.getRequestSerial());
        }
        if (CollectionUtils.isNotEmpty(tagQueryResultReq.getOrderNos())) {
            criteria.andOrderNoIn(tagQueryResultReq.getOrderNos());
        }
        List<TagDataRecord> tagDataRecordList = tagDataRecordMapper.selectByExample(example);
        return CollectionUtils.isEmpty(tagDataRecordList) ? Lists.newArrayList() : tagDataRecordList;
    }

    /**
     * 构建查询打标结果响应体
     *
     * @param tagBatch          打标记录
     * @param tagBatchDetails   打标明细
     * @return 查询打标结果响应体
     */
    public TagQueryResultResponse buildTagQueryResultResponse(TagBatch tagBatch, List<TagBatchDetail> tagBatchDetails) {
        TagQueryResultResponse tagQueryResultResponse = new TagQueryResultResponse();
        List<TagQueryResultResponse.TagDetail> tagDetails = JDFrame.read(tagBatchDetails).group(TagBatchDetail::getStageOrderNo).map(e -> {
            String orderNo = e.getC1();
            List<TagBatchDetail> currentTagBatchDetails = e.getC2();
            TagBatchDetailStatusEnum tagBatchDetailStatus = getTagBatchDetailStatus(currentTagBatchDetails);
            String statusDesc = getStatusDesc(tagBatchDetailStatus, currentTagBatchDetails);
            return TagQueryResultResponse.TagDetail.builder()
                    .orderNo(orderNo)
                    .statusEnum(tagBatchDetailStatus)
                    .statusDesc(statusDesc)
                    .build();
        }).toLists();
        tagQueryResultResponse.setTagDetails(tagDetails);
        return tagQueryResultResponse;
    }

    /**
     * 构建查询打标结果响应体
     *
     * @param tagBatch          打标记录
     * @return 查询打标结果响应体
     */
    public TagQueryResultMsg buildTagQueryResultMsg(TagBatch tagBatch) {
        TagQueryResultMsg tagQueryResultMsg = new TagQueryResultMsg();
        tagQueryResultMsg.setBizSerial(tagBatch.getWorkOrderNo());
        tagQueryResultMsg.setRequestSerial(tagBatch.getBatchNo());
        if (StringUtils.isNotBlank(tagBatch.getTagSource())) {
            tagQueryResultMsg.setTagSourceEnum(EnumUtil.fromString(TagSourceEnum.class, tagBatch.getTagSource()));
        }
        // 获取打标记录
        List<TagDataRecord> tagDataRecordList = getTagRecord(TagQueryResultReq.builder().requestSerial(tagBatch.getBatchNo()).build());
        if (CollectionUtils.isEmpty(tagDataRecordList)) {
            return tagQueryResultMsg;
        }
        List<TagQueryResultMsg.TagDetail> tagDetails = tagDataRecordList.stream().map(this::getTagDetailMsg).collect(Collectors.toList());
        // 返回查询结果
        tagQueryResultMsg.setTagType(EnumUtil.fromString(TagTypeEnum.class, tagDataRecordList.get(0).getTagType()));
        tagQueryResultMsg.setTagDetails(tagDetails);
        return tagQueryResultMsg;
    }

    void updateTagDataRecordStatus(String batchNo) {
        List<TagBatchDetail> tagBatchDetails = tagWorkOrderProxy.selectTabBatchRecordByBatchNo(batchNo);
        if (CollectionUtils.isEmpty(tagBatchDetails)) {
            return;
        }
        JDFrame.read(tagBatchDetails).group(TagBatchDetail::getStageOrderNo).forEach(e -> {
            String orderNo = e.getC1();
            List<TagBatchDetail> currentTagBatchDetails = e.getC2();
            TagBatchDetailStatusEnum tagBatchDetailStatus = getTagBatchDetailStatus(currentTagBatchDetails);
            TagApplyStatusEnum targetTagApplyStatusEnum = TagApplyStatusEnum.fromTagBatchDetailStatusEnum(tagBatchDetailStatus);
            String statusDesc = getStatusDesc(tagBatchDetailStatus, tagBatchDetails);
            tagWorkOrderProxy.updateTagDataRecordStatusByOrderNos(batchNo, Collections.singletonList(orderNo), TagApplyStatusEnum.PROCESSING, targetTagApplyStatusEnum, statusDesc);
        });
    }

    /**
     * 标签打标完成
     * @param tagBatch tagBatch
     */
    @Transactional(transactionManager = "transactionManager0")
    public void doneBatch(TagBatch tagBatch) {
        /*** 如果所有的明细没有INIT 则说明批次推送完成 ***/
        List<String> result = tagBatchDetailMapper.selectByBatchNoAndStatus(tagBatch.getBatchNo(), 1, null);
        if (CollectionUtils.isEmpty(result)) {
            TagBatch batch = new TagBatch();
            batch.setId(tagBatch.getId());
            batch.setStatus(TagBatchStatusEnum.DONE.name());
            tagBatchMapper.updateByPrimaryKeySelective(batch);
            log.info("batchNo[{}],打标完成", tagBatch.getBatchNo());
            TagRequestTypeEnum tagRequestTypeEnum = Optional.ofNullable(tagBatch.getExtend())
                    .map(extend -> JSON.parseObject(extend, TagBatchExtendBo.class))
                    .map(TagBatchExtendBo::getTagRequestTypeEnum)
                    .orElse(TagRequestTypeEnum.WORKER_ORDER);
            if (tagRequestTypeEnum != TagRequestTypeEnum.WORKER_ORDER) {
                // 更新tag_data_record状态
                log.info("batchNo[{}],打标完成，更新tag_data_record状态", tagBatch.getBatchNo());
                updateTagDataRecordStatus(tagBatch.getBatchNo());
            }
            // 法诉平台发送结果消息
            if (TagSourceEnum.THEMIS.name().equals(tagBatch.getTagSource())) {
                log.info("batchNo[{}],打标完成，发送结果消息", tagBatch.getBatchNo());
                // 获取打标明细
                TagQueryResultMsg tagQueryResultMsg = buildTagQueryResultMsg(tagBatch);
                log.info("batchNo[{}],打标完成，发送结果消息[{}]", tagBatch.getBatchNo(), JSON.toJSONString(tagQueryResultMsg));
                accountingOperationProducer.sendTagResultDeliverMsg(tagQueryResultMsg);
                log.info("batchNo[{}],打标完成，发送结果消息成功", tagBatch.getBatchNo());
            }
        }
    }

    /**
     * 获取打标记录状态描述
     * @param tagBatchDetailStatus 打标记录状态
     * @param tagBatchDetails 打标详情
     * @return 打标记录状态描述
     */
    private String getStatusDesc(TagBatchDetailStatusEnum tagBatchDetailStatus, List<TagBatchDetail> tagBatchDetails) {
        if (TagBatchDetailStatusEnum.DONE == tagBatchDetailStatus) {
            return TagStatusEnum.SUCCEED.getDesc();
        } else if (TagBatchDetailStatusEnum.INIT == tagBatchDetailStatus) {
            return TagStatusEnum.INIT.getDesc();
        } else {
            Optional<TagBatchDetail> optionalTagBatchDetail = tagBatchDetails.stream().filter(e -> TagBatchDetailStatusEnum.FAILED.name().equals(e.getStatus()) && StringUtils.isNotBlank(e.getMessage())).findFirst();
            if (optionalTagBatchDetail.isPresent()) {
                return optionalTagBatchDetail.get().getMessage();
            } else {
                return TagStatusEnum.FAILED.getDesc();
            }
        }
    }

    /**
     * 获取打标记录状态
     * @param tagBatchDetails 打标记录
     * @return 打标记录状态
     */
    private TagBatchDetailStatusEnum getTagBatchDetailStatus(List<TagBatchDetail> tagBatchDetails) {
        boolean isAllDone = tagBatchDetails.stream().allMatch(e -> TagBatchDetailStatusEnum.DONE.name().equals(e.getStatus()));
        boolean anyMatch = tagBatchDetails.stream().anyMatch(e -> TagBatchDetailStatusEnum.INIT.name().equals(e.getStatus()));
        log.info("状态处理orderNo[{}], isAllDone[{}], anyMatch[{}], tagBatchDetails[{}]", tagBatchDetails.get(0).getStageOrderNo(), isAllDone, anyMatch, JSON.toJSONString(tagBatchDetails));
        if (isAllDone) {
            return TagBatchDetailStatusEnum.DONE;
        } else if (anyMatch) {
            return TagBatchDetailStatusEnum.INIT;
        } else {
            return TagBatchDetailStatusEnum.FAILED;
        }
    }

    /**
     * 查询需要处理的数据
     * @param jobCommonBo job参数
     * @return batchNo
     */
    public List<String> queryHandleDatas(JobCommonBo jobCommonBo) {
        return tagDataRecordMapper.queryHandleDatas(jobCommonBo);
    }

    /**
     * 处理接口打标请求
     * @param batchNo batchNo
     */
    public void handleTagDataRecordBatchRequest(String batchNo) {
        // 获取打标提交对象
        BatchTagBo batchTagBo = getBatchTagBo(batchNo);
        // 处理打标
        handleTagOrder(batchTagBo);
    }

    private BatchTagBo getBatchTagBo(String batchNo) {
        List<TagDataRecord>  tagDataRecordList = getTagRecordByBatchNo(batchNo);
        List<String> orderNos = tagDataRecordList.stream().map(TagDataRecord::getOrderNo).distinct().collect(Collectors.toList());
        TagDataRecord tagDataRecord = tagDataRecordList.get(0);
        Date tagDate = DateUtil.convert2Date(tagDataRecord.getTagDate(), DateUtil.DATE_FORMAT_WITH_HYPHEN);
        JSONObject jsonObject = Optional.ofNullable(tagDataRecord.getTagExtend()).map(JSON::parseObject).orElse(new JSONObject());
        TagSourceEnum tagSourceEnum = EnumUtil.fromString(TagSourceEnum.class, Optional.ofNullable(jsonObject.getString(TagConstants.TAG_SOURCE_ENUM)).orElse(TagSourceEnum.DEFAULT.name()));
        TagTypeEnum tagType = EnumUtil.fromString(TagTypeEnum.class, tagDataRecord.getTagType());
        TagGroupEnum tagGroupEnum = EnumUtil.fromString(TagGroupEnum.class, tagDataRecord.getTagGroup());
        TagRequestTypeEnum tagRequestTypeEnum = EnumUtil.fromString(TagRequestTypeEnum.class, tagDataRecord.getRequestType(), TagRequestTypeEnum.INTERFACE_ASYNC);
        return BatchTagBo.builder()
                .orderNos(orderNos)
                .tagType(tagType)
                .tagDate(tagDate)
                .bizSerial(jsonObject.getString(TagConstants.TAG_BIZ_SERIAL))
                .batchNo(batchNo)
                .litigationCompany(jsonObject.getString(TagConstants.LITIGATION_COMPANY))
                .tagSourceEnum(tagSourceEnum)
                .tagGroupEnum(tagGroupEnum)
                .extend(jsonObject)
                .interfaceTypeEnum(InterfaceTypeEnum.ASYNC)
                .tagRequestTypeEnum(tagRequestTypeEnum).build();

    }

    private List<TagDataRecord> getTagRecordByBatchNo(String batchNo) {
        TagDataRecordExample tagDataRecordExample = new TagDataRecordExample();
        TagDataRecordExample.Criteria criteria = tagDataRecordExample.createCriteria();
        criteria.andBatchNoEqualTo(batchNo);
        criteria.andHandleStatusEqualTo(TagApplyStatusEnum.INIT.name());
        List<TagDataRecord> tagDataRecordList = tagDataRecordMapper.selectByExample(tagDataRecordExample);
        Checker.checkAndThrowException(CollectionUtils.isEmpty(tagDataRecordList), "未查询到打标数据");
        return tagDataRecordList;
    }

    private class AsynUploadAndValidateData implements Runnable {
        private Sheet sheet;
        private String tagGroup;
        private String batchNo;
        private String tagTypeDetail;

        public AsynUploadAndValidateData(Sheet sheet, String tagGroup, String batchNo, String tagTypeDetail) {
            this.sheet = sheet;
            this.tagGroup = tagGroup;
            this.batchNo = batchNo;
            this.tagTypeDetail = tagTypeDetail;
        }

        @Override
        public void run() {
            tagProcessService.parseUploadTagDatas(sheet, tagGroup, batchNo, tagTypeDetail);
        }

    }

    /**
     * 校验回购标签明细类型
     * @param tagApplyConfirmReq
     */
    private void checkTagTypeDetail(TagApplyConfirmReq tagApplyConfirmReq){
        String tagTypeDetail = tagApplyConfirmReq.getTagTypeDetail();
        if(StringUtils.isNotBlank(tagTypeDetail)){
            TagTypeDetailEnum resolve = TagTypeDetailEnum.resolve(tagTypeDetail);
            Checker.checkAndThrowException(resolve == null, "标签明细类型错误");
        }
    }

    /**
     * 校验是否存在原始标
     * @param tagDataRecords
     */
    public void validateDuplicate(List<TagDataRecord> tagDataRecords){
        for(int i = 0;i < tagDataRecords.size(); i++){
            TagDataRecord record = tagDataRecords.get(i);
            //撤回标需要校验是否有原始标
            tagProcessService.validateOriginTag(record);
        }
    }

    /**
     * 批量更新打标记录
     * @param tagApplyStatusEnum 打标记录状态
     * @param batchNo 批次号
     * @param desc 描述
     */
    public void batchUpdateTagRecordByBatchNo(TagApplyStatusEnum tagApplyStatusEnum,String batchNo, String desc){
        TagDataRecordExample tagDataRecordExample = new TagDataRecordExample();
        TagDataRecordExample.Criteria criteria = tagDataRecordExample.createCriteria();
        criteria.andBatchNoEqualTo(batchNo);
        TagDataRecord tagDataRecord = new TagDataRecord();
        tagDataRecord.setHandleStatus(tagApplyStatusEnum.getValue());
        tagDataRecord. setHandleDesc(desc);
        tagDataRecordMapper.updateByExampleSelective(tagDataRecord, tagDataRecordExample);
    }
}
