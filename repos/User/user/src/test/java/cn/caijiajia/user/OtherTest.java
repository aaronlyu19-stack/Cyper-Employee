package cn.caijiajia.user;

/**
 * Tests
 *
 * @author huangchengkang
 * @date 2021/8/13 14:53
 */
public class OtherTest {

    @org.junit.Test
    public void test(){
        String emailRegex = "^\\s*\\w+(?:\\.{0,1}[\\w-]+)*@[a-zA-Z0-9]+(?:[-.][a-zA-Z0-9]+)*\\.[a-zA-Z]+\\s*$";
        System.out.println("793272863@qq.com".matches(emailRegex));
    }
}
