package cn.caijiajia.channelcore.difference.jingdong.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongQueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;

import static org.junit.Assert.*;

public class JingdongQueryCreditConvertTest extends PowerMockBaseTest {
    @InjectMocks
    private JingdongQueryCreditConvert jingdongQueryCreditConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Mock
    private Validator validator;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        JingdongQueryCreditRequest jingdongQueryCreditRequest =new JingdongQueryCreditRequest();

        jingdongQueryCreditConvert.convertorToRequest(jingdongQueryCreditRequest);
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        QueryCreditResponse queryCreditResponse =new QueryCreditResponse();

        jingdongQueryCreditConvert.convertToDto(queryCreditResponse);
    }

    @Test
    public void exceptionConvert01() {
        HttpReqContextLocal.creation();

        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setCreatedAt(DateUtil.getNewDate());
        userApplyLog.setStatus(SubmitStatusEnum.SUBMIT_FAIL.name());
        HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);

        ServiceException serviceException=new ServiceException();
        serviceException.setErrorCode(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.name());
        jingdongQueryCreditConvert.exceptionConvert(serviceException);
    }

    @Test
    public void exceptionConvert02() {
        HttpReqContextLocal.creation();
        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setCreatedAt(DateUtil.getNewDate());
//        userApplyLog.setStatus(SubmitStatusEnum.SUBMIT_FAIL.name());
        HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
        ServiceException serviceException=new ServiceException();
        serviceException.setErrorCode(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.name());
        jingdongQueryCreditConvert.exceptionConvert(serviceException);
    }

    @Test
    public void exceptionConvert03() {
        HttpReqContextLocal.creation();
        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setCreatedAt(DateUtil.getNewDate());
        userApplyLog.setStatus(SubmitStatusEnum.SUBMIT_FAIL.name());
        HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
        ServiceException serviceException=new ServiceException();
//        serviceException.setErrorCode(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.name());
        jingdongQueryCreditConvert.exceptionConvert(serviceException);
    }

    @Test
    public void exceptionConvert04() {
        HttpReqContextLocal.creation();
        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setCreatedAt(DateUtil.getNewDate());
        userApplyLog.setStatus(SubmitStatusEnum.SUBMIT_FAIL.name());
        HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
        BizException bizException=new BizException();
//        serviceException.setErrorCode(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.name());
        jingdongQueryCreditConvert.exceptionConvert(bizException);
    }

    @Test
    public void exceptionConvert05() {
        HttpReqContextLocal.creation();
        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setCreatedAt(DateUtil.getNewDate());
        userApplyLog.setStatus(SubmitStatusEnum.SUBMIT_FAIL.name());
        HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
//        serviceException.setErrorCode(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.name());
        jingdongQueryCreditConvert.exceptionConvert(new Exception());
    }
}