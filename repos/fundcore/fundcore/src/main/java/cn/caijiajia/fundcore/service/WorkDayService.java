package cn.caijiajia.fundcore.service;

import cn.caijiajia.confplus.starter.global.ConfVersionType;
import cn.caijiajia.fundcore.service.configs.ConfPlusService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 工作日服务
 */
@Slf4j
@Service
public class WorkDayService {

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Autowired
    private ConfPlusService confPlusService;

    private static final String OWN_APPLICATION_NAME = "fundcore";

    private static final String WORKDAY_CONF_PLUS_KEY = "fundcore_workday";

    @Value("${spring.application.name}")
    private String currentApplicationName;

    public void saveWorkDayToConfPlus(String bucketName, String ossPath) {
        List<WorkDay> workDays = s3FileTransferService.processFiles(bucketName, ossPath, initializeIndexMap(), WorkDay.class);

        if (CollectionUtils.isEmpty(workDays)) {
            log.warn("工作日数据文件为空，bucketName {}, ossPatch {}", bucketName, ossPath);
            return;
        }

        // 如果工作日列表不为空，则写入confplus, key为年份，value为该年的工作日列表
        Map<String, List<String>> workDayMap = workDays.stream().collect(Collectors.groupingBy(WorkDay::getYear,
                Collectors.mapping(WorkDay::getDate, Collectors.toList())));

        confPlusService.saveAppConfig(OWN_APPLICATION_NAME, WORKDAY_CONF_PLUS_KEY, workDayMap, ConfVersionType.MAP);

        // fundcore一个配置，多个应用可以共用。所属应用都属于fundcore, 所以需要将不是fundcore的应用关联到当前应用
        if (!currentApplicationName.equals(OWN_APPLICATION_NAME)) {
            confPlusService.relateConfig(WORKDAY_CONF_PLUS_KEY, currentApplicationName);
        }
    }

    /**
     * 初始化索引映射表
     *
     * @return Map<String, Integer> 返回一个映射表，其中键表示字段名称，值表示字段在数据结构中的索引位置。
     */
    private Map<String, Integer> initializeIndexMap() {
        // 创建一个初始容量为8的HashMap对象，用于存储字段名称和其对应的索引值
        Map<String, Integer> indexMap = new HashMap<>(8);

        // 为每个字段指定其索引值
        indexMap.put("date", 0);
        indexMap.put("year", 1);

        // 返回包含字段与索引值映射关系的Map对象
        return indexMap;
    }

    /**
     * 工作日
     */
    @Data
    public static class WorkDay {
        /**
         * 日期
         */
        private String date;

        /**
         * 年份
         */
        private String year;

    }

}
