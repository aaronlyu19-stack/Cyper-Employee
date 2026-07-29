package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019/9/30
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BaoFooCardVerifyInnerResp {

    /**
     * 响应状态
     */
    @JSONField(name = "success")
    private Boolean success;

    /**
     * 错误码
     */
    @JSONField(name = "errorCode")
    private String errorCode;

    /**
     * 错误信息
     */
    @JSONField(name = "errorMsg")
    private String errorMsg;

    /**
     * 业务成功数据
     */
    @JSONField(name = "data")
    private BaoFooCardVerifyInnerRespContent data;
}
