package cn.caijiajia.repayengine.service.hbase;

import cn.caijiajia.hbase.starter.template.HbaseTemplate;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
import cn.caijiajia.repayengine.repository.slaver.dto.TRepayApplySlaver;
import cn.caijiajia.repayengine.service.hbase.table.RepayArchInfo;
import cn.caijiajia.repayengine.service.util.RepayCategoryConverter;
import cn.caijiajia.repayengine.util.DateUtil;
import com.alibaba.lindorm.client.core.utils.Bytes;
import java.util.Collections;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.hadoop.hbase.CompareOperator;
import org.apache.hadoop.hbase.client.Scan;
import org.apache.hadoop.hbase.filter.Filter;
import org.apache.hadoop.hbase.filter.FilterList;
import org.apache.hadoop.hbase.filter.PageFilter;
import org.apache.hadoop.hbase.filter.SingleColumnValueFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: hbase
 * @author: wuqingwu
 * @create: 2023/06/25 11:37
 */
@Service
public class HBaseService {
    @Autowired
    private HbaseTemplate hbaseTemplate;



    /**
     * 根据rowKey保存数据
     *
     * @param rowKey
     * @param t
     * @return
     */
    public <T> T saveByRowKey(String rowKey, T t) throws Exception {
        return hbaseTemplate.saveByRowKey(t, rowKey);
    }

    /**
     * 批量保存
     *
     * @param dataMap key是rowKey,value是rowKey对应的对象
     */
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
    public void deleteBatch(String tableName, List<String> rowKeys, String familyName) {
        hbaseTemplate.deleteBatch(tableName, rowKeys, familyName);
    }

    public List<TRepayApplySlaver> selectByMutilCondition(QueryRepayApplyDef def, int limitSize) {
        if(limitSize <= 0 || def == null){
            return Collections.emptyList();
        }
        Scan scan = new Scan();
        FilterList filterList = new FilterList(FilterList.Operator.MUST_PASS_ALL);
        Filter filter = new SingleColumnValueFilter(RepayArchInfo.FAMILY.getBytes(), RepayArchInfo.UID_COULUM.getBytes(), CompareOperator.EQUAL, def.getUid().getBytes());
        filterList.addFilter(filter);

        if(def.getLastId() != null && def.getLastId() > 0){
            Filter filter1 = new SingleColumnValueFilter(RepayArchInfo.FAMILY.getBytes(), RepayArchInfo.ID_COULUM.getBytes(), CompareOperator.LESS, Bytes.toBytes(def.getLastId()));
            filterList.addFilter(filter1);
        }
        if (def.getTimeStart() != null) {
            Filter filter1 = new SingleColumnValueFilter(RepayArchInfo.FAMILY.getBytes(), RepayArchInfo.CREATE_AT_COULUM.getBytes(), CompareOperator.GREATER_OR_EQUAL, Bytes.toBytes(DateUtil.toLongDateString(def.getTimeStart())));
            filterList.addFilter(filter1);
        }

        if (def.getTimeEnd() != null) {
            Filter filter1 = new SingleColumnValueFilter(RepayArchInfo.FAMILY.getBytes(), RepayArchInfo.CREATE_AT_COULUM.getBytes(), CompareOperator.LESS_OR_EQUAL, Bytes.toBytes(DateUtil.toLongDateString(def.getTimeStart())));
            filterList.addFilter(filter1);
        }
        filterList.addFilter(new PageFilter(limitSize));
        scan.setFilter(filterList);
        scan.setCaching(100);
        List<RepayArchInfo> repayArchInfoList = hbaseTemplate.findByPage(scan, RepayArchInfo.class);
        if(CollectionUtils.isNotEmpty(repayArchInfoList)){
            return repayArchInfoList.stream().map(RepayArchInfo::getRepayApply).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
