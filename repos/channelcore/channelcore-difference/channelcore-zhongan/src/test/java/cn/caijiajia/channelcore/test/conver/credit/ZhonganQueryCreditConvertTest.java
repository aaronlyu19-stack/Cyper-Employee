package cn.caijiajia.channelcore.test.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.zhongan.conver.credit.ZhonganQueryCreditConvert;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit.ZhonganQueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganQueryCreditConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganQueryCreditConvert zhonganQueryCreditConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        zhonganQueryCreditConvert.convertorToRequest("{\"apiName\":\"creditQuery\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 17:52:47\",\"outerCreditApplyNo\":\"HB202205261740402490575614\",\"reqNo\":\"b4f9efb9-e498-477a-80aa-1161b48df707\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_210895060\"}");
    }

    @Test
    public void convertorToRequest01() throws Exception{
        HttpReqContextLocal.creation();
        UserApply ua =new UserApply();
        when(userApplyWrapMapper, "getUserApplyBySerial", any(),any()).thenReturn(ua);
        zhonganQueryCreditConvert.convertorToRequest("{\"apiName\":\"creditQuery\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 17:52:47\",\"outerCreditApplyNo\":\"HB202205261740402490575614\",\"reqNo\":\"b4f9efb9-e498-477a-80aa-1161b48df707\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_210895060\"}");
    }

    @Test
    public void convertorToRequest02() throws Exception{
        HttpReqContextLocal.creation();
        UserApply ua =new UserApply();
        UserApplyLog userApplyLog=new UserApplyLog();
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(),any()).thenReturn(userApplyLog);
        zhonganQueryCreditConvert.convertorToRequest("{\"apiName\":\"creditQuery\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 17:52:47\",\"outerCreditApplyNo\":\"HB202205261740402490575614\",\"reqNo\":\"b4f9efb9-e498-477a-80aa-1161b48df707\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_210895060\"}");
    }


    @Test
    public void convertToDto() throws Exception{
        HttpReqContextLocal.creation();
        QueryCreditResponse queryCreditResponse =new QueryCreditResponse();
        queryCreditResponse.setResult("F");
        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setApplyInfo("{\"contactInfoBO\":{\"closeMobile\":\"13301234567\",\"closeName\":\"顾二二\",\"contactNameFst\":\"顾二二\",\"contactNameSec\":\"顾一一\",\"contactNbrFst\":\"13301234567\",\"contactNbrSec\":\"13301245678\",\"contactRelFst\":\"父母\",\"contactRelSec\":\"子女\"},\"deviceInfoBO\":{},\"faceInfoBO\":{\"facePhoto\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"a92320e4-3aa7-484d-ac50-1079e315b372\",\"filePath\":\"HELLO/face/photo/\"},\"hackScore\":\"100.0\",\"identifyScore\":\"100.0\",\"photo1\":{\"$ref\":\"$.faceInfoBO.facePhoto\"},\"photo2\":{\"$ref\":\"$.faceInfoBO.facePhoto\"},\"photo3\":{\"$ref\":\"$.faceInfoBO.facePhoto\"},\"photo4\":{\"$ref\":\"$.faceInfoBO.facePhoto\"},\"supplier\":\"TENCENT\"},\"identificationInfoBO\":{\"idCardBack\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"7d9b1e36-3c7a-418a-89f1-ff9f93f116e5\",\"filePath\":\"HELLO/idCard/photo/\"},\"idCardFront\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"b51b40d4-30dd-4c49-b599-2c659ddcd078\",\"filePath\":\"HELLO/idCard/photo/\"},\"identificationAddress\":\"江苏省滨海县五汛镇东街路152号\",\"identificationNo\":\"320922198801241786\",\"issueGroup\":\"滨海县公安局\",\"name\":\"顾竹筠\",\"nation\":\"汉\",\"validDate\":\"2034-06-24\"},\"lbsInfoBO\":{},\"userBaseInfoBO\":{\"educationEnum\":\"JUNIOR_SCHOOL\",\"identificationNo\":\"320922198801241786\",\"mobile\":\"13612340000\",\"name\":\"顾竹筠\",\"residenceAddress\":\"北京北京市东城区咯欧诺哦咯lzX5\",\"sex\":\"女\"}}");
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(),any()).thenReturn(userApplyLog);
        queryCreditResponse.setLimit(1000);
        queryCreditResponse.setMinAmount(1000000);
        zhonganQueryCreditConvert.convertToDto(queryCreditResponse);
    }

    @Test
    public void exceptionConvert01() {
        HttpReqContextLocal.creation();
        ZhonganQueryCreditRequest zhonganQueryCreditRequest=new ZhonganQueryCreditRequest();
        HttpReqContextLocal.getArgs().put("zhonganQueryCreditRequest",zhonganQueryCreditRequest);

        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setStatus(SubmitStatusEnum.SUBMIT_FAIL.name());
        HttpReqContextLocal.getArgs().put("userApplyLog",zhonganQueryCreditRequest);
        zhonganQueryCreditConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode()));
    }

    @Test
    public void exceptionConvert02() {
        HttpReqContextLocal.creation();
        ZhonganQueryCreditRequest zhonganQueryCreditRequest=new ZhonganQueryCreditRequest();
        HttpReqContextLocal.getArgs().put("zhonganQueryCreditRequest",zhonganQueryCreditRequest);

        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setStatus(SubmitStatusEnum.SUBMIT_FAIL.name());
        HttpReqContextLocal.getArgs().put("userApplyLog",zhonganQueryCreditRequest);
        zhonganQueryCreditConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode()));
    }

    @Test
    public void exceptionConvert03() {
        HttpReqContextLocal.creation();
        ZhonganQueryCreditRequest zhonganQueryCreditRequest=new ZhonganQueryCreditRequest();
        HttpReqContextLocal.getArgs().put("zhonganQueryCreditRequest",zhonganQueryCreditRequest);

        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setStatus(SubmitStatusEnum.SUBMIT_FAIL.name());
        HttpReqContextLocal.getArgs().put("userApplyLog",zhonganQueryCreditRequest);
        zhonganQueryCreditConvert.exceptionConvert(new BizException());
    }
}