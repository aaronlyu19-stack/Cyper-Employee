package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Esign二次签署
 *
 * @Author wangjingyuan
 * @Date 2019-06-25 19:28
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EsignSecondSign {

    /**
     * 业务编号
     */
    private String bizSerial;

    /**
     * 模板编号
     */
    private String templateCode;

    /**
     * 用户Id
     */
    private String borrowerUid;

    /**
     * 桶名称
     */
    private String bucketName;

    /**
     * 合同S3路径
     */
    private String filePath;

    private String repair;

}
