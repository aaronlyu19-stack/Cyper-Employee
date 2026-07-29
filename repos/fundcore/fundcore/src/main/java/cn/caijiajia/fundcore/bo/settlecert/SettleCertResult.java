package cn.caijiajia.fundcore.bo.settlecert;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 结清证明结果
 *
 * @author 胡彪
 * @date 2020-10-13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettleCertResult implements IBaseResult {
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
    private String iosuNo;

    /**
     * 结清证明路径
     */
    private String path;

    /**
     * 下载桶名
     */
    private String bucketName;

    /**
     * 结清证明文件字节流
     */
    private byte[] byteStream;
}
