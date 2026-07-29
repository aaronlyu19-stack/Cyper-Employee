package cn.caijiajia.hbloandeal.card.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 禁用弹窗req
 *
 * @author 黄昊
 * @date 2024/9/3 3:11 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PopupBoxForbiddenReq {

    /**
     * 用户id
     */
    private String uid;

    /**
     * 弹窗类型
     */
    private String popupType;

    /**
     * 是否禁用
     */
    private Boolean forbidden = true;


}
