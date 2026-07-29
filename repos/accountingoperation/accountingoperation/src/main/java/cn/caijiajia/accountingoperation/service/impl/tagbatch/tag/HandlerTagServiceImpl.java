package cn.caijiajia.accountingoperation.service.impl.tagbatch.tag;

import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.bo.tag.TagDataBo;
import cn.caijiajia.accountingoperation.bo.tag.TagDataRecordBo;
import cn.caijiajia.accountingoperation.bo.tag.TagJudgeBo;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.ExceedStatus;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.domain.TagBatchDetail;
import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum.FPN_SET;
import static cn.caijiajia.accountingoperation.util.ExcelToolUtil.getCellValue;

/**
 * 处置标相关逻辑
 * create date: 2020/9/8
 * @author yuzhimin
 */
@Component
public class HandlerTagServiceImpl extends AbstractMarkTag {

    //assetId
    private static final int ASSET_ID_INDEX = 0;
    //订单号
    private static final int ORDER_NO_INDEX = 1;
    //处置标类型
    private static final int TAG_TYPE_INDEX = 2;
    //受让方
    private static final int SOLD_TO_INDEX = 3;
    //项目编号
    private static final int PROJECT_NAME_INDEX = 4;
    //打标日期
    private static final int TAG_DATE_INDEX = 5;
    //待出让状态
    private static final String PRE_SOLD = "PRE_SOLD";

    @Override
    public List<TagDataRecord> getUploadRecordList(Row row, String batchNo, String tagTypeDetail) {
        //抵押、解抵押时不处理
        if (isMortageOrReleaseMortage(row)) {
            return Lists.emptyList();
        }

        TagDataRecordBo record = super.buildBaseTagDataRecord(getCellValue(row.getCell(ASSET_ID_INDEX)),
                getCellValue(row.getCell(ORDER_NO_INDEX)),
                getCellValue(row.getCell(TAG_TYPE_INDEX)),
                getCellValue(row.getCell(TAG_DATE_INDEX)));
        record.setTagExtend(JSON.toJSONString(getTagContent(row)));
        record.setBatchNo(batchNo);
        record.setTagGroup(TagGroupEnum.HANDLE.name());

        return this.validTagRecordList(record, tagTypeDetail, false);
    }

    @Override
    public List<TagDataRecord> validTagRecordList(TagDataRecordBo record, String tagTypeDetail, boolean isReValidate) {
        TagJudgeBo tagJudgeBo = this.checkDataAndAddErrMsg(record);
        super.setHandleResult(record, tagJudgeBo);
        return Lists.newArrayList(record);
    }

    @Override
    public TagJudgeBo checkDataAndAddErrMsg(TagDataRecordBo record) {
        StringBuilder sb = new StringBuilder();
        TagJudgeBo tagJudgeBo = new TagJudgeBo();

        super.checkNullParamAndAddErrMsg(sb, record);

        TnqBillRespFeignV2 stageOrdersResp = super.getAndCheckStageOrder(record, sb);
        List<LoanTermNewItemFeignV2> planInfoList = Lists.newArrayList();
        if (stageOrdersResp != null && CollectionUtils.isNotEmpty(stageOrdersResp.getLoanList())) {
            LoanInfoNewItemFeignV2 info = stageOrdersResp.getLoanList().get(0);
            planInfoList = info.getTermList();
        }

        //抵押标签只能变更为解抵押标签
        boolean isMortgage = false;
        if (CollectionUtils.isNotEmpty(planInfoList)) {
            isMortgage = planInfoList.stream().allMatch(it -> TagTypeEnum.MORTGAGE.name().equals(it.getHandleTagType()));
            //未结清的出让标需要校验打完待出让
            this.checkPreSoldStatusIfSoldAndAppendErrMsg(sb, record, planInfoList);
        }

        boolean flag = TagTypeEnum.RELEASE_MORTGAGE.name().equals(record.getTagType());
        if (isMortgage && !flag) {
            sb.append(Constants.MORTGAGE_ONLY_CHANGE_RELEASE_MORTGAGE);
        }else {
            //查询台帐获取资产标信息
            AssetLabelDTO assetLabelDTO = queryAssetLabelInfo(record.getOrderNo(), record.getAssetId());

            TagContentData tagContentData = JSONObject.parseObject(record.getTagExtend(), TagContentData.class);
            if (TagTypeEnum.SOLD.name().equals(record.getTagType())
                    && StringUtils.isBlank(tagContentData.getSoldTo())) {
                sb.append(Constants.TAG_SOLDTO_ERROR);
            }

            if (TagTypeEnum.ABS.name().equals(record.getTagType())
                    && StringUtils.isBlank(tagContentData.getProjectName())) {
                sb.append(Constants.TAG_PROJECTNO_ERROR);
            }
            checkTagDateAndAppendErrMsg(record.getTagDate(), sb);
            checkTagTypeAndAppendErrMsg(TagGroupEnum.HANDLE, record.getTagType(), sb);
            judgeSold(record, stageOrdersResp, sb);
            judgeFpn(record, stageOrdersResp, sb, assetLabelDTO);
            judgeAbs(record, stageOrdersResp, sb, assetLabelDTO);
            judgeAbsRevert(record, stageOrdersResp, sb);
            judgeMortgage(record, stageOrdersResp, sb, assetLabelDTO);
            releaseJudgeMortgage(record, stageOrdersResp, sb);
            judgeLitigation(record, stageOrdersResp, sb, assetLabelDTO);
        }
        buildBaseCommon(tagJudgeBo, stageOrdersResp, sb);
        tagJudgeBo.setTagExtend(super.getTagExtend(stageOrdersResp, tagJudgeBo));
        //受让方，项目编号
        tagJudgeBo.setTagExtend(this.gethandleTagExtend(tagJudgeBo.getTagExtend(), record.getTagExtend()));
        return tagJudgeBo;
    }

    /**
     * 判断fpn
     * 1. 订单结清
     *
     * @param record
     * @param stageOrdersResp
     * @param sb
     * @param assetLabelDTO
     */
    private void judgeFpn(TagDataRecordBo record, TnqBillRespFeignV2 stageOrdersResp, StringBuilder sb, AssetLabelDTO assetLabelDTO) {
        if(stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getLoanList())){
            return;
        }
        if (!TagTypeEnum.FPN_END.name().equals(record.getTagType())) {
            return;
        }
        if (!StringUtils.equals(StageOrderStatus.PAY_OFF.name(), OrderStatusConverter.loanCore2LoanOrderStatusV2(stageOrdersResp.getLoanList().get(0))))
            sb.append(Constants.LITIG_UN_PAY_OFF);

        if (Objects.nonNull(assetLabelDTO)) {
            if (!FPN_SET.contains(assetLabelDTO.getProcessingLabel())) {
                sb.append(Constants.FPN_PROCESS_TAG_NOT_EXIST);
            }
        }

    }

    /**
     * 出让需要校验分期为待出让
     * @param sb
     * @param record
     */
    private void checkPreSoldStatusIfSoldAndAppendErrMsg(StringBuilder sb, TagDataRecord record,
                                                         List<LoanTermNewItemFeignV2> planInfoList) {
        if (!TagTypeEnum.SOLD.name().equals(record.getTagType())) {
            return;
        }

        planInfoList.stream().filter(f->!PAY_OFFS.contains(f.getTermStatus().name())).forEach(planInfo -> {
            if (!TagTypeEnum.PRE_SOLD.name().equals(planInfo.getProcessTagType())) {
                sb.append(Constants.PROCESS_TAG_VALIDATE);
            }
        });

        planInfoList.stream().filter(f->!PAY_OFFS.contains(f.getTermStatus().name())).forEach(planInfo -> {
            if (TagTypeEnum.SOLD.name().equals(planInfo.getHandleTagType())) {
                sb.append(Constants.PROCESS_HANDLE_TABLE_VALIDATE);
            }
        });
    }

    @Override
    public TagDataBo checkTagBatchDetail(TagBatchDetail tagBatchDetail, String tagTypeDetail, boolean isApproved) {
        TagDataRecordBo tagDataRecord = new TagDataRecordBo();
        tagDataRecord.setAssetId(tagBatchDetail.getAssetId());
        tagDataRecord.setOrderNo(tagBatchDetail.getStageOrderNo());
        tagDataRecord.setTagType(tagBatchDetail.getTagType());
        if (!Objects.isNull(tagBatchDetail.getTagDate())) {
            tagDataRecord.setTagDate(DateUtil.convert2Str(tagBatchDetail.getTagDate(), FORMAT_DATE));
        }
        tagDataRecord.setTagExtend(tagBatchDetail.getTagContent());
        TagJudgeBo tagJudgeBo = this.checkDataAndAddErrMsg(tagDataRecord);
        super.setHandleResult(tagDataRecord, tagJudgeBo);
        return TagDataBo.builder()
                .tagDataRecord(tagDataRecord)
                .build();

    }

    /**
     * 是否抵押或者解抵押
     * @param row
     * @return
     */
    private boolean isMortageOrReleaseMortage(Row row) {
        String tagType = getCellValue(row.getCell(TAG_TYPE_INDEX));
        if (TagTypeEnum.MORTGAGE.name().equals(tagType)
                ||TagTypeEnum.RELEASE_MORTGAGE.name().equals(tagType)) {
            return true;
        }
        return false;
    }

    /**
     * 获取标签内容
     * @param row
     * @return
     */
    private TagContentData getTagContent(Row row) {
        TagContentData tagContentData = new TagContentData();
        tagContentData.setSoldTo(getCellValue(row.getCell(SOLD_TO_INDEX)));
        tagContentData.setProjectName(getCellValue(row.getCell(PROJECT_NAME_INDEX)));
        return tagContentData;
    }

    /**
     * 判断抵押
     * @param handle
     * @param stageOrdersResp
     * @param sb
     */
    private void judgeMortgage(TagDataRecord handle, TnqBillRespFeignV2 stageOrdersResp, StringBuilder sb, AssetLabelDTO assetLabelDTO) {
        if(stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getLoanList())){
            return;
        }
        if (TagTypeEnum.MORTGAGE.name().equals(handle.getTagType())) {
            LoanInfoNewItemFeignV2 info = stageOrdersResp.getLoanList().get(0);
            List<LoanTermNewItemFeignV2> planInfoList = info.getTermList();
            //状态为待出让、诉讼中、已判决或者核销标状态为已核销时，不能打抵押标
            Set<String> unexpectedType = Sets.newHashSet(TagTypeEnum.PRE_SOLD.name(), TagTypeEnum.LITIGATION.name(), TagTypeEnum.ADJUDICATED.name());
            if (CollectionUtils.isNotEmpty(planInfoList) && planInfoList.stream().anyMatch(it -> unexpectedAbs(it, unexpectedType))) {
                sb.append(Constants.MORTGAGE_UNEXPECTED_PRE);
                return;
            }
            if(assetLabelDTO != null && TagTypeEnum.OUT_TABLE.name().equals(assetLabelDTO.getWriteOffLabel())){
                sb.append(Constants.MORTGAGE_UNEXPECTED_PRE);
                return;
            }
            Set<String> handleSet = Sets.newHashSet(TagTypeEnum.SOLD.name(), TagTypeEnum.ABS.name());
            if (CollectionUtils.isNotEmpty(planInfoList)) {
                //当处置标状态为出让或abs时，资产无法打上“抵押”标签
                if(planInfoList.stream().allMatch(it -> handleSet.contains(it.getHandleTagType()))){
                    sb.append(Constants.HANDLE_SOLD_ABS);
                    return;
                }
                //当所有的分期计划还款本金都为已还清时，不能打抵押标
                if(planInfoList.stream().map(LoanTermNewItemFeignV2::getBnpList)
                        .flatMap(Collection::stream).filter(f->f.getBnpType().equals(BnpTypeEnum.PRINCIPAL.getBnpType()))
                        .allMatch(it->it.getUnpaidAmt() <=0)){
                    sb.append(Constants.MORTGAGE_PAY_OFF);
                    return;
                }
            }
        }
    }

    /**
     * 判断解抵押
     * @param handle
     * @param stageOrdersResp
     * @param sb
     */
    private void releaseJudgeMortgage(TagDataRecord handle, TnqBillRespFeignV2 stageOrdersResp, StringBuilder sb) {
        if(stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getLoanList())){
            return;
        }
        if (TagTypeEnum.RELEASE_MORTGAGE.name().equals(handle.getTagType())) {
            List<LoanTermNewItemFeignV2> planInfoList = stageOrdersResp.getLoanList().get(0).getTermList();
            boolean match = planInfoList.stream().allMatch(it -> {
                String handType = it.getHandleTagType() == null ? "" : it.getHandleTagType();
                return handType.equals(TagTypeEnum.MORTGAGE.name());
            });
            if(!match){
                sb.append(Constants.RELEASE_MORTGAGE);
            }
        }
    }

    /**
     * 判断sold
     * @param handle
     * @param stageOrdersResp
     * @param sb
     */
    private void judgeSold(TagDataRecord handle, TnqBillRespFeignV2 stageOrdersResp, StringBuilder sb) {
        if(stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getLoanList())){
            return;
        }
        if (TagTypeEnum.SOLD.name().equals(handle.getTagType())) {
            List<LoanTermNewItemFeignV2> planInfoList = stageOrdersResp.getLoanList().get(0).getTermList();
            //当所有的分期计划还款本金都为已还清时，不能打SOLD标
            if(planInfoList.stream().map(LoanTermNewItemFeignV2::getBnpList)
                    .flatMap(Collection::stream).filter(f->f.getBnpType().equals(BnpTypeEnum.PRINCIPAL.getBnpType()))
                    .allMatch(it->it.getUnpaidAmt() <=0)){
                sb.append(Constants.SOLD_PAY_OFF);
                return;
            }
        }
    }

    /**
     * 诉讼完成标校验
     * @param handle
     * @param stageOrdersResp
     * @param sb
     */
    private void judgeLitigation(TagDataRecord handle, TnqBillRespFeignV2 stageOrdersResp, StringBuilder sb, AssetLabelDTO assetLabel) {
        if(stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getLoanList())){
            return;
        }
        if (TagTypeEnum.LITIGATION_FINISH.name().equals(handle.getTagType())) {
            List<LoanTermNewItemFeignV2> planInfoList = stageOrdersResp.getLoanList().get(0).getTermList();
            //订单已结清才能打诉讼完成标
            if(!planInfoList.stream().map(LoanTermNewItemFeignV2::getBnpList)
                    .flatMap(Collection::stream).filter(f->f.getBnpType().equals(BnpTypeEnum.PRINCIPAL.getBnpType()))
                    .allMatch(it->it.getUnpaidAmt() <=0)){
                sb.append(Constants.LITIG_UN_PAY_OFF);
                return;
            }
            //过程标为诉讼中才能打诉讼完成标
            if(assetLabel != null && !TagTypeEnum.LITIGATION.name().equals(assetLabel.getProcessingLabel())) {
                sb.append(Constants.LITIG_PROCESS_VALIDATE);
                return;
            }
        }
    }

    /**
     * 判断abs
     * @param handle
     * @param stageOrdersResp
     * @param sb
     */
    private void judgeAbs(TagDataRecord handle, TnqBillRespFeignV2 stageOrdersResp, StringBuilder sb, AssetLabelDTO assetLabelDTO) {
        if(stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getLoanList())){
            return;
        }
        if (TagTypeEnum.ABS.name().equals(handle.getTagType())) {
            LoanInfoNewItemFeignV2 info = stageOrdersResp.getLoanList().get(0);
            List<LoanTermNewItemFeignV2> planInfoList = info.getTermList();
            if (!"FOCUS_LOAN".equals(info.getBank())) {
                sb.append(Constants.BANK_NOT_FOCUS_LOAN);
                return;
            }
            for (LoanTermNewItemFeignV2 planInfo : planInfoList) {
                if (!ExceedStatus.M0.getDescription().equals(planInfo.getExceedStatus())) {
                    sb.append(Constants.ABS_EXCEED_STATUS_NOT_M0);
                    return;
                }
            }
            //当所有的分期计划还款本金都为已还清时，不能打ABS标
            if(planInfoList.stream().map(LoanTermNewItemFeignV2::getBnpList)
                    .flatMap(Collection::stream).filter(f->f.getBnpType().equals(BnpTypeEnum.PRINCIPAL.getBnpType()))
                    .allMatch(it->it.getUnpaidAmt() <=0)){
                sb.append(Constants.ABS_PAY_OFF);
                return;
            }
            //状态为待出让、诉讼中、已判决或者核销标状态为已核销时，不能打ABS标
            Set<String> unexpectedType = Sets.newHashSet(TagTypeEnum.PRE_SOLD.name(),
                                                         TagTypeEnum.LITIGATION.name(),
                                                         TagTypeEnum.ADJUDICATED.name());
            if (planInfoList.stream().anyMatch(it -> unexpectedAbs(it, unexpectedType))) {
                sb.append(Constants.ABS_UNEXPECTED_PRE);
                return;
            }
            if(assetLabelDTO != null && TagTypeEnum.OUT_TABLE.name().equals(assetLabelDTO.getWriteOffLabel())){
                sb.append(Constants.ABS_UNEXPECTED_PRE);
                return;
            }

        }
    }

    /**
     * 判断是否未预期的abs类型
     * @param planInfo
     * @param unexpectedType
     * @return
     */
    private boolean unexpectedAbs(LoanTermNewItemFeignV2 planInfo,Set<String> unexpectedType){
        String processType = planInfo.getProcessTagType() == null ? "" : planInfo.getProcessTagType();
        return unexpectedType.contains(processType);
    }

    /**
     * 判断abs撤销
     * @param handle
     * @param stageOrdersResp
     * @param sb
     */
    private void judgeAbsRevert(TagDataRecord handle, TnqBillRespFeignV2 stageOrdersResp, StringBuilder sb) {
        if(stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getLoanList())){
            return;
        }
        if (TagTypeEnum.ABS_REVERT.name().equals(handle.getTagType())) {
            List<LoanTermNewItemFeignV2> planInfoList = stageOrdersResp.getLoanList().get(0).getTermList();
            boolean match = planInfoList.stream().allMatch(it -> {
                String handType = it.getHandleTagType() == null ? "" : it.getHandleTagType();
                return handType.equals(TagTypeEnum.ABS.name());
            });
            if(!match){
                sb.append(Constants.ABS_REVERT);
            }
        }
    }

    /**
     * 扩展赋值
     * SoldTo,ProjectName
     * @param tagExtend
     * @param extend
     * @return
     */
    private String gethandleTagExtend(String tagExtend, String extend) {
        TagContentData temp = JSONObject.parseObject(extend, TagContentData.class);
        TagContentData tagContentData = JSONObject.parseObject(tagExtend, TagContentData.class);
        tagContentData.setSoldTo(temp.getSoldTo());
        tagContentData.setProjectName(temp.getProjectName());
        return JSON.toJSONString(tagContentData);
    }
}
