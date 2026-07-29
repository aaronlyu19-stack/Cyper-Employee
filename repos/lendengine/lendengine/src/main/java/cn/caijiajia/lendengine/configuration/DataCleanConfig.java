package cn.caijiajia.lendengine.configuration;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据清洗配置类
 *
 * @author 张能华
 * @date 2025/8/9 15:53
 */
@Getter
@Setter
public class DataCleanConfig {

    //生产大数据桶
    private String bucketName;

     /**
     * 文件名称
     */
    private String fileName;

    /**
     * 读取 OSS 的文件个数，分页
     */
    private int pageCount = 3;

    /**
     * 循环读取次数
     */
    private int loadCount = 100;


    /**
     * 承接对象 映射oss数据索引
     */
    Map<String, Integer> columnIndex = new HashMap<>();

    /**
     * 停止开关
     */
    private Integer stopSwitch = 0;

    /**
     * 线程数
     */
    private Integer threadCount = 3;

    /**
     * 分割符
     */
    private String delimiter = "&";

    private int batchSaveSize = 30;
}
