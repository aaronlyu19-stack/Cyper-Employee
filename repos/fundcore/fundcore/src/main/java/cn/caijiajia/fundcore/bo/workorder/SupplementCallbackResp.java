package cn.caijiajia.fundcore.bo.workorder;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 工单内容追加回调响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplementCallbackResp {

    private StatusEnum status;

    private String retCode;

    private String retMsg;
}
