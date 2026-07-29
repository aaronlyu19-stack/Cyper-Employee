package cn.caijiajia.fundcore.test;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.obtaindata.TemplateAndParamKey;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
 * @Author wangjingyuan
 * @Date 2019-05-13 14:47
 * @Version 1.0
 **/
@Slf4j
public class UnitTest extends BaseMockTest {
    @Test
    public void test() {
        TemplateAndParamKey key1 = new TemplateAndParamKey();
        key1.setTmplKey("A");
        key1.setOrder(1);

        TemplateAndParamKey key2 = new TemplateAndParamKey();
        key2.setTmplKey("B");
        key2.setOrder(1);

        TemplateAndParamKey key3 = new TemplateAndParamKey();
        key3.setTmplKey("C");
        key3.setOrder(2);


        List<TemplateAndParamKey> tmplAndParamKeys = new ArrayList() {{
            add(key1);
            add(key2);
            add(key3);
        }};
        tmplAndParamKeys.sort(Comparator.comparing(TemplateAndParamKey::getOrder));
        LinkedList<TemplateAndParamKey> linkedList = new LinkedList(tmplAndParamKeys);
        String json = JSONObject.toJSONString(linkedList);
        log.info("{}", JSONObject.toJSONString(linkedList));
        List<TemplateAndParamKey> keys = (List<TemplateAndParamKey>)JSONObject.parse(json);
        log.info("{}", keys);
    }
}
