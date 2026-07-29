package cn.caijiajia.fundcore.bo.filegwnotify;


import cn.caijiajia.bankgateway.common.req.FileGwFileMoveNotifyReq;
import cn.caijiajia.fundcore.enums.FileMoveTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件网关通知上下文
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMoveNotifyContext {

    /**
     * 文件类型
     */
    private FileMoveTypeEnum fileMoveTypeEnum;

    /**
     * 资方
     */
    private String bank;

    /**
     * 文件网关转移通知请求
     */
    private FileGwFileMoveNotifyReq fileGwFileMoveNotifyReq;


}
