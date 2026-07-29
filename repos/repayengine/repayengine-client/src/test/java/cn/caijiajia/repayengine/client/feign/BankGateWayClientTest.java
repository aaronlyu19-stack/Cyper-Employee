package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.bankgateway.common.dto.EntryNotifyDto;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;

/**
 * BankGateWayClient 单测
 *
 * @author: wuqingwu
 * @create: 2025/12/24
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class BankGateWayClientTest {

    @InjectMocks
    private BankGateWayClient bankGateWayClient;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    /**
     * 【BS-6488】测试entryNotify方法 - 正常场景
     */
    @Test
    public void testEntryNotify_Success() {
        // 准备测试数据
        EntryNotifyDto entryNotifyDto = new EntryNotifyDto();
        entryNotifyDto.setBank(BankEnum.SELF.name());
        entryNotifyDto.setBizSerial("BIZ_SERIAL_001");
        entryNotifyDto.setUid("test_uid_001");
        entryNotifyDto.setRepayAmount(100000);
        entryNotifyDto.setRepayDate(new Date());
        entryNotifyDto.setStagePlanItemList(Lists.newArrayList());
        entryNotifyDto.setDeductBills(Lists.newArrayList());

        // Mock返回值
        Mockito.doNothing().when(bankGatewayProxyService).entryNotify(Mockito.any(EntryNotifyDto.class));

        // 执行测试
        bankGateWayClient.entryNotify(entryNotifyDto);

        // 验证调用
        Mockito.verify(bankGatewayProxyService, Mockito.times(1)).entryNotify(entryNotifyDto);
    }

    /**
     * 【BS-6488】测试entryNotify方法 - 异常场景
     */
    @Test
    public void testEntryNotify_Exception() {
        // 准备测试数据
        EntryNotifyDto entryNotifyDto = new EntryNotifyDto();
        entryNotifyDto.setBank(BankEnum.SELF.name());
        entryNotifyDto.setBizSerial("BIZ_SERIAL_002");
        entryNotifyDto.setUid("test_uid_002");
        entryNotifyDto.setRepayAmount(200000);
        entryNotifyDto.setRepayDate(new Date());

        // Mock抛出异常
        RuntimeException exception = new RuntimeException("Test exception");
        Mockito.doThrow(exception).when(bankGatewayProxyService).entryNotify(Mockito.any(EntryNotifyDto.class));

        // 执行测试并捕获异常
        try {
            bankGateWayClient.entryNotify(entryNotifyDto);
            Assert.fail("Should throw exception");
        } catch (RuntimeException e) {
            // 验证异常
            Assert.assertEquals("Test exception", e.getMessage());
        }

        // 验证调用
        Mockito.verify(bankGatewayProxyService, Mockito.times(1)).entryNotify(entryNotifyDto);
    }

    /**
     * 【BS-6488】测试entryNotify方法 - 验证参数传递
     */
    @Test
    public void testEntryNotify_VerifyParameters() {
        // 准备测试数据
        String expectedBank = BankEnum.SELF.name();
        String expectedBizSerial = "BIZ_SERIAL_003";
        String expectedUid = "test_uid_003";
        Integer expectedRepayAmount = 300000;
        Date expectedRepayDate = new Date();

        EntryNotifyDto entryNotifyDto = new EntryNotifyDto();
        entryNotifyDto.setBank(expectedBank);
        entryNotifyDto.setBizSerial(expectedBizSerial);
        entryNotifyDto.setUid(expectedUid);
        entryNotifyDto.setRepayAmount(expectedRepayAmount);
        entryNotifyDto.setRepayDate(expectedRepayDate);
        entryNotifyDto.setStagePlanItemList(Lists.newArrayList());
        entryNotifyDto.setDeductBills(Lists.newArrayList());

        // Mock返回值
        Mockito.doNothing().when(bankGatewayProxyService).entryNotify(Mockito.any(EntryNotifyDto.class));

        // 执行测试
        bankGateWayClient.entryNotify(entryNotifyDto);

        // 验证调用并检查参数
        Mockito.verify(bankGatewayProxyService, Mockito.times(1)).entryNotify(Mockito.argThat(dto -> {
            Assert.assertEquals(expectedBank, dto.getBank());
            Assert.assertEquals(expectedBizSerial, dto.getBizSerial());
            Assert.assertEquals(expectedUid, dto.getUid());
            Assert.assertEquals(expectedRepayAmount, dto.getRepayAmount());
            Assert.assertEquals(expectedRepayDate, dto.getRepayDate());
            Assert.assertNotNull(dto.getStagePlanItemList());
            Assert.assertNotNull(dto.getDeductBills());
            return true;
        }));
    }
}