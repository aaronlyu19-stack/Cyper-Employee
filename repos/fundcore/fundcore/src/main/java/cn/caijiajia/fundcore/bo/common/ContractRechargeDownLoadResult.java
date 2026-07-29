package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 协议回灌结果
 *
 * @author huchen
 * @date 2025/01/22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractRechargeDownLoadResult implements IBaseResult {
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
     * 回灌的协议名
     */
    private String fileName;

    /**
     * 文件内容base64编码
     */
    private String fileContent;

}
