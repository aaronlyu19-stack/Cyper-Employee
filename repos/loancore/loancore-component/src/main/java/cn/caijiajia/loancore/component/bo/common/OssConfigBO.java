package cn.caijiajia.loancore.component.bo.common;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * OSS配置
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class OssConfigBO {
    /**
     * 文件存储桶名称
     */
    private String bucketName;

    /**
     * 字段配置key:类型 value:字段列表
     */
    private Map<String, String> filedsMap;
}
