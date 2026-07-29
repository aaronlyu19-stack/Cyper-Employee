package cn.caijiajia.accountingoperation.service.tag;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.bo.tag.TagDataRecordBo;
import cn.caijiajia.accountingoperation.bo.tag.TagJudgeBo;
import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.TagBatchStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.req.tag.TagDetailReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.TagBatch;
import cn.caijiajia.accountingoperation.domain.TagBatchDetail;
import cn.caijiajia.accountingoperation.domain.TagBatchExample;
import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.caijiajia.accountingoperation.mapper.TagBatchDetailMapper;
import cn.caijiajia.accountingoperation.mapper.TagBatchMapper;
import cn.caijiajia.accountingoperation.proxy.TagWorkOrderProxy;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.ConvertService;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.MarkTagService;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.TagProcessService;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.tag.TagGroupFactory;
import cn.caijiajia.accountingoperation.service.tagbatch.TagBatchService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * @author yuyizhao
 */
@Ignore
public class TagServiceTest extends BaseTest {
    @Autowired
    private TagProcessService tagProcessService;
    @Autowired
    private TagWorkOrderProxy tagWorkOrderProxy;
    @Autowired
    private TagBatchMapper batchMapper;
    @Autowired
    private TagBatchDetailMapper detailMapper;
    @Autowired
    private TagBatchDetailMapper tagBatchDetailMapper;
    @Autowired
    private ConvertService convertService;
    @Autowired
    private TagBatchService tagBatchService;
    @Autowired
    private TagGroupFactory tagGroupFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private MarkTagService markTagService;

    private Sheet getWorkSheet(String fileName) {
        try {
            InputStream in = this.getClass().getClassLoader().getResourceAsStream(fileName);
            Workbook wb = WorkbookFactory.create(in);
            return wb.getSheetAt(0);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Test
    @Ignore
    public void buildBelongRecord(){
        TagDataRecord record = new TagDataRecord();
        record.setOrderNo("123");
        record.setBank("SNCFC");
        record.setAssetId("SNCFC");
        record.setTagExtend(JSON.toJSONString(new TagContentData()));
        TagDataRecord record1 = tagWorkOrderProxy.buildBelongRecord(record, UUID.randomUUID().toString(), null, null);

        TagDataRecord record2 = tagWorkOrderProxy.buildBelongRecord(record, UUID.randomUUID().toString(), "sncfc|snb", null);
        System.out.println("");
    }

    @Test
    @Ignore
    public void updateStatusByStagePlanNo() {
        TagBatchDetail tagBatchDetail = new TagBatchDetail();
        tagBatchDetail.setBatchNo("20191223630_HANDLE");
        tagBatchDetail.setStagePlanNo("BT201909300000260600");
        tagBatchDetail.setMessage("success");
        tagBatchDetail.setStatus("DONE");
        int rows = tagBatchDetailMapper.updateStatusByStagePlanNo(Lists.newArrayList(tagBatchDetail));
        System.out.println("****");
    }

    @Test
    @Ignore
    public void testValidate() {
        TagDataRecordBo record = tagDataRecord(TagGroupEnum.HANDLE, TagTypeEnum.SOLD,
                null, null, null, null);
        TagJudgeBo tagJudgeBo = tagGroupFactory.getTagGroupClass(TagGroupEnum.HANDLE.name())
                .checkDataAndAddErrMsg(record);

        record = tagDataRecord(TagGroupEnum.OBTAIN, TagTypeEnum.COMPENSATE,
                null, null, null, null);
        tagJudgeBo = tagGroupFactory.getTagGroupClass(TagGroupEnum.OBTAIN.name())
                .checkDataAndAddErrMsg(record);

        record = tagDataRecord(TagGroupEnum.OBTAIN, TagTypeEnum.COMPENSATE,
                "a", "a", "a", "2019-10-10");
        TagContentData tagContentData = TagContentData.builder().considerationRatio(-1).build();
        record.setTagExtend(JSONObject.toJSONString(tagContentData));
        tagJudgeBo = tagGroupFactory.getTagGroupClass(TagGroupEnum.OBTAIN.name()).checkDataAndAddErrMsg(record);
        System.out.println("");
    }

    @Test
    @Ignore
    public void convertToTagBatchDetail(){
        TagDataRecord detail = tagDataRecord(TagGroupEnum.HANDLE,TagTypeEnum.SOLD,"TEST_FUND_1",
                "BT20190425000016","BT201904250000160300","2019-10-10");
        List<TagBatchDetail> tagBatchDetails = convertService.convertToTagBatchDetail(detail);
        System.out.println("");
    }

    @Test
    @Ignore
    public void testObtain() {
        Sheet workSheet = getWorkSheet("obatin.xlsx");
        tagProcessService.parseUploadTagDatas(workSheet, TagGroupEnum.OBTAIN.name(), UUID.randomUUID().toString(), "BUYBACK_ASSETS");

    }

    @Ignore
    @Test
    public void asyncThreadUpdate() {
//        TagBatch batch = prepraeData();
        List<TagBatch> tagBatches = tagWorkOrderProxy.selectTagBatchByBatchNo("20220509655_OBTAIN");
        tagWorkOrderProxy.asyncThreadUpdate("TAG-202205090016", tagBatches.get(0));
    }


    @Test
    @Ignore
    public void tagBatchDetails(){
        TagDetailReq tagDetailReq = new TagDetailReq();
        tagDetailReq.setCurrentPage(1);
        tagDetailReq.setPageSize(10);
        tagDetailReq.setTagGroup(TagGroupEnum.HANDLE.name());
        List<TagBatchDetail> tagBatchDetails = tagWorkOrderProxy.tagBatchDetails("20191223630_HANDLE", tagDetailReq);
        System.out.println("");
    }

    private TagDataRecordBo tagDataRecord(TagGroupEnum groupEnum,
                                          TagTypeEnum tagTypeEnum,
                                          String assetId,
                                          String order,
                                          String plan,
                                          String date) {
        TagDataRecordBo record = new TagDataRecordBo();
        record.setAssetId(assetId);
        record.setOrderNo(order);
        record.setStagePlanNo(plan);
        record.setTagType(tagTypeEnum.name());
        record.setTagGroup(groupEnum.name());
        record.setTagDate(date);
        return record;
    }

    private TagBatch prepraeData() {
        TagBatch batch = new TagBatch();
        batch.setBatchNo(UUID.randomUUID().toString());
        batch.setTagGroup(TagGroupEnum.OBTAIN.name());
        batch.setStatus(TagBatchStatusEnum.INIT.name());
        batch.setBatchTime(new Date());
        batchMapper.insertSelective(batch);

        TagBatchDetail detail = buildDetail(batch.getBatchNo());
        detailMapper.insertSelective(detail);

        TagBatchExample example = new TagBatchExample();
        example.createCriteria().andBatchNoEqualTo(batch.getBatchNo());

        return batchMapper.selectByExample(example).get(0);
    }

    private TagBatchDetail buildDetail(String batchNo){
        TagBatchDetail detail = new TagBatchDetail();
        detail.setBatchNo(batchNo);
        detail.setTagType(TagTypeEnum.BUYBACK.name());
        detail.setStageOrderNo("BT20190425000016");
        detail.setStagePlanNo("BT201904250000160300");
        detail.setBank("FOCUS_LOAN");
        detail.setTagDate(new Date());
        TagContentData data = new TagContentData();
        data.setBuyBackAmount(1);
        data.setConsiderationRatio(1);
        detail.setTagContent(JSON.toJSONString(data));
        detail.setStagePlan(1);
        detail.setAssetId("TEST_FUND_1");
        detail.setStatus(TagBatchDetailStatusEnum.INIT.name());
        return detail;
    }

    @Ignore
    @Test
    public void test1() {
        List<String> banks = configs.getManualDeductionCheckBanks();
        boolean s = banks.contains("CCICBANK");
        tagBatchService.tagBatchPush("");
        System.out.println();
    }

    @Test
    public void testProcessTag() {
        Sheet workSheet = getWorkSheet("process.xlsx");
        tagProcessService.parseUploadTagDatas(workSheet, TagGroupEnum.PROCESS.name(), UUID.randomUUID().toString(), null);
    }

    @Test
    public void testHandleTag() {
        Sheet workSheet = getWorkSheet("handle.xlsx");
        tagProcessService.parseUploadTagDatas(workSheet, TagGroupEnum.HANDLE.name(), UUID.randomUUID().toString(), null);
    }

    @Ignore
    @Test
    public void testObtainTag() {
        Sheet workSheet = getWorkSheet("obation_null.xlsx");
        tagProcessService.parseUploadTagDatas(workSheet, TagGroupEnum.OBTAIN.name(), UUID.randomUUID().toString(), "BUYBACK_ASSETS");
    }

    @Ignore
    @Test
    public void testOutTableTag() {
        Sheet workSheet = getWorkSheet("outtable.xlsx");
        tagProcessService.parseUploadTagDatas(workSheet, TagGroupEnum.OUT_TABLE.name(), UUID.randomUUID().toString(), null);
    }

    @Test
    public void testReValidate(){
        markTagService.reValidateExcelTag("20220512583_PROCESS");
    }
}
