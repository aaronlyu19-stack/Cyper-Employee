package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2020-03-08
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreciseRecoveryBo {

    //接收到消息
    private boolean consumerFlag;

    //推荐金额
    private Integer recommendAmount;

    //推荐分期
    private List<String> recommendStageList;

}
