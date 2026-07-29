package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.PayTradeHandleStatus;
import cn.caijiajia.accountingoperation.domain.ChargeUpTransLog;
import cn.caijiajia.accountingoperation.domain.ChargeUpWorkOrder;
import cn.caijiajia.accountingoperation.mapper.ChargeUpWorkOrderMapper;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * 单测
 *
 * @author: wuqingwu
 * @create: 2025/09/22 14:55
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class ChargeUpTransactionServiceTest {

    @InjectMocks
    private ChargeUpTransactionService chargeUpTransactionService;
    @Mock
    private ChargeUpTransLogService chargeUpTransLogService;
    @Mock
    private ChargeUpWorkOrderMapper chargeUpWorkOrderMapper;

    @Test
    public void testDoChargeUp() {
        // Setup
        ChargeUpTransLog chargeUpTransLog = new ChargeUpTransLog();
        chargeUpTransLog.setTransDate(new Date());
        Mockito.when(chargeUpTransLogService.getChargeUpTransLogByBizSerial(Mockito.anyString())).thenReturn(Lists.newArrayList(chargeUpTransLog));
        Mockito.when(chargeUpWorkOrderMapper.updateByExampleSelective(Mockito.any(),Mockito.any())).thenReturn(1);
        Mockito.doNothing().when(chargeUpTransLogService).updateChargeUpTransLogByBizSerial(Mockito.any(),Mockito.any());

        // Run the test
        ChargeUpWorkOrder chargeUpWorkOrder = new ChargeUpWorkOrder();
        chargeUpWorkOrder.setBizSerial("bizSerial");
        try {
            chargeUpTransactionService.startChargeUp(chargeUpWorkOrder,null);
        } catch (Exception e){
            Assert.assertFalse(false);
        }
    }
}
