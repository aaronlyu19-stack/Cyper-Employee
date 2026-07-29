package cn.caijiajia.accountingoperation.service.impl.tagbatch.tag;

import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.bo.tag.TagDataBo;
import cn.caijiajia.accountingoperation.bo.tag.TagDataRecordBo;
import cn.caijiajia.accountingoperation.bo.tag.TagJudgeBo;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.TagBatchDetail;
import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.accountingoperation.service.chargeup.ExcelUtil.getCellValue;

/**
 * 过程标相关处理
 * create date: 2020/9/8
 * @author yuzhimin
 */
@Component
public class ProcessTagServiceImpl extends AbstractMarkTag {

    //assetId
    private static final int ASSET_ID_INDEX = 0;
    //订单号
    private static final int ORDER_NO_INDEX = 1;
    //过程标类型
    private static final int TAG_TYPE_INDEX = 2;
    //打标日期
    private static final int TAG_DATE_INDEX = 3;
    //
    private static final int LITI_COM_INDEX = 4;

    public static final List<String> PLAN_UNPAID_STATUS = Lists.newArrayList(TermStatus.U.name(),TermStatus.X.name(),TermStatus.O.name());
    //扣款状态，N未扣款
    public static final String PAY_FLAG = "N";

    @Autowired
    private NegotiateRepayServiceImpl negotiateRepayService;



    @Override
    public List<TagDataRecord> getUploadRecordList(Row row, String batchNo, String tagTypeDetail) {
        TagDataRecordBo record = super.buildBaseTagDataRecord(getCellValue(row.getCell(ASSET_ID_INDEX)),
                getCellValue(row.getCell(ORDER_NO_INDEX)),
                getCellValue(row.getCell(TAG_TYPE_INDEX)),
                getCellValue(row.getCell(TAG_DATE_INDEX)));
        //诉讼中-增加诉讼机构字段(必传)
        record.setLitigationCompany(getCellValue(row.getCell(LITI_COM_INDEX)));
        record.setTagGroup(TagGroupEnum.PROCESS.name());
        record.setBatchNo(batchNo);

        return this.validTagRecordList(record, tagTypeDetail, false);
    }

    @Override
    public List<TagDataRecord> validTagRecordList(TagDataRecordBo record, String tagTypeDetail, boolean isReValidate) {
        TagJudgeBo tagJudgeBo = this.checkDataAndAddErrMsg(record);
        super.setHandleResult(record, tagJudgeBo);
        //生成订单号所对应的多条分期
        List<TagDataRecord> dataRecordList = Lists.newArrayList();
        List<LoanTermNewItemFeignV2> stagePlanList = tagJudgeBo.getStagePlanList();
        if (CollectionUtils.isNotEmpty(stagePlanList)) {
            List<AssetLabelDTO> results = super.queryAssetLabelList(record.getOrderNo(), record.getAssetId());
            //统计订单剩余未还总本金
            int sum = stagePlanList.stream().filter(p -> !PAY_OFF.equals(p.getTermStatus().name())).mapToInt(planInfo -> Optional.ofNullable(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.PRINCIPAL.getBnpType()).intValue())
                    .orElse(0)).sum();
            if(isReValidate) {
                LoanTermNewItemFeignV2 planInfo = stagePlanList.stream().filter(f->f.getTermId().equals(record.getStagePlanNo())).findFirst().orElse(null);
                //待出让已结清的分期剔除
                if (!PAY_OFFS.contains(planInfo.getTermStatus().name())) {
                    dataRecordList.add(originTagPlanValid(sum, planInfo, record, results));
                }
            } else {
                for (LoanTermNewItemFeignV2 planInfo : stagePlanList) {
                    //撤销标没有校验逻辑
                    if(TagTypeEnum.getRevertEnumList().contains(record.getTagType())) {
                        //待出让已结清的分期剔除
                        if (PAY_OFFS.contains(planInfo.getTermStatus().name())) {
                            continue;
                        }
                        TagDataRecord dataRecord = new TagDataRecord();
                        BeanUtils.copyProperties(record, dataRecord);
                        dataRecord.setStagePlan(Integer.valueOf(planInfo.getTermNo()));
                        dataRecord.setStagePlanNo(planInfo.getTermId());
                        dataRecord.setHandleStatus(Constants.TAG_APPLY_SUCCESS);
                        dataRecord.setTagExtend(JSON.toJSONString(this.getStageTagExtend(record.getTagExtend(), planInfo)));
                        dataRecordList.add(dataRecord);
                    } else {
                        //待出让已结清的分期剔除
                        if (PAY_OFFS.contains(planInfo.getTermStatus().name())) {
                            continue;
                        }
                        dataRecordList.add(originTagPlanValid(sum, planInfo, record, results));
                    }
                }
            }
        }
        return dataRecordList;
    }

    /**
     * 原始标分期校验逻辑
     * @param planInfo
     * @param record
     * @return
     */
    private TagDataRecord originTagPlanValid(int sum, LoanTermNewItemFeignV2 planInfo, TagDataRecord record, List<AssetLabelDTO> results) {
        TagDataRecord dataRecord = new TagDataRecord();
        BeanUtils.copyProperties(record, dataRecord);
        dataRecord.setStagePlan(Integer.valueOf(planInfo.getTermNo()));
        dataRecord.setStagePlanNo(planInfo.getTermId());
        dataRecord.setTagExtend(JSON.toJSONString(this.getStageTagExtend(record.getTagExtend(), planInfo)));
        //校验分期订单还款日、状态、金额
        StringBuilder sb = new StringBuilder(nullToEmpty(dataRecord.getHandleDesc()));
        if (sum <= 0) {
            sb.append(" 订单剩余本金为0");
        } else {
            this.checkStagePlanAndAppendErrMsg(record, sb, planInfo, results);
        }
        dataRecord.setHandleDesc(sb.toString());
        String handleStatus = StringUtils.isNotEmpty(sb.toString())
                ? Constants.TAG_APPLY_FAILURE : Constants.TAG_APPLY_SUCCESS;
        dataRecord.setHandleStatus(handleStatus);
        return dataRecord;
    }

    @Override
    public TagJudgeBo checkDataAndAddErrMsg(TagDataRecordBo record) {
        TagJudgeBo tagJudgeBo = new TagJudgeBo();
        StringBuilder sb = new StringBuilder();

        //数据校验
        super.checkNullParamAndAddErrMsg(sb, record);
        super.checkTagTypeAndAppendErrMsg(TagGroupEnum.PROCESS, record.getTagType(), sb);
        super.checkTagDateAndAppendErrMsg(record.getTagDate(), sb);
        //诉讼中,诉讼机构不能为空
        if(TagTypeEnum.LITIGATION.name().equals(record.getTagType())) {
            if(StringUtils.isEmpty(record.getLitigationCompany())) {
                sb.append(blank(Constants.LITI_COM));
            }
        }
        //获取分期号、校验
        TnqBillRespFeignV2 stageOrdersResp = super.getAndCheckStageOrder(record, sb);
        List<LoanTermNewItemFeignV2> planInfoList = this.getPlanInfoList(stageOrdersResp);
        tagJudgeBo.setStagePlanList(planInfoList);
        tagJudgeBo.setLitigationCompany(record.getLitigationCompany());
        super.buildBaseCommon(tagJudgeBo, stageOrdersResp, sb);
        tagJudgeBo.setTagExtend(super.getTagExtend(stageOrdersResp, tagJudgeBo));
        return tagJudgeBo;
    }

    @Override
    public TagDataBo checkTagBatchDetail(TagBatchDetail tagBatchDetail, String tagTypeDetail, boolean isApproved) {
        TagDataRecordBo tagDataRecord = new TagDataRecordBo();
        tagDataRecord.setAssetId(tagBatchDetail.getAssetId());
        tagDataRecord.setOrderNo(tagBatchDetail.getStageOrderNo());
        tagDataRecord.setStagePlanNo(tagBatchDetail.getStagePlanNo());
        tagDataRecord.setTagType(tagBatchDetail.getTagType());
        if (!Objects.isNull(tagBatchDetail.getTagDate())) {
            tagDataRecord.setTagDate(DateUtil.convert2Str(tagBatchDetail.getTagDate(), FORMAT_DATE));
        }
        //诉讼机构赋值
        TagContentData contentData = JSONObject.parseObject(tagBatchDetail.getTagContent(), TagContentData.class);
        tagDataRecord.setLitigationCompany(contentData.getLitigationCompany());

        TagJudgeBo tagJudgeBo = this.checkDataAndAddErrMsg(tagDataRecord);
        super.setHandleResult(tagDataRecord, tagJudgeBo);

        return TagDataBo.builder().tagDataRecord(tagDataRecord).build();
    }

    /**
     * 获取分期信息列表
     * @param stageOrdersResp
     * @return
     */
    private List<LoanTermNewItemFeignV2> getPlanInfoList(TnqBillRespFeignV2 stageOrdersResp) {
        if (stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getLoanList())) {
            return null;
        }
        return stageOrdersResp.getLoanList().get(0).getTermList();
    }

    /**
     * 校验分期计划信息
     * @param sb
     */
    private void checkStagePlanAndAppendErrMsg(TagDataRecord record, StringBuilder sb, LoanTermNewItemFeignV2 planInfo, List<AssetLabelDTO> results) {
        //全部分期处于lending状态（扣款中不允许打标）
        //订单剩余未还本金金额>0
        if (!this.isLending(planInfo)) {
            sb.append("不处于lending状态");
        } else {
            record.setStagePlan(Integer.valueOf(planInfo.getTermNo()));
            AssetLabelDTO assetLabel = results.stream().filter(f->f.getStageNo().toString().equals(planInfo.getTermNo())).findFirst().orElse(null);
            if(TagTypeEnum.LITIGATION.name().equals(record.getTagType())) {
                if(assetLabel != null) {
                    if(TagGroupEnum.getTagGroupEnumList(TagGroupEnum.PROCESS.name()).contains(assetLabel.getProcessingLabel())) {
                        sb.append("当前过程标为：").append(assetLabel.getProcessingLabel()).append(",过程标不正确");
                    }
                }
                // 协商还款校验 协商还款中订单不支持诉讼中标签打标
                if(negotiateRepayService.checkOrderNegotiating(record.getOrderNo())) {
                    sb.append("协商还款中");
                }

                //归属表校验
                super.checkBelongTagAndAppendErrMsg(sb, record, TagTypeEnum.LITIGATION, " 归属标不正确");
            } else if(TagTypeEnum.FPN_SET.contains(record.getTagType())) {
                if(assetLabel != null) {
                    if(TagGroupEnum.getTagGroupEnumList(TagGroupEnum.PROCESS.name()).contains(assetLabel.getProcessingLabel())) {
                        sb.append("当前过程标为：").append(assetLabel.getProcessingLabel()).append(",过程标不正确");
                    }
                    if(TagTypeEnum.OUT_TABLE.name().equals(assetLabel.getWriteOffLabel())) {
                        sb.append("核销标签为已核销");
                    }
                    if(TagTypeEnum.SOLD.name().equals(assetLabel.getHandledLabel())) {
                        sb.append("处置标签为出让");
                    }
                }
                //归属表校验
                super.checkBelongTagAndAppendErrMsg(sb, record, EnumUtils.getEnum(TagTypeEnum.class, record.getTagType()), " 归属标不正确");
            } else {
                if(assetLabel != null) {
                    if(TagTypeEnum.SOLD.name().equals(assetLabel.getHandledLabel())) {
                        sb.append("处置标签为出让");
                    }
                    if(TagGroupEnum.getTagGroupEnumList(TagGroupEnum.PROCESS.name()).contains(assetLabel.getProcessingLabel())) {
                        sb.append("当前过程标为：").append(assetLabel.getProcessingLabel()).append(",过程标不正确");
                    }
                }
                // 协商还款校验 协商还款中订单不支持待出让标签打标
                if(negotiateRepayService.checkOrderNegotiating(record.getOrderNo())) {
                    sb.append("协商还款中");
                }
                //归属表校验
                super.checkBelongTagAndAppendErrMsg(sb, record, TagTypeEnum.PRE_SOLD, " 归属标不正确");
            }
        }
    }



    /**
     * 是否lenging状态
     * @param planInfo
     * @return
     */
    private boolean isLending(LoanTermNewItemFeignV2 planInfo) {
        if(PLAN_UNPAID_STATUS.contains(planInfo.getTermStatus().name()) && PAY_FLAG.equals(planInfo.getPayFlag())) {
            return true;
        }
        return false;
    }

    /**
     * 分期维度剩余未还金额
     * @param tagExtend
     * @param planInfo
     * @return
     */
    private TagContentData getStageTagExtend(String tagExtend, LoanTermNewItemFeignV2 planInfo) {
        if(StringUtils.isNotEmpty(tagExtend)) {
            TagContentData temp = JSONObject.parseObject(tagExtend, TagContentData.class);
            return TagContentData.builder()
                    .ownedLabel(temp.getOwnedLabel())
                    .leftPrincipal(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.PRINCIPAL.getBnpType()))
                    .leftFee(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.INTEREST.getBnpType()))
                    .leftWarrantyFee(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.GUARANTEE_FEE.getBnpType()))
                    .leftInterest(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.PENALTY.getBnpType()))
                    .leftLateFee(super.getPlanUnpaidAmt(planInfo, BnpTypeEnum.LATE_FEE.getBnpType()))
                    .litigationCompany(temp.getLitigationCompany()).build();
        }
        return null;
    }
}
