package cn.caijiajia.hbloandeal.lend.msg;

import cn.caijiajia.loanproduct.common.constant.LendStepEnum;
import lombok.*;

import java.util.Date;

/**
 * LendStepMsg
 *
 * @author: huang_jiangling
 * @date: 2019-05-31
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendStepMsg {

    private String uid;

    private Date time;

    private String bank;

    private String assetId;

    private LendStepEnum step;

    private String orderNo;

    private Integer amount;

    private String businessType;
}
