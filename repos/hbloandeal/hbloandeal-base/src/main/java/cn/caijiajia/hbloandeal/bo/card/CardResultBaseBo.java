package cn.caijiajia.hbloandeal.bo.card;

import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import lombok.*;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午8:00 2018/1/31
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardResultBaseBo {

    /** 处理状态:SUCCESS/FAILED */
    protected CardBindStatusEnum status;

    /** 失败的Code */
    protected Integer code;

    /** 0表示客户端,1表示服务端Error */
    protected Integer errorLevel;

    /** 解绑失败原因 */
    protected String message;

    /** 失败节点 */
    protected String nodeName;

    /** 如果抛异常的异常信息 */
    protected Exception e;
}
