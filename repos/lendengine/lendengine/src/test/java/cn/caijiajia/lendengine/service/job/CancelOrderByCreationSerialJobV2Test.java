package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;

@Slf4j
public class CancelOrderByCreationSerialJobV2Test {

    private static void updateServiceNormal(CancelOrderByCreationSerialJobV2 jobV2) {
        jobV2.setLoanCoreService(new LoanCoreService() {

            @Override
            public void simpleCancelOrderV2(String bizSerial, boolean rejected, Integer lendAmount, String apiRejectHlOwner) {
                // 测试用
            }
        });
    }

    private static void updateServiceException(CancelOrderByCreationSerialJobV2 jobV2) {
        jobV2.setLoanCoreService(new LoanCoreService() {

            @Override
            public void simpleCancelOrderV2(String bizSerial, boolean rejected, Integer lendAmount, String apiRejectHlOwner) {
                throw new CjjClientException(0, "单元测试用");
            }
        });
    }

    @Test
    public void testJobV2() {
        CancelOrderByCreationSerialJobV2 jobV2 = new CancelOrderByCreationSerialJobV2();
        LELog.info(log, () -> jobV2.execute(null));
        LELog.info(log, () -> jobV2.execute(" "));
        updateServiceNormal(jobV2);
        LELog.info(log, () -> jobV2.execute("\n, sdfsd dsfsdf ,\n\n\n\n sdfsdf\n\n, fdsfsd\n"));
        LELog.info(log, () -> jobV2.execute("\r\n, sdfsd dsfsdf ,\n\n\n\r\n\n\n sdfsdf\r\n\n, fdsfsd\r\n"));
        updateServiceException(jobV2);
        LELog.info(log, () -> jobV2.execute("\r\n, sdfsddsfsdf ,\n\n\n\r\n\n\n, \r\n"));
        Assert.assertNotNull("测试用", jobV2);
    }
}