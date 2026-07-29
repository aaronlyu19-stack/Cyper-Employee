package cn.caijiajia.customercenter.base.resp.card;

import cn.caijiajia.customercenter.base.vo.CardVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 卡查询返回信息
 *
 * @author 黄昊
 * @date 2024/4/29 6:48 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardWrapperResp {

    /**
     * 卡信息
     */
    private CardVo cardVo;

    /**
     * 是否预绑卡 true/是 false/否
     */
    private Boolean preBind;

    /**
     * 是否是注销用户的卡 true/是 false/否
     */
    private Boolean closeUserCard;

    /**
     * 是否是本人卡 true/是 false/否
     */
    private Boolean cardOwner;

}
