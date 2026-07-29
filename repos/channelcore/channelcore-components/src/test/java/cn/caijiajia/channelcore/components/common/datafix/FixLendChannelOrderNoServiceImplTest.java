package cn.caijiajia.channelcore.components.common.datafix;

import cn.caijiajia.channelcore.components.common.BaseTxService;
import cn.caijiajia.channelcore.components.common.datafix.IDataFixService;
import cn.caijiajia.channelcore.components.common.datafix.impl.FixLendChannelOrderNoServiceImpl;
import cn.caijiajia.channelcore.components.common.datamigrate.DataMigrateTaskService;
import cn.caijiajia.channelcore.components.common.datamigrate.enums.DataMigrateDetailStatus;
import cn.caijiajia.channelcore.components.domain.fix.LendOrderNoFixBO;
import cn.caijiajia.channelcore.repository.entity.DataMigrateDetail;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.runners.MockitoJUnitRunner;
import org.slf4j.Logger;

import java.util.Date;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class FixLendChannelOrderNoServiceImplTest {

    @InjectMocks
    private IDataFixService fixService = new FixLendChannelOrderNoServiceImpl();

    @Mock
    private BaseTxService baseTxService;

    @Mock
    private DataMigrateTaskService dataMigrateTaskService;

    @Mock
    private LendOrderRepo lendOrderRepo;

    @Mock
    private Logger logger;

    private DataMigrateDetail detail;

    @Before
    public void setUp() {
        detail = new DataMigrateDetail();
        detail.setId(1L);
        detail.setDynamicFields("{\"channel\":\"testChannel\",\"orderNo\":\"testOrderNo\",\"channelOrderNo\":\"newChannelOrderNo\"}");
        detail.setUid("testUid");
        detail.setHandleStatus(DataMigrateDetailStatus.INIT.name());
        detail.setCreatedAt(new Date());
    }

    @Test
    public void testDoFix_Success() {
        // Arrange
        LendOrder lendOrder = new LendOrder();
        lendOrder.setId(1L);
        lendOrder.setChannel("testChannel");
        lendOrder.setOrderNo("testOrderNo");
        lendOrder.setChannelOrderNo("oldChannelOrderNo");

        when(lendOrderRepo.findOneByChannelAndOrderNo("testChannel", "testOrderNo")).thenReturn(lendOrder);

        // Act
        fixService.doFix(detail);

    }

    @Test
    public void testDoFix_Ignore() {
        // Arrange
        when(lendOrderRepo.findOneByChannelAndOrderNo("testChannel", "testOrderNo")).thenReturn(null);

        // Act
        fixService.doFix(detail);

    }

    @Test
    public void testDoFix_Failed_ParseError() {
        // Arrange
        detail.setDynamicFields("invalid-json");

        // Act
        fixService.doFix(detail);

    }

    @Test
    public void testDoFix_Failed_ExceptionDuringUpdate() {
        // Arrange
        LendOrder lendOrder = new LendOrder();
        lendOrder.setId(1L);
        lendOrder.setChannel("testChannel");
        lendOrder.setOrderNo("testOrderNo");

        when(lendOrderRepo.findOneByChannelAndOrderNo("testChannel", "testOrderNo")).thenReturn(lendOrder);
        doThrow(new RuntimeException("DB Error")).when(lendOrderRepo).updateByPrimaryKey(any(LendOrder.class));

        // Act
        fixService.doFix(detail);

    }
}
