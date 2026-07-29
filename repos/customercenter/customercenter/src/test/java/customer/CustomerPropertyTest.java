package customer;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerCompanyInfoForm;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.util.PhoneUtil;
import cn.caijiajia.customercenter.customer.repository.CustomerCompanyInfoRepo;
import cn.caijiajia.customercenter.customer.service.impl.CustomerPropertyServiceImpl;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

/**
 * 客户资产类单元测试
 *
 * @author 黄士民
 * @date 2024/5/22 16:49
 */
public class CustomerPropertyTest extends BaseMockTest {

    @InjectMocks
    private CustomerPropertyServiceImpl customerPropertyService;

    @Mock
    private CustomerCompanyInfoRepo customerCompanyInfoRepo;


    @Test
    public void testSaveCustomerProperty() {
        CustomerPropertyInfoReq customerPropertyInfoReq = toObject("mockData/customer/CustomerPropertyInfoBo.json", CustomerPropertyInfoReq.class);
        customerPropertyService.saveProperty(customerPropertyInfoReq);

        verify(customerCompanyInfoRepo).saveAllByHints(any(List.class), any());
    }

    @Test
    public void testQueryCustomerProperty() {

    }

    /**
     * 测试手机号归属地工具类
     */
    @Test
    public void test() {
        System.out.println(PhoneUtil.getPhoneGeo("18566027108"));
        System.out.println(PhoneUtil.getPhoneGeo("13644014006"));
        System.out.println(PhoneUtil.getPhoneGeo("18539637811"));
        System.out.println(PhoneUtil.getPhoneGeo("13888784143"));
        System.out.println(PhoneUtil.getPhoneGeo("14737307221"));
    }

    @Test
    public void test1() {
        CustomerCompanyInfoForm customerCompanyInfoForm = new CustomerCompanyInfoForm();
        customerCompanyInfoForm.setCompanyName("aaaa");
        customerCompanyInfoForm.setCompanyAddress("上海市");

        CustomerCompanyInfoForm customerCompanyInfoForm1 = new CustomerCompanyInfoForm();
        customerCompanyInfoForm1.setCompanyName("aaaa");
        customerCompanyInfoForm1.setCompanyAddress("上海市");

        String jsonString = JSONObject.toJSONString(customerCompanyInfoForm);
        String jsonString1 = JSONObject.toJSONString(customerCompanyInfoForm1);

        System.out.println(jsonString1.equals(jsonString));
    }

    @Test
    public void test2() {
        String companyName = "哈尔滨(上海)数禾科技有限公司（个人）";
        if (companyName.contains("（") && companyName.endsWith("）")) {
            int indexOf = companyName.lastIndexOf("（");
            String natureOfBusiness = companyName.substring(indexOf + 1, companyName.length() - 1);
            System.out.println("natureOfBusiness = " + natureOfBusiness);
        }
    }
}
