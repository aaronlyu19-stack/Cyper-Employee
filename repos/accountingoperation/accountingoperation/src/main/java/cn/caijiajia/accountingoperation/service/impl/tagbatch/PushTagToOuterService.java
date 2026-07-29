package cn.caijiajia.accountingoperation.service.impl.tagbatch;

import cn.caijiajia.accountingoperation.bo.tag.TagBatchExtendBo;
import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.resp.tag.LoanTagBatchDetailResp;
import cn.caijiajia.accountingoperation.common.resp.tag.LoanTagBatchResp;
import cn.caijiajia.accountingoperation.constant.tag.TagTypeDetailEnum;
import cn.caijiajia.accountingoperation.domain.TagBatch;
import cn.caijiajia.accountingoperation.domain.TagBatchDetail;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.proxy.BankGatewayProxyServiceProxy;
import cn.caijiajia.accountingoperation.proxy.TagWorkOrderProxy;
import cn.caijiajia.bankgateway.common.req.LabelOrderInfoReq;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loanutil.util.more.preconditions.CheckTypesEnum;
import cn.caijiajia.loanutil.util.more.preconditions.ServerExceptionMaker;
import cn.caijiajia.standingbook.common.constants.assetlabel.AssetLabelEnum;
import cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum;
import cn.caijiajia.standingbook.common.req.assetlabel.AddAssetLabelDTO;
import cn.caijiajia.standingbook.common.req.assetlabel.AddAssetLabelListReq;
import cn.caijiajia.standingbook.feignclient.AssetLabelFeignClient;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 */
@Service
@Slf4j
public class PushTagToOuterService {
    @Autowired
    private AssetLabelFeignClient assetLabelFeignClient;
    @Autowired
    private BankGatewayProxyServiceProxy bankGatewayProxyServiceProxy;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private TagWorkOrderProxy tagWorkOrderProxy;
    /**
     * 推送
     * @param tagBatch
     * @param tagBatchDetails
     * @param isEnd
     * @return
     */
    public LoanTagBatchResp pushToOuter(TagBatch tagBatch, List<TagBatchDetail> tagBatchDetails, boolean isEnd) {
        try {
            TagGroupEnum group = TagGroupEnum.valueOf(tagBatch.getTagGroup());
            //获取标包含归属标
            if (group == TagGroupEnum.OBTAIN) {
                processObtain(tagBatch, tagBatchDetails,isEnd);
            } else {
                pushInvoke(tagBatch, group, tagBatchDetails,isEnd);
            }
            return createResponse(tagBatch, tagBatchDetails, TagStatusEnum.SUCCEED, "");
        } catch (Exception ex) {
            if (ex instanceof HttpClientException) {
                log.warn("Push tag to standing book {} error", tagBatch.getBatchNo(), ex);
                HttpClientException exception = (HttpClientException) ex;
                String message = exception.getErrorResponse().getDeveloperMessage();
                message = message == null ? "" : message;
                return createResponse(tagBatch, tagBatchDetails, TagStatusEnum.FAILED, StringUtils.left(message, 200));
            }
            throw ex;
        }
    }

    /**
     * 兼容获取标会自动生成归属标,在同一个批次上传，同一个审批流.
     */
    private void processObtain(TagBatch tagBatch, List<TagBatchDetail> tagBatchDetails,boolean isEnd) {
        List<TagBatchDetail> belongs = tagBatchDetails.stream()
                .filter(it -> {
                    TagTypeEnum tagTypeEnum = TagTypeEnum.valueOf(it.getTagType());
                    return TagGroupEnum.BELONG.getTagTypes().contains(tagTypeEnum);
                }).collect(Collectors.toList());
        List<TagBatchDetail> obtain = tagBatchDetails.stream()
                .filter(it -> {
                    TagTypeEnum tagTypeEnum = TagTypeEnum.valueOf(it.getTagType());
                    return TagGroupEnum.OBTAIN.getTagTypes().contains(tagTypeEnum);
                }).collect(Collectors.toList());
        pushInvoke(tagBatch, TagGroupEnum.OBTAIN, obtain, isEnd);
        pushInvoke(tagBatch, TagGroupEnum.BELONG, belongs, isEnd);
    }

    /**
     * 推送服务
     * @param tagBatch
     * @param groupEnum
     * @param tagBatchDetails
     * @param isEnd
     */
    private void pushInvoke(TagBatch tagBatch, TagGroupEnum groupEnum, List<TagBatchDetail> tagBatchDetails, boolean isEnd) {
        if(CollectionUtils.isEmpty(tagBatchDetails)){
            log.info("groupEnum = {}, isEnd = {}, tagBatch = {}",
                    JSON.toJSONString(groupEnum), isEnd, tagBatch.getBatchNo());
            return;
        }
        String batchNo = tagBatch.getBatchNo();
        List<String> stagePlanNoCollect = tagBatchDetails.stream().map(TagBatchDetail::getStagePlanNo).collect(Collectors.toList());
        log.info("groupEnum = {}, isEnd = {}, tagBatch = {}, tagBatchDetails = {}",
                JSON.toJSONString(groupEnum), isEnd, JSON.toJSONString(tagBatch), JSON.toJSONString(tagBatchDetails));
        // 因为该方法会被多线程调用，在日志中traceId会出现为空的情况，如果出现了问题，定位问题很困难，这里将订单号关键日志打印出来
        String logStr = String.format("batchNo = 【%s】, stagePlanNoCollect = 【%s】",batchNo, JSON.toJSONString(stagePlanNoCollect));

        Boolean syncDocking = tagBatch.getSyncDocking();
        AddAssetLabelListReq batchReq = new AddAssetLabelListReq();
        batchReq.setBatchNo(batchNo);
        batchReq.setOpUser(tagBatch.getUpdateBy());
        batchReq.setLabelType(convert(groupEnum));
        batchReq.setAssetLabelList(convert(tagBatch, tagBatchDetails));
        batchReq.setEndFlag(isEnd);
        batchReq.setSyncDocking(syncDocking);
        if (TagGroupEnum.OBTAIN.equals(groupEnum)) {
            TagBatchExtendBo tagBatchExtendBo = JSONObject.parseObject(tagBatch.getExtend(), TagBatchExtendBo.class);
            if (tagBatchExtendBo != null) {
                batchReq.setBankBatchNo(tagBatchExtendBo.getBankBatchNo());
                batchReq.setTotalAmount((long) tagBatchExtendBo.getBankBuybackAmount());
            }
        }

        /**
         * 当为回购标类型时候，需要控制流程走向：
         *  1.当选择结算标，且勾选“是否同步至docking”时，使用现有打标至台账后同步至docking打标流程。
         *  2.当选择结算标，且不勾选“是否同步至docking”时，使用新的docking打标流程。
         *  3.当选择资产标时，无论勾不勾选“是否同步至docking”，均使用新的台账打标流程。
         */
        String tagTypeDetail = tagBatch.getTagTypeDetail();
        TagTypeDetailEnum resolve = TagTypeDetailEnum.resolve(tagTypeDetail);
        boolean tagTypeDetailNotNull = resolve != null;
        // 条件2， 只推送到docking
        boolean pushDocking = tagTypeDetailNotNull && TagTypeDetailEnum.BUYBACK_SETTLE.matches(resolve) && !syncDocking;
        log.info("{}, pushDocking = {}, isEnd = {}", logStr, pushDocking, isEnd);
        if(pushDocking && isEnd){
            log.info("{}, 只推送到docking", logStr);
            // 订单号
            List<String> orderNoCollect = batchReq.getAssetLabelList().stream().map(AddAssetLabelDTO::getOrderNo).distinct().collect(Collectors.toList());
            TNQBillRespFeign byBills = tnqBillClientProxy.findByBills(orderNoCollect, RangeType.L);
            // 推送资金
            syncLabelOrderInfo(byBills, tagBatchDetails, batchNo);
            return;
        }

        // 条件3，推送到台账, 且标记不推送docking
        boolean pushStanDingBook = tagTypeDetailNotNull && TagTypeDetailEnum.BUYBACK_ASSETS.matches(resolve);
        log.info("{}, pushStanDingBook = {}", logStr, pushStanDingBook);
        if(pushStanDingBook){
            log.info("{}, 推送到台账, 且标记不推送docking", logStr);
            batchReq.setSyncDocking(false);
        }
        // 推送台账
        if(!pushDocking){
            pushStandingBook(batchReq);
            return;
        }
        log.info("{}, groupEnum = {}, isEnd = {}, 不推送", logStr,JSON.toJSONString(groupEnum), isEnd);
    }

    /**
     * 推送台帐
     * @param batchReq
     */
    private void pushStandingBook(AddAssetLabelListReq batchReq) {
        log.info("invokeStandingBook batchReq = {}", JSON.toJSONString(batchReq));
        assetLabelFeignClient.addLabelList(batchReq);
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

    private LabelTypeEnum convert(TagGroupEnum group) {
        if (group == TagGroupEnum.PROCESS) {
            return LabelTypeEnum.PROCESSING;
        }
        if (group == TagGroupEnum.HANDLE) {
            return LabelTypeEnum.HANDLED;
        }
        if (group == TagGroupEnum.OBTAIN) {
            return LabelTypeEnum.OBTAINED;
        }
        if (group == TagGroupEnum.OUT_TABLE) {
            return LabelTypeEnum.OUT_TABLE;
        }
        if (group == TagGroupEnum.BELONG) {
            return LabelTypeEnum.OWNED;
        }
        throw new ServerExceptionMaker().make(CheckTypesEnum.CHECK_ARGUMENT, "标签分组异常");
    }

    private List<AddAssetLabelDTO> convert(TagBatch tagBatch, List<TagBatchDetail> tagBatchDetails) {
        return tagBatchDetails.stream().map(it -> {
            AddAssetLabelDTO dto = new AddAssetLabelDTO();
            dto.setAssetBank(it.getBank());
            dto.setLendFundName(it.getLendFund());
            dto.setAssetId(it.getAssetId());
            dto.setOrderNo(it.getStageOrderNo());
            dto.setStageNo(it.getStagePlan());
            dto.setLabel(convertTagType(it.getTagType()));
            dto.setLabelAt(it.getTagDate());
            if (StringUtils.isNotBlank(it.getTagContent())) {
                TagContentData contentData = JSONObject.parseObject(it.getTagContent(), TagContentData.class);
                AddAssetLabelDTO.LabelAttribute attribute = new AddAssetLabelDTO.LabelAttribute();
                attribute.setAssignee(contentData.getSoldTo());
                attribute.setBuyBackAmount(contentData.getBuyBackAmount());
                attribute.setConsiderationRatio(contentData.getConsiderationRatio());
                attribute.setProjectName(contentData.getProjectName());
                attribute.setOwnedLabel(contentData.getOwnedLabel());
                dto.setLabelAttribute(attribute);
            }
            return dto;
        }).collect(Collectors.toList());
    }

    public static AssetLabelEnum convertTagType(String groupEnum) {
        //台账的标签枚举一致
        return AssetLabelEnum.valueOf(groupEnum);
    }

    /**
     * 回购标签推送docking
     * @param byBills 订单分期列表
     * @param tagBatchDetails 打标明细
     * @param batchNo 批次号
     */
    public void syncLabelOrderInfo(TNQBillRespFeign byBills, List<TagBatchDetail> tagBatchDetails, String batchNo) {
        log.info("syncLabelOrderInfo()，tagBatchDetails = {}", JSON.toJSONString(tagBatchDetails));
        Map<String, LoanInfoNewItemFeign> orderNoMap = byBills.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, Function.identity()));

        Map<String, List<TagBatchDetail>> assetIdCollect1 = tagBatchDetails.stream().collect(Collectors.groupingBy(TagBatchDetail::getAssetId));
        // 更新batchSerial
        assetIdCollect1.forEach((assetId, list) -> {
            Map<String, List<TagBatchDetail>> batchSerialCollected = list.stream().collect(Collectors.groupingBy(e-> StringUtils.defaultIfEmpty(e.getBatchSerial(), "")));
            batchSerialCollected.forEach((batchSerial, currentTagBatchDetails) -> {
                // batchSerial为空，第一次推送
                if (StringUtils.isBlank(batchSerial)) {
                    batchSerial = UUID.randomUUID().toString();
                    // TagBatchDetail保存batchSerial
                    tagWorkOrderProxy.updateTagBatchDetail(currentTagBatchDetails, batchSerial);
                }
            });
        });
        // 推送
        assetIdCollect1.forEach((assetId, list) -> {
            Map<String, List<TagBatchDetail>> batchSerialCollected = list.stream().collect(Collectors.groupingBy(TagBatchDetail::getBatchSerial));
            batchSerialCollected.forEach((batchSerial, currentTagBatchDetails) -> {
                // 推动资方 batchNo+batchSerial
               syncLabelOrderInfoByBatchSerial(currentTagBatchDetails, batchNo, batchSerial, assetId, orderNoMap);

            });
        });
    }


    /**
     * 推送给资金方 batchNo+batchSerial
     * @param tagBatchDetails
     * @param batchNo
     * @param batchSerial
     * @param assetId
     * @param orderNoMap
     */
    private void syncLabelOrderInfoByBatchSerial(List<TagBatchDetail> tagBatchDetails, String batchNo, String batchSerial, String assetId, Map<String, LoanInfoNewItemFeign> orderNoMap) {
        // 分期号排序
        List<TagBatchDetail> collect = tagBatchDetails.stream().sorted(Comparator.comparing(TagBatchDetail::getStagePlan)).collect(Collectors.toList());
        LabelOrderInfoReq req = new LabelOrderInfoReq();
        req.setBank(tagBatchDetails.get(0).getBank());
        req.setAssetId(assetId);
        req.setBatchNo(batchNo);
        req.setBizSerial(batchSerial);
        List<LabelOrderInfoReq.LabelPlan> labelPlanList = new ArrayList<>();
        collect.forEach(tagBatchDetail -> {
            String stageOrderNo = tagBatchDetail.getStageOrderNo();
            TagContentData contentData = JSONObject.parseObject(tagBatchDetail.getTagContent(), TagContentData.class);

            LabelOrderInfoReq.LabelPlan labelPlan = new LabelOrderInfoReq.LabelPlan();
            labelPlan.setUid(orderNoMap.get(stageOrderNo).getUid());
            labelPlan.setStageOrderNo(stageOrderNo);
            labelPlan.setStageNo(tagBatchDetail.getStagePlan());
            labelPlan.setLabelAmount(contentData.getBuyBackAmount());
            labelPlan.setLabelDate(tagBatchDetail.getTagDate());
            labelPlan.setLabelType(PushTagToOuterService.convertTagType(tagBatchDetail.getTagType()));
            labelPlanList.add(labelPlan);
            req.setLabelPlanList(labelPlanList);
        });
        log.info("syncLabelOrderInfo = {}", JSON.toJSONString(req));
        bankGatewayProxyServiceProxy.syncLabelOrderInfo(req);
    }
}
