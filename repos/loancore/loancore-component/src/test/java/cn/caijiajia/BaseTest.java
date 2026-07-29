package cn.caijiajia;


import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Charsets;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

//@Profile({"local"})
@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationTest.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Slf4j
public class BaseTest {

    @Before
    public void initData() {
    }

    protected String readFile(String fileName) {
        try {
            ClassLoader classLoader = this.getClass().getClassLoader();
            InputStream resource = classLoader.getResourceAsStream(fileName);
            byte[] data = new byte[resource.available()];
            resource.read(data);
            String json = StringUtils.toEncodedString(data, Charsets.UTF_8);
            resource.close();
            return json;
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return null;
        }
    }


    protected <T> T readFile(String fileName, Class<T> clz) {
        return JSONObject.parseObject(readFile(fileName), clz);
    }

    protected <T> List<T> readFileList(String fileName, Class<T> clz) {
        return JSONObject.parseArray(readFile(fileName), clz);
    }

    public Map<String, String> loadProperties(String fileName) {
        try {
            InputStream inputStream = ClassLoader.getSystemResourceAsStream(fileName);
            Properties properties = new Properties();
            properties.load(inputStream);

            return properties.entrySet().stream().collect(Collectors.toMap(
                    e -> (String) e.getKey(), e -> (String) e.getValue()));
        } catch (IOException e) {
            return Maps.newHashMap();
        }
    }

    protected <T> void check(T except, T actual) {
        BaseTestWithoutSpring.check(except, actual);
    }
}
