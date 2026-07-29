package cn.caijiajia.channelcore.difference.fql.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:12
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlSceneAgreeRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 273697546489350537L;
    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    private String openId;


    /**
     * 合作方授信流水号
     * 授信接口返回的合作方授信流水号
     */
    private String creditFlowId;


    /**
     * 场景列表
     * 可传多个。1 注册协议，2 授信协议，3 绑卡代扣协议 4 借钱协议
     * 以下为特殊合作方使用，
     * 10 用信1协议补录
     * 11 用信2协议补录
     * (加密前会转成json字符串，解析需要把json字符串转成json数组对象)
     */
    @NotEmpty(message = "场景列表必填")
    private String scenes;


    /**
     * 合作方借钱订单号
     */
    private String partnerOrderId;

    /**
     * 借款金额
     */
    private Double amount;

    /**
     * 借款期数
     */
    private Integer fqNum;

    /**
     * 借钱用途
     */
    private String usage;

    /**
     * 查询试算详情流水号
     */
    private String querySeqNo;

    /**
     * 手机号
     */
    private String mobileHash;

    /**
     * 姓名
     */
    private String nameHash;

    /**
     * 身份证
     */
    private String creditIdHash;

}
