package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.ApplicationTest;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Charsets;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.io.InputStream;
import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationTest.class})
@ActiveProfiles("local")
@Ignore
public class BaseTest {

  protected <T> List<T> loadTestObjArray(String path, String fileName, Class<T> clazz) {
    try {
      return JSON.parseArray(loadTestStr(path,fileName), clazz);
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
  }


  protected <T> T loadTestObj(String path, String fileName, Class<T> clazz) {
    try {
      return JSON.parseObject(loadTestStr(path,fileName), clazz);
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
  }

  protected String loadTestStr(String path, String fileName) {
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



  @Test
  public void test() {
    Assert.assertTrue(true);
  }
}
