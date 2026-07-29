package cn.caijiajia.channelcore.difference.jingdong.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.difference.jingdong.conver.access.JingdongAccessConvert;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongCreditApplyRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongCreditApplyResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class JingdongCreditApplyConvertTest extends PowerMockBaseTest {
    @InjectMocks
    private JingdongCreditApplyConvert jingdongCreditApplyConvert;

    @Mock
    private Validator validator;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        JSONObject channelParam = new JSONObject();

        //1
        try {
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);
        } catch (Exception e) {
            e.printStackTrace();
        }

        jingdongCreditApplyConvert.convertorToRequest("{\n" +
                "    \"ocrInfo\": {\n" +
                "        \"signPlace\": \"南京市公安局\",\n" +
                "        \"address\": \"南京市玄武区\",\n" +
                "        \"validDate\": \"20210604-20410604\",\n" +
                "        \"sex\": \"男\",\n" +
                "        \"ethnicGroups\": \"汉\",\n" +
                "        \"name\": \"方舱\",\n" +
                "        \"idNumber\": \"4201***73\"\n" +
                "    },\n" +
                "    \"userInfo\": {\n" +
                "        \"profession\": \"PROFESSION_003\",\n" +
                "        \"education\": \"UNDERGRADUATE\",\n" +
                "        \"userTel\": \"1821***13 \",\n" +
                "        \"username\": \"李莉\",\n" +
                "        \"userId\": \"ss19b5a7e0cb40f78bb1b9462def0012\",\n" +
                "        \"certNo\": \"4201***73\",\n" +
                "        \"homeAddressProvince\": \"上海\",\n" +
                "        \"homeAddressCity\": \"上海市\",\n" +
                "        \"homeAddressArea\": \"徐汇区\",\n" +
                "        \"homeAddressDetail\": \"上海上海市徐汇区天平路街道京东大厦A座\",\n" +
                "        \"school\": \"河北工业大学\",\n" +
                "        \"marriage\": \"UNMARRIED\",\n" +
                "        \"emergList\": [\n" +
                "            {\n" +
                "                \"emergName\": \"任波光\",\n" +
                "                \"emergRelation\": \"PARENT\",\n" +
                "                \"emergTel\": \"\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"emergName\": \"阿里发\",\n" +
                "                \"emergRelation\": \"CLASSMATE\",\n" +
                "                \"emergTel\": \"1876***32\"\n" +
                "            }\n" +
                "        ],\n" +
                "        \"monthlyIncome\": \"LEVEL_7\"\n" +
                "    },\n" +
                "    \"productId\": \"1917980058\",   //测试和生产都是这个\n" +
                "    \"applyNo\": \"ss1220711433111003\",\n" +
                "    \"notifyUrl\": \"http://59.151.67.81:1239/inv/crpl/loan/v2\",\n" +
                "    \"applyTime\": \"20220711140644\"\n" +
                "}");



    }


    @Test
    public void convertorToRequest2() {
        HttpReqContextLocal.creation();
        JSONObject channelParam = new JSONObject();

        //1
        try {
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);
        } catch (Exception e) {
            e.printStackTrace();
        }

        jingdongCreditApplyConvert.convertorToRequest("{\n" +
                "    \"ocrInfo\": {\n" +
                "        \"signPlace\": \"南京市公安局\",\n" +
                "        \"address\": \"南京市玄武区\",\n" +
                "        \"validDate\": \"20210604-20410604\",\n" +
                "        \"sex\": \"男\",\n" +
                "        \"ethnicGroups\": \"汉\",\n" +
                "        \"name\": \"方舱\",\n" +
                "        \"idNumber\": \"4201***73\"\n" +
                "    },\n" +
                "    \"userInfo\": {\n" +
                "        \"profession\": \"PROFESSION_003\",\n" +
                "        \"education\": \"UNDERGRADUATE\",\n" +
                "        \"userTel\": \"1821***13 \",\n" +
                "        \"username\": \"李莉\",\n" +
                "        \"userId\": \"ss19b5a7e0cb40f78bb1b9462def0012\",\n" +
                "        \"certNo\": \"4201***73\",\n" +
                "        \"homeAddressProvince\": \"上海\",\n" +
                "        \"homeAddressCity\": \"上海市\",\n" +
                "        \"homeAddressArea\": \"徐汇区\",\n" +
                "        \"homeAddressDetail\": \"上海上海市徐汇区天平路街道京东大厦A座\",\n" +
                "        \"school\": \"河北工业大学\",\n" +
                "        \"marriage\": \"UNMARRIED\",\n" +
                "        \"emergList\": [\n" +
                "            {\n" +
                "                \"emergName\": \"任波光\",\n" +
                "                \"emergRelation\": \"PARENT\",\n" +
                "                \"emergTel\": \"\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"emergName\": \"阿里发\",\n" +
                "                \"emergRelation\": \"CLASSMATE\",\n" +
                "                \"emergTel\": \"1876***32\"\n" +
                "            }\n" +
                "        ],\n" +
                "        \"monthlyIncome\": \"LEVEL_7\"\n" +
                "    },\n" +
                "    \"productId\": \"1917980058\",   //测试和生产都是这个\n" +
                "    \"applyNo\": \"ss1220711433111003\",\n" +
                "    \"notifyUrl\": \"http://59.151.67.81:1239/inv/crpl/loan/v2\",\n" +
                "    \"applyTime\": \"20220711140644\"\n" +
                "}");



    }

    @Test
    public void convertToDto() {
        DefaultResponseBody responseBody=new DefaultResponseBody();
        jingdongCreditApplyConvert.convertToDto(responseBody);
    }



    @Test
    public void exceptionConvert() {
        TerminationException terminationException=new TerminationException(new JingdongCreditApplyResponse());
        jingdongCreditApplyConvert.exceptionConvert(terminationException);
    }
}