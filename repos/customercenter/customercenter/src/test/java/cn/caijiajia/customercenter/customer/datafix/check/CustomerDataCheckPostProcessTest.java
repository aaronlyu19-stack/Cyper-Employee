package cn.caijiajia.customercenter.customer.datafix.check;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.customer.po.CustomerErrTagRecord;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerErrTagRecordRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CustomerDataCheckPostProcessTest {

    @InjectMocks
    private CustomerDataCheckPostProcess process;

    @Mock
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Mock
    private CustomerErrTagRecordRepo customerErrTagRecordRepo;

    @Mock
    private CardRepo cardRepo;

    private CustomerDataCheckContext dataContext;
    private ProcessContext<CustomerDataCheckContext> processContext;
    private CustomerDataCheckHengineResult hengineResult;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        dataContext = new CustomerDataCheckContext();
        CustomerMainInfo mainInfo = new CustomerMainInfo();
        mainInfo.setUid("123");
        mainInfo.setCustomerNo("CN123");
        mainInfo.setName("张三");
        dataContext.setCustomerMainInfo(mainInfo);
        dataContext.setScene(SceneEnum.SYSTEM_DATA_FIX);
        dataContext.setReason("数据不一致");

        processContext = mock(ProcessContext.class);
        when(processContext.getRequestParam()).thenReturn(dataContext);

        hengineResult = new CustomerDataCheckHengineResult();
        hengineResult.setCustomer_error_tags(Arrays.asList("TAG_1", "TAG_2"));
        hengineResult.setCustomer_error_tags_fixed(Collections.singletonList("TAG_1"));

        CustomerDataCheckHengineResult.FieldItem fieldItem = new CustomerDataCheckHengineResult.FieldItem();
        fieldItem.setField("name");
        fieldItem.setValue("李四");
        fieldItem.setTag("TAG_1");
        hengineResult.setCustomer_error_fields_fixed(Collections.singletonList(fieldItem));

        when(processContext.getFacts()).thenReturn(
                JSON.parseObject("{\"customer_error_fields_fixed\": [{\"field\":\"name\",\"value\":\"李四\"}], " +
                        "\"customer_error_tags_fixed\":[\"TAG_1\"], " +
                        "\"customer_error_tags\":[\"TAG_1\"]," +
                        "\"customer_error_fields\": [{\"field\":\"name\",\"value\":\"张三\"}]}"));
    }

    @Test
    public void testProcess_ShouldUpdateCustomerAndCard() {
        // Given
        when(customerErrTagRecordRepo.findByUid("123")).thenReturn(Collections.emptyList());
        when(customerErrTagRecordRepo.invalidTag(anyString(), anyList())).thenReturn(1);

        when(customerMainInfoRepo.updateByPrimaryKeyHints(any(), any(Hints.class))).thenReturn(1);
        when(cardRepo.updateByPrimaryKeyHints(any(), any(Hints.class))).thenReturn(1);

        List<Card> cards = new ArrayList<>();
        cards.add(new Card());
        when(cardRepo.getAllCardByUid("123")).thenReturn(cards);

        // When
        ProcessResult result = process.process(processContext, dataContext);

        // Then
        assertNotNull(result);
        assertSame(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(CustomerMainInfo.class), any(Hints.class));
        verify(cardRepo, times(0)).updateByPrimaryKeyHints(any(Card.class), any(Hints.class));
    }

    @Test
    public void testParseErrorTagRecord_ShouldCreateNewTags() {
        // Given
        when(customerErrTagRecordRepo.findByUid("123")).thenReturn(Collections.emptyList());

        // When
        Map<String, CustomerErrTagRecord> result = process.parseErrorTagRecord(dataContext, dataContext.getCustomerMainInfo(), hengineResult);

        // Then
        assertEquals(2, result.size());
        assertTrue(result.containsKey("TAG_1"));
        assertTrue(result.containsKey("TAG_2"));
    }

    @Test
    public void testRealNameFix_ShouldUpdateCards() {
        // Given
        List<Card> cards = Arrays.asList(
                new Card(),
                new Card()
        );
        cards.get(0).setCustomerNo("OTHER");
        cards.get(1).setCustomerNo("CN123");

        when(cardRepo.getAllCardByUid("123")).thenReturn(cards);

        when(cardRepo.updateByPrimaryKeyHints(any(Card.class), any(Hints.class))).thenReturn(1);

        // When
        process.realNameFix("123", "CN123", true);

        // Then
        verify(cardRepo, times(1)).updateByPrimaryKeyHints(any(Card.class), any(Hints.class));
    }

    @Test
    public void buildHengineResult() {
        String factsJson = "{\n" +
                "    \"rt_usr_first_credit_time_all_heavy_new\": \"D#999\",\n" +
                "    \"runUsingHistoryData\": false,\n" +
                "    \"groupCodes\": [\n" +
                "        \"BIZ_SCENE_TECH_JYLC\",\n" +
                "        \"tree_plane_KHZX\"\n" +
                "    ],\n" +
                "    \"check_data_index\": 2,\n" +
                "    \"dayOfYear\": \"20250520\",\n" +
                "    \"_triggerType\": \"SYSTEM_TRIGGER\",\n" +
                "    \"businessId\": \"cdc_9051c5ba-adb9-4939-9021-b1739d281fcc_1000_1199\",\n" +
                "    \"currentDate\": \"2025-05-20\",\n" +
                "    \"bizSerial\": \"cdc_9051c5ba-adb9-4939-9021-b1739d281fcc_1000_1199\",\n" +
                "    \"customer_error_tags\": [\n" +
                "        \"customer_realname_apply2024\"\n" +
                "    ],\n" +
                "    \"extendedVersion\": \"null\",\n" +
                "    \"customer_error_tags_fixed\": [\n" +
                "        \"customer_realname_apply2024\"\n" +
                "    ],\n" +
                "    \"uid\": \"003613a2-83de-40e1-8199-9e943a79500b\",\n" +
                "    \"customer_error_fields\": [\n" +
                "        {\n" +
                "            \"field\": \"realname\",\n" +
                "            \"tag\": \"customer_realname_apply2024\",\n" +
                "            \"value\": \"0\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"customer_error_fields_fixed\": [\n" +
                "            {\n" +
                "                \"$ref\": \"$.customer\\\\_error\\\\_fields\\\\_fixed[0]\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"$ref\": \"$.customer\\\\_error\\\\_fields\\\\_fixed[1]\"\n" +
                "            }\n" +
                "    ],\n" +
                "    \"weekDay\": \"2\",\n" +
                "    \"dataCheckTypes\": \"MAIN\",\n" +
                "    \"TRIGGER_METHOD-9ffca328-80e2-4a29-b67e-4a82eb4feaac\": {\n" +
                "        \"nodeName\": \"系统触发\",\n" +
                "        \"nodeKey\": \"9ffca328-80e2-4a29-b67e-4a82eb4feaac\",\n" +
                "        \"params\": []\n" +
                "    },\n" +
                "    \"customer_updated_time\": \"2021-08-20 10:29:44\",\n" +
                "    \"customer_created_time\": \"2016-09-05 08:01:54\",\n" +
                "    \"tag\": \"customer_realname_apply2024\",\n" +
                "    \"value\": \"2025-01-07 15:29:03\",\n" +
                "    \"OUTPUT\": {\n" +
                "        \"customer_error_fields\": [\n" +
                "            {\n" +
                "                \"$ref\": \"$.customer\\\\_error\\\\_fields[0]\"\n" +
                "            }\n" +
                "        ],\n" +
                "        \"customer_error_fields_fixed\": [\n" +
                "        {\n" +
                "            \"field\": \"realname\",\n" +
                "            \"tag\": \"customer_realname_apply2024\",\n" +
                "            \"value\": \"1\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"field\": \"realnameTime\",\n" +
                "            \"tag\": \"customer_realname_apply2024\",\n" +
                "            \"value\": \"2025-01-07 15:29:03\"\n" +
                "        }\n" +
                "        ],\n" +
                "        \"customer_error_tags\": [\n" +
                "            \"customer_realname_apply2024\"\n" +
                "        ],\n" +
                "        \"customer_error_tags_fixed\": [\n" +
                "            \"customer_realname_apply2024\"\n" +
                "        ]\n" +
                "    },\n" +
                "    \"iv\": \"null\",\n" +
                "    \"_priority\": \"LOW\",\n" +
                "    \"currentTime\": \"16:09:35\",\n" +
                "    \"customer_main_info\": {\n" +
                "        \"applyAddressId\": 93342417,\n" +
                "        \"certificateBackId\": \"66bdfbb7-7da4-47f7-bc74-503c011fac66\",\n" +
                "        \"certificateFrontId\": \"600d8fa0-6733-48ce-82ab-059fdbe88852\",\n" +
                "        \"certificateNo\": \"320***30\",\n" +
                "        \"certificateType\": \"身份证\",\n" +
                "        \"certificateValidFrom\": \"2011.02.09\",\n" +
                "        \"certificateValidTo\": \"2021.02.09\",\n" +
                "        \"createdAt\": 1473033714000,\n" +
                "        \"customerNo\": \"0170340867\",\n" +
                "        \"email\": \"284438804@qq.com\",\n" +
                "        \"hasDead\": false,\n" +
                "        \"highestAcademic\": \"大专\",\n" +
                "        \"id\": 1002,\n" +
                "        \"identificationAddress\": \"江苏省洪泽县岔河镇幸福村一组41号\",\n" +
                "        \"issueGroup\": \"洪泽县公安局\",\n" +
                "        \"latestDetailAddress\": \"江苏省洪泽县岔河镇幸福村一组41号\",\n" +
                "        \"latestMobile\": \"151***76\",\n" +
                "        \"marriage\": \"已婚\",\n" +
                "        \"mobileCode\": \"86\",\n" +
                "        \"name\": \"谭正雪\",\n" +
                "        \"nationality\": \"中国\",\n" +
                "        \"realname\": 0,\n" +
                "        \"status\": \"ACTIVE\",\n" +
                "        \"uid\": \"003613a2-83de-40e1-8199-9e943a79500b\",\n" +
                "        \"updatedAt\": 1629426584000,\n" +
                "        \"workCompanyName\": \"鼎虎科技苏州有限公司\"\n" +
                "    },\n" +
                "    \"field\": \"realnameTime\",\n" +
                "    \"rt_usr_min_credit_audit_time_after_24_year\": \"2025-01-07 15:29:03\",\n" +
                "    \"bizKey\": \"PF-tradebiz-customercenter-error-data-tag\",\n" +
                "    \"hourOfDay\": \"16\",\n" +
                "    \"rt_usr_first_credit_time_all_light\": \"D#999\",\n" +
                "    \"taskId\": 140136,\n" +
                "    \"platformCode\": \"tradebiz\"\n" +
                "}";
        Map<String, Object> facts = JSON.parseObject(factsJson);

        CustomerDataCheckHengineResult hengineResult = JSON.parseObject(JSON.toJSONString(facts), CustomerDataCheckHengineResult.class);
        ProcessInfo<CustomerDataCheckContext> processInfo = ProcessInfo.<CustomerDataCheckContext>builder().facts(new HashMap<>()).build();
        ProcessContext<CustomerDataCheckContext> processContext = BizflowProcessContext.<CustomerDataCheckContext>builder().processInfo(processInfo).build();
        processContext.addFacts(facts);

        new CustomerDataCheckPostProcess().buildHengineResult(hengineResult, processContext);
        List<CustomerDataCheckHengineResult.FieldItem> fieldsFixed = hengineResult.getCustomer_error_fields_fixed();
        System.out.println(fieldsFixed.get(0).getField());
    }
}