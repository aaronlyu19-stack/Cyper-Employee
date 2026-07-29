package cn.caijiajia.user.dao;

import cn.caijiajia.framework.db.routing.RoutingDataSourcePolicy;
import org.springframework.stereotype.Component;

/**
 * @author zhangjiwei
 * @date 2018/11/23
 */
@Component("dynamicDataSource")
public class DynamicDataSource implements RoutingDataSourcePolicy {

    @Override
    public Object determineCurrentLookupKey() {
        return DataSourceContextHolder.getType();
    }

    public static class DataSourceContextHolder {

        public static final String KEY_HUANBEI = "huanbei";
        public static final String KEY_LANSHAN = "lanshan";

        // 线程本地环境
        private static final ThreadLocal<String> contextHolder = new ThreadLocal<String>();

        public static void setHuanbeiType() {
            setType(KEY_HUANBEI);
        }

        public static void setLanshanType() {
            setType(KEY_LANSHAN);
        }

        // 设置数据源类型
        public static void setType(String type) {
            contextHolder.set(type);
        }

        // 获取数据源类型
        public static String getType() {
            String type = contextHolder.get();
            if (type == null) {
                setHuanbeiType();
            }
            return contextHolder.get();
        }

        // 清除数据源类型
        public static void clearType() {
            contextHolder.remove();
        }
    }
}
