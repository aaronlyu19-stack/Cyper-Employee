package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Getter;
import lombok.Setter;

/**
 * 授信结果查询字段映射
 *
 * @author wangtaotao
 */
@Getter
@Setter
public class QueryCreditFieldHandleVo {

    /**
     * 响应结果
     */
    private String result;
    /**
     * 返回码
     */
    private String reasonCode;
    /**
     * 返回信息
     */
    private String reasonMsg;
    /**
     * 授信申请流水号
     */
    private String applyNo;

    private Float dayFeeRate;
}
