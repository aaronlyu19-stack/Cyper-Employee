package cn.caijiajia.fundcore.multidb.route;

import cn.caijiajia.framework.db.routing.RoutingDataSourcePolicy;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 数据库路由策略
 *
 * @Author wangjingyuan
 * @Date 2019-05-10 18:59
 * @Version 1.0
 **/
@Slf4j
@Component
public class FundcoreRoutingPolicy implements RoutingDataSourcePolicy {

    /**
     * 获取当前线程处理的资方信息
     *
     * @return
     */
    @Override
    public Object determineCurrentLookupKey() {
        return DbKeyThreadlocalStore.getBankThreadLocal();
    }
}
