package cn.caijiajia.loancore.component.bo.common;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 跑批配置
 * @author zfl
 * @date 2024/9/25 11:54
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BatchJobConfigBo {

    private OssConfig ossConfigMap = new OssConfig();

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OssConfig {
        private String fileType;
        private String bucketName;
        private String delimiter;
        //不同的表不同folder
        private String folderName;
        private Integer readeSize;
        private long maxFileSize;
    }
}
