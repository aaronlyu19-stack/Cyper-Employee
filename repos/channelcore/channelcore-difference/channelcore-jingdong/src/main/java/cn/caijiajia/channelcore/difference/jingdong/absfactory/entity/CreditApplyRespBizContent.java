package cn.caijiajia.channelcore.difference.jingdong.absfactory.entity;

import lombok.*;

import java.io.Serializable;

/**
 * 授信申请响应相关信息的实体类
 *
 * @author wangtaotao
 * @version 1.0
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CreditApplyRespBizContent implements Serializable {


    private static final long serialVersionUID = 4109092569915085837L;
    /**
     * 授信申请单号，由字母及数字组成，不能包含标点符号。
     * 建议格式为 orgCode+yyyyMMdd+sequence 或 orgCode+合作方自身申请编号，最大长度为 40 位。
     * 此参数为必填项。
     */
    private String applicationNo;

    /**
     * 授信状态，参考码表。申请接口一般只会返回处理中状态，最终状态依赖回调通知或者查询接口。
     * 此参数为必填项。
     */
    private String applyStatus;
}