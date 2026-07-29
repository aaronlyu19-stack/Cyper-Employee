package cn.caijiajia.channelcore.difference.jingdong.absfactory.entity;

import lombok.*;

import java.io.Serializable;

/**
 * 授信结果查询响应相关的信息。
 *
 * @author wangtaotao
 * @version 1.0
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CreditQueryRespBizContent implements Serializable {

    private static final long serialVersionUID = 818306533456737353L;
    /**
     * 授信申请单号，由字母及数字组成，不能包含标点符号。
     * 建议按照 "orgCode+yyyyMMdd+sequence" 或者 "orgCode+合作方自身申请编号" 的格式生成，最大长度为 40 位。
     * 该参数是必填项，用于唯一标识一笔授信申请业务。
     */
    private String applicationNo;

    /**
     * 授信状态，需要参考特定的码表来确定具体含义。
     * 该参数是必填项，用于表示当前授信申请所处的阶段或状态。
     */
    private String applyStatus;
}