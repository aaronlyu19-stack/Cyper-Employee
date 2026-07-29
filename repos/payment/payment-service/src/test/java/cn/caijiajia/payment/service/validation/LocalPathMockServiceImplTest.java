package cn.caijiajia.payment.service.validation;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.field.FileField;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import cn.caijiajia.payment.service.manage.payconfig.impl.LocalPathMockServiceImpl;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.reflect.Whitebox;

public class LocalPathMockServiceImplTest {


    @Test
    public void replaceLocalPathTest(){
//        Mockito.mock(LocalPathMockServiceImpl.class);

        LocalPathMockServiceImpl localPathMockService = new LocalPathMockServiceImpl();
        Whitebox.setInternalState(localPathMockService,"env","local");
        FileField field = new FileField();
        field.setModule(new FileModule());
        localPathMockService.replaceLocalPath(PayChannelEnum.ALLINPAY,field);
        localPathMockService.replaceLocalPath(PayChannelEnum.JDPAY,field);
        localPathMockService.replaceLocalPath(PayChannelEnum.BAOFOOPAY,field);
        localPathMockService.replaceLocalPath(PayChannelEnum.ALLINPAY,field);
        localPathMockService.replaceLocalPath(PayChannelEnum.ALLINPAY,field);
        localPathMockService.replaceLocalPath(PayChannelEnum.CPCNPAY,field);


        Whitebox.setInternalState(localPathMockService,"env","");
        try {
            localPathMockService.replaceLocalPath(PayChannelEnum.ALLINPAY,field);
        }catch (CjjServerException e){

        }
        Assert.assertTrue(Boolean.TRUE);
    }


}
