package cn.caijiajia.accountingoperation.service.impl.tagbatch.tag;

import cn.caijiajia.accountingoperation.bo.tag.TagDataBo;
import cn.caijiajia.accountingoperation.bo.tag.TagDataRecordBo;
import cn.caijiajia.accountingoperation.bo.tag.TagJudgeBo;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.TagBatchDetail;
import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.Row;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.accountingoperation.service.chargeup.ExcelUtil.getCellValue;

/**
 * 核销标处理
 * create date: 2020/9/8
 * @author yuzhimin
 */
@Component
public class OutTableTagServiceImpl extends AbstractMarkTag {

    //assetId
    private static final int ASSET_ID_INDEX = 0;
    //订单号
    private static final int ORDER_NO_INDEX = 1;
    //核销标类型
    private static final int TAG_TYPE_INDEX = 2;
    //打标日期
    private static final int TAG_DATE_INDEX = 3;

    @Override
    public List<TagDataRecord> getUploadRecordList(Row row, String batchNo, String tagTypeDetail) {
        TagDataRecordBo record = super.buildBaseTagDataRecord(getCellValue(row.getCell(ASSET_ID_INDEX)),
                getCellValue(row.getCell(ORDER_NO_INDEX)),
                getCellValue(row.getCell(TAG_TYPE_INDEX)),
                getCellValue(row.getCell(TAG_DATE_INDEX)));
        record.setTagGroup(TagGroupEnum.OUT_TABLE.name());
        record.setBatchNo(batchNo);

        return this.validTagRecordList(record, tagTypeDetail, false);
    }

    @Override
    public List<TagDataRecord> validTagRecordList(TagDataRecordBo record, String tagTypeDetail, boolean isReValidate) {
        TagJudgeBo tagJudgeBo = checkDataAndAddErrMsg(record);
        super.setHandleResult(record, tagJudgeBo);
        return Lists.newArrayList(record);
    }

    @Override
    public TagJudgeBo checkDataAndAddErrMsg(TagDataRecordBo record) {
        TagJudgeBo tagJudgeBo = new TagJudgeBo();
        StringBuilder sb = new StringBuilder();

        //参数校验
        super.checkNullParamAndAddErrMsg(sb, record);
        super.checkTagDateAndAppendErrMsg(record.getTagDate(), sb);
        super.checkTagTypeAndAppendErrMsg(TagGroupEnum.OUT_TABLE, record.getTagType(), sb);

        //获取分期订单、校验参数
        TnqBillRespFeignV2 stageOrdersResp = getAndCheckStageOrder(record, sb);
        this.checkStagePlanAndAppendErrMsg(record, sb, stageOrdersResp);
        //标签判断
        List<AssetLabelDTO> results = super.queryAssetLabelList(record.getOrderNo(), record.getAssetId());
        this.judgeTagLable(sb, results);
        super.buildBaseCommon(tagJudgeBo, stageOrdersResp, sb);
        tagJudgeBo.setTagExtend(super.getTagExtend(stageOrdersResp, tagJudgeBo));
        return tagJudgeBo;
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
        TagJudgeBo tagJudgeBo = this.checkDataAndAddErrMsg(tagDataRecord);
        super.setHandleResult(tagDataRecord, tagJudgeBo);

        return TagDataBo.builder().tagDataRecord(tagDataRecord).build();
    }

    /**
     * 校验分期计划信息
     * @param stageOrdersResp
     */
    private void checkStagePlanAndAppendErrMsg(TagDataRecord record, StringBuilder sb, TnqBillRespFeignV2 stageOrdersResp) {
        if (CollectionUtils.isEmpty(stageOrdersResp.getLoanList())) {
            return;
        }

        Date now = new Date();
        List<LoanTermNewItemFeignV2> planInfoList = stageOrdersResp.getLoanList().get(0).getTermList();
        for (LoanTermNewItemFeignV2 planInfo: planInfoList) {
            //已结清订单不参与校验
            if (PAY_OFF.equals(planInfo.getTermStatus().name())) {
                continue;
            }
            //订单剩余未还本金金额>0
            if (super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.PRINCIPAL.getBnpType()) <= 0) {
                sb.append(String.format(" 第%s分期无剩余未还本金", planInfo.getTermNo()));
            } else if (now.compareTo(planInfo.getPmtDueDate()) <= 0) {
                sb.append(String.format(" 第%s分期未到期", planInfo.getTermNo()));
            } else {
                super.checkBelongTagAndAppendErrMsg(sb, record, TagTypeEnum.OUT_TABLE,
                        String.format(" 第%s分期归属标不正确", planInfo.getTermNo()));
            }
        }
    }

    /**
     * 处置标签不能为出让
     * 过程标签不能为待出让
     * @param sb
     * @param results
     */
    private void judgeTagLable(StringBuilder sb, List<AssetLabelDTO> results) {
        if(results.size() > 0) {
            boolean isSold = false;
            boolean isPreSold = false;
            for (AssetLabelDTO assetLabelDTO : results) {
                //处置标签不能为出让
                if(TagTypeEnum.SOLD.name().equals(assetLabelDTO.getHandledLabel())){
                    isSold = true;
                }
                //过程标签不能为待出让
                if(TagTypeEnum.PRE_SOLD.name().equals(assetLabelDTO.getProcessingLabel())){
                    isPreSold = true;
                }
            }
            if(isSold){
                sb.append(Constants.OUTTABLE_HANDLE_IS_SOLE);
                return;
            }
            if(isPreSold){
                sb.append(Constants.OUTTABLE_PROCESS_IS_PRESOLE);
                return;
            }
        }
    }

}
