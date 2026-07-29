package cn.caijiajia.lendengine.common.mq;

import lombok.*;

import java.util.Date;

/**
 * 请款消息
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendConfirmMsg {

    private String uid;

    private Date time;

    private String bank;

    private String assetId;

    private String orderNo;

    private Integer amount;

    private String businessType;
}