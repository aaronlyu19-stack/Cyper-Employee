package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 * 你我贷绑卡签约响应类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NwdBindCardResponse implements Serializable, cn.caijiajia.channelcore.facade.Response {

    private static final long serialVersionUID = -1581124086379690494L;
    /**
     * 绑卡签约状态；
     * 1-绑卡成功（完成绑卡全流程）
     * 2-绑卡失败（该状态下卡可以不返回，若返回需在desc返回失败原因）
     * 3-未完成签约（只完成部分绑卡）
     * 4-绑卡中（表示当前某一步处于绑卡中）
     * 其他-都做失败处理
     */
    private Integer status;
    /**
     * 当返回预绑卡失败时，需要返回失败原因分类：
     * 1.绑卡失败，银行卡格式有误；
     * 2.绑卡失败，预留手机号和签约行预留手机号不一致；
     * 3.绑卡失败，签约人证件到期；
     * 4.绑卡失败，其它原因；
     */
    private String desc;
    /**
     * 签约号
     */
    private String signNo;
}
