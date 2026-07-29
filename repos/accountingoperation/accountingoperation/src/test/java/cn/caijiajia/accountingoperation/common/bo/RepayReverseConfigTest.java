package cn.caijiajia.accountingoperation.common.bo;

import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * Name: RepayReverseConfigTest<br>
 * Date: 2018/6/20<br>
 * Time: 下午4:28<br>
 *
 * @author yaocheng
 */
@Ignore
public class RepayReverseConfigTest {
    RepayReverseConfig repayReverseConfig = new RepayReverseConfig();


    @Test
    public void testToString() {
        System.out.println(JSON.toJSONString(repayReverseConfig));
    }
}

