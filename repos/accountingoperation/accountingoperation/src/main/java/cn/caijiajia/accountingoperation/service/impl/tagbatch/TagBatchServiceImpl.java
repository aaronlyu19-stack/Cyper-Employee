package cn.caijiajia.accountingoperation.service.impl.tagbatch;

import cn.caijiajia.accountingoperation.bo.tag.TagBatchExtendBo;
import cn.caijiajia.accountingoperation.bo.tag.TagBatchRetryExternalData;
import cn.caijiajia.accountingoperation.bo.log.AoLogMonitorBo;
import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.TagBatchStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.*;
import cn.caijiajia.accountingoperation.common.msg.TagQueryResultMsg;
import cn.caijiajia.accountingoperation.common.req.tag.LoanTagBatchDetailReq;
import cn.caijiajia.accountingoperation.common.req.tag.LoanTagBatchReq;
import cn.caijiajia.accountingoperation.common.resp.tag.LoanTagBatchDetailResp;
import cn.caijiajia.accountingoperation.common.resp.tag.LoanTagBatchResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.log.AoLogMonitorEnum;
import cn.caijiajia.accountingoperation.datamarket.domain.TableauFOvdM2OrderPlan;
import cn.caijiajia.accountingoperation.datamarket.marketmapper.TableauFOvdM2OrderPlanMapper;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.log.LogMonitorUtils;
import cn.caijiajia.accountingoperation.mapper.TTagWorkOrderMapper;
import cn.caijiajia.accountingoperation.mapper.TagBatchDetailMapper;
import cn.caijiajia.accountingoperation.mapper.TagBatchMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.proxy.TagWorkOrderProxy;
import cn.caijiajia.accountingoperation.service.loancore.LoanTagGrayService;
import cn.caijiajia.accountingoperation.service.chargeup.ExcelUtil;
import cn.caijiajia.accountingoperation.service.tagbatch.TagBatchService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.feignclient.LoanTagFeignClient;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import io.github.burukeyou.dataframe.iframe.JDFrame;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.constant.Constants.BATCH_MERGE_PARAM_ERR;
import static cn.caijiajia.accountingoperation.constant.Constants.BATCH_RETRY_PARAM_ERR;

/**
 * date 2019/12/6
 * time 下午5:40
 *
 * @author lizhuang
 */
@Slf4j
@Service
public class TagBatchServiceImpl implements TagBatchService {

    @Autowired
    private TagBatchMapper tagBatchMapper;
    @Autowired
    private TagBatchDetailMapper tagBatchDetailMapper;
    @Autowired
    private TTagWorkOrderMapper tagWorkOrderMapper;
    @Autowired
    private TableauFOvdM2OrderPlanMapper tableauFOvdM2OrderPlanMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private ExcelUtil excelUtil;
    @Autowired
    private LoanTagFeignClient loanTagFeignClient;
    @Autowired
    private PushTagToOuterService pushTagToOuterService;

    @Autowired
    private LoanTagGrayService loanTagGrayService;

    @Autowired
    private TagWorkOrderProxy tagWorkOrderProxy;

    @Autowired
    private MarkTagService markTagService;



    public static final String SOLD_TO = "soldTo";
    private static final Set<TagGroupEnum> LOAN_GROUP = Sets.newHashSet(TagGroupEnum.PROCESS, TagGroupEnum.HANDLE);


    /**
     * 快鱼逾期订单同步
     *
     * @param externalData
     */
    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void kyOrderPlanSync(String externalData) {
        String queryDate = StringUtils.isNotBlank(externalData) ? externalData : LocalDate.now().toString();
        int queryId = 0;
        // 批次号
        String batchNo = excelUtil.getUuid();
        // 是否保存
        boolean isSave = true;
        // 查询总数
        int querySum = 0;
        // 处理成功数量
        int succeedCnt = 0;
        String kyTagContent = configs.getKyTagContent();
        while (true) {
            // 查询快鱼逾期订单信息
            List<TableauFOvdM2OrderPlan> orderPlanList = tableauFOvdM2OrderPlanMapper.selectByBatAdt(queryDate, queryId);
            if (CollectionUtils.isEmpty(orderPlanList)) {
                log.info("快鱼逾期订单同步，逾期订单信息为空，忽略不作处理，当前queryId = {}", queryId);
                break;
            }
            querySum += orderPlanList.size();
            if (isSave) {
                // 批次时间
                Date batchTime = orderPlanList.get(0).getBatAdt();
                // 保存打批信息
                saveTagBatch(batchNo, batchTime);
                isSave = false;
            }
            List<TagBatchDetail> saveTagBatchDetails = Lists.newArrayList();
            for (TableauFOvdM2OrderPlan orderPlan : orderPlanList) {
                queryId = orderPlan.getEtlId();
                // 构建打批明细信息
                TagBatchDetail tagBatchDetail = tagBatchDetailBuild(batchNo, kyTagContent, orderPlan);
                saveTagBatchDetails.add(tagBatchDetail);
            }
            // 保存打批明细信息
            int rows = tagBatchDetailMapper.insertList(saveTagBatchDetails);
            log.info("快鱼逾期订单同步，批量保存打批明细信息，影响{}行", rows);
            succeedCnt += rows;
        }
        log.info("快鱼逾期订单同步，总共查询到{}条，处理成功{}条", querySum, succeedCnt);
    }

    /**
     * 保存打批信息
     *
     * @param batchNo
     * @param batchTime
     * @return
     */
    private void saveTagBatch(String batchNo, Date batchTime) {
        TagBatch tagBatch = new TagBatch();
        tagBatch.setBatchNo(batchNo);
        tagBatch.setBatchTime(batchTime);
        tagBatch.setTagGroup(TagGroupEnum.HANDLE.name());
        tagBatch.setStatus(TagBatchStatusEnum.APRROVED.name());
        int row = tagBatchMapper.insertSelective(tagBatch);
        log.info("快鱼逾期订单同步，保存打批信息成功，影响{}行", row);
    }

    /**
     * 构建打批明细信息
     *
     * @param batchNo
     * @param kyTagContent
     * @param orderPlan
     * @return
     */
    private TagBatchDetail tagBatchDetailBuild(String batchNo, String kyTagContent, TableauFOvdM2OrderPlan orderPlan) {
        TagBatchDetail tagBatchDetail = new TagBatchDetail();
        tagBatchDetail.setBatchNo(batchNo);
        tagBatchDetail.setBank(BankEnum.MNW.name());
        tagBatchDetail.setAssetId(BankEnum.MNW.name());
        tagBatchDetail.setStageOrderNo(orderPlan.getOrdNo());
        tagBatchDetail.setStagePlanNo(orderPlan.getStgPlnNo());
        tagBatchDetail.setStagePlan(orderPlan.getStgNo());
        tagBatchDetail.setTagType(TagTypeEnum.SOLD.name());
        tagBatchDetail.setStatus(TagBatchDetailStatusEnum.INIT.name());
        tagBatchDetail.setTagDate(new Date());
        Map<String, String> tagContent = Maps.newHashMap();
        tagContent.put(SOLD_TO, kyTagContent);
        tagBatchDetail.setTagContent(JSON.toJSONString(tagContent));
        return tagBatchDetail;
    }

    /**
     * 打批信息推送
     *
     * @param externalData
     */
    @Override
    public void tagBatchPush(String externalData) {
        Map<String, Integer> jobTagBatchCfg = configs.getJoTagBatchCfg();
        Integer threadCnt = jobTagBatchCfg.get("threadNum");
        ExecutorService executorService = new ThreadPoolExecutor(threadCnt, threadCnt, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>());
        // 查询数量
        int queryCnt = StringUtils.isNotBlank(externalData) ? Integer.parseInt(externalData) : 3;
        Long tagBatchId = 0L;
        // 处理成功数量
        Integer succeedCnt = 0;
        while (true) {
            // 查询审核通过状态的打批信息
            List<TagBatch> tagBatchList = queryTagBatch(queryCnt, tagBatchId);
            if (CollectionUtils.isEmpty(tagBatchList)) {
                log.info("打批信息为空，忽略不作处理");
                break;
            }
            for (TagBatch tagBatch : tagBatchList) {
                tagBatchId = tagBatch.getId();
                Date effectiveTime = tagBatch.getEffectiveTime();
                if (effectiveTime != null) {
                    if (new Date().before(effectiveTime)) {
                        log.info("该批次标签生效时间还未到，跳过不处理");
                        continue;
                    }
                }
                // 批次号
                String batchNo = tagBatch.getBatchNo();
                Integer fetchSize = jobTagBatchCfg.get("fetchSize");
                Integer partitionSize = jobTagBatchCfg.get("partitionSize");
                List<Future<LoanTagBatchResp>> futureList = Lists.newArrayList();
                String maxStageOrderNo = null;
                while (true) {
                    // 查询初始状态的打批明细信息
                    List<String> stageOrderNos = tagBatchDetailMapper.selectByBatchNoAndStatus(batchNo, fetchSize, maxStageOrderNo);
                    if (CollectionUtils.isEmpty(stageOrderNos)) {
                        log.info("打批明细信息为空，忽略跳过本次处理，batchNo = [{}]", batchNo);
                        break;
                    }
                    List<List<String>> queryOrderNos = Lists.partition(stageOrderNos, partitionSize);
                    for (List<String> queryOrderNo : queryOrderNos) {
                        Future<LoanTagBatchResp> loanTagBatchRespFuture = executorService.submit(new LoanTagPush(tagBatch, queryOrderNo,
                                loanTagFeignClient, tagBatchDetailMapper, pushTagToOuterService,loanTagGrayService));
                        futureList.add(loanTagBatchRespFuture);
                    }
                    maxStageOrderNo = stageOrderNos.get(stageOrderNos.size() - 1);
                    // 非过程标、处置标，这里为最终推送
                    TagGroupEnum groupEnum = TagGroupEnum.valueOf(tagBatch.getTagGroup());
                    if (!LOAN_GROUP.contains(groupEnum) && CollectionUtils.isNotEmpty(stageOrderNos)) {
                        // 查询打批明细信息
                        List<TagBatchDetail> tagBatchDetails = tagBatchDetailMapper.selectByBatchAndOrderNos(batchNo, stageOrderNos);
                        LoanTagBatchResp loanTagBatchResp = pushTagToOuterService.pushToOuter(tagBatch, tagBatchDetails, true);
                        updateTagBatchDetail(loanTagBatchResp, batchNo);
                    } else {
                        succeedCnt += pushResultDispose(batchNo,futureList);
                    }
                }

                markTagService.doneBatch(tagBatch);
            }
        }
        log.info("打批信息推送任务结果，成功处理{}个批次", succeedCnt);
        executorService.shutdown();
    }

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void mergeBatchNo(String externalData) throws InterruptedException {
        if (StringUtils.isEmpty(externalData)) {
            throw new CjjClientException(1005, BATCH_MERGE_PARAM_ERR);
        }

        //externalData：【新批次号,备注】
        String[] arr = externalData.split(",");
        if (arr.length != 2) {
            throw new CjjClientException(1005, BATCH_MERGE_PARAM_ERR);
        }

        String newBatchNo = arr[0];
        String comment = arr[1];

        List<TagBatch> tagBatchList = getTagBatchListByComment(comment);
        if (CollectionUtils.isEmpty(tagBatchList)) {
            log.warn("tag_batch表没有包含comment like '%s%'的数据", comment);
            return;
        }

        if (newBatchNo.equals(tagBatchList.get(0).getBatchNo())) {
            log.warn("job 已执行，请不要重复执行");
            return;
        }

        List<String> oldBatchNoList = tagBatchList.stream().map(TagBatch::getBatchNo)
                .collect(Collectors.toList());

        int cnt = 0;
        do {
            //1000一批更新tag_batch_detail，更新完后sleep
            cnt = tagBatchDetailMapper.updateBatchNoByOldBatchNoAndLimit(oldBatchNoList, newBatchNo, 10000);
            //减少数据库压力，避免io堵塞
            Thread.sleep(1000);
        } while (cnt > 0 );

        log.info("tag_batch_detail 数据更新完成");

        //取最后一条,更新为新批次号
        TagBatch tagBatch = tagBatchList.get(0);
        //更新tag_work_order
        updateTagWorkOrderBatchNo(tagBatch.getBatchNo(), newBatchNo);

        log.info("tag_work_order 更新完成");

        //更新tag_batch
        tagBatch.setBatchNo(newBatchNo);
        tagBatch.setUpdatedAt(new Date());
        tagBatchMapper.updateByPrimaryKeySelective(tagBatch);

        log.info("tag_batch 更新完成");
    }

    /**
     * 重试批量信息推送
     * @param externalData
     */
    @Override
    public void tagBatchPushRetry(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            throw new CjjClientException(1005, BATCH_RETRY_PARAM_ERR);
        }
        TagBatchRetryExternalData tagBatchRetryExternalData = JSON.parseObject(externalData, TagBatchRetryExternalData.class);
        // 参数校验
        checkTagBatchRetryExternalData(tagBatchRetryExternalData);
        TagGroupEnum tagGroup = tagBatchRetryExternalData.getTagGroup();
        if (TagGroupEnum.OBTAIN.equals(tagGroup)) {
            obtainTagBatchPushRetry(tagBatchRetryExternalData);
        }
    }

    /**
     * 获取标重试推送
     * @param tagBatchRetryExternalData
     */
    private void obtainTagBatchPushRetry(TagBatchRetryExternalData tagBatchRetryExternalData) {
        String batchNo = tagBatchRetryExternalData.getBatchNo();
        TagBatch tagBatch = tagWorkOrderProxy.getTagBatchInfo(batchNo);
        Checker.checkAndThrowException(Objects.isNull(tagBatch), "没有对应的标签推送记录， batchNo:{}" + batchNo);
        // 获取标签明细记录
        List<TagBatchDetail> tagBatchDetails = tagWorkOrderProxy.queryTagBatchDetailWithTagDetailReq(tagBatchRetryExternalData);
        log.info("batchNo{},打标明细{}", batchNo, JSON.toJSONString(tagBatchDetails));
        // 推送
        if (CollectionUtils.isNotEmpty(tagBatchDetails)) {
            Map<String, List<TagBatchDetail>> listMap = tagBatchDetails.stream().collect(Collectors.groupingBy(TagBatchDetail::getBatchSerial));
            listMap.forEach((batchSerial, currentTagBatchDetail) -> {
                pushTagToOuterService.pushToOuter(tagBatch, tagBatchDetails,false);
                LoanTagBatchResp loanTagBatchResp = pushTagToOuterService.pushToOuter(tagBatch, currentTagBatchDetail, true);
                updateTagBatchDetail(loanTagBatchResp, batchNo);
            });
        }

    }

    /**
     * 参数校验
     * @param tagBatchRetryExternalData
     */
    private void checkTagBatchRetryExternalData(TagBatchRetryExternalData tagBatchRetryExternalData) {
        Checker.checkAndThrowException(Objects.isNull(tagBatchRetryExternalData), "入参对象为空");
        Checker.checkAndThrowException(Objects.isNull(tagBatchRetryExternalData.getBatchNo()), "batchNo为空");
        Checker.checkAndThrowException(Objects.isNull(tagBatchRetryExternalData.getTagGroup()), "tagGroup为空");
    }

    /**
     * 根据comment获取tagbatch 列表
     * @param comment
     * @return
     */
    private List<TagBatch> getTagBatchListByComment(String comment) {
        TagBatchExample tagBatchExample = new TagBatchExample();
        tagBatchExample.createCriteria().andCommentLike(comment + "%");
        tagBatchExample.setOrderByClause(" id desc ");
        return tagBatchMapper.selectByExample(tagBatchExample);
    }

    /**
     * 更新老批次对应的工单为新批次
     * @param oldBatchNo
     * @param newBatchNo
     */
    private void updateTagWorkOrderBatchNo(String oldBatchNo, String newBatchNo) {
        TTagWorkOrderExample tagWorkOrderExample = new TTagWorkOrderExample();
        tagWorkOrderExample.createCriteria().andBatchNoEqualTo(oldBatchNo);
        List<TTagWorkOrder> tagWorkOrderList = tagWorkOrderMapper.selectByExample(tagWorkOrderExample);
        if (CollectionUtils.isEmpty(tagWorkOrderList)) {
            throw new CjjServerException(500, String.format("工单表没有工单号[%s]的数据", oldBatchNo));
        }

        //更新工单
        TTagWorkOrder tagWorkOrder = tagWorkOrderList.get(0);
        tagWorkOrder.setBatchNo(newBatchNo);
        tagWorkOrder.setUpdatedAt(new Date());
        tagWorkOrderMapper.updateByPrimaryKeySelective(tagWorkOrder);

        log.info("tag_work_order更新完成，工单号：%s", tagWorkOrder.getWorkOrderNo());
    }

    /**
     * 推送结果处理
     *
     * @param futureList
     * @return
     */
    private Integer pushResultDispose(String batchNo,List<Future<LoanTagBatchResp>> futureList) {
        Integer succeedCnt = 0;
        for (Future<LoanTagBatchResp> loanTagBatchRespFuture : futureList) {
            LoanTagBatchResp loanTagBatchResp;
            try {
                loanTagBatchResp = loanTagBatchRespFuture.get();
            } catch (Exception e) {
                log.error("获取打批信息推送结果异常", e);
                continue;
            }
            if (loanTagBatchResp == null) {
                log.info("获取到的打批明细信息为空，忽略跳过本次处理");
                continue;
            }
            updateTagBatchDetail(loanTagBatchResp, batchNo);
            succeedCnt++;
        }
        futureList.clear();
        return succeedCnt;
    }

    private void updateTagBatchDetail(LoanTagBatchResp loanTagBatchResp, String batchNo) {
        List<TagBatchDetail> updateTagBatchDetails = Lists.newArrayList();
        List<LoanTagBatchDetailResp> detailResps = loanTagBatchResp.getDetailResps();
        for (LoanTagBatchDetailResp detailResp : detailResps) {
            if (TagStatusEnum.INIT.name().equals(detailResp.getStatus().name())) {
                log.info("批次号为[{}]的打批明细信息返回初始状态不作处理", loanTagBatchResp.getBatchNo());
                continue;
            }
            String status = TagStatusEnum.SUCCEED.name().equals(detailResp.getStatus().name()) ? TagBatchDetailStatusEnum.DONE.name() : TagBatchDetailStatusEnum.FAILED.name();
            TagBatchDetail tagBatchDetail = new TagBatchDetail();
            tagBatchDetail.setBatchNo(batchNo);
            tagBatchDetail.setStagePlanNo(detailResp.getStagePlanNo());
            tagBatchDetail.setMessage(detailResp.getMessage());
            tagBatchDetail.setStatus(status);
            tagBatchDetail.setTagDate(new Date());
            updateTagBatchDetails.add(tagBatchDetail);
            try {
                //推送失败监控
                if(!TagStatusEnum.SUCCEED.name().equals(detailResp.getStatus().name())) {
                    AoLogMonitorBo logMonitorBo = AoLogMonitorBo.builder()
                            .bizKey(AoLogMonitorEnum.PUSH_TAG_FAIL_ERROR.getValue())
                            .desc(AoLogMonitorEnum.PUSH_TAG_FAIL_ERROR.getDesc())
                            .batchNo(batchNo)
                            .tagType(detailResp.getTagType().name())
                            .build();
                    LogMonitorUtils.logMonitor(logMonitorBo);
                }
            } catch (Exception e) {
                log.error("print log exception",e);
            }
        }
        if (CollectionUtils.isNotEmpty(updateTagBatchDetails)) {
            // 更新打批明细信息状态
            int rows = tagBatchDetailMapper.updateStatusByStagePlanNo(updateTagBatchDetails);
            log.info("更新批次号为[{}]的打批明细信息状态成功影响{}行", TagBatchDetailStatusEnum.DONE.name(), rows);
        }
    }

    /**
     * 查询审核通过状态的打批信息
     *
     * @param queryCnt
     * @param tagBatchId
     * @return
     */
    private List<TagBatch> queryTagBatch(int queryCnt, Long tagBatchId) {
        TagBatchExample tagBatchExample = new TagBatchExample();
        tagBatchExample.setOrderByClause("id");
        tagBatchExample.setLimit(queryCnt);
        tagBatchExample.createCriteria().andIdGreaterThan(tagBatchId).andStatusEqualTo(TagBatchStatusEnum.APRROVED.name());
        return tagBatchMapper.selectByExampleWithBLOBs(tagBatchExample);
    }

    @AllArgsConstructor
    public static class LoanTagPush implements Callable<LoanTagBatchResp> {

        private TagBatch tagBatch;

        private List<String> orderNos;

        private LoanTagFeignClient loanTagFeignClient;

        private TagBatchDetailMapper tagBatchDetailMapper;

        private PushTagToOuterService pushTagToOuterService;

        private LoanTagGrayService loanTagGrayService;

        @Override
        public LoanTagBatchResp call() {
            // 批次号
            String batchNo = tagBatch.getBatchNo();
            // 查询打批明细信息
            List<TagBatchDetail> tagBatchDetails = tagBatchDetailMapper.selectByOrderNos(batchNo, orderNos);

            TagGroupEnum groupEnum = TagGroupEnum.valueOf(tagBatch.getTagGroup());
            if (LOAN_GROUP.contains(groupEnum)) {
                return pushToLoan(batchNo, tagBatchDetails);
            } else {
                return pushTagToOuterService.pushToOuter(tagBatch, tagBatchDetails,false);
            }
        }


        private LoanTagBatchResp pushToLoan(String batchNo, List<TagBatchDetail> tagBatchDetails) {
            LoanTagBatchResp loanTagBatchResp = null;
            try {
                LoanTagBatchReq batchReq = new LoanTagBatchReq();
                batchReq.setBatchNo(batchNo);
                batchReq.setBatchTime(tagBatch.getBatchTime());
                batchReq.setTagGroup(TagGroupEnum.valueOf(tagBatch.getTagGroup()));
                batchReq.setDetailReqs(Lists.newArrayList());
                // 构建分期标签信息
                loanTagBatchDetailBuild(batchReq, tagBatchDetails);
                loanTagBatchResp=loanTagGrayService.loanTag(batchReq);
//                    loanTagBatchResp = loanTagFeignClient.loanTag(batchReq);

            } catch (Exception e) {
                if (e instanceof HttpClientException) {
                    log.warn("Push tag to loan {} error", tagBatch.getBatchNo(), e);
                    HttpClientException exception = (HttpClientException) e;
                    String message = exception.getErrorResponse().getDeveloperMessage();
                    message = message == null ? "" : message;
                    return createResponse(tagBatch, tagBatchDetails, TagStatusEnum.FAILED, StringUtils.left(message, 200));
                }
                log.error("处理打批信息批次号[{}]推送任务异常", tagBatch.getBatchNo(), e);
            }
            return loanTagBatchResp;
        }

        private LoanTagBatchResp createResponse(TagBatch tagBatch, List<TagBatchDetail> tagBatchDetails, TagStatusEnum status, String message) {
            LoanTagBatchResp resp = new LoanTagBatchResp();
            resp.setTagGroup(TagGroupEnum.valueOf(tagBatch.getTagGroup()));
            resp.setBatchNo(tagBatch.getBatchNo());
            resp.setDetailResps(tagBatchDetails.stream().map(it -> {
                LoanTagBatchDetailResp detailResp = new LoanTagBatchDetailResp();
                detailResp.setStageOrderNo(it.getStageOrderNo());
                detailResp.setStagePlanNo(it.getStagePlanNo());
                detailResp.setStatus(status);
                detailResp.setMessage(message);
                return detailResp;
            }).collect(Collectors.toList()));
            return resp;
        }

        /**
         * 构建分期标签信息
         *
         * @param batchReq
         * @param tagBatchDetailList
         */
        private void loanTagBatchDetailBuild(LoanTagBatchReq batchReq, List<TagBatchDetail> tagBatchDetailList) {
            for (TagBatchDetail tagBatchDetail : tagBatchDetailList) {
                LoanTagBatchDetailReq detailReq = new LoanTagBatchDetailReq();
                detailReq.setStageOrderNo(tagBatchDetail.getStageOrderNo());
                detailReq.setStagePlan(tagBatchDetail.getStagePlan());
                detailReq.setStagePlanNo(tagBatchDetail.getStagePlanNo());
                detailReq.setTagType(TagTypeEnum.valueOf(tagBatchDetail.getTagType()));
                detailReq.setTagTime(tagBatchDetail.getTagDate());
                detailReq.setTagContent(tagBatchDetail.getTagContent());
                batchReq.getDetailReqs().add(detailReq);
            }
        }
    }
}
