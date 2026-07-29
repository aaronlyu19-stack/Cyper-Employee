package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.util.List;

/**
 * 绑卡返回结果
 *
 * @Author wuhw
 * @Date 2021-11-09
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BindCardListResult implements IBaseResult{

    /**
     * 状态
     */
    private StatusEnum status;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    List<CardInfoBean> userBindCardList;

}
