package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Esign签章结果
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 20:16
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EsignResult {

    /**
     * 业务编号
     */
    private String bizSerial;

    /**
     * 模板编号
     */
    private String templateCode;

    /**
     * 处理状态 SUCCESS，FAIL
     */
    private String status;

    /**
     * 合同上传路径，状态是SUCCESS有值
     */
    private String filePath;

    /**
     *
     */
    private String imagePath;

    private String bucketName;

    /**
     * 失败原因，状态是FAIL有值
     */
    private String failedReason;

    /**
     * 失败时间，状态是FAIL有值
     */
    private String failTime;

}
