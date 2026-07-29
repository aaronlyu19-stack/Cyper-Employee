package cn.sunline.cls.base.facility.hbase;

import cn.caijiajia.hbase.starter.template.HbaseTemplate;
import cn.sunline.cls.base.facility.aspect.executetime.ExecuteTime;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.hadoop.hbase.CompareOperator;
import org.apache.hadoop.hbase.client.Scan;
import org.apache.hadoop.hbase.filter.Filter;
import org.apache.hadoop.hbase.filter.FilterList;
import org.apache.hadoop.hbase.filter.SingleColumnValueFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * hbase相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/14
 */
@Service
public class HbaseService {


    @Autowired
    private HbaseTemplate hbaseTemplate;

    /**
     * 根据rowKey保存数据
     *
     * @param rowKey
     * @param t
     * @return
     */
    @ExecuteTime(name = "hbase:saveByRowKey")
    public <T> T saveByRowKey(String rowKey, T t) throws Exception {
        return hbaseTemplate.saveByRowKey(t, rowKey);
    }

    /**
     * 批量保存
     *
     * @param dataMap key是rowKey,value是rowKey对应的对象
     * @param <T>
     * @return
     */
    @ExecuteTime(name = "hbase:saveBatch")
    public <T> Map<String, T> saveBatch(Map<String, T> dataMap) throws Exception {
        return hbaseTemplate.saveBatch(dataMap);
    }

    /**
     * 根据rowkey获取结果
     *
     * @param rowKey
     * @param clazz
     * @return
     */
    @ExecuteTime(name = "hbase:getByRowKey")
    public <T> T getByRowKey(String rowKey, Class<T> clazz) {
        if (StringUtils.isBlank(rowKey)) {
            return null;
        }
        return hbaseTemplate.getByRowKey(rowKey, clazz);
    }

    /**
     * 根据列查询
     *
     * @param family      裂蔟
     * @param columnName  子列名
     * @param columnValue 子列值
     * @param limit       分页数
     * @param clazz       返回类型
     * @return
     */
    @ExecuteTime(name = "hbase:getByColumn")
    public <T> List<T> getByColumn(String family, String columnName, String columnValue, Integer limit, Class<T> clazz) {
        if (StringUtils.isBlank(columnValue)) {
            return Lists.newArrayList();
        }
        Scan scan = new Scan();
        FilterList filterList = new FilterList(FilterList.Operator.MUST_PASS_ALL);
        Filter filter1 = new SingleColumnValueFilter(family.getBytes(), columnName.getBytes(), CompareOperator.EQUAL, columnValue.getBytes());
        filterList.addFilter(filter1);
        scan.setFilter(filterList);
        scan.setCaching(1000);
        return hbaseTemplate.find(scan, limit, clazz);
    }

    /**
     * 根据列查询
     *
     * @param family      裂蔟
     * @param columnName  子列名
     * @param columnValues 子列值
     * @param limit       分页数
     * @param clazz       返回类型
     * @return
     */
    @ExecuteTime(name = "hbase:getByColumns")
    public <T> List<T> getByColumns(String family, String columnName, List<String> columnValues, Integer limit, Class<T> clazz) {
        Scan scan = new Scan();
        FilterList filterList = new FilterList(FilterList.Operator.MUST_PASS_ONE);
        for (String columnValue : columnValues) {
            if (StringUtils.isNotBlank(columnValue)) {
                Filter filter1 = new SingleColumnValueFilter(family.getBytes(), columnName.getBytes(), CompareOperator.EQUAL, columnValue.getBytes());
                filterList.addFilter(filter1);
            }
        }
        if (CollectionUtils.isNotEmpty(filterList.getFilters())) {
            scan.setFilter(filterList);
            scan.setCaching(1000);
            return hbaseTemplate.find(scan, limit, clazz);
        }
        return Lists.newArrayList();
    }

    /**
     * 根据rowKey删除数据
     *
     * @param tableName  表名
     * @param rowKeys    行列表
     * @param familyName 列簇
     * @return
     */
    @ExecuteTime(name = "hbase:deleteBatch")
    public void deleteBatch(String tableName, List<String> rowKeys, String familyName) {
        hbaseTemplate.deleteBatch(tableName, rowKeys, familyName);
    }
}
