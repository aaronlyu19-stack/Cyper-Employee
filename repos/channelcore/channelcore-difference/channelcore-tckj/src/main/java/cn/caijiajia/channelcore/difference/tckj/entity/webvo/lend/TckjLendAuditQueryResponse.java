package cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/3 14:16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjLendAuditQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = -6367144980076485859L;
    /**
     * 状态
     * 0:借款审核成功；（可以开始放款）
     * 1:借款审核失败；
     * 2.借款审核中；（需要机构审核）
     * 3:需要增验信息（supplements、url、sms三项中只有一项有值）
     * 4: 重路由资方,需重新试算
     *
     * @see cn.caijiajia.channelcore.difference.tckj.constants.http.LendStatusEnum
     */
    private Integer status;

    /**
     * 选项类型
     * 1，返回supplements；
     * 2，返回机构url；
     * 3，返回sms
     * 一次返回一个选项类型，若机构需要多次补充流程，先返回1增验项目，后返回2跳转机构，最后返回3短信验证码。
     *
     * @see cn.caijiajia.channelcore.difference.tckj.constants.http.BusiTypeEnum
     */
    private Integer busiType;

    /**
     * 增验项目
     * {
     * "2":"人脸活体验证",
     * "4":"身份证照片",
     * "5":"用户基本信息"
     * "7":"设备信息",
     * "8":"58信用分"
     * "13":"补录协议"
     * }
     */
    private JSONObject supplements;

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

}
