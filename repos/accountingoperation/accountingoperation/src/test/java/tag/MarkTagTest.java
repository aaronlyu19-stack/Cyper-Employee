package tag;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresSubmitReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagOrderReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagQueryResultReq;
import cn.caijiajia.accountingoperation.common.resp.BaseResponse;
import cn.caijiajia.accountingoperation.common.resp.tag.TagQueryResultResponse;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.MarkTagService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Spy;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService.standardErrorMsg;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/15 18:42
 */
@Slf4j
public class MarkTagTest extends BaseTest {


    @Autowired
    private MarkTagService markTagService;

    public static final String PATH = "tag";

    public static final String requestSerial = UUID.randomUUID().toString();

    /**
     * 异步打标提交
     */
    @Test
    public void  manualDeductAresSubmitTest() {
        try {
            TagOrderReq tagOrderReq = loadTestObj(PATH, "tag_order_req.json", TagOrderReq.class);
            tagOrderReq.setBizSerial(UUID.randomUUID().toString());
            tagOrderReq.setRequestSerial(requestSerial);
            // 发起异步打标
            BaseResponse baseResponse = markTagService.tagOrder(tagOrderReq);
            Assert.assertEquals(1, baseResponse.getCode());
            TagQueryResultReq tagQueryResultReq = TagQueryResultReq.builder().requestSerial(tagOrderReq.getRequestSerial()).build();
            TagQueryResultResponse tagQueryResultResponse = markTagService.queryTagResult(tagQueryResultReq);
            Assert.assertEquals(tagQueryResultResponse.getTagDetails().size(), 1);
            Assert.assertEquals(tagQueryResultResponse.getTagDetails().get(0).getStatusEnum().toString(), ManualDeductTaskStatus.INIT.name());
        } catch (Exception e) {
            log.info("出现异常", e);
        }
    }


    /**
     * 打标请求job处理
     */
    @Test
    public void  tagDataRecordBatchRequestJobTest() {
        try {
            // 捞数处理
            markTagService.handleTagDataRecordBatchRequest(requestSerial);
            TagQueryResultReq tagQueryResultReq = TagQueryResultReq.builder().requestSerial(requestSerial).build();
            TagQueryResultResponse tagQueryResultResponse = markTagService.queryTagResult(tagQueryResultReq);
            Assert.assertEquals(tagQueryResultResponse.getTagDetails().size(), 1);
            // 都在处理中
            boolean anyMatch = tagQueryResultResponse.getTagDetails().stream().anyMatch(e -> e.getStatusEnum() == TagBatchDetailStatusEnum.INIT);
            Assert.assertFalse(anyMatch);
        } catch (Exception e) {
            log.info("出现异常", e);
        }
    }


}
