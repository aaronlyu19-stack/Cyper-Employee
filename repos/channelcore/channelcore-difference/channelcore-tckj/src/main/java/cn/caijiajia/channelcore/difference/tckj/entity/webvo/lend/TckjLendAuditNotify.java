package cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/2 15:32
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjLendAuditNotify extends RestFulRequestBody {

    private static final long serialVersionUID = -2395951954156030361L;

    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    private Long orderId;

    /**
     * 审核结果
     * 0：成功
     * 1：失败
     * 2 : 借款审核中
     * 3：需要增验信息（supplements、url、sms三项中只有一项有值）
     * 4: 重路由资方,需重新试算
     *
     * @see cn.caijiajia.channelcore.difference.tckj.constants.http.TckjLendAuditStatusEnum
     */
    private Integer status;

    /**
     * 借款金额
     * 成功时非空，单位:分
     */
    private Integer amount;

    /**
     * 实际到账金额
     * 成功时非空，单位:分
     */
    private Integer actualAmount;

    /**
     * 借款期数
     * 成功时非空
     */
    private Integer term;

    /**
     * 失败原因
     * 审核失败原因[失败时非空]
     */
    private String reason;

    /**
     * 选项类型
     * 1，返回supplements；
     * 2，返回机构url；
     * 3，返回sms 一次返回一个选项类型，若机构需要多次补充流程，先返回1增验项目，后返回2跳转机构，最后返回3短信验证码。
     */
    private Integer busiType;

    /**
     * 增验项目
     * {
     * "2":"人脸活体验证",
     * "4":"身份证照片",
     * "7":"设备信息",
     * "8":"58信用分"
     * }
     */
    private String supplements;

    /**
     * 跳转机构
     * 要跳转到机构的页面地址。回跳地址会在请求时穿过去。fromUrl=xxx
     */
    private String url;

    /**
     * 发送短信/重发短信
     * 返回短信验证码长度。比如：4位，或者6位。
     */
    private String sms;


}
