package cn.caijiajia.loancore.component.bo.common;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件回灌配置
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class LoanFileRechargeConfig {
    /**
     * 文件前缀
     */
    private String filePathPrefix;

    /**
     * 文件批量处理数量
     */
    private Integer batchSize;

    /**
     * 删除文件批量处理数量
     */
    private Integer deleteBatchSize;

    /**
     * 来源与文件类型的映射关系
     * key:来源
     * value:文件类型
     */
    private Map<String, List<String>> sourceFileTypeMapping = new HashMap<>();
}
