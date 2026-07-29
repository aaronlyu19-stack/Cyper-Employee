package cn.caijiajia.hbloandeal.common.msg;

import lombok.*;

/**
 * @author shehong
 * @date 2019/12/25
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BeyondMaxFeeRateMsg {

    private String uid;

    private String businessType;

    private Integer stageNo;
}

