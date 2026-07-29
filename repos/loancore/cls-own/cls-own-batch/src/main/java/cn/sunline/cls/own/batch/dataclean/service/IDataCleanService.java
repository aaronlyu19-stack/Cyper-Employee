package cn.sunline.cls.own.batch.dataclean.service;

import cn.sunline.cls.own.batch.dataclean.vo.DataCleanExternalData;

import java.util.List;

/**
 * 定义数据清理服务的接口。
 * 此接口规定了处理和清理特定类型数据的方法，适用于不同的数据清理场景。
 *
 * @param <T> 输入数据类型，表示待清理数据的类型。
 * @param <E> 输出结果类型，表示清理后数据或处理结果的类型。
 * @author wangtaotao
 * @date 2024/5/29
 */
public interface IDataCleanService<T,E> {

    /**
     * 根据外部数据查询需要清理的数据。
     *
     * @param dataCleanExternalData 外部数据，可能包含用于查询条件的信息。
     * @return List<T> 查询到的数据列表，类型为T。
     */
    List<T> queryDataClean(DataCleanExternalData dataCleanExternalData);

    /**
     * 将查询到的数据转换为处理所需的上下文对象。
     *
     * @param t 查询到的原始数据对象。
     * @return E 转换后的上下文对象，类型为E。
     */
    E convertContext(T t);

    /**
     * 处理数据清理逻辑，使用转换后的上下文对象。
     *
     * @param e 上下文对象，包含处理所需的信息。
     */
    void processDataClean(E e);
}
