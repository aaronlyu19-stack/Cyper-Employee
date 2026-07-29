package cn.caijiajia;


import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationTest.class})
public class BaseTest {
  @Test
  public void test() {
    System.out.println("test");
  }

}
