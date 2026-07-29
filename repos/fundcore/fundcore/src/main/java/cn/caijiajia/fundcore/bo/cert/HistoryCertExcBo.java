package cn.caijiajia.fundcore.bo.cert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.bo.cert
 * @BelongsProject: fundcore
 * @Description：历史凭证拉取执行参数
 * @date 3/28/23 9:18 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HistoryCertExcBo {

    /**
     * 开始时间
     */
    private String startAt;

    /**
     * 结束时间
     */
    private String endAt;

    /**
     * 放款凭证文件传输接口
     */
    private String loanInterfaceId;

    /**
     * 代偿凭证文件传输接口
     */
    private String compensationInterfaceId;

    /**
     * 放款凭证文件trigger
     */
    private String loanTriggerId;

    /**
     * 代偿凭证文件trigger
     */
    private String compensationTriggerId;

    /**
     * 结清证明文件传输接口
     */
    private String settleInterfaceId;

    /**
     * 结清证明文件trigger
     */
    private String settleTriggerId;

}
