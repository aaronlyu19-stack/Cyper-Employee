package cn.caijiajia.customercenter.customer.datafix.check;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.customercenter.base.enums.CustomerEventType;
import cn.caijiajia.customercenter.base.resp.CustomerEventDto;
import cn.caijiajia.customercenter.base.util.MapUtil;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.configuration.CustomerDataCheckConfig;
import cn.caijiajia.customercenter.customer.datafix.FactsEnum;
import cn.caijiajia.customercenter.customer.po.CustomerChangeLog;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import lombok.var;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CustomerDataFixSucProcessTest {

    @InjectMocks
    private CustomerDataFixSucProcess customerDataFixSucProcess;

    @Mock
    private CustomerSnapshotService customerSnapshotService;

    @Mock
    private CustomerProducer customerProducer;

    @Mock
    private CustomerConfigs customerConfigs;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testProcess_NoTagsFixed_ShouldReturnSuccessResult() {
        // Arrange
        ProcessContext<CustomerDataCheckContext> processContext = mock(ProcessContext.class);
        CustomerDataCheckContext dataContext = mock(CustomerDataCheckContext.class);
        when(processContext.getFacts()).thenReturn(MapUtil.of(FactsEnum.CUSTOMER_ERROR_TAGS_FIXED_OUTPUT.getKey(), Collections.emptyList()));

        // Act
        var result = customerDataFixSucProcess.process(processContext, dataContext);

        // Assert
        assertNotNull(result);
        assertSame(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    @Test
    public void testSaveCustomerChangeLog_ShouldCallService() {
        // Arrange
        CustomerMainInfo mainInfoFix = new CustomerMainInfo();
        CustomerMainInfo source = new CustomerMainInfo();
        String bizSerial = "testBizSerial";

        // Act
        customerDataFixSucProcess.saveCustomerChangeLog(mainInfoFix, source, bizSerial);

        // Assert
        verify(customerSnapshotService, times(1)).saveChangeLog(any(CustomerChangeLog.class), eq(source), eq(mainInfoFix));
    }

    @Test
    public void testSendCustomerEvent_ShouldSendMessage() {
        // Arrange
        CustomerMainInfo mainInfoFix = new CustomerMainInfo();
        CustomerMainInfo source = new CustomerMainInfo();
        String bizSerial = "testBizSerial";
        List<String> customerErrorTagsFixed = Arrays.asList("TAG1", "TAG2");

        when(customerConfigs.getCustomerDataCheckConfig()).thenReturn(mock(CustomerDataCheckConfig.class));
        when(customerConfigs.getCustomerDataCheckConfig().getTagCustomerEventMapper())
                .thenReturn(MapUtil.of("TAG1", "CHANGE_INFO"));

        // Act
        customerDataFixSucProcess.sendCustomerEvent(mainInfoFix, source, bizSerial, customerErrorTagsFixed);

        // Assert
        verify(customerProducer, times(1)).customerEvent(any(CustomerEventDto.class));
    }

    @Test
    public void testGetEventTypes_WithValidTags_ShouldReturnEventTypes() {
        // Arrange
        List<String> customerErrorTagsFixed = Arrays.asList("TAG1", "TAG2");

        CustomerDataCheckConfig config = mock(CustomerDataCheckConfig.class);
        when(config.getTagCustomerEventMapper()).thenReturn(MapUtil.of(
                "TAG1", "CREATE,CHANGE_INFO",
                "TAG2", "CHANGE_INFO"
        ));
        when(customerConfigs.getCustomerDataCheckConfig()).thenReturn(config);

        // Act
        Set<CustomerEventType> result = customerDataFixSucProcess.getEventTypes(customerErrorTagsFixed);

        // Assert
        assertTrue(result.contains(CustomerEventType.CREATE));
        assertTrue(result.contains(CustomerEventType.CHANGE_INFO));
        assertEquals(2, result.size());
    }
}
