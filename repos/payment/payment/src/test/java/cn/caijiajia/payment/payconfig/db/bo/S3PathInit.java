package cn.caijiajia.payment.payconfig.db.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-06-26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class S3PathInit {
    private String remotePath;
    private String localPath;
    private String s3bucket;
    private String absolutePath;
}
