package cn.caijiajia.paymentengine.common.bo;

import lombok.*;

/**
 * 解除卡绑定关系
 * @description: 解除卡绑定关系
 * @author: wuqingwu
 * @create: 2024/08/12 20:25
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoveBindRelationBo {

    /**
     * 用户标识
     */
    private String uid;

    /**
     * 请求流水号
     */
    private String bizSerial;


    /**
     * 渠道
     */
    private String cardChannel;


    /**
     * 业务类型
     */
    private String businessType;


}
