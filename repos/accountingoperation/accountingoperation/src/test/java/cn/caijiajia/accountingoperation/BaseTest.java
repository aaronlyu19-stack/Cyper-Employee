package cn.caijiajia.accountingoperation;

import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.innersso.feignclient.InnerssoVoFeignClient;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.realrisk.feignclient.LimitAdjustFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.io.InputStream;
import java.util.List;



/**
 * @author yuyizhao
 */
// @Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = {Application.class})
@ActiveProfiles("local")
public class BaseTest {
  public static final String YYZ = "ea2ca543-3f1c-4eb3-86c2-7db3c0b57db5";
  public static final String YYZ_ORG = "f2cb08b4-ae9e-4671-b79b-9ffcb99afcbf";

  public static final List<String> reasons =
      Lists.newArrayList("死亡", "诈骗", "黄赌毒", "刑事");
  public static final List<String> groups =
      Lists.newArrayList( "特殊");

  @Autowired
  private InnerssoVoFeignClient feignClient;

  @Ignore
  @Test
  public void testListOrg(){
    List<Org> orgs = feignClient.listOrg();
    System.out.println(orgs);
  }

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
}
