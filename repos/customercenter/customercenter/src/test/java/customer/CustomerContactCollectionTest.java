package customer;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionRepo;
import cn.caijiajia.customercenter.customer.service.impl.CustomerContactCollectionServiceImpl;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.*;

/**
 * 客户号码服务单元测试
 *
 * @author 黄士民
 * @date 2024/5/18 17:42
 */
public class CustomerContactCollectionTest extends BaseMockTest {

    @Mock
    private CustomerContactCollectionRepo customerContactCollectionRepo;

    @Mock
    private CustomerProducer customerProducer;

    @InjectMocks
    private CustomerContactCollectionServiceImpl customerContactCollectionService;

    @Test
    public void addContactCollection() {
        // Arrange
        ContactCollectionSaveReq contactCollectionBo = toObject("mockData/customer/CustomerContactCollectionBo.json", ContactCollectionSaveReq.class);

        customerContactCollectionService.addContactCollection(contactCollectionBo);

        verify(customerContactCollectionRepo, times(1)).saveAllByHints(anyList(), any());
        verify(customerProducer, times(1)).sendContactInfo(anyList());
    }

}
