package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.difference.yqg.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.mockito.InjectMocks;

import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_METHOD;
import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_SERVICE_ID;
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.YQG;

public class YqgCreditApplyConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private YqgCreditConvertServiceImpl yqgCreditConvertService;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.CREDIT_APPLY);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.CREDIT_APPLY);
        String requestStr = "{\n" +
                "        \"basic_info\": {\n" +
                "            \"credit_no\": \"1478173014173\",\n" +
                "            \"user_id\": \"90856356\",\n" +
                "            \"product_id\": \"456\",\n" +
                "            \"mobile\": \"15265135632\",\n" +
                "            \"user_name\": \"谢冰冰\",\n" +
                "            \"identity_number\": \"430323199308033037\",\n" +
                "            \"credit_time\": 1732184301000,\n" +
                "            \"contract_agree\": 1\n" +
                "        },\n" +
                "        \"apply_info\": {\n" +
                "            \"source_channel\": 1,\n" +
                "            \"user_education\": 4,\n" +
                "            \"industry\": \"住宿和餐饮业\",\n" +
                "            \"career\": \"店长\",\n" +
                "            \"monthly_income\": 5000,\n" +
                "            \"address_province\": \"湖南省\",\n" +
                "            \"address_city\": \"长沙市\",\n" +
                "            \"address_district\": \"其他\",\n" +
                "            \"address_detail\": \"湖南省桃源柒五组\",\n" +
                "            \"gps_province\": \"湖南省\",\n" +
                "            \"gps_city\": \"长沙市\",\n" +
                "            \"gps_district\": \"岳麓区\",\n" +
                "            \"gps_address\": \"潇湘中路 \",\n" +
                "            \"longitude\": \"112.96724\",\n" +
                "            \"latitude\": \"28.211238\",\n" +
                "            \"immediate_contact\": {\n" +
                "                \"name\": \"兰三妹\",\n" +
                "                \"mobile_phone_no\": \"15165135613\",\n" +
                "                \"relationship\": \"配偶\"\n" +
                "            },\n" +
                "            \"second_immediate_contact\": {\n" +
                "                \"name\": \"伟媳\",\n" +
                "                \"mobile_phone_no\": \"13965135649\",\n" +
                "                \"relationship\": \"朋友\"\n" +
                "            },\n" +
                "            \"loan_use\": 7,\n" +
                "            \"option_info\": {\n" +
                "                \"marital_status\": \"1\"\n" +
                "            },\n" +
                "            \"custom_info\": {\n" +
                "\n" +
                "            }\n" +
                "        },\n" +
                "        \"id_info\": {\n" +
                "            \"name\": \"谢冰冰\",\n" +
                "            \"id_no\": \"430323199308033037\",\n" +
                "            \"sex\": \"男\",\n" +
                "            \"nation\": \"汉\",\n" +
                "            \"address\": \"湖南省桃源县门前街7号\",\n" +
                "            \"issue_agency\": \"桃源县公安局\",\n" +
                "            \"issue_date\": 1222358400000,\n" +
                "            \"expire_date\": 1853510400000,\n" +
                "            \"front_image\": \"token://bd3961396***0f5f37432df\",\n" +
                "            \"back_image\": \"token://414276a5c***4a6f50a8343\"\n" +
                "        },\n" +
                "        \"living_info\": {\n" +
                "            \"image_best\": \"token://45640fd12***2b994ab51f8\",\n" +
                "            \"image_env\": \"token://4fd899af7***81e13be5fdf\",\n" +
                "            \"result_faceid\": {\n" +
                "                \"confidence\": 95.29\n" +
                "            },\n" +
                "            \"living_service\": \"2\"\n" +
                "        },\n" +
                "        \"device_info\": {\n" +
                "            \"ip\": \"120.228.199.113\",\n" +
                "            \"device_model\": \"V1965A\",\n" +
                "            \"os_type\": \"Android\",\n" +
                "            \"os_version\": \"10\",\n" +
                "            \"udid\": \"e7f5838e451a2b24331bf824c9cc71e0c84780595dd5deefc584d3cac5f96350\",\n" +
                "            \"imei\": \"e7f5838e451a2b24331bf824c9cc71e0c84780595dd5deefc584d3cac5f96350\",\n" +
                "            \"app_list\": [\n" +
                "\n" +
                "            ],\n" +
                "            \"sim_card_status\": \"Y\",\n" +
                "            \"is_emulator\": \"N\"\n" +
                "        }\n" +
                "    }";
        CreditApplyRequest request = (CreditApplyRequest) yqgCreditConvertService.convertorToRequest(requestStr, new CreditApplyRequest());
        System.out.println(JSON.toJSONString(request));
        System.out.println(request.getChannelParams());
    }
}
