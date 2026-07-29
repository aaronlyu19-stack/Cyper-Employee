package cn.caijiajia.fundcore.bo.workorder;


import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @ClassName DownloadFileResult
 * @Author huangzhida
 * @Date 2025-11-26 10:46
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderResp implements IBaseResult {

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

    /**
     * 资方工单号（对应合作机构的serno）
     */
    private String channelWorkOrderNo;

    /**
     * 客服系统工单号（对应合作机构的bizNo）
     */
    private String workOrderNo;

}
