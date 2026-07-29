package cn.caijiajia.paymentengine.service.factory;

import org.junit.Test;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/02/22 10:36
 */
public class RedisClientWrapperBeanFactoryTest {

    private RedisClientWrapperBeanFactory redisClientWrapperBeanFactory = new RedisClientWrapperBeanFactory();

    @Test
    public void test(){
        redisClientWrapperBeanFactory.createRedisClientWrapper();
    }
}
