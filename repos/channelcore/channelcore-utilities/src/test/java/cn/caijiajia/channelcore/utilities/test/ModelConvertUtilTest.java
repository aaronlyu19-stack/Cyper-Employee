package cn.caijiajia.channelcore.utilities.test;

import cn.caijiajia.channelcore.utilities.convert.ModelConvertUtil;
import org.junit.Ignore;
import org.junit.Test;

import java.util.Date;

@Ignore
public class ModelConvertUtilTest extends PowerMockBaseTest {

    @Test
    public void copyProperties() throws Exception {

        ModelConvertUtil.copyProperties(new Date(), new Date());
    }
}

