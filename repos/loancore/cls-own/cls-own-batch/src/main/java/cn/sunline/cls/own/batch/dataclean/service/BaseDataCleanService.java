package cn.sunline.cls.own.batch.dataclean.service;

import cn.sunline.cls.own.batch.dataclean.vo.DataCleanExternalData;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * 提供数据清理服务的基础抽象类。
 * 此类设计为泛型类，允许处理不同类型的输入数据T与预期结果E，
 * 并实现了IDataCleanService接口，要求子类必须定义具体的数据处理逻辑。
 *
 * @param <T> 输入数据类型，表示待清理数据的类型。
 * @param <E> 输出结果类型，表示清理后数据或处理结果的类型。
 * @author wangtaotao
 * @date 2024/5/29
 */
public abstract class BaseDataCleanService<T, E> implements IDataCleanService<T, E> {

    /**
     * 处理并清理数据。
     * 该方法首先查询需要清理的数据，然后对每条数据进行上下文转换，最后处理每条转换后的数据。
     *
     * @param dataCleanExternalData 包含外部数据清理所需信息的对象。此对象提供了清理数据所需的所有外部依赖信息。
     */
    public void dataClean(DataCleanExternalData dataCleanExternalData) {
        // 查询需要清理的数据
        final List<T> needCleanDataList = this.queryDataClean(dataCleanExternalData);
        if (CollectionUtils.isNotEmpty(needCleanDataList)) {
            // 对查询到的每条数据进行上下文转换，并处理每条转换后的数据
            needCleanDataList.stream()
                    .map(this::convertContext)
                    .forEach(this::processDataClean);
        }
    }


}
