package cn.caijiajia.lendengine.common.mq;

import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendHoldAmountMsg {

    private String assetId;
    private String type;     //HOLD_AMOUNT,LEND_LIMIT
    private Long amount;
    private Long transTime;
    private String bizSerial;
    private String batchSerial;

    private String bizType;
}
