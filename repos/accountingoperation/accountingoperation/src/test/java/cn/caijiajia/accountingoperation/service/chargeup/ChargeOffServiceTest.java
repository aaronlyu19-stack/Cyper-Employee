package cn.caijiajia.accountingoperation.service.chargeup;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.Data;
import org.junit.Ignore;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
@Ignore
public class ChargeOffServiceTest {
    @Test
    public void testJSON() {
        TestBean testBean = new TestBean();
        testBean.setA("test1");
        testBean.setB("test2");
        String jsonString = JSON.toJSONString(testBean);
        String array = "[{\"a\":\"test1\",\"b\":\"test2\"},{\"a\":\"test3\",\"b\":\"test4\"}]";
        ArrayList<TestBean> testBeans = JSON.parseObject(array, new TypeReference<ArrayList<TestBean>>() {
        });
        testBeans.stream().map(testBean1 -> "testBean1 = " + testBean1.getA()).forEach(System.out::println);

    }


}

@Data
class TestBean {
    private String a;
    private String b;
}
