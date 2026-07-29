package cn.caijiajia.payment.bo.baofoo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Created by qmac on 18/4/11.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResponseInfoBo {

    private boolean success;

    /**
     * 接口应答码
     */
    private String respCode;

    /**
     * 业务应答码
     */
    private String bizRespCode;

    private String errorMsg;

    private Map<String, String> respParams;
}
