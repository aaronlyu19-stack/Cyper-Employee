package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.bo.tag.TagContentData;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.resp.tag.LoanTagBatchResp;
import cn.caijiajia.accountingoperation.domain.TagBatch;
import cn.caijiajia.accountingoperation.domain.TagBatchDetail;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.PushTagToOuterService;
import cn.caijiajia.accountingoperation.service.tagbatch.TagBatchService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.UUID;

/**
 * @author yuyizhao
 */
@Ignore
public class PushTagToStandingBookServiceTest extends BaseTest {
    @Autowired
    private PushTagToOuterService tagToStandingBookService;

    @Autowired
    private TagBatchService tagBatchService;

    @Test
    @Ignore
    public  void tagBatchPush(){
        tagBatchService.tagBatchPush("");
    }

    @Test
    @Ignore
    public void test() {
        TagBatch batch = new TagBatch();
        batch.setBatchNo(UUID.randomUUID().toString());
        batch.setBatchTime(new Date());
        batch.setTagGroup(TagGroupEnum.BELONG.name());
        batch.setUpdateBy("test");
        LoanTagBatchResp resp = tagToStandingBookService.pushToOuter(batch, Lists.newArrayList(buildTagBatchDetail()),true);
        System.out.println("");
    }

    @Test
    @Ignore
    public void test1() {
        TagBatch batch = new TagBatch();
        batch.setBatchNo(UUID.randomUUID().toString());
        batch.setBatchTime(new Date());
        batch.setTagGroup(TagGroupEnum.OUT_TABLE.name());
        batch.setUpdateBy("test1");
        LoanTagBatchResp resp = tagToStandingBookService.pushToOuter(batch, Lists.newArrayList(buildTagBatchDetail1()),true);
        System.out.println("");
    }

    private TagBatchDetail buildTagBatchDetail1(){
        TagBatchDetail detail = new TagBatchDetail();
        detail.setAssetId("FOCUS_LOAN");
        detail.setBank("FOCUS_LOAN");
        detail.setLendFund(null);
        detail.setStageOrderNo("BT20190425000014");
        detail.setStagePlan(1);
        detail.setStagePlanNo("BT201904250000140300");
        detail.setStatus(TagStatusEnum.INIT.name());
        detail.setTagType(TagTypeEnum.OUT_TABLE.name());
        TagContentData data = new TagContentData();
        data.setSoldTo("sold to");
        data.setBuyBackAmount(1);
        data.setConsiderationRatio(1);
        data.setProjectName("project");
        data.setOwnedLabel("ownedLabel");
        detail.setTagContent(JSONObject.toJSONString(data));
        return detail;
    }

    private TagBatchDetail buildTagBatchDetail(){
        TagBatchDetail detail = new TagBatchDetail();
        detail.setAssetId("FOCUS_LOAN");
        detail.setBank("FOCUS_LOAN");
        detail.setLendFund(null);
        detail.setStageOrderNo("BT20190425000014");
        detail.setStagePlan(1);
        detail.setStagePlanNo("BT201904250000140300");
        detail.setStatus(TagStatusEnum.INIT.name());
        detail.setTagType(TagTypeEnum.BELONG.name());
        TagContentData data = new TagContentData();
        data.setSoldTo("sold to");
        detail.setTagContent(JSONObject.toJSONString(data));
        return detail;
    }
}
