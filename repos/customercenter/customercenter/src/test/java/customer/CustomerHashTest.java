package customer;


import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.HashTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerInfoBaseBo;
import cn.caijiajia.customercenter.customer.po.CustomerHash;
import cn.caijiajia.customercenter.customer.repository.CustomerHashRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.service.impl.CustomerHashServiceImpl;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;



/**
 * '
 * 客户hash单元测试
 *
 * @author 黄士民
 * @date 2024/5/17 17:34
 */
@MockitoSettings(strictness = Strictness.LENIENT)
public class CustomerHashTest extends BaseMockTest {

    @InjectMocks
    private CustomerHashServiceImpl customerHashService;


    @Mock
    private CustomerHashRepo customerHashRepo;

    @Mock
    private ICustomerMainService customerMainService;

    @Mock
    private DistributedLock distributedLock;

    private CustomerInfoBaseBo baseBo;

    @Before
    public void setUp() {
        baseBo = new CustomerInfoBaseBo();
        baseBo.setUid("123");
        baseBo.setMobile("13800138000");
        baseBo.setCertificateNo("110101199003072117");
        baseBo.setName("张三");
    }
    @Test
    public void testSaveOrUpdateCustomerHash_WithBlankMobileOrCertificateNo_ShouldReturnEarly() {
        // 准备数据 - 手机号为空
        baseBo.setMobile("");
        baseBo.setCertificateNo("110101199003072117");

        // 执行方法
        customerHashService.saveOrUpdateCustomerHash(baseBo);

        // 验证没有调用其他方法
        verifyNoInteractions(customerHashRepo);
        verifyNoInteractions(customerMainService);
        verifyNoInteractions(distributedLock);

        // 准备数据 - 身份证号为空
        baseBo.setMobile("13800138000");
        baseBo.setCertificateNo("");

        // 执行方法
        customerHashService.saveOrUpdateCustomerHash(baseBo);

        // 验证没有调用其他方法
        verifyNoInteractions(customerHashRepo);
        verifyNoInteractions(customerMainService);
        verifyNoInteractions(distributedLock);
    }


    @Test
    public void testGetCustomerHashByMd5_ValidType_ShouldReturnList() {
        // 准备数据
        String md5 = "md5hashvalue";
        String type = "mobile_sha256";
        List<CustomerHash> expectedList = new ArrayList<>();
        CustomerHash hash = new CustomerHash();
        hash.setId(1L);
        hash.setUid("123");
        expectedList.add(hash);

        // 模拟方法调用
        when(customerHashRepo.findHahByHashTypeAndMd5(anyString(), any(HashTypeEnum.class))).thenReturn(expectedList);

        // 执行方法
        List<CustomerHash> result = customerHashService.getCustomerHashByMd5(md5, type);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Long.valueOf(1L), result.get(0).getId());
        verify(customerHashRepo, times(1)).findHahByHashTypeAndMd5(anyString(), any(HashTypeEnum.class));
    }

    @Test(expected = CjjClientException.class)
    public void testGetCustomerHashByMd5_InvalidType_ShouldThrowException() {
        // 准备数据 - 无效的类型
        String md5 = "md5hashvalue";
        String type = "INVALID_TYPE";

        // 执行方法，期望抛出异常
        customerHashService.getCustomerHashByMd5(md5, type);
    }

    @Test
    public void testGetCustomerHashByMd5() {
        String md5 = "0deffe0f61494960836b18086a900a77";
        String type = "mobile";
        List<CustomerHash> customerHashList = new ArrayList<>();

        when(customerHashRepo.findHahByHashTypeAndMd5(md5, HashTypeEnum.valueOfByType(type))).thenReturn(customerHashList);

        List<CustomerHash> result = customerHashService.getCustomerHashByMd5(md5, type);
        assertTrue(result.isEmpty());
        verify(customerHashRepo).findHahByHashTypeAndMd5(md5, HashTypeEnum.valueOfByType(type));
    }


    @Test
    public void testCalculateDiffDays() {
        System.out.println(100 % 1);
    }

    @Test
    public void testCustomerCollection() {
        List<String> stringList = Lists.newArrayList("211998e3-c69d-42c2-a1f0-81a3ecfb0d67");
        Integer length = 128;
        tableName(128, stringList);
        tableName(16, stringList);

    }

    private void tableName(Integer length, List<String> stringList) {
        int h;
        int tableName;

        for (String value : stringList) {
            if(value == null){
                tableName=  0;
            }else{
                h = value.hashCode();
                int hash = h ^ (h >>> 16);
                tableName =  (length - 1) & hash;
            }

            System.out.println(value + " = " + tableName);

        }
    }

}
