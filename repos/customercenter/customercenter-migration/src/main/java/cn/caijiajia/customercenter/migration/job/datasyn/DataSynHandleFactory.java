package cn.caijiajia.customercenter.migration.job.datasyn;

import cn.caijiajia.customercenter.base.util.SpringBeanUtil;
import cn.caijiajia.customercenter.migration.enums.DataType;

/**
 * 数据同步处理 Handle 工厂
 *
 * @author 付晓飞
 * @date 2024/6/24 5:27 下午
 */
public class DataSynHandleFactory {

    /**
     * 根据数据类型获取数据同步处理类
     *
     * @param dataType 数据类型
     * @return 数据同步处理类
     */
    @SuppressWarnings("unchecked")
    public static <T extends ISynData> IDataSynHandle<? extends T> getDataSynHandle(DataType dataType) {
        return (IDataSynHandle<T>) SpringBeanUtil.getBean(dataType.getHandleClass());
    }

}
