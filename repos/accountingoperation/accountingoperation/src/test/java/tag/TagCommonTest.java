package tag;

import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductConfigBo;
import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresSubmitReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagOrderReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.mapper.TagBatchMapper;
import cn.caijiajia.accountingoperation.mapper.TagDataRecordMapper;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.MarkTagService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.hutool.core.util.ReflectUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/15 18:42
 */
@Slf4j
public class TagCommonTest extends BaseTestMock {

    @Spy
    private MarkTagService markTagService;

    @Mock
    private TagBatchMapper tagBatchMapper;


    @Mock
    private TagDataRecordMapper tagDataRecordMapper;

    @Mock
    private Configs configs;
    public static final String PATH = "tag";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        configs = Mockito.mock(Configs.class);
        ReflectUtil.setFieldValue(markTagService, "tagBatchMapper", tagBatchMapper);
        ReflectUtil.setFieldValue(markTagService, "tagDataRecordMapper", tagDataRecordMapper);
        ReflectUtil.setFieldValue(markTagService, "configs", configs);
        Map<String, Object> stringObjectMap = new HashMap<>();
        stringObjectMap.put(Constants.TAG_BATCH_TAG_SIZE, 1);
        Mockito.when(configs.getTagBatchConfig()).thenReturn(stringObjectMap);
    }



        /**
         * 参数校验——扩展字段
         */
    @Test
    public void  checkTagOrderReq1() {

        TagOrderReq tagOrderReq = loadTestObj(PATH, "tag_order_req_error.json", TagOrderReq.class);
        tagOrderReq.setBizSerial(UUID.randomUUID().toString());
        tagOrderReq.setRequestSerial(UUID.randomUUID().toString());
        Assert.assertThrows("诉讼中打标，诉讼机构不能为空", Error.class, () -> markTagService.checkTagOrderReq(tagOrderReq));

    }

    /**
     * 幂等校验
     */
    @Test
    public void  checkTagOrderReq2() {
        Mockito.when(tagBatchMapper.countByExample(Mockito.any())).thenReturn(1);
        Mockito.when(tagDataRecordMapper.countByExample(Mockito.any())).thenReturn(1);
        TagOrderReq tagOrderReq = loadTestObj(PATH, "tag_order_req.json", TagOrderReq.class);
        tagOrderReq.setBizSerial(UUID.randomUUID().toString());
        tagOrderReq.setRequestSerial(UUID.randomUUID().toString());
        Assert.assertThrows("诉讼中打标，诉讼机构不能为空", Error.class, () -> markTagService.checkTagOrderReq(tagOrderReq));

    }







}
