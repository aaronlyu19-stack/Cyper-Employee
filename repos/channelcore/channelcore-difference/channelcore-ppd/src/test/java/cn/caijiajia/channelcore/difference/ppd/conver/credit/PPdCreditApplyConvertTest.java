package cn.caijiajia.channelcore.difference.ppd.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdInDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.difference.ppd.service.PpdUserImageService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.difference.ppd.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class PPdCreditApplyConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private PPdCreditApplyConvert ppdCreditApplyConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private PpdUserImageService ppdUserImageService;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(PPdInDTO.builder().build());
        HttpReqContextLocal.getArgs().put("facts",new JSONObject());
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject());
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        when(userApplyWrapMapper, "getUserApplyPass", any(), any()).thenReturn(new UserApply());
        ppdCreditApplyConvert.convertorToRequest(JSONObject.parseObject("{\"addr_detail\": \"\\u6c5f\\u82cf\\u7701\\u5bbf\\u8fc1\\u5e02\\u5bbf\\u8c6b\\u533a\\u6d66\\u4e1c\\u56fd\\u9645\\u82b1\\u56ed\\u535733\", \"applyDetail\": {\"user_education\": 1, \"is_op_type\": 1, \"user_marriage\": 1, \"email\": \"1002858409@163.com\"}, \"creditInfo\": {\"creditScore\": 4, \"creditLimit\": 0.0, \"idNo\": \"4306123447\", \"realName\": \"\\u595a\\u6c5d\\u946b\", \"mobile\": \"13541234791\", \"contacts_num\": 100, \"creditScoreDetails\": [{\"scoreType\": \"creditScore_v1\", \"score\": 4}]}, \"orderInfo\": {\"order_no\": \"6f25e426-d281-11ec-ad99-00163e0655ea\", \"address_info\": \"{\\\"city\\\": \\\"\\u5e02\\u8f96\\u533a\\\", \\\"town\\\": \\\"\\u4e1c\\u57ce\\u533a\\\", \\\"detail\\\": \\\"\\u5317\\u4eac\\u5e02\\u4e30\\u53f0\\u533a\\u9a6c\\u5bb6\\u5821\\\", \\\"cityKey\\\": \\\"110100\\\", \\\"townKey\\\": \\\"110101\\\", \\\"province\\\": \\\"\\u5317\\u4eac\\u5e02\\\", \\\"provinceKey\\\": \\\"110000\\\"}\", \"product_id\": 13509}, \"work_info\": {\"business_type\": \"1\", \"type\": \"3\", \"name\": \"\\u4fe1\\u4e5f\\u79d1\\u6280\", \"address\": \"\\u5317\\u7f8e\\u56fd\\u9645\\u5546\\u52a1\\u4e2d\\u5fc3\", \"phone\": \"0107856963\", \"area\": \"{\\\"province\\\":\\\"\\u5317\\u4eac\\u5e02\\\",\\\"city\\\":\\\"\\u5e02\\u8f96\\u533a\\\",\\\"town\\\":\\\"\\u4e30\\u53f0\\u533a\\\",\\\"provinceKey\\\":\\\"110000\\\",\\\"cityKey\\\":\\\"110100\\\",\\\"townKey\\\":\\\"110106\\\"}\"}, \"app_location\": {\"lat\": \"31.171998\", \"lon\": \"121.218676\", \"address\": \"\\u4e0a\\u6d77\\u5e02\\u9752\\u6d66\\u533a\\u8d75\\u5df7\\u9547\\u5609\\u677e\\u4e2d\\u8def158\\u53f7\"}, \"emergency_contact_personA_relationship\": \"3\", \"emergency_contact_personB_relationship\": \"7\", \"emergency_contact_personA_name\": \"\\u5f20\\u4e09\", \"emergency_contact_personA_phone\": \"18011234423\", \"emergency_contact_personB_name\": \"\\u6768\\u67f3\", \"emergency_contact_personB_phone\": \"18611234296\", \"Name_OCR\": \"\\u595a\\u6c5d\\u946b\", \"ID_Number_OCR\": \"4306123447\", \"ID_Due_time_OCR\": \"2010.04.05-2030.04.05\", \"ID_Address_OCR\": \"\\u6c5f\\u82cf\\u7701\\u5bbf\\u8fc1\\u5e02\\u5bbf\\u8c6b\\u533a\\u6d66\\u4e1c\\u56fd\\u9645\\u82b1\\u56ed\\u535733\", \"ID_Sex_OCR\": \"\\u7537\", \"ID_Ethnic_OCR\": \"\\u7572\", \"ID_Issue_Org_OCR\": \"\\u5357\\u4eac\\u5e02\\u516c\\u5b89\\u5c40\\u6c5f\\u5b81\\u5206\\u5c40\", \"ID_Positive\": [\"eWwySmtrWHpSVFlhcXhtQ3lPL21VdG1WWk5nemhJZVpXUVY1SFhZYzlvbDVaOU04eUpMRmR4YlFwdVNqdVhraVZwcDNwVVN3YmNhMzdjbjRXYmY2bXRGV2JKTHQ0bjUwd0J2aVRJZ0F1U009\"], \"ID_Negative\": [\"eWwySmtrWHpSVFlhcXhtQ3lPL21VaTRHSVFteXB1eWttWWJSYWQwdWVlVW9mSTdwNTZmTmlrVmVQc1JBc2dyMFFZN3IzNkZiSk9QL1YzbjE4c3REaFhjR1h4cDVObzFsZDBXTUhtQ3RuR1U9\"], \"photo_assay\": {\"eyes_file\": \"eWwySmtrWHpSVFlhcXhtQ3lPL21VaEdaWlc3MVFRSHBrZXJPbXlzbUlPbWhQODFpdEgxaDZJVzdLWWZBTU9PVEt6amlaREliOGtSOUxNNVZCa3lQdHM1M2N6WWVNMGo1anlvV2MzdlJvTHc9\"}, \"confidence_score\": 0.93, \"platform\": \"Android\", \"ip\": \"172.21.32.111\", \"device_info\": {\"android_id\": \"a6269a7d79471fa6\", \"bettary\": 0.96, \"device_id\": \"866778037482407\", \"device_info\": \"Meizu 16th\", \"dns\": \"172.21.35.5\", \"IMEI\": \"866778037482407\", \"is_root\": \"false\", \"is_simulator\": \"false\", \"mac\": \"90:f0:52:73:39:3a\", \"memory\": \"5966196736\", \"os_type\": \"Android\", \"os_version\": \"8.1.0\", \"storage\": \"55824236544\", \"tele_num\": \"[]\", \"udid\": \"866778037482407\", \"unuse_storage\": \"36428881920\", \"wifi\": \"true\", \"wifi_name\": \"ppdai\", \"platform\": \"Android\"}}"));

        ppdCreditApplyConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        ppdCreditApplyConvert.exceptionConvert(new ServiceException());
        ppdCreditApplyConvert.exceptionConvert(new BizException());
        ppdCreditApplyConvert.exceptionConvert(new TerminationException(PPdOutDTO.builder()
                .code(RespPPdSysCode.ERROR_400.getCode())
                .msg("error")
                .build()));

    }


}
