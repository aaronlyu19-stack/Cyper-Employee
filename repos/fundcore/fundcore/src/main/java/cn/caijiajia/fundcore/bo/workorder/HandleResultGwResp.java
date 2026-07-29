package cn.caijiajia.fundcore.bo.workorder;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName HandleResultResp
 * @Author huangzhida
 * @Date 2025-11-26 10:46
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HandleResultGwResp implements IBaseResult {

    /**
     * 查询状态
     */
    private StatusEnum status;

    /**
     * 返回码
     */
    private String retCode;

    /**
     * 返回消息
     */
    private String retMsg;
}
