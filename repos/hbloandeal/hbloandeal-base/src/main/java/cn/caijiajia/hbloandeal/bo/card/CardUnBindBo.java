package cn.caijiajia.hbloandeal.bo.card;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午3:53 2018/1/31
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardUnBindBo {

    /** 卡Id */
    private String cardId;

    /** 卡号 */
    private String cardNo;

    /** 加密数据 */
    private String c;

    /** 加密Token */
    private String token;

    private String uid;

    private String disableUnbindCardMsg;

    private Integer disableUnbindCardCode;
}
