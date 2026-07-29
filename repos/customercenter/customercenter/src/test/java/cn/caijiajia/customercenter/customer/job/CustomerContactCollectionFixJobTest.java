
package cn.caijiajia.customercenter.customer.job;


import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.customer.po.CustomerContactCollectionFix;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionFixRepo;
import cn.caijiajia.customercenter.customer.service.datafix.CustomerOnceFixService;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CustomerContactCollectionFixJobTest {

    @InjectMocks
    private CustomerContactCollectionFixJob customerContactCollectionFixJob;

    @Mock
    private CustomerContactCollectionFixRepo customerContactCollectionFixRepo;

    @Mock
    private CustomerOnceFixService customerOnceFixService;

    @Before
    public void setUp() {
        // 在每个测试之前进行任何必要的设置
    }

    @Test
    public void execute_PhoneTypeNotExist_FailJobResult() {
        String externalData = "{\"phoneType\":\"INVALID_PHONE_TYPE\",\"dataNum\":500}";
        JobResult result = customerContactCollectionFixJob.execute(externalData);
        assertEquals(JobResult.fail("不存在该phoneType：INVALID_PHONE_TYPE").getMessage(), result.getMessage());
    }

    @Test
    public void execute_DataNumIsNull_DefaultDataNumUsed() {
        String externalData = "{\"phoneType\":\"PHONE_TYPE_CONTACTS_1\",\"dataNum\":null}";
        List<CustomerContactCollectionFix> collectionFixes = Collections.singletonList(new CustomerContactCollectionFix());
        when(customerContactCollectionFixRepo.findToFix(any(PhoneTypeEnum.class), any(Integer.class)))
                .thenReturn(collectionFixes);

        JobResult result = customerContactCollectionFixJob.execute(externalData);

        assertEquals(JobResult.success().getCode(), result.getCode());
    }

    @Test
    public void execute_NoDataToFix_SuccessJobResult() {
        String externalData = "{\"phoneType\":\"PHONE_TYPE_CONTACTS_1\",\"dataNum\":500}";
        when(customerContactCollectionFixRepo.findToFix(any(PhoneTypeEnum.class), any(Integer.class)))
                .thenReturn(Collections.emptyList());

        JobResult result = customerContactCollectionFixJob.execute(externalData);

        assertEquals(JobResult.success().getCode(), result.getCode());
    }

    @Test
    public void execute_DataToFix_SuccessJobResult() {
        String externalData = "{\"phoneType\":\"PHONE_TYPE_CONTACTS_1\",\"dataNum\":500}";
        CustomerContactCollectionFix collectionFix = new CustomerContactCollectionFix();
        collectionFix.setUid("123");
        List<CustomerContactCollectionFix> collectionFixes = Collections.singletonList(collectionFix);
        when(customerContactCollectionFixRepo.findToFix(any(PhoneTypeEnum.class), any(Integer.class)))
                .thenReturn(collectionFixes);

        JobResult result = customerContactCollectionFixJob.execute(externalData);

        assertEquals(JobResult.success().getCode(), result.getCode());
        Mockito.verify(customerOnceFixService, Mockito.times(1)).contactCollectionStatusFix(any(String.class), any(PhoneTypeEnum.class));
    }
}