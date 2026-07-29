package cn.caijiajia.customercenter.card.bo;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 绑卡结果Bo
 *
 * @author 黄昊
 * @date 2024/5/7 4:41 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PutCardResultBo {

    /**
     * 结果code
     */
    private CodeEnum resultCode;

    /**
     * 卡ID
     */
    private String cardId;

}
