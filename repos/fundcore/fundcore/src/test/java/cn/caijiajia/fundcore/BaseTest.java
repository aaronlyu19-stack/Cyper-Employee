package cn.caijiajia.fundcore;

import cn.caijiajia.fundcore.config.groovy.GroovyScriptManageServerConfig;
import cn.caijiajia.fundcore.job.listener.JobAutoLoadListener;
import lombok.extern.slf4j.Slf4j;
import org.junit.runner.RunWith;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author wangjingyuan
 * @Date 2019-05-10 18:11
 * @Version 1.0
 **/

@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT)
@ActiveProfiles("local")
@RunWith(SpringRunner.class)
@Slf4j
public abstract class BaseTest {

    public static void main(String [] args) throws IOException {
        List<String> list = Files.readAllLines(Paths.get("C:\\Users\\admin\\Desktop\\数禾科技\\极融", "ft_msfund_repaydetail_20231124_202311250000000197.txt"));
        for (String str : list) {
            if (str.contains("110103003611100005070003")) {
                System.out.println(str);
            }
        }
    }

}
