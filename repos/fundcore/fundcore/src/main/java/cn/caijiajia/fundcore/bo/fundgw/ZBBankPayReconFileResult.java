package cn.caijiajia.fundcore.bo.fundgw;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TODO
 *
 * @author wanweiying
 * @className ZBBankCompensatoryReconFileQueryResult
 * @date 2025/3/10 15:13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZBBankPayReconFileResult implements IBaseResult {

    /**
     * 结果
     */
    private StatusEnum status;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 文件唯一标识
     */
    private String fileId;
}
