package cn.caijiajia.customercenter.base.resp.card;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 卡绑定/修改返回信息
 *
 * @author 黄昊
 * @date 2024/4/29 4:53 PM
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardPutResp {

    /**
     * 卡id
     */
    private String cardId;
}
