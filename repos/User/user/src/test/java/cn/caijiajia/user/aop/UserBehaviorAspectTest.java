package cn.caijiajia.user.aop;

import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.vcode.common.req.SendVCodeReq;
import cn.caijiajia.vcode.common.req.VerifyVCodeReq;
import org.aspectj.lang.JoinPoint;
import org.jetbrains.annotations.NotNull;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class UserBehaviorAspectTest extends BaseTest {
    @InjectMocks
    private UserBehaviorAspect aspect;

    @Mock
    private UserBehaviorService userBehaviorService;

    @Mock
    private UserDao userDao;

    @Test
    public void testSendVCodePointCut() throws Exception {
        try {
            aspect.sendVCodePointCut();
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testVerifyVCodePointCut() throws Exception {
        try {
            aspect.verifyVCodePointCut();
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSendVCodeBehaviorOnException() throws Exception {
        CjjClientException cjjClientException = new CjjClientException();
        JoinPoint joinPoint = getSendVCodeJoinPoint();
        try {
            aspect.sendVCodeBehaviorOnException(joinPoint, cjjClientException);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSendVCodeBehaviorOnSuccess() throws Exception {
        JoinPoint joinPoint = getSendVCodeJoinPoint();
        try {
            aspect.sendVCodeBehaviorOnSuccess(joinPoint);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    @NotNull
    private JoinPoint getSendVCodeJoinPoint() {
        JoinPoint joinPoint = PowerMockito.mock(JoinPoint.class);
        SendVCodeReq sendVCodeReq = new SendVCodeReq();
        Object[] args = new Object[]{sendVCodeReq};
        PowerMockito.when(joinPoint.getArgs()).thenReturn(args);
        PowerMockito.doNothing().when(userBehaviorService).saveBehavior(any());
        PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(null);
        return joinPoint;
    }


    @Test
    public void testCommitVcodeBehavior() throws Exception {
        JoinPoint joinPoint = getVerifyVCodeJoinPoint();
        try {
            aspect.commitVcodeBehavior(joinPoint);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testVerifyVCodeBehaviorOnException() throws Exception {
        JoinPoint joinPoint = getVerifyVCodeJoinPoint();
        CjjClientException cjjClientException = new CjjClientException();
        try {
            aspect.verifyVCodeBehaviorOnException(joinPoint, cjjClientException);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testVerifyVCodeBehaviorOnSuccess() throws Exception {
        JoinPoint joinPoint = getVerifyVCodeJoinPoint();
        try {
            aspect.verifyVCodeBehaviorOnSuccess(joinPoint);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testIsNoRegisterUser() throws Exception {
        PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(null);
        Assert.assertFalse(aspect.isNoRegisterUser(mobile()));
    }

    @NotNull
    private JoinPoint getVerifyVCodeJoinPoint() {
        JoinPoint joinPoint = PowerMockito.mock(JoinPoint.class);
        VerifyVCodeReq verifyVCodeReq = new VerifyVCodeReq();
        Object[] args = new Object[]{verifyVCodeReq};
        PowerMockito.when(joinPoint.getArgs()).thenReturn(args);
        PowerMockito.doNothing().when(userBehaviorService).saveBehavior(any());
        PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(null);
        return joinPoint;
    }

}
