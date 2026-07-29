package cn.caijiajia.hbloandeal.lend.v4;

import lombok.*;

/**
 * 权益确认提交返回
 *
 * @author: 黄昊
 * @date: 2025/6/7 11:05 AM
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SureEquityResp {

    /**
     * 请求提交结果状态码
     * 200为成功 给前端区分失败类型用来判断是否需要重试
     */
    private Integer code;

    /**
     * 权益提交失败toast提示
     */
    private String errorToast;

    /**
     * 兼容客户端购买，需要在200的情况下也有toast，故新增,后续errorToast废弃，以toast为准
     */
    private String toast;

    /**
     * 异常时候，引导跳转的链接
     */
    private String jumpUrl;

    public void success() {
        this.code = 200;
    }

}
