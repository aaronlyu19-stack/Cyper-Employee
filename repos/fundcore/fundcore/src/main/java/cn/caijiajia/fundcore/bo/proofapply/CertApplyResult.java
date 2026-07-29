package cn.caijiajia.fundcore.bo.proofapply;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName CertApplyResult
 * @Description TODO
 * @Author wangweiye
 * @Date 2023/6/19 10:46
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertApplyResult implements IBaseResult {
    /**
     * 结果
     */
    private StatusEnum status;

    /**
     * 结清证明申请流水
     */
    private String transSerial;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 资方下载编号
     */
    private String downloadNo;
    /**
     * 资方查询编号
     */
    private String queryNo;

    /**
     * 结清证明路径
     */
    private String path;

    private String targetPath;

    /**
     * 下载桶名
     */
    private String bucketName;

    /**
     * 是否通流下载
     */
    private boolean loadStream;

    /**
     * 资方借据号
     */
    private String loanReceiptNo;

    /**
     * Base64文件字符串
     */
    private String base64Stream;


}
