package cn.caijiajia.repayengine.service.configuration.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/05/14 13:51
 */
@Getter
@Setter
public class ThreadPoolConfig {

    private int corePoolSize;

    private int maxPoolSize;

    private int keepAliveSeconds;

    private int queueCapacity;

}
