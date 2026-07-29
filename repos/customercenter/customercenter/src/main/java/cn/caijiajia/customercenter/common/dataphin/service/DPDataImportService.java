package cn.caijiajia.customercenter.common.dataphin.service;

import cn.caijiajia.conditioncomputestarter.service.function.util.groovy.SpringBeanUtils;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.common.dataphin.anotations.DPColumn;
import cn.caijiajia.customercenter.common.dataphin.anotations.DPTable;
import cn.caijiajia.customercenter.common.dataphin.interfaces.DPIFiledValueErrorProcess;
import cn.caijiajia.customercenter.common.oss.S3FileTransferService;
import cn.caijiajia.onemeta.common.domain.Column;
import cn.caijiajia.onemeta.common.domain.Table;
import cn.caijiajia.onemeta.feignclient.MetaFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 大屏数据导入服务
 *
 * @author 付晓飞
 * @date 2023/2/23 3:28 下午
 */
@Slf4j
@Service
public class DPDataImportService {

    private final String scene = "DPExport";

    @Resource
    private MetaFeignClient metaFeignClient;

    @Resource
    private S3FileTransferService s3FileTransferService;

    /**
     * 导出数据到指定的数据结构
     * 该方法从数据源读取数据，并将其转换为指定类型的列表
     * 主要步骤包括：获取数据表信息、下载数据、解析数据并转换为指定类型
     *
     * @param dataCls 数据结构的类，用于指定返回列表中元素的类型
     * @param <T> 泛型参数，表示返回列表中元素的类型
     * @return 返回一个指定类型T的列表
     */
    public <T> List<T> export(Class<T> dataCls, String fileName) {

        // 1. 获取dp表信息
        Annotation annotation = dataCls.getAnnotation(DPTable.class);
        if (annotation == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.DP_TABLE_EMPTY, scene, dataCls.getName());
        }
        DPTable dpTable = (DPTable) annotation;
        String table = dpTable.table();
        String app = dpTable.app();
        String schema = dpTable.schema();
        // 2. 根据表信息获取列信息
        Table tableDetail = metaFeignClient.getTableDetail(app, schema, table);
        List<Column> columns = tableDetail.getColumns();

        // 3. 生成文件名规则和下载表数据
        List<String> lines = s3FileTransferService.downloadList(fileName);

        // 4. 根据dp列列表构建set方法
        // 4-1: 按照column的顺序，构建column->顺序的Map
        Map<String, Integer> columnIndex = new HashMap<>(columns.size());
        for (int i = 0; i < columns.size(); i++) {
            String column = columns.get(i).getColumn();
            columnIndex.put(column, i);
        }
        // 4-2: 遍历dataCls的所有属性，根据@DPColumn注解，获取字段的顺序，将Field插入对应的顺序的位置
        Field[] setMethods = new Field[columnIndex.size()];
        Field[] declaredFields = dataCls.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            DPColumn dpColumn = declaredField.getAnnotation(DPColumn.class);
            if (dpColumn == null) {
                continue;
            }
            Integer index = columnIndex.get(dpColumn.column());
            if (index == null) {
                LogUtil.warn("DP字段不存在", scene, log, dataCls.getName(), declaredField.getName(), dpColumn.column());
                continue;
            }
            setMethods[index] = declaredField;
        }

        // 5. 解析数据，并转换成 dataCls
        List<Field> fields = Arrays.asList(setMethods);

        List<T> result = lines.stream().map(line -> {
            String[] split = line.split(",");
            T t = null;
            try {
                t = dataCls.newInstance();
            } catch (Exception e) {
                log.error("");
                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.DATA_CLASS_CONSTRUCTOR_ERROR, scene, dataCls.getName());
            }
            for (int i = 0; i < split.length; i++) {
                // 当对应的列存在时，进行赋值
                if (fields.size() > i && fields.get(i) != null) {
                    Field field = fields.get(i);
                    Object val;
                    String sourceVal = split[i];
                    try {
                        val = valConvert(sourceVal, field.getType());
                    } catch (Exception e) {
                        DPIFiledValueErrorProcess process = SpringBeanUtils.getBean(field.getAnnotation(DPColumn.class).errorProcess());
                        val = process.errorProcess(sourceVal, e, field.getAnnotation(DPColumn.class), field.getType());
                    }
                    try {
                        field.setAccessible(true);
                        field.set(t, val);
                    } catch (IllegalAccessException e) {
                        LogUtil.warn("数据转换异常", scene, log, dataCls.getName(), field.getName(), val, sourceVal);
                    }
                }
            }
            return t;
        }).collect(Collectors.toList());

        // 6. 返回数据
        return result;
    }

    /**
     * 值转换
     *
     * @param source 原值
     * @param type   需要转换的值类型
     * @return 默认返回原值
     */
    private Object valConvert(String source, Class type) {
        if (String.class.equals(type)) {
            return source;
        } else if (Integer.class.equals(type)) {
            return Integer.parseInt(source);
        } else if (BigDecimal.class.equals(type)) {
            return new BigDecimal(source);
        } else if (Date.class.equals(type)) {
            try {
                return DateUtil.parseDate(source, DateStyle.YYYY_MM_DD_HH_MM_SS);
            } catch (Exception e) {
                return DateUtil.parseDate(source, DateStyle.YYYY_MM_DD);
            }
        }
        return source;
    }

}
