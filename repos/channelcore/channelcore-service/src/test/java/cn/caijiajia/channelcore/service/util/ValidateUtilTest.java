package cn.caijiajia.channelcore.service.util;

import cn.caijiajia.channelcore.entity.webvo.BeanValidMsg;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Arrays;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 17:15
 */
public class ValidateUtilTest {


    @Mock
    private ValidatorFactory validatorFactory;

    @Mock
    private Validator validator;

    @InjectMocks
    private ValidateUtil validateUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void validate() {
        // Arrange
        Object obj = null;

        // Act & Assert
        try {
            validateUtil.validate(obj);
            Assert.fail("Expected BizException to be thrown");
        } catch (BizException e) {
            // Verify the exception message and code
            Assert.assertEquals(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), e.getErrorCode());
            Assert.assertEquals("验证参数不能为空", e.getMessage());
        }

    }

    @Test
    public void testValidate() {

    }

    @Test
    public void isWhiteListHit() {
        List<String> whiteList = Arrays.asList();
        BeanValidMsg validMsg = new BeanValidMsg();
        validMsg.setField("test");

        boolean result = ValidateUtil.isWhiteListHit(validMsg, whiteList);

        Assert.assertFalse(result);
    }
}