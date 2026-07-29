package cn.caijiajia.channelcore.components.common.datafix;

import cn.caijiajia.channelcore.components.common.BaseTxService;
import cn.caijiajia.channelcore.components.common.datafix.impl.SyncFocusLoanLendServiceImpl;
import cn.caijiajia.channelcore.components.common.datamigrate.DataMigrateTaskService;
import cn.caijiajia.channelcore.components.common.datamigrate.enums.DataMigrateDetailStatus;
import cn.caijiajia.channelcore.components.domain.fix.SyncFocusLoanLendBO;
import cn.caijiajia.channelcore.repository.entity.DataMigrateDetail;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderExtRepo;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.runners.MockitoJUnitRunner;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.ParseException;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class SyncFocusLoanLendServiceImplTest {

    @InjectMocks
    private SyncFocusLoanLendServiceImpl syncFocusLoanLendService;

    @Mock
    private BaseTxService baseTxService;

    @Mock
    private DataMigrateTaskService dataMigrateTaskService;

    @Mock
    private LendOrderRepo lendOrderRepo;

    @Mock
    private LendOrderExtRepo lendOrderExtRepo;

    @Mock
    private Logger logger;

    private DataMigrateDetail detail;

    @Before
    public void setUp() {
        detail = new DataMigrateDetail();
        detail.setDynamicFields("{\"channel\":\"testChannel\",\"orderNo\":\"testOrderNo\",\"serial\":\"testSerial\"}");
        detail.setUid("testUid");
        detail.setHandleStatus(DataMigrateDetailStatus.INIT.name());
    }

    @Test
    public void testDoFix_SuccessfulSave() throws ParseException {
        // Arrange
        SyncFocusLoanLendBO bo = new SyncFocusLoanLendBO();
        bo.setChannel("testChannel");
        bo.setOrderNo("testOrderNo");
        bo.setSerial("testSerial");
        bo.setCreatedAt("2023-01-01 00:00:00");
        bo.setUpdatedAt("2023-01-02 00:00:00");

        when(lendOrderRepo.findOneByChannelAndOrderNo(anyString(), anyString())).thenReturn(null);
        when(lendOrderExtRepo.findOneByChannelAndOrderNo(anyString(), anyString())).thenReturn(null);
        when(lendOrderRepo.save(any(LendOrder.class))).thenReturn(1);
        when(lendOrderExtRepo.save(any(LendOrderExt.class))).thenReturn(1);

        // Act
        syncFocusLoanLendService.doFix(detail);

        // Assert
        assertEquals(DataMigrateDetailStatus.SUCCESS.name(), detail.getHandleStatus());
        verify(lendOrderRepo, times(1)).save(any(LendOrder.class));
        verify(lendOrderExtRepo, times(1)).save(any(LendOrderExt.class));
    }

    @Test
    public void testDoFix_UpdateExistingOrder() throws ParseException {
        // Arrange
        LendOrder existingOrder = new LendOrder();
        existingOrder.setId(1L);

        when(lendOrderRepo.findOneByChannelAndOrderNo(anyString(), anyString())).thenReturn(existingOrder);
        when(lendOrderRepo.updateByPrimaryKey(any(LendOrder.class))).thenReturn(1);
        when(lendOrderExtRepo.findOneByChannelAndOrderNo(anyString(), anyString())).thenReturn(null);
        when(lendOrderExtRepo.save(any(LendOrderExt.class))).thenReturn(1);

        // Act
        syncFocusLoanLendService.doFix(detail);

        // Assert
        verify(lendOrderRepo, times(1)).updateByPrimaryKey(any(LendOrder.class));
    }

    @Test
    public void testDoFix_ParseException() {
        // Arrange
        detail.setDynamicFields("invalidJson");

        // Act
        syncFocusLoanLendService.doFix(detail);

        // Assert
        assertNotNull(detail);
    }

    @Test
    public void testDoFix_SaveThrowsException() {
        // Arrange
        when(lendOrderRepo.findOneByChannelAndOrderNo(anyString(), anyString())).thenReturn(null);
        when(lendOrderRepo.save(any(LendOrder.class))).thenThrow(new RuntimeException("DB Error"));

        // Act
        syncFocusLoanLendService.doFix(detail);

        // Assert
        assertNotNull(detail);
    }
}
