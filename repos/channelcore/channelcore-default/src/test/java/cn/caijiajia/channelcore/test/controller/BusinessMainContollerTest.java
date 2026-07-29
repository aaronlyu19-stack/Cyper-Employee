package cn.caijiajia.channelcore.test.controller;

import cn.caijiajia.channelcore.difference.defaults.controller.BusinessMainContoller;
//import cn.caijiajia.channelcore.difference.defaults.handle.access.AccessHandlerService;
import cn.caijiajia.channelcore.entity.InDTO;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.configplus.ConfigPlus;
import cn.caijiajia.channelcore.module.remoting.DefaultHttpConvertorImpl;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;
import cn.caijiajia.channelcore.module.remoting.filter.JopGroupFilterChain;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.LoggerOutPutInfo;
//import cn.caijiajia.channelcore.service.common.access.impl.AccessExecutor;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.google.common.collect.Maps;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.reflect.Whitebox;
import org.springframework.http.HttpHeaders;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-12 11:00:08
*/
@Ignore
public class BusinessMainContollerTest extends PowerMockBaseTest {
    @InjectMocks
    private BusinessMainContoller businessMainContoller;
//    @InjectMocks
//    private AccessHandlerService accessHandlerService;
    @Inject
    private BaseController baseController;
    @InjectMocks
    private LoggerOutPutInfo loggerOutPutInfo;
    @Mock
    private JopGroupFilterChain jopGroupFilterChain;
//    @Mock
//    private AccessExecutor accessExecutor;
    @Test
    public void init() throws Exception {
        HttpServletRequest request=null;
        Map<String,String> map= Maps.newHashMap();
        map.put("HELLO","default_Groupling_HELLO");

        Whitebox.setInternalState(businessMainContoller,"systemGroup",map);

//        when(accessExecutor,"access",any()).thenReturn(true);
//
//        Whitebox.setInternalState(accessHandlerService,"accessExecutor",accessExecutor);

        Map<String , RestFullHandlerService> restFulHandlerMap=Maps.newHashMap();
//        restFulHandlerMap.put("access",accessHandlerService);
        Map<String, GroovyHttpConvertor> groovyHttpConvertors=Maps.newHashMap();
        groovyHttpConvertors.put("CONVER_DEAULT", new DefaultHttpConvertorImpl());
        Whitebox.setInternalState(businessMainContoller,"restFulHandlerMap",restFulHandlerMap);
        Whitebox.setInternalState(businessMainContoller,"groovyHttpConvertors",groovyHttpConvertors);

        Whitebox.setInternalState(loggerOutPutInfo,"configPlus",new ConfigPlus());
        Whitebox.setInternalState(businessMainContoller,"loggerOutPutInfo",loggerOutPutInfo);

        AccessRequest accessRequest=new AccessRequest();

        when(jopGroupFilterChain,"doFilter",any(),any()).thenReturn(accessRequest);

        businessMainContoller.init(request,"HELLO","access","{}",new HttpHeaders());

        Whitebox.invokeMethod(businessMainContoller,"handle",null,"HELLO","access","{}");
        InDTO inDTO=new InDTO();
        HttpReqContextLocal.get().setRequest(inDTO);
        ServiceException se=new ServiceException("500","test service exception..");

        Whitebox.invokeMethod(businessMainContoller,"handleException",se);

    }
    @Test
    public  void handle() throws Exception{
        HttpServletRequest request=null;
        Map<String,String> map= Maps.newHashMap();
        map.put("HELLO","default_Groupling_HELLO");

        Whitebox.setInternalState(businessMainContoller,"systemGroup",map);

//        when(accessExecutor,"access",any()).thenReturn(true);
//
//        Whitebox.setInternalState(accessHandlerService,"accessExecutor",accessExecutor);

        Map<String , RestFullHandlerService> restFulHandlerMap=Maps.newHashMap();
//        restFulHandlerMap.put("access",accessHandlerService);
        Map<String, GroovyHttpConvertor> groovyHttpConvertors=Maps.newHashMap();
        groovyHttpConvertors.put("CONVER_DEAULT", new DefaultHttpConvertorImpl());
        Whitebox.setInternalState(businessMainContoller,"restFulHandlerMap",restFulHandlerMap);
        Whitebox.setInternalState(businessMainContoller,"groovyHttpConvertors",groovyHttpConvertors);

        Whitebox.setInternalState(loggerOutPutInfo,"configPlus",new ConfigPlus());
        Whitebox.setInternalState(businessMainContoller,"loggerOutPutInfo",loggerOutPutInfo);

        AccessRequest accessRequest=new AccessRequest();

        when(jopGroupFilterChain,"doFilter",any(),any()).thenReturn(accessRequest);

        Whitebox.invokeMethod(businessMainContoller,"handle","","HELLO","access","{}");

    }

    @Test
    public void handleException() throws Exception{
        HttpReqContextLocal.creation();
        InDTO inDTO=new InDTO();
        HttpReqContextLocal.get().setRequest(inDTO);
        ServiceException se=new ServiceException("500","test service exception..");
        Whitebox.invokeMethod(businessMainContoller,"handleException",se);

    }
}

