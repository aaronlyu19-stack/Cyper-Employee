package cn.caijiajia.channelcore.openapi.convert.dxm.lend;

import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmResponse;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/5 18:13
 */
@Ignore
public class DxmLendQueryConvertServiceImplTest {

    @InjectMocks
    private DxmLendQueryConvertServiceImpl service;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {

    }

    @Test
    public void convertToDto() {
    }

    @Test
    public void exceptionConvert() {
        // given
        Throwable throwable = new ServiceException("Service Error", "Error code: 100");

        // when
        DxmResponse response = (DxmResponse) service.exceptionConvert(throwable, null);

        // then
        Assert.assertEquals(DxmResCode.WRONG_ERROR.getCode(), response.getData().getRespCode());
        Assert.assertEquals("系统错误", response.getData().getRespMsg());

        System.out.println(JSON.toJSONString(response));
    }
}