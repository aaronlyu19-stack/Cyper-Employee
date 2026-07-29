package cn.caijiajia.user.utils;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.dao.DynamicDataSource;
import org.apache.commons.lang3.StringUtils;

/**
 * @author zhangjiwei
 * @date 2018/11/23
 */
public class DataSourceUtil {

    public static String JXD = "jxd";

    public static String JXD_PREFIX = JXD + "-";

    public static final String ENTERPRISE_SHUHE = "shuhe";

    public static final String ENTERPRISE_ZHIHE = "zhihe";

    public static void setDataSource() {
        setDataSourceByAppName(ParameterThreadLocal.getRequestChannel(), true);
        setDataSourceByUserId(ParameterThreadLocal.getUid());
    }

    public static void setDataSourceByAppName(String appName, boolean defaultHbIfBlank) {
        if (StringUtils.isNotBlank(appName)) {
            String appNameLow = appName.toLowerCase();
            if (appNameLow.startsWith(JXD)) {
                DynamicDataSource.DataSourceContextHolder.setLanshanType();
            } else if (appNameLow.startsWith("hb") || appNameLow.startsWith("advisor") || appNameLow
                    .startsWith("latte")) {
                DynamicDataSource.DataSourceContextHolder.setHuanbeiType();
            } else if (defaultHbIfBlank) {
                DynamicDataSource.DataSourceContextHolder.setHuanbeiType();
            }
        } else if (defaultHbIfBlank) {
            DynamicDataSource.DataSourceContextHolder.setHuanbeiType();
        }
    }

    public static void setDataSourceByUserId(String userId) {
        if (StringUtils.isBlank(userId)) {
            return;
        }
        if (userId.toLowerCase().startsWith(JXD_PREFIX)) {
            DynamicDataSource.DataSourceContextHolder.setLanshanType();
        } else {
            DynamicDataSource.DataSourceContextHolder.setHuanbeiType();
        }
    }

    public static void setDataSourceByEnterprise(String enterprise) {
        if(StringUtils.isNotBlank(enterprise)) {
            if(StringUtils.equalsIgnoreCase(enterprise, ENTERPRISE_ZHIHE)) {
                DynamicDataSource.DataSourceContextHolder.setLanshanType();
            } else {
                DynamicDataSource.DataSourceContextHolder.setHuanbeiType();
            }
        }
    }

    public static void clearDataSourceType() {
        DynamicDataSource.DataSourceContextHolder.clearType();
    }

    public static String getDataSourceType() {
        return DynamicDataSource.DataSourceContextHolder.getType();
    }

    public static void setDataSourceType(String type) {
        DynamicDataSource.DataSourceContextHolder.setType(type);
    }

    public static boolean isJxd() {
        String type = DynamicDataSource.DataSourceContextHolder.getType();
        if (DynamicDataSource.DataSourceContextHolder.KEY_LANSHAN.equalsIgnoreCase(type)) {
            return true;
        }
        return false;
    }
}
