package cn.caijiajia.payment.service.ossDataSync.process;


import cn.caijiajia.payment.common.enums.SyncDataProcessorEnum;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * 数据同步模版类
 *
 * @Description: 数据同步模版类
 * @Author: caijiajia
 * @Date: 2020/9/5 17:05
 * @param <T> 数据同步对象
 */
public abstract class SyncDataProcessor<T> implements InitializingBean {

    public static final Map<SyncDataProcessorEnum, SyncDataProcessor<?>> INSTANCE_MAP = new HashMap<>();

    /**
     * 数据类型转换
     *
     * @param line 数据行
     * @return 数据类型
     */
    public abstract T convert(String line);

    /**
     * 批量保存数据
     *
     * @param dataList 数据列表
     */
    public abstract void batchSave(List<T> dataList);

    /**
     * 数据类型
     *
     * @return 数据类型枚举
     */
    public abstract SyncDataProcessorEnum dataType();

    @Override
    public void afterPropertiesSet() {
        INSTANCE_MAP.putIfAbsent(dataType(), this);
    }

}
