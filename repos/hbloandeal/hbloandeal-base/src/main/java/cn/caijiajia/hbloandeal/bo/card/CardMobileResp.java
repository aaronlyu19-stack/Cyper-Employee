package cn.caijiajia.hbloandeal.bo.card;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 银行卡绑定的手机号
 * @author: cheneyting
 * @create: 2023-06-5 14:19
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardMobileResp {

    private String mobile;
}
