package cn.caijiajia.lendengine.rpcservice.vipship.po;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 权益创建入参
 *
 * @author 付晓飞
 * @date 2025/6/7 11:01
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EquityCreateInput {

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 订单号
     */
    private String orderNo;


    /**
     * 权益产品编码
     */
    private String equityProductCd;

    /**
     * 权益token
     */
    private String equityToken;

    /**
     * 资方
     */
    private String bank;

    /**
     * 借款金额
     */
    private Integer lendAmount;

    /**
     * 借款渠道
     */
    private String lendSource;

    /**
     * 开通场景所在资源位
     */
    private String sceneType;

}
