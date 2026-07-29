package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

import java.util.Date;

/**
 * @author shehong
 * @date 2019/9/9
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnjoyPayPrePayResp {

    //出账日
    private Date outAccountDate;

    //还款日
    private Date repayDate;

    //利息
    private Integer interest;
}
