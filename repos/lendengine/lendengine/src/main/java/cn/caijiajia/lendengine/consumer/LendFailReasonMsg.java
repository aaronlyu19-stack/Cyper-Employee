package cn.caijiajia.lendengine.consumer;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by guoxijin on 2018/6/25.
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendFailReasonMsg {

    private String uid;

    private String bank;

    private Integer amount;

    private String stageOrderNo;

    private Long lendDate;

    private String failReason;

    private String assetId;
}
