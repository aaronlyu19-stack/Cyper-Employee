package cn.sunline.cls.base.facility;

import com.alibaba.fastjson.JSON;
import org.apache.commons.io.Charsets;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.mockito.MockitoAnnotations;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Type;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/12/4.
 */
public class BaseTest {

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    private String loanCaseJson(String path, String fileName) {
        try {
            ClassLoader classLoader = this.getClass().getClassLoader();
            InputStream resource = StringUtils.isBlank(path) ? classLoader.getResourceAsStream(fileName) :
                    classLoader.getResourceAsStream(path + File.separator + fileName);
            byte[] data = new byte[resource.available()];
            resource.read(data);
            String json = StringUtils.toEncodedString(data, Charsets.UTF_8);
            resource.close();
            return json;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    protected <T> T loanTestObject(String path, String fileName, Class<T> clazz) {
        String data = loanCaseJson(path, fileName);
        return JSON.parseObject(data, clazz);
    }

    protected <T> T loanTestObject(String path, String fileName, Type type) {
        String data = loanCaseJson(path, fileName);
        return JSON.parseObject(data, type);
    }
}
