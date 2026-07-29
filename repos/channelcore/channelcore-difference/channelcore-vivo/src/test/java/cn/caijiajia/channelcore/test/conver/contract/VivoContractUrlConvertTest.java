package cn.caijiajia.channelcore.test.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.vivo.conver.contract.VivoContractUrlConvert;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoOutDTO;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class VivoContractUrlConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private VivoContractUrlConvert vivoContractUrlConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("serviceData","1");
        when(userApplyWrapMapper, "getUserApplyPassByCuidNoStatus", any(), any()).thenReturn(new UserApply());
        vivoContractUrlConvert.convertorToRequest(JSONObject.parseObject("{\"openId\":\"1001006884333011066255364\",\"idNo\":\"5221***33\",\"scene\":\"1\",\"phoneNumber\":\"1878***14\",\"creditRefNo\":\"5964975449628672\",\"name\":\"胡游\",\"contactAddress\":\"{\\\"city\\\":\\\"未知市\\\",\\\"detail\\\":\\\"贵州省遵义县虾子镇八节村毛坝组\\\",\\\"district\\\":\\\"遵义县\\\",\\\"province\\\":\\\"贵州省\\\",\\\"street\\\":\\\"虾子镇八节村毛坝组\\\"}\",\"creditTime\":\"20220322 172959\"} "));

        vivoContractUrlConvert.convertToDto(ContractUrlResponse.builder().build());

        //公共异常处理
        vivoContractUrlConvert.exceptionConvert(new ServiceException());
        vivoContractUrlConvert.exceptionConvert(new BizException());
        vivoContractUrlConvert.exceptionConvert(new TerminationException(VivoOutDTO.builder()
                .respCode(RespVivoSysCode.ERROR_400.getCode())
                .errorMsg("error").respDateTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .encryptType("AES")
                .build()));

    }


}
