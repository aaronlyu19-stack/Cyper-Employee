package cn.caijiajia.fundcore.bo.fundgw;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 国民信托对账文件下载结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuomintrustAccountFileDownloadResult implements IBaseResult {

    /**
     * 返回状态
     */
    private StatusEnum status;

    /**
     * 返回状态码
     */
    private String retCode;

    /**
     * 返回状态描述
     */
    private String retMsg;

    /**
     * base64(zip) 格式的对账文件
     */
    private String zipAcctPkg;
}
