package cn.caijiajia.payment.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * Created by zengxiaojie on 2019/6/4.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeLogResp {

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务编号
     */
    private String bizNo;

    /**
     * 操作类型
     */
    private String action;

    /**
     * 操作描述
     */
    private String actionDesc;

    /**
     * 请求服务
     */
    private String systemCode;

    /**
     * 修改日志详情信息
     */
    private String remark;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String updatedBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date updatedAt;

}
