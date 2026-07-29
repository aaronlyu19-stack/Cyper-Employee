package cn.caijiajia.fundcore.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * @author huanghao
 * 证明相关处理状态枚举
 */

public enum CertIssueStatusEnum {
    UPLOADING("文件上传中"),
    INIT("初始化"),
    SUCCESS("成功"),
    FAILED("失败"),
    PROCESSING("文件处理中"),
    PART_SUCCESS("部分成功");

    String desc;

    CertIssueStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public static Map<String, String> CertIssueStatusEnumMap() {
        Map<String, String> CertIssueStatusEnumMap = new HashMap<>();
        for (CertIssueStatusEnum certIssueStatusEnum : values()) {
            CertIssueStatusEnumMap.put(certIssueStatusEnum.name(), certIssueStatusEnum.desc);
        }
        return CertIssueStatusEnumMap;
    }
}
