package cn.caijiajia.channelcore.difference.jingdong.absfactory.entity;

import lombok.*;

import java.io.Serializable;

/**
 * 授信结果查询业务请求中的关键参数信息
 *
 * @author wangtaotao
 * @version 1.0
 */
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditQueryReqBizContent implements Serializable {

    private static final long serialVersionUID = 6579742172252750447L;
    /**
     * 外部流水号，一次请求一个全局唯一的流水号。
     * 暂时没有重复性校验，生成规则为 TX + orgCode + yyyyMMdd + sequence，长度不超过 40 位。
     * 此参数为必填项。
     */
    private String outTradeNo;

    /**
     * 机构编号，用于标识发起请求的机构。
     * 最大长度为 32 位，此参数为必填项。
     */
    private String orgCode;

    /**
     * 项目编号，用于标识具体的项目。
     * 最大长度为 32 位，此参数为必填项。
     */
    private String proNo;

    /**
     * 授信申请单号，由字母及数字组成，不能包含标点符号。
     * 建议格式为 orgCode + yyyyMMdd + sequence 或 orgCode + 合作方自身申请编号，最大长度为 40 位。
     * 此参数为必填项。
     */
    private String applicationNo;
}