package cn.caijiajia.accountingoperation.service.impl.tagbatch.tag;

import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.bo.tag.TagDataRecordBo;
import cn.caijiajia.accountingoperation.bo.tag.TagJudgeBo;
import cn.caijiajia.accountingoperation.bo.tag.TagDataBo;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.tag.TagTypeDetailEnum;
import cn.caijiajia.accountingoperation.domain.TagBatchDetail;
import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.accountingoperation.util.MathUtils;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.accountingoperation.util.ExcelToolUtil.getCellValue;

/**
 * 获取标处理
 * create date: 2020/9/8
 * @author yuzhimin
 */
@Slf4j
@Component
public class ObtainTagServiceImpl extends AbstractMarkTag {

    //assetId
    private static final int ASSET_ID_INDEX = 0;
    //订单号
    private static final int ORDER_NO_INDEX = 1;
    //分期期数
    private static final int STGE_PLAN_INDEX = 2;
    //获取标类型
    private static final int TAG_TYPE_INDEX = 3;
    //对价比例
    private static final int CONSIDERATION_RATIO_INDEX = 4;
    //回购/受让金额
    private static final int BUY_BACK_AMT_INDEX = 5;
    //打标日期
    private static final int TAG_DATE_INDEX = 6;

    @Override
    public List<TagDataRecord> getUploadRecordList(Row row, String batchNo, String tagTypeDetail) {
        TagDataRecordBo record = super.buildBaseTagDataRecord(getCellValue(row.getCell(ASSET_ID_INDEX)),
                getCellValue(row.getCell(ORDER_NO_INDEX)),
                getCellValue(row.getCell(TAG_TYPE_INDEX)),
                getCellValue(row.getCell(TAG_DATE_INDEX)));
        record.setTagGroup(TagGroupEnum.OBTAIN.name());
        record.setBatchNo(batchNo);

        Integer stagePlan = Integer.valueOf(getCellValue(row.getCell(STGE_PLAN_INDEX)));
        record.setStagePlan(stagePlan == null ? null : Integer.valueOf(stagePlan));

        record.setTransAmountObj(getCellValue(row.getCell(BUY_BACK_AMT_INDEX)));
        record.setConsiderationRate(getCellValue(row.getCell(CONSIDERATION_RATIO_INDEX)));

        return this.validTagRecordList(record, tagTypeDetail, false);
    }

    @Override
    public List<TagDataRecord> validTagRecordList(TagDataRecordBo record, String tagTypeDetail, boolean isReValidate) {
        TagJudgeBo tagJudgeBo = this.checkData(record, record.getTransAmountObj(), record.getConsiderationRate(), tagTypeDetail, false);
        record.setTagExtend(tagJudgeBo.getTagExtend());
        setHandleResult(record, tagJudgeBo);
        return Lists.newArrayList(record);
    }

    @Override
    public TagJudgeBo checkDataAndAddErrMsg(TagDataRecordBo record) {
        return null;
    }

    /**
     *
     * @param record
     * @param buyBackAmount
     * @param considerationRatio
     * @param tagTypeDetail 回购标签类型：资产，结算
     * @param isApproved 审批通过标示，bpm流程审批通过，会处理record表成功记录
     * @return
     */
    public TagJudgeBo checkData(TagDataRecord record, String buyBackAmount, String considerationRatio, String tagTypeDetail, boolean isApproved) {
        TagJudgeBo tagJudgeBo = new TagJudgeBo();
        StringBuilder sb = new StringBuilder();

        //校验数据
        super.checkNullParamAndAddErrMsg(sb, record);
        this.checkStageNoAndAppendErrMsg(sb, record);
        this.checkTagDateAndAppendErrMsg(record.getTagDate(), sb);
        this.checkTagTypeAndAppendErrMsg(TagGroupEnum.OBTAIN, record.getTagType(), sb);

        Integer considerationRate = this.getConsiderationRate(considerationRatio, record.getTagType(), sb, tagTypeDetail);
        Integer bAmount = this.amountRule(buyBackAmount, record.getTagType(), sb, tagTypeDetail);
        TnqBillRespFeignV2 stageOrdersResp = orderInfoRule(record, sb);

        AssetLabelDTO assetLabelDTO = queryAssetLabelInfo(record.getOrderNo(), record.getAssetId(), record.getStagePlan());
        judgeCompensate(record, sb, assetLabelDTO, tagTypeDetail, isApproved);
        judgeBugBack(record, sb, assetLabelDTO, tagTypeDetail, isApproved);
        judgeTransfer(record, sb, assetLabelDTO, tagTypeDetail, isApproved);

        super.buildBaseCommon(tagJudgeBo, stageOrdersResp, sb);
        tagJudgeBo.setBuyBackAmount(bAmount);
        tagJudgeBo.setConsiderationRatio(considerationRate);

        tagJudgeBo.setTransAmountObj(buyBackAmount);
        tagJudgeBo.setConsiderationRate(considerationRatio);
        tagJudgeBo.setStagePlan(record.getStagePlan());
        tagJudgeBo.setTagExtend(this.getObtainTagExtend(tagJudgeBo, stageOrdersResp, record.getStagePlan()));
        return tagJudgeBo;
    }

    @Override
    public TagDataBo checkTagBatchDetail(TagBatchDetail tagBatchDetail, String tagTypeDetail, boolean isApproved) {
        TagDataRecord tagDataRecord = new TagDataRecord();
        tagDataRecord.setAssetId(tagBatchDetail.getAssetId());
        tagDataRecord.setOrderNo(tagBatchDetail.getStageOrderNo());
        tagDataRecord.setStagePlanNo(tagBatchDetail.getStagePlanNo());
        tagDataRecord.setTagType(tagBatchDetail.getTagType());
        if (!Objects.isNull(tagBatchDetail.getTagDate())) {
            tagDataRecord.setTagDate(DateUtil.convert2Str(tagBatchDetail.getTagDate(), FORMAT_DATE));
        }
        tagDataRecord.setTagExtend(tagBatchDetail.getTagContent());
        tagDataRecord.setStagePlan(tagBatchDetail.getStagePlan());
        TagContentData contentData = JSONObject.parseObject(tagBatchDetail.getTagContent(), TagContentData.class);
        TagJudgeBo tagJudgeBo = this.checkData(tagDataRecord,
                                                           contentData.getBuyBackAmount().toString(),
                                                           contentData.getConsiderationRatio().toString(), tagTypeDetail, isApproved);
        setHandleResult(tagDataRecord, tagJudgeBo);
        boolean isValidPass = false;
        if (Constants.TAG_APPLY_SUCCESS.equals(tagDataRecord.getHandleStatus())) {
            isValidPass = true;
        }
        return TagDataBo.builder()
                .tagDataRecord(tagDataRecord)
                .lendFundCode(tagJudgeBo.getLendFundCode())
                .validateTrue(isValidPass)
                .build();
    }

    /**
     * 扩展赋值
     * ConsiderationRatio,BuyBackAmount
     * @param judgeBo
     * @return
     */
    private String getObtainTagExtend(TagJudgeBo judgeBo, TnqBillRespFeignV2 stageOrdersResp, Integer stageNo) {
        TagContentData tagContentData = new TagContentData();
        if (stageOrdersResp != null && stageOrdersResp.getLoanList().size() > 0) {
            LoanTermNewItemFeignV2 planInfo = stageOrdersResp.getLoanList().stream()
                    .map(LoanInfoNewItemFeignV2::getTermList)
                    .flatMap(Collection::stream).filter(f-> f.getTermNo().equals(stageNo.toString())).findFirst().orElse(null);
            //保存订单未还金额
            tagContentData.setLeftPrincipal(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.PRINCIPAL.getBnpType()));
            tagContentData.setLeftFee(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.INTEREST.getBnpType()));
            tagContentData.setLeftWarrantyFee(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.GUARANTEE_FEE.getBnpType()));
            tagContentData.setLeftInterest(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.PENALTY.getBnpType()));
            tagContentData.setLeftLateFee(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.LATE_FEE.getBnpType()));
        }
        //获取归属方
        tagContentData.setOwnedLabel(super.getOwnedLabel(judgeBo.getBank(), judgeBo.getAssetId(), judgeBo.getLendFundCode()));

        tagContentData.setConsiderationRatio(judgeBo.getConsiderationRatio());
        tagContentData.setBuyBackAmount(judgeBo.getBuyBackAmount());
        tagContentData.setTransAmountObj(judgeBo.getTransAmountObj());
        tagContentData.setConsiderationRate(judgeBo.getConsiderationRate());
        return JSON.toJSONString(tagContentData);
    }

    /**
     * 回购金额判断
     * @param transAmountObj
     * @param tagType
     * @param errorMap
     * @return
     */
    private Integer amountRule(String transAmountObj, String tagType, StringBuilder errorMap, String tagTypeDetail) {
        //代偿标不做必传校验
        if(StringUtils.isBlank(transAmountObj) && !Objects.equals(tagType, TagTypeEnum.COMPENSATE.name())){
            //回购标，当标签为结算标时，对价比例和回购金额字段为必填项。当标签为资产标时，对价比例和回购金额字段为非必填项
            if(Objects.equals(tagType, TagTypeEnum.BUYBACK.name()) && TagTypeDetailEnum.BUYBACK_ASSETS.getValue().equals(tagTypeDetail)) {
                return null;
            }
            errorMap.append(blank(Constants.TAG_BUYBACK));
            return null;
        }

        if(StringUtils.isNotBlank(transAmountObj)) {
            try {
                if (!AccountingOperationUtil.isNumber(transAmountObj)) {
                    errorMap.append(transAmountObj)
                            .append(Constants.TAG_AMOUNT_TWO_PLACE_ERROR);
                    return null;
                }
                return MathUtils.yuanStr2FenInteger(transAmountObj);
            } catch (Exception e) {
                errorMap.append(transAmountObj)
                        .append(Constants.TAG_AMOUNT_ERROR);
            }
        }
        return null;
    }

    private TnqBillRespFeignV2 orderInfoRule(TagDataRecord obtainTagBo, StringBuilder sb) {
        String orderNO = obtainTagBo.getOrderNo();
        Integer stagePlan = obtainTagBo.getStagePlan();
        if (StringUtils.isBlank(orderNO)) {
            return null;
        }

        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(Lists.newArrayList(orderNO));
        tnqBillReqFeign.setRange(RangeType.T.name());
        TnqBillRespFeignV2 respFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        if (respFeignV2 == null
                || CollectionUtils.isEmpty(respFeignV2.getLoanList())
                || !orderNO.equals(respFeignV2.getLoanList().get(0).getBillNo())) {
            sb.append(Constants.TAG_ORDER_NOT_FOUND);
        } else {
            LoanInfoNewItemFeignV2 ordersInfo = respFeignV2.getLoanList().get(0);
            if (stagePlan != null) {
                LoanTermNewItemFeignV2 planInfo = null;
                for (LoanTermNewItemFeignV2 info : ordersInfo.getTermList()) {
                    if (stagePlan.toString().equals(info.getTermNo())) {
                        obtainTagBo.setStagePlanNo(info.getTermId());
                        planInfo = info;
                        break;
                    }
                }

                if (planInfo == null) {
                    sb.append(Constants.STAGE_PLAN_NOT_FOUND);
                }
            }
            obtainTagBo.setAssetId(respFeignV2.getLoanList().get(0).getAssetId());
        }
        return respFeignV2;
    }

    /**
     * 校验分期
     * @param sb
     * @param record
     * @return
     */
    private boolean checkStageNoAndAppendErrMsg(StringBuilder sb, TagDataRecord record) {
        boolean result = false;
        if (record.getStagePlan() == null) {
            result = true;
            sb.append(blank(Constants.STAGE_PLAN_PERIOD));
        }
        return result;
    }

    /**
     * 获取对价比例
     * @param considerationRate
     * @param tagType
     * @param errorMap
     * @return
     */
    private Integer getConsiderationRate(String considerationRate, String tagType, StringBuilder errorMap, String tagTypeDetail) {
        //代偿标不做必传校验
        if(StringUtils.isBlank(considerationRate) && !Objects.equals(tagType, TagTypeEnum.COMPENSATE.name())){
            //回购标，当标签为结算标时，对价比例和回购金额字段为必填项。当标签为资产标时，对价比例和回购金额字段为非必填项
            if(Objects.equals(tagType, TagTypeEnum.BUYBACK.name()) && TagTypeDetailEnum.BUYBACK_ASSETS.getValue().equals(tagTypeDetail)) {
                return null;
            }
            errorMap.append(blank(Constants.TAG_CONSIDERATION));
            return null;
        }

        Integer value = null;
        if (StringUtils.isNotBlank(considerationRate) && StringUtils.isNotBlank(tagType)) {
            try {
                value = Integer.valueOf(considerationRate);
                if(value<0 || value > 100){
                    errorMap.append(considerationRate + Constants.TAG_CONSIDERRATE_RANGE);
                }else{
                    if ((TagTypeEnum.BUYBACK.name().equals(tagType)
                            || TagTypeEnum.TRANSFER.name().equals(tagType))
                            && value > 100) {
                        errorMap.append(considerationRate + Constants.TAG_CONSIDERRATE_ERROR);
                    }
                    if (TagTypeEnum.COMPENSATE.name().equals(tagType) && value != 100) {
                        errorMap.append(considerationRate + Constants.TAG_CONSIDERRATE_EQUAL_100_ERROR);
                    }
                }
            } catch (Exception e) {
                errorMap.append(considerationRate + Constants.TAG_CONSIDERRATE_NOT_NUM_ERROR);
            }
        }
        return value;
    }

    /**
     * 代偿标校验
     * 查询接口返回"确认发起（markTag）"标示，业务确认后继续执行
     * @param obtain
     * @param sb
     * @param assetLabelDTO
     * @param tagTypeDetail 结算标不校验
     * @param isApproved 审批通过不校验
     */
    private void judgeCompensate(TagDataRecord obtain, StringBuilder sb, AssetLabelDTO assetLabelDTO, String tagTypeDetail, boolean isApproved) {
        //若已有除代偿标外获取标，则提示“当前计划已打获取标，请确认是否打标”，确认后发起工单。
        if (TagTypeEnum.COMPENSATE.name().equals(obtain.getTagType()) && assetLabelDTO != null && !TagTypeDetailEnum.BUYBACK_SETTLE.getValue().equals(tagTypeDetail)) {
            if(TagTypeEnum.COMPENSATE.name().equals(assetLabelDTO.getObtainedLabel())){
                sb.append(Constants.OBTAIN_COMPENSATE_TAG_EXIST);
            } else if(StringUtils.isNotEmpty(assetLabelDTO.getObtainedLabel()) && !isApproved) {
                //审批成功后，不做该校验
                sb.append(Constants.OBTAIN_TAG_EXIST_CONFIRM);
            }
        }
    }

    /**
     * 回购标校验
     * 查询接口返回"确认发起（markTag）"标示，业务确认后继续执行
     * @param obtain
     * @param sb
     * @param tagTypeDetail 结算标不校验
     * @param isApproved 审批通过不校验
     */
    private void judgeBugBack(TagDataRecord obtain, StringBuilder sb, AssetLabelDTO assetLabelDTO, String tagTypeDetail, boolean isApproved) {
        //若已有除回购标外获取标，则提示“当前计划已打获取标，请确认是否打标”，确认后发起工单。
        if (TagTypeEnum.BUYBACK.name().equals(obtain.getTagType()) && assetLabelDTO != null && !TagTypeDetailEnum.BUYBACK_SETTLE.getValue().equals(tagTypeDetail)) {
            if(TagTypeEnum.BUYBACK.name().equals(assetLabelDTO.getObtainedLabel())){
                sb.append(Constants.OBTAIN_BUYBACK_TAG_EXIST);
            } else if(StringUtils.isNotEmpty(assetLabelDTO.getObtainedLabel()) && !isApproved) {
                //审批成功后，不做该校验
                sb.append(Constants.OBTAIN_TAG_EXIST_CONFIRM);
            }
        }
    }

    /**
     * 受让标校验
     * 查询接口返回"确认发起（markTag）"标示，业务确认后继续执行
     * @param obtain
     * @param sb
     * @param tagTypeDetail 结算标不校验
     * @param isApproved 审批通过不校验
     */
    private void judgeTransfer(TagDataRecord obtain, StringBuilder sb, AssetLabelDTO assetLabelDTO, String tagTypeDetail, boolean isApproved) {
        //若已有除受让标外获取标，则提示“当前计划已打获取标，请确认是否打标”，确认后发起工单。
        if (TagTypeEnum.TRANSFER.name().equals(obtain.getTagType()) && assetLabelDTO != null && !TagTypeDetailEnum.BUYBACK_SETTLE.getValue().equals(tagTypeDetail)) {
            if(TagTypeEnum.TRANSFER.name().equals(assetLabelDTO.getObtainedLabel())){
                sb.append(Constants.OBTAIN_TRANSFER_TAG_EXIST);
            } else if(StringUtils.isNotEmpty(assetLabelDTO.getObtainedLabel()) && !isApproved) {
                //审批成功后，不做该校验
                sb.append(Constants.OBTAIN_TAG_EXIST_CONFIRM);
            }
        }
    }

}
