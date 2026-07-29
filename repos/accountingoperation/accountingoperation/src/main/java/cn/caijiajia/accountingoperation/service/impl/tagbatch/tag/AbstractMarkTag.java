package cn.caijiajia.accountingoperation.service.impl.tagbatch.tag;

import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.bo.tag.TagDataBo;
import cn.caijiajia.accountingoperation.bo.tag.TagDataRecordBo;
import cn.caijiajia.accountingoperation.bo.tag.TagJudgeBo;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.constant.BelongTagEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.TagBatchDetail;
import cn.caijiajia.accountingoperation.domain.TagBatchDetailExample;
import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.mapper.TagBatchDetailMapper;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.client.TradeFundProvider;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfig;
import cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum;
import cn.caijiajia.standingbook.common.req.assetlabel.LabelInfoCondition;
import cn.caijiajia.standingbook.common.req.assetlabel.QueryAssetLabelListReq;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.caijiajia.standingbook.feignclient.AssetLabelFeignClient;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;

/**
 * 抽象打标逻辑
 * create date: 2020/9/7
 * @author yuzhimin
 */
@Slf4j
public abstract class AbstractMarkTag {

    @Autowired
    protected LoanFeignClient loanFeignClient;

    @Autowired
    private TagBatchDetailMapper tagBatchDetailMapper;

    @Autowired
    private AssetLabelFeignClient assetLabelFeignClient;

    @Autowired
    private TradeFundProvider tradeFundProvider;

    @Autowired
    public TnqBillClientV2 tnqBillClientV2;

    //已结清
    public static final String PAY_OFF = "S";
    public static final List<String> PAY_OFFS = Lists.newArrayList("S","A");
    public static final String FORMAT_DATE = "yyyy-MM-dd";

    /**
     * 获取上传excel结果
     * @param row
     * @param batchNo
     * @return
     */
    public abstract List<TagDataRecord> getUploadRecordList(Row row, String batchNo, String tagTypeDetail);

    /**
     *
     * @param record
     * @param tagTypeDetail 回购标签类型 - 获取标使用
     * @param isReValidate 重复校验标示 - 重新打标接口 为true
     * @return
     */
    public abstract List<TagDataRecord> validTagRecordList(TagDataRecordBo record, String tagTypeDetail, boolean isReValidate);

    /**
     * 校验数据
     * @param record
     * @return
     */
    public abstract TagJudgeBo checkDataAndAddErrMsg(TagDataRecordBo record);

    /**
     *
     * 校验tagBatchDetail
     * @pa ram tagBatchDetail
     * @param isApproved 打标工单审核通过标示
     * @return
     */
    public abstract TagDataBo checkTagBatchDetail(TagBatchDetail tagBatchDetail, String tagTypeDetail, boolean isApproved);

    /**
     * 设置处理结果
     * @param tagBo
     * @param tagJudgeBo
     */
    void setHandleResult(TagDataRecord tagBo, TagJudgeBo tagJudgeBo) {
        tagBo.setStagePlan(tagJudgeBo.getStagePlan());
        tagBo.setBank(tagJudgeBo.getBank());
        tagBo.setLendFund(tagJudgeBo.getLendFundCode());
        if(!Constants.TAG_EXTEND_NEMPTY.equals(tagJudgeBo.getTagExtend())) {
            tagBo.setTagExtend(tagJudgeBo.getTagExtend());
        }
        if (StringUtils.isBlank(tagJudgeBo.getErrorMsg())) {
            tagBo.setHandleStatus(Constants.TAG_APPLY_SUCCESS);
        } else {
            tagBo.setHandleStatus(Constants.TAG_APPLY_FAILURE);
            tagBo.setHandleDesc(StringUtils.substring(tagJudgeBo.getErrorMsg(), 0, 199));
        }
    }

    /**
     * 构建基础tagDataRecord对象
     * @param assetId
     * @param orderNo
     * @param tagType
     * @param tagDate
     * @return
     */
    public TagDataRecordBo buildBaseTagDataRecord(String assetId, String orderNo, String tagType, String tagDate) {
        TagDataRecordBo handle = new TagDataRecordBo();
        handle.setAssetId(assetId);
        handle.setOrderNo(orderNo);
        handle.setTagType(tagType);
        handle.setTagDate(tagDate);
        return handle;
    }

    /**
     * 校验打标日志、添加错误的打标日期
     * @param tagDate
     * @param errorMap
     */
    void checkTagDateAndAppendErrMsg(String tagDate, StringBuilder errorMap) {
        if(StringUtils.isBlank(tagDate)){
            return;
        }
        if (DateUtil.convert2Date(tagDate, DateUtil.DATE_FORMAT_WITH_HYPHEN) == null) {
            errorMap.append(tagDate).append(Constants.TAG_TAG_DATE_ERROR);
        }
    }

    /**
     * 有任何参数为空（订单、打标类型、打标时间）
     * @param sb
     * @param record
     * @return
     */
    boolean checkNullParamAndAddErrMsg(StringBuilder sb, TagDataRecord record) {
        boolean result = false;
        if(StringUtils.isBlank(record.getOrderNo())){
            result = true;
            sb.append(blank(Constants.ORDER));
        }
        if(StringUtils.isBlank(record.getTagType())){
            result = true;
            sb.append(blank(Constants.TAG));
        }
        if(StringUtils.isBlank(record.getTagDate())){
            result = true;
            sb.append(blank(Constants.TAG_TIME));
        }
        return result;
    }

    /**
     * 空信息
     * @param prefix
     * @return
     */
    String blank(String prefix){
        return prefix + Constants.BLANK;
    }

    /**
     * 校验打标类型、添加错误的打标类型
     * @param tagGroupEnum
     * @param tagType
     * @param sb
     */
    void checkTagTypeAndAppendErrMsg(TagGroupEnum tagGroupEnum, String tagType, StringBuilder sb) {
        if(StringUtils.isBlank(tagType)){
            return;
        }
        try {
            if (!tagGroupEnum.getTagTypes().contains(TagTypeEnum.valueOf(tagType))) {
                sb.append(tagType).append(Constants.TAG_TYPE_ERROR);
            }
        } catch (Exception e) {
            log.warn("转换异常", e);
            sb.append(tagType).append(Constants.TAG_TYPE_ERROR);
        }

    }

    /**
     * 构建基础信息
     * @param tagJudgeBo
     * @param stageOrdersResp
     * @param sb
     */
    void buildBaseCommon(TagJudgeBo tagJudgeBo, TnqBillRespFeignV2 stageOrdersResp, StringBuilder sb) {
        List<LoanInfoNewItemFeignV2> loanList = stageOrdersResp.getLoanList();
        if (stageOrdersResp == null || CollectionUtils.isEmpty(loanList)) {
            tagJudgeBo.setBank(null);
            tagJudgeBo.setAssetId(null);
            tagJudgeBo.setLendFundCode(null);
        } else {
            tagJudgeBo.setBank(loanList.get(0).getBank());
            tagJudgeBo.setAssetId(loanList.get(0).getAssetId());
            tagJudgeBo.setLendFundCode(loanList.get(0).getLendFundCode());
        }
        tagJudgeBo.setErrorMsg(sb.toString());
    }

    /**
     * 获取分期订单，添加错误信息
     * @param record
     * @param sb
     * @return
     */
    TnqBillRespFeignV2 getAndCheckStageOrder(TagDataRecord record, StringBuilder sb) {
        if(StringUtils.isBlank(record.getOrderNo())){
            return null;
        }
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(Lists.newArrayList(record.getOrderNo()));
        tnqBillReqFeign.setRange(RangeType.T.name());
        TnqBillRespFeignV2 respFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);

        if (respFeignV2 == null
                || CollectionUtils.isEmpty(respFeignV2.getLoanList())
                || !record.getOrderNo().equals(respFeignV2.getLoanList().get(0).getBillNo())) {
            sb.append(Constants.TAG_ORDER_NOT_FOUND);
        } else {
            if (StringUtils.isNotBlank(record.getStagePlanNo())
                    && respFeignV2.getLoanList().get(0).getTermList().stream()
                    .noneMatch(item -> record.getStagePlanNo().equals(item.getTermId()))) {
                sb.append(Constants.TAG_PLAN_NOT_FOUND);
            }
            record.setAssetId(respFeignV2.getLoanList().get(0).getAssetId());
        }
        return respFeignV2;
    }

    List<TagBatchDetail> getTagBatchList(TagDataRecord record, String tagType) {
        //校验
        TagBatchDetailExample example = new TagBatchDetailExample();
        TagBatchDetailExample.Criteria criteria = example.createCriteria();
        criteria.andStageOrderNoEqualTo(record.getOrderNo())
                .andTagTypeEqualTo(tagType);

        if (StringUtils.isNotEmpty(record.getStagePlanNo())) {
            criteria.andStagePlanNoEqualTo(record.getStagePlanNo());
        }
        return tagBatchDetailMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 校验待出让，添加校验信息
     * @param sb
     * @param record
     */
    void checkBelongTagAndAppendErrMsg(StringBuilder sb, TagDataRecord record, TagTypeEnum tagTypeEnum, String errMsg) {
        if (!tagTypeEnum.name().equals(record.getTagType())) {
            return;
        }

        PagingResult<AssetLabelDTO> resp = queryAssetLableFromStandingBook(record);
        if (resp == null || CollectionUtils.isEmpty(resp.getRecords())) {
            sb.append(errMsg);
            return;
        }

        for (AssetLabelDTO assetLabel : resp.getRecords()) {
            //归属标需要为数禾/小贷/中禾信
            if (!containBelongTag(assetLabel)) {
                sb.append(errMsg);
                break;
            }
        }
    }

    /**
     * 查询台账是否打过归属标
     * @param record
     * @return
     */
    private PagingResult<AssetLabelDTO> queryAssetLableFromStandingBook(TagDataRecord record) {
        LabelInfoCondition labelInfoCondition = new LabelInfoCondition();
        labelInfoCondition.setLabelType(LabelTypeEnum.OWNED);

        QueryAssetLabelListReq req = new QueryAssetLabelListReq();
        req.setAssetId(record.getAssetId());
        req.setOrderNo(record.getOrderNo());
        req.setStageNo(record.getStagePlan());
        req.setPageSize(Integer.MAX_VALUE);
        req.setLabelInfoConditions(Lists.newArrayList(labelInfoCondition));

        return assetLabelFeignClient.queryAssetLabelList(req);
    }

    /**
     * 归属标为数禾/小贷/中禾信
     * @param assetLabel
     * @return
     */
    private boolean containBelongTag(AssetLabelDTO assetLabel) {
        return BelongTagEnum.getBelongTagList().contains(assetLabel.getOwnedLabel());
    }

    /**
     * null转空
     * @param desc
     * @return
     */
    String nullToEmpty(String desc){
        return desc == null ? "" : desc;
    }

    /**
     * 获取资产标信息
     * @param orderNo
     * @param assetId
     * @return
     */
    public AssetLabelDTO queryAssetLabelInfo(String orderNo, String assetId) {
        List<AssetLabelDTO> results = queryAssetLabelList(orderNo, assetId);
        if(CollectionUtils.isNotEmpty(results)){
            return results.get(0);
        }
        return null;
    }

    /**
     * 获取分期明细标签信息
     * @param orderNo
     * @param assetId
     * @return
     */
    List<AssetLabelDTO> queryAssetLabelList(String orderNo, String assetId) {
        QueryAssetLabelListReq listReq = new QueryAssetLabelListReq();
        listReq.setOrderNo(orderNo);
        listReq.setAssetId(assetId);
        listReq.setPageSize(Integer.MAX_VALUE);
        PagingResult<AssetLabelDTO> result = assetLabelFeignClient.queryAssetLabelList(listReq);
        return result.getRecords();
    }

    /**
     * 获取资产标信息,分期号筛选结果
     * @param orderNo
     * @param assetId
     * @return
     */
    AssetLabelDTO queryAssetLabelInfo(String orderNo, String assetId, int stageNo) {
        QueryAssetLabelListReq listReq = new QueryAssetLabelListReq();
        listReq.setOrderNo(orderNo);
        listReq.setAssetId(assetId);
        listReq.setPageSize(Integer.MAX_VALUE);
        PagingResult<AssetLabelDTO> result = assetLabelFeignClient.queryAssetLabelList(listReq);
        if(CollectionUtils.isNotEmpty(result.getRecords())){
            return result.getRecords().stream().filter(f->f.getStageNo() == stageNo).findFirst().orElse(null);
        }
        return null;
    }

    /**
     * 构建标签扩展属性
     * @param stageOrdersResp
     * @param tagJudgeBo
     * @return
     */
    String getTagExtend(TnqBillRespFeignV2 stageOrdersResp, TagJudgeBo tagJudgeBo) {
        TagContentData temp = new TagContentData();
        List<LoanInfoNewItemFeignV2> loanList = stageOrdersResp.getLoanList();
        if (stageOrdersResp != null && loanList.size() > 0) {
            //保存订单未还金额
            temp.setLeftPrincipal(this.getOrderUnpaidAmt(loanList.get(0), BnpTypeEnum.PRINCIPAL.getBnpType()));
            temp.setLeftFee(this.getOrderUnpaidAmt(loanList.get(0), BnpTypeEnum.INTEREST.getBnpType()));
            temp.setLeftWarrantyFee(this.getOrderUnpaidAmt(loanList.get(0), BnpTypeEnum.GUARANTEE_FEE.getBnpType()));
            temp.setLeftInterest(this.getOrderUnpaidAmt(loanList.get(0), BnpTypeEnum.PENALTY.getBnpType()));
            temp.setLeftLateFee(this.getOrderUnpaidAmt(loanList.get(0), BnpTypeEnum.LATE_FEE.getBnpType()));
        }
        if(StringUtils.isNotEmpty(tagJudgeBo.getLitigationCompany())) {
            temp.setLitigationCompany(tagJudgeBo.getLitigationCompany());
        }
        temp.setOwnedLabel(this.getOwnedLabel(tagJudgeBo.getBank(), tagJudgeBo.getAssetId(), tagJudgeBo.getLendFundCode()));
        return JSON.toJSONString(temp);
    }

    /**
     * 获取归属方
     * @param bank
     * @param assetId
     * @param lendFundCode
     * @return
     */
    public String getOwnedLabel(String bank, String assetId, String lendFundCode) {
        String finalLendFundCode = lendFundCode == null ? assetId : lendFundCode;
        return this.queryCompensator(bank, assetId, finalLendFundCode);
    }

    private String queryCompensator(String bank, String assetId, String lendFundCode) {
        CalfeeConfig calfeeConfig = tradeFundProvider.getCalfeeConfig(bank, assetId, lendFundCode);
        if(calfeeConfig == null) {
            log.warn("bank:{},assetId:{},lendFundCode:{}-未获取到归属方", bank, assetId, lendFundCode);
        }
        return calfeeConfig == null ? null : calfeeConfig.getCompensator();
    }

    /**
     * 订单未还金额
     * @param loanInfo
     * @param bnpType
     * @return
     */
    public Long getOrderUnpaidAmt(LoanInfoNewItemFeignV2 loanInfo, String bnpType) {
        return loanInfo.getTermList().stream().map(LoanTermNewItemFeignV2::getBnpList)
                .flatMap(Collection::stream).filter(f->f.getBnpType().equals(bnpType)).mapToLong(f->f.getUnpaidAmt()).sum();
    }

    /**
     * 分期未还金额
     * @param planInfo
     * @param bnpType
     * @return
     */
    public Long getPlanUnpaidAmt(LoanTermNewItemFeignV2 planInfo, String bnpType) {
        if(planInfo != null) {
            return planInfo.getBnpList().stream().filter(f->f.getBnpType().equals(bnpType)).mapToLong(f->f.getUnpaidAmt()).sum();
        }
        return new Long(0);
    }
}
