package cn.caijiajia.channelcore.difference.ppd.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.ppd.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendSubmitRequest;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class PPdLendSubmitConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private PPdLendSubmitConvert ppdLendSubmitConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        LendOrder lendOrder =new LendOrder();
        lendOrder.setLoanStatus("PROCESSING");
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject() {
        });
        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setApplyInfo("{\"applyNo\":\"PPgelitest03340000351111\",\"channelParams\":{\"creditScore\":1,\"creditScoreDetails\":[{\"score\":1,\"scoreType\":\"creditScore_v1\"}],\"creditLimit\":0},\"contactInfoBO\":{\"closeMobile\":\"18015962143\",\"closeName\":\"张三\",\"commonMobile\":\"18612185196\",\"commonName\":\"杨柳\",\"contactNameFst\":\"张三\",\"contactNameSec\":\"杨柳\",\"contactNbrFst\":\"18015962143\",\"contactNbrSec\":\"18612185196\",\"contactRelFst\":\"父母\",\"contactRelSec\":\"其他\",\"otherContactList\":[{\"name\":\"张三\",\"phone\":\"18015962143\"},{\"name\":\"杨柳\",\"phone\":\"18612185196\"}]},\"cuid\":\"4de2d0f965ee1c4e5921f26a03c96e47\",\"deviceInfoBO\":{\"androidId\":\"a6269a7d79471fa6\",\"brand\":\"M\",\"channel\":\"PPD\",\"clientMac\":\"90:f0:52:73:39:3a\",\"imei\":\"866778037482407\",\"isRoot\":\"false\",\"model\":\"e\",\"osType\":\"Android\",\"osVersion\":\"8.1.0\"},\"extendData\":{\"wifi\":true,\"memory\":\"5966196736\",\"device_id\":\"866778037482407\",\"os_version\":\"8.1.0\",\"dns\":\"172.21.35.5\",\"storage\":\"55824236544\",\"is_root\":\"false\",\"is_simulator\":\"false\",\"mac\":\"90:f0:52:73:39:3a\",\"platform\":\"Android\",\"bettary\":0.96,\"unuse_storage\":\"36428881920\",\"device_info\":\"Meizu 16th\",\"tele_num\":\"[]\",\"wifi_name\":\"ppdai\",\"os_type\":\"Android\",\"iMEI\":\"866778037482407\",\"android_id\":\"a6269a7d79471fa6\",\"udid\":\"866778037482407\"},\"faceInfoBO\":{\"facePhoto\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"b697e71d-49c5-427e-aea7-17eca9296903\",\"filePath\":\"channelcore/PPD/face/photo/\"},\"photo1\":{\"$ref\":\"$.faceInfoBO.facePhoto\"},\"photo2\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"5990199c-cb0b-44ad-b43d-78c04f871fa1\",\"filePath\":\"channelcore/PPD/face/photo/\"},\"photo3\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"0cd91c66-9bb2-4a4f-9150-6364bda36048\",\"filePath\":\"channelcore/PPD/face/photo/\"},\"supplier\":\"TC\"},\"identificationInfoBO\":{\"idCardBack\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"16888ffe-ae92-4504-85af-a433fc942ceb\",\"filePath\":\"channelcore/PPD/idCard/photo/\"},\"idCardFront\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"7631a47d-299d-4d1b-abd5-253c05ee9663\",\"filePath\":\"channelcore/PPD/idCard/photo/\"},\"identificationAddress\":\"江苏省宿迁市宿豫区浦东国际花园南33\",\"identificationNo\":\"420101198503252768\",\"issueGroup\":\"南京市公安局江宁分局\",\"name\":\"殷欣欣\",\"nation\":\"汉\",\"validDate\":\"2010.04.05-2030.04.05\"},\"lbsInfoBO\":{\"detailAddress\":\"上海市青浦区赵巷镇嘉松中路158号\",\"ip\":\"172.21.32.111\",\"meridian\":\"31.171998\",\"parallel\":\"121.218676\"},\"userBaseInfoBO\":{\"auditMobile\":\"13750328493\",\"educationEnum\":\"DOCTOR\",\"identificationNo\":\"420101198503252768\",\"marriageEnum\":\"UN_MARRIAGED\",\"mobile\":\"13750328493\",\"name\":\"殷欣欣\",\"sex\":\"男\"}}");
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(),any()).thenReturn(userApplyLog);
        when(apiLendPurposeDictService, "apiLendPurpose", any(),any(),any()).thenReturn("1");

        PPdLendSubmitRequest ppdLendSubmitRequest = JSONObject.parseObject("{\"bank_card\":\"6217***05\",\"bank_mobile\":\"1726***45\",\"loan_amount\":\"1000.0\",\"loan_no\":\"PP05SUB1524999920072941568540\",\"loan_purpose\":\"1\",\"loan_term\":12,\"operation_type\":1,\"order_no\":\"PP051518424009318928384880\",\"term_unit\":2}",PPdLendSubmitRequest.class);

        ppdLendSubmitConvert.convertorToRequest(JSON.toJSONString(ppdLendSubmitRequest));
        DefaultResponseBody lendSubmitResponse=new DefaultResponseBody();
        ppdLendSubmitConvert.convertToDto(lendSubmitResponse);

        //公共异常处理
        ServiceException serviceException=new ServiceException("Error message");
        ppdLendSubmitConvert.exceptionConvert(serviceException);
        ppdLendSubmitConvert.exceptionConvert(new BizException("Error message"));
        ppdLendSubmitConvert.exceptionConvert(new TerminationException(PPdOutDTO.builder()
                .code(RespPPdSysCode.ERROR_400.getCode())
                .msg("error")
                .build()));

    }


}
