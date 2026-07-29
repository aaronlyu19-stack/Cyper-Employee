package cn.caijiajia.customercenter.customer.datafix.check;


import com.alibaba.fastjson.JSON;
import org.junit.Test;

import java.util.Map;

public class CustomerDataCheckHengineResultTest {

    @Test
    public void getErrorFields() {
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
                "                \"$ref\": \"$.OUTPUT.customer\\\\_error\\\\_fields\\\\_fixed[0]\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"$ref\": \"$.OUTPUT.customer\\\\_error\\\\_fields\\\\_fixed[1]\"\n" +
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

        CustomerDataCheckHengineResult hengineResult = JSON.parseObject(JSON.toJSONString(facts.get("OUTPUT")), CustomerDataCheckHengineResult.class);
        Map<String, Object> customerRealnameHistoryclean = hengineResult.getFixedFields("customer_realname_apply2024");
        assert customerRealnameHistoryclean.get("realname").equals("1");
    }

    @Test
    public void getFixedFields() {
    }

    @Test
    public void getAllFixedFields() {
    }
}