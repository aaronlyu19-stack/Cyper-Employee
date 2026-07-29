package cn.caijiajia.paymentengine.wrapper.card;

import lombok.*;

/**
 * 用户实名信息
 *
 * @author: wuqingwu
 * @create: 2025/03/20 11:18
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRealInfoBO {

    private String uid;
    private String name;
    private String certificateNo;
    private String mobile;
}
