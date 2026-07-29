package cn.caijiajia.lendengine.service.transdata.dataclean;

import cn.caijiajia.lendengine.constant.DataCleanType;

import java.util.List;
import java.util.Map;

/**
 * 数据清洗接口
 *
 * @author 张能华
 * @date 2025/8/9 15:47
 */
public interface DataCleanByDpInterface<T> {

    /**
     * 数据转换
     *
     * @param dataMap 对象map
     * @return 数据类型
     */
    T convert(Map<String, String> dataMap);

    /**
     * 数据处理
     *
     * @param dataList 数据列表
     */
    void dataProcess(List<T> dataList);

    /**
     * 数据类型
     *
     * @return 数据类型
     */
    DataCleanType dataType();

}
