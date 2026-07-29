package cn.caijiajia.channelcore.service.util;

import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;

public class ContactCheckUtilTest extends PowerMockBaseTest {

    @InjectMocks
    private ContactCheckUtil contactCheckUtil;

    @Mock
    private Configs configs;

    @Test
    public void testContactCheck(){
        Mockito.when(configs.getContactNameLength()).thenReturn(60);
        ArrayList<String> sensitiveList = Lists.newArrayList("套现", "抵押", "担保", "代还", "养卡", "零首付", "黑户", "赌", "白条", "卡中介", "高息", "高代", "套公积金", "贷", "催收", "博彩", "bocai");
        Mockito.when(configs.getAddressBookSensitiveList()).thenReturn(sensitiveList);
        ArrayList<String> notSupportList = Lists.newArrayList("自己","我","me","my","本人","新号","工作的手机号","联通号","大王卡","电信卡","移动号","本机","另外的号","另外的卡","卡1","卡2","我的");
        Mockito.when(configs.getContactsNotSupportNameList()).thenReturn(notSupportList);
        try {
            contactCheckUtil.checkMobileNotEqual("17865145634","17865145633");
            contactCheckUtil.checkMoblieRepeat(Lists.newArrayList("17865145635","17865145633"));
            contactCheckUtil.contactNameCheck("赌场老板");
        }catch (BizException e){
            System.out.println(e.getErrorCode() + e.getErrorMessage());
        }
    }

}
