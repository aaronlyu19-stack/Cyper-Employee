package cn.caijiajia.user.service;

import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * ScriptServiceTest
 *
 * @author huangchengkang
 * @date 2022/5/25 22:38
 */
@RunWith(MockitoJUnitRunner.class)
public class ScriptServiceTest extends TestCase {
    @InjectMocks
    private ScriptService scriptService;


    @Test
    public void testCloseUserByUid() {
        scriptService.closeUserByUid("");
        scriptService.closeUserByUid("1,2");
        Assert.assertTrue(true);
    }
    @Test
    public void testCloseUserByMobile() {
        scriptService.closeUserByMobile("");
        scriptService.closeUserByMobile("1,2");
        Assert.assertTrue(true);
    }
}