package cn.caijiajia.loancore.springbatch.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * @author zfl
 * @date 2024/10/17 10:14
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FileOssConfig {
    private String fileType = "oss";
    private String bucketName = "lattebank-bankgateway-sit";
    private String delimiter = ",";
    //不同的表不同folder
    private String folderName = "";
    private Integer readeSize = 30;
    private Date batchDate = new Date();
    private long maxFileSize = 50;
}
