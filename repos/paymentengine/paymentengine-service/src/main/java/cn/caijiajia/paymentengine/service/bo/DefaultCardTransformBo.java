package cn.caijiajia.paymentengine.service.bo;

import lombok.*;

import java.util.Date;

/**
 * @description: 查询默认卡转换对象
 * @author: wuqingwu
 * @create: 2022/09/13 09:48
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefaultCardTransformBo {
    /**
     * cardid和cardno 二选一不为空
     */
    private String cardId;
    private String cardNo;
    /**
     * 确认不能为空。
     */
    private Date updDateTime;
}
