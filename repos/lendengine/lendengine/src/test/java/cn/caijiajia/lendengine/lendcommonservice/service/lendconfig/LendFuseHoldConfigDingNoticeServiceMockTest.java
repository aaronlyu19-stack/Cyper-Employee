package cn.caijiajia.lendengine.lendcommonservice.service.lendconfig;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.bo.dingnotice.DingFundScheduleBasicConfigBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.DingNoticeBaseBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.FundScheduleDingNoticeConfBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.LendFuseConfigNoticeBo;
import cn.caijiajia.lendengine.common.constant.DataOperationType;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.dingnotice.AbstractDingNoticeBaseService;
import cn.caijiajia.lendengine.lendcommonservice.service.dingnotice.LendFuseHoldConfigDingNoticeService;
import com.alibaba.fastjson.JSON;
import com.dingtalk.api.DingTalkClient;
import com.taobao.api.ApiException;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.lendengine.lendcommonservice.service.lendconfig
 * @BelongsProject: lendengine
 * @Description：对该类的描述（该类的功能）
 * @date 2023-11-16 15:16
 * @Version 1.0
 */
public class LendFuseHoldConfigDingNoticeServiceMockTest extends BaseMockTest {

    @InjectMocks
    AbstractDingNoticeBaseService service = new LendFuseHoldConfigDingNoticeService();
    @Mock
    DingTalkClient client;
    @InjectMocks
    private LendFuseHoldConfigDingNoticeService lendFuseHoldConfigDingNoticeService;
    @Mock
    private LcConfigs configs;

    @Test
    public void operationTemplateMarkdownRouterTest() {
        DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo = new DingFundScheduleBasicConfigBo();
        dingFundScheduleBasicConfigBo.setOperationTitle("钉钉通知操作单测试");
        LendFuseConfigNoticeBo afterLendFuseConfigNoticeBo = JSON.parseObject("{\n" +
                "    \"assetBankName\":\"ZYB\",\n" +
                "    \"assetProductId\":\"ZYB\",\n" +
                "    \"batchNumber\":\"eab413ed-eb8e-4036-be73-1708dab98d98\",\n" +
                "    \"createdAt\":1559614001000,\n" +
                "    \"holdStatus\":\"1\",\n" +
                "    \"holdType\":\"PUSH_ORDER\",\n" +
                "    \"id\":93,\n" +
                "    \"releaseLimitTotal\":0,\n" +
                "    \"updatedAt\":1687871302000,\n" +
                "    \"version\":5,\n" +
                "    \"freezeTime\":5,\n" +
                "    \"reserveTimes\":[\n" +
                "        {\n" +
                "            \"beginDate\":\"2023-11-14 00:00:00\",\n" +
                "            \"endDate\":\"2023-11-15 23:59:59\"\n" +
                "        },{\n" +
                "            \"beginDate\":\"2023-11-14 00:00:00\",\n" +
                "            \"endDate\":\"2023-11-15 23:59:59\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"updatedBy\":\"huanghao\"\n" +
                "}", LendFuseConfigNoticeBo.class);
        LendFuseConfigNoticeBo beforeLendFuseConfigNoticeBo = JSON.parseObject("{\n" +
                "    \"assetBankName\":\"ZYB\",\n" +
                "    \"assetProductId\":\"ZYB\",\n" +
                "    \"batchNumber\":\"eab413ed-eb8e-4036-be73-1708dab98d98\",\n" +
                "    \"createdAt\":1559614001000,\n" +
                "    \"holdStatus\":\"1\",\n" +
                "    \"holdType\":\"PUSH_ORDER\",\n" +
                "    \"id\":93,\n" +
                "    \"releaseLimitTotal\":0,\n" +
                "    \"updatedAt\":1687871302000,\n" +
                "    \"version\":5,\n" +
                "    \"freezeTime\":5,\n" +
                "    \"reserveTimes\":[\n" +
                "        {\n" +
                "            \"beginDate\":\"2023-11-14 00:00:00\",\n" +
                "            \"endDate\":\"2023-11-15 23:59:59\"\n" +
                "        },{\n" +
                "            \"beginDate\":\"2023-11-14 00:00:00\",\n" +
                "            \"endDate\":\"2023-11-15 23:59:59\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"updatedBy\":\"huanghao\"\n" +
                "}", LendFuseConfigNoticeBo.class);
        dingFundScheduleBasicConfigBo.setAfterLendFuseConfigNoticeBo(afterLendFuseConfigNoticeBo);
        dingFundScheduleBasicConfigBo.setBeforeLendFuseConfigNoticeBo(beforeLendFuseConfigNoticeBo);
        dingFundScheduleBasicConfigBo.setOperationType(DataOperationType.UPDATE);
        dingFundScheduleBasicConfigBo.setOperationTime("2023-10-20");
        dingFundScheduleBasicConfigBo.setOperator("hh");
        dingFundScheduleBasicConfigBo.setOperationItem("test");
        dingFundScheduleBasicConfigBo.setFundScheduleDingNoticeConfBo(new FundScheduleDingNoticeConfBo());
        lendFuseHoldConfigDingNoticeService.operationTemplateMarkdownRouter(dingFundScheduleBasicConfigBo);
    }

    @Test
    public void markDownDingNotice() {
        FundScheduleDingNoticeConfBo fundScheduleDingNoticeConfBo = new FundScheduleDingNoticeConfBo();
        // 假的
        fundScheduleDingNoticeConfBo.setDingHooksUrl("https://oapi.dingtalk.com/robot/send?access_token=8836a129bc90605fa2c77994f2655e28ae67ecf8ac702bb963971ea4dae2");
        fundScheduleDingNoticeConfBo.setDingToken("11111111");
        fundScheduleDingNoticeConfBo.setLendFuseConfigUrl("http://dingholk.com");
        Mockito.when(configs.getFundScheduleDingNoticeConfBo()).thenReturn(fundScheduleDingNoticeConfBo);
        DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo = new DingFundScheduleBasicConfigBo();
        try {
            Mockito.when(client.execute(Mockito.any())).thenReturn(null);
        } catch (ApiException e) {
            e.printStackTrace();
        }
        dingFundScheduleBasicConfigBo.setBeforeLendFuseConfigNoticeBo(new LendFuseConfigNoticeBo());
        dingFundScheduleBasicConfigBo.setAfterLendFuseConfigNoticeBo(new LendFuseConfigNoticeBo());
        dingFundScheduleBasicConfigBo.setOperationType(DataOperationType.UPDATE);
        dingFundScheduleBasicConfigBo.setOperationTime("2023-10-20");
        dingFundScheduleBasicConfigBo.setOperator("hh");
        dingFundScheduleBasicConfigBo.setOperationItem("test");
        dingFundScheduleBasicConfigBo.setFundScheduleDingNoticeConfBo(new FundScheduleDingNoticeConfBo());
        service.markDownDingNotice(dingFundScheduleBasicConfigBo);
    }
}
