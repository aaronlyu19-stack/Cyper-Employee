package cn.sunline;

import cn.sunline.batch.exectorJob.StartJob;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import com.alibaba.fastjson.JSON;
import org.apache.commons.io.Charsets;
import cn.sunline.common.spring.ServiceDaemon;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.*;
import java.util.Date;
import java.util.UUID;


/**
 * @author yuyizhao
 */
@RunWith(ClsSpringJUnit4ClassRunner.class)
@SpringBootTest(classes = {ServiceDaemon.class})
@ActiveProfiles("local")
public class BaseTest {

  @Autowired
  private StartJob startJob;

  @Test
  public void test() {
    startJob.execute("1");
    System.out.println("test loancorejob");
  }


}
