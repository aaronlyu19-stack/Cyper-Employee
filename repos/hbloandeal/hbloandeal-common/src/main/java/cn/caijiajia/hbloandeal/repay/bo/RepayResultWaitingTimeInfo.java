package cn.caijiajia.hbloandeal.repay.bo;

import lombok.*;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.bo
 * @date:2020/11/23
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayResultWaitingTimeInfo {

    private Integer waitingTime;

    private String waitingTimeDesc;

    private String waitingStatusDesc;

}
