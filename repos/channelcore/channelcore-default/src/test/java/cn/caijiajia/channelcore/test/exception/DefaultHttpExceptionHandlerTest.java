package cn.caijiajia.channelcore.test.exception;

import cn.caijiajia.channelcore.difference.defaults.exception.DefaultHttpExceptionHandlers;
import cn.caijiajia.channelcore.entity.InDTO;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * @author xun.wang
 * @description DefaultHttpExceptionHandlerTest
 * @date 2020/11/12 2:43 下午
 */
@Ignore
public class DefaultHttpExceptionHandlerTest extends PowerMockBaseTest {


    @InjectMocks
    private DefaultHttpExceptionHandlers defaultHttpExceptionHandlers;

    @Test
    public void handleException(){
        HttpReqContextLocal.creation();
        InDTO inDTO=new InDTO();
        HttpReqContextLocal.get().setRequest(inDTO);
        ServiceException se=new ServiceException("500","test service exception..");
        defaultHttpExceptionHandlers.handleException(se);
    }
}
