package cn.caijiajia.payment.domain.bo.withdraw;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserPayCollectionAccountWithdrawInput {

    private PayChannelEnum payChannelEnum;

    private Date transDate;

}
