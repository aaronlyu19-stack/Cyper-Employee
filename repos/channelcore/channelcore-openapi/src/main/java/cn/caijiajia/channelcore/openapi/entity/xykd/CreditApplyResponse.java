package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 授信返回结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditApplyResponse implements Serializable {

    private static final long serialVersionUID = 9204305937934002673L;
    /**
     * 开放平台用户id
     */
    private String openId;
    /**
     * 申请结果状态
     */
    private String result;
    /**
     * 不允许申请原因
     */
    private String refuseMsg;
}
