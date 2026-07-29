package cn.caijiajia.channelcore.openapi.entity.msxj;

import lombok.*;

import java.io.Serializable;

/**
 * 还款提交响应
 *
 * @author wuxiaoxing
 * @date 2024/5/10 17:46
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MsxjRepaySubmitResponse implements Serializable {

    private static final long serialVersionUID = 1205876571157048916L;

    /**
     * 结果
     * 0处理中 1成功 2拒绝
     */
    private String result;
    /**
     * 有效期
     * 单位秒 目前支持60s
     */
    private Integer validityTime = 60;
    /**
     * 资方还款流水号
     * 不发送短信时必传
     */
    private String partnerRepayNo;
    /**
     * 短信长度
     * 只支持6位
     */
    private Integer smsCodeLength = 6;
    /**
     * 原始原因
     * 失败必传
     */
    private String rejectReason;
    /**
     * 映射码
     * 失败必传
     */
    private String rejectCode;
    /**
     * 申请单号
     */
    private String applyNo;
    /**
     * 是否发送短信
     */
    private String sendMsg;
    /**
     * 还款流水
     */
    private String repayNo;
}
