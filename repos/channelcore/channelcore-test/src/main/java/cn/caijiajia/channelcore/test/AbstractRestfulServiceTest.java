package cn.caijiajia.channelcore.test;


import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.AbstractTransactionalJUnit4SpringContextTests;
import org.springframework.test.context.junit4.SpringRunner;

//import cn.caijiajia.channelcore.Application;

/**
 * @author shaowei.duan test
 */
@RunWith(SpringRunner.class)
@SpringBootTest( 
//		classes = Application.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ContextConfiguration( initializers = {} )
@AutoConfigureMockMvc
public abstract  class AbstractRestfulServiceTest extends 
AbstractTransactionalJUnit4SpringContextTests{

	@Value("${server.servlet.context-path}")
	protected String contextPath ;

}

