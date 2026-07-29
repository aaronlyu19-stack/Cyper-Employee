package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2023/8/3 14:40
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmSigningCardResp implements Serializable {
    private static final long serialVersionUID = -4330112387845152949L;

    /**
     * 绑卡状态
     * 1-绑卡成功 2-绑卡失败
     */
    private Integer bindStatus;
    /**
     * 绑卡单号
     */
    private String bindId;
    /**
     * 绑卡失败原因码
     */
    private String failCode;
    /**
     * 绑卡失败原因
     */
    private String failReason;

}
