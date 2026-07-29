package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件传输结果
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 12:04
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileTransferResultBo {

    /**
     * 传输结果
     * <p>
     * SUCCESS(成功), FAIL（失败）, PROCESS（已处理）
     */
    private StatusEnum status;

    /**
     * 上传文件的业务序号
     */
    private String bizSerial;

    /**
     * 目标路径
     */
    private String dstPath;

}
