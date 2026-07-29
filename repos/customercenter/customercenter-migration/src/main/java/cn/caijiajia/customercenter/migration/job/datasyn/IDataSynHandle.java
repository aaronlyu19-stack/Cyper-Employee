package cn.caijiajia.customercenter.migration.job.datasyn;

import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Objects;

/**
 * 数据同步处理
 *
 * @author 付晓飞
 * @date 2024/6/24 5:25 下午
 */
public interface IDataSynHandle<T extends ISynData> {

    /**
     * 获取数据（历史同步使用），
     * 需要查询的区间为[minId, maxId]
     *
     * @param minId 最小id
     * @param maxId 最大id
     * @return 数据列表
     */
    List<T> fetchData(Long minId, Long maxId);

    /**
     * 获取数据(增量同步使用)
     * dataPkType 数据查询的主键（可以不是数据库的主键）类型，可以是id、uid、cardId等，
     * 需要根据插入时的类型实现不同的数据查询
     * dataPk 数据查询的主键（可以不是数据库的主键），允许根据插入时的结构实现不同的数据解析
     *
     * @param task
     * @return 数据列表
     */
    default List<T> fetchDataByPk(IncrementDataSynTask task) {
        return null;
    }

    /**
     * 获取数据(增量同步使用)
     * dataPkType 数据查询的主键（可以不是数据库的主键）类型，可以是id、uid、cardId等，
     * 需要根据插入时的类型实现不同的数据查询
     * dataPk 数据查询的主键（可以不是数据库的主键），允许根据插入时的结构实现不同的数据解析
     *
     * @param dataTable  数据表名
     * @param dataPkType 数据查询的主键（可以不是数据库的主键）类型
     * @param dataPk     数据查询的主键
     * @return 数据列表
     */
    default List<T> fetchDataByPk(String dataTable, String dataPkType, String dataPk) {
        IncrementDataSynTask incrementDataSynTask = new IncrementDataSynTask();
        incrementDataSynTask.setDataTable(dataTable);
        incrementDataSynTask.setDataPkType(dataPkType);
        incrementDataSynTask.setDataPk(dataPk);
        return fetchDataByPk(incrementDataSynTask);
    }

    /**
     * 同步数据
     * 抛出 {@link SkipSynException} 时可以通过排除
     * "skeep" 的 error_msg ，跳过同步，
     *
     * @param data 数据
     * @return 是否同步成功
     * 如果返回 false，记录异常信息为：同步失败，任务会下次重新执行，且重试次数不会增加（可能会重复一直执行），适合需要等待某个更新时使用；
     * 如果返回 true，记录异常信息为：同步成功，任务结束；
     * 如果抛出异常（非 SkipSynException），同步失败，记录异常信息，重试次数增加，适合逻辑处理异常的情况；
     */
    boolean synData(T data) throws SkipSynException;

    /**
     * 删除数据
     * 抛出 {@link SkipSynException} 时可以通过排除
     * "skeep" 的 error_msg ，跳过同步，
     *
     * @param dataTable  原数据表名
     * @param dataPk     原数据主键
     * @param dataPkType 原数据主键类型
     * @return 是否同步成功
     * 如果返回 false，记录异常信息为：同步失败，任务会下次重新执行，且重试次数不会增加（可能会重复一直执行），适合需要等待某个更新时使用；
     * 如果返回 true，记录异常信息为：同步成功，任务结束；
     * 如果抛出异常（非 SkipSynException），同步失败，记录异常信息，重试次数增加，适合逻辑处理异常的情况；
     * 默认抛出 SkipSynException，跳过删除处理
     */
    default boolean deleteData(String dataTable, String dataPkType, String dataPk) throws SkipSynException {
        throw SkipSynException.of("跳过删除处理");
    }

    /**
     * 增量数据同步，数据来源binlog
     *
     * @param data          需要同步的数据
     * @param operationType 数据操作类型
     *                      如果返回 false，记录异常信息为：同步失败，任务会下次重新执行，且重试次数不会增加（可能会重复一直执行），适合需要等待某个更新时使用；
     *                      如果返回 true，记录异常信息为：同步成功，任务结束；
     */
    default boolean synIncrementData(T data, String operationType) {
        return false;
    }

    /**
     * 数据比对执行
     *
     * @param data   原数据
     * @param pkType 主键类型
     * @param pk     主键值
     * @return 比对结果：不匹配 true 匹配 false
     */
    default boolean compareData(T data, String pkType, Object pk) {
        return true;
    }

    /**
     * 数据修复执行
     *
     * @param data       原数据
     * @param dataPkType 主键类型
     * @param dataPk     主键值
     * @param errMsg     异常信息
     * @return 修复结果：通过 false 不通过
     */
    default boolean dataRepair(T data, String dataPkType, String dataPk,String errMsg) {
        return true;
    }

    /**
     * 无需处理异常
     */
    class SkipSynException extends RuntimeException {

        private SkipSynException(String msg) {
            super(msg);
        }

        public static SkipSynException of(String msg) {
            return new SkipSynException(msg);
        }
    }


    /**
     * 数据比对公用方法
     *
     * @param originalData 源数据
     * @param targetData   目标表数据
     * @param msg          对比不通过异常信息
     */
    default void compare(Object originalData, Object targetData, String msg) {
        if (Objects.nonNull(originalData) && !Objects.equals(originalData, targetData)) {
            throw CompareException.of(msg);
        }
    }

    /**
     * 数据数量比对
     *
     * @param data 客户中心表数据
     */
    default void numberCompare(List<?> data, String key) {
        if (CollectionUtils.isEmpty(data)) {
            throw CompareException.of(key + "源表存在，目标表不存在");
        }
        if (data.size() > 1) {
            throw CompareException.of(key + "目标表存在多条");
        }
    }

    /**
     * 数据对比不通过抛出异常
     */
    class CompareException extends RuntimeException {
        private CompareException(String msg) {
            super(msg);
        }

        public static CompareException of(String msg) {
            return new CompareException(msg);
        }
    }

    /**
     * 数据修复异常
     */
    class RepairException extends RuntimeException {
        private RepairException(String msg) {
            super(msg);
        }

        public static RepairException of(String msg) {
            return new RepairException(msg);
        }
    }
}
