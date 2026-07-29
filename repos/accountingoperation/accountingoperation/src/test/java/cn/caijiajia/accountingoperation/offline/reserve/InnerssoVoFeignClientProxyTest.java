package cn.caijiajia.accountingoperation.offline.reserve;

import cn.caijiajia.accountingoperation.Application;
import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.innersso.feignclient.InnerssoVoFeignClient;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.innersso.vo.User;
import com.google.common.collect.Lists;
import lombok.Setter;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = {Application.class})
@ActiveProfiles("local")
public class InnerssoVoFeignClientProxyTest {

  @Autowired
  private InnerssoVoFeignClientProxy feignClientProxy;
  @Autowired
  @Setter
  private InnerssoVoFeignClient innerssoVoFeignClient;

  @Ignore
  @Test
  public void subOrg(){
    ArrayList<String> strings = Lists.newArrayList("信贷中台研发部", "测试部门");
    List<Org> orgs1 = feignClientProxy.subOrg(strings);
    System.out.println("");
  }

  @Ignore
  @Test
  public void mysUser(){
    List<User> users = innerssoVoFeignClient.listEmployee();
    User user = users.stream().filter(it -> it.getCommonName().equals("余以召")).findFirst().get();
    //userId= ea2ca543-3f1c-4eb3-86c2-7db3c0b57db5
    //org = f2cb08b4-ae9e-4671-b79b-9ffcb99afcbf
    System.out.println("");
  }


}
