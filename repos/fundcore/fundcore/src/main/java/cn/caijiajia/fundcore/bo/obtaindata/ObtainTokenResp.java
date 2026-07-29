package cn.caijiajia.fundcore.bo.obtaindata;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

/**
 * Created by huangshimin on 2019-09-30.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ObtainTokenResp implements IBaseResult {
    /**
     * token
     */
    private String accessToken;
    /**
     * 超时时间
     */
    private String timeOut;
    /**
     * 返回状态
     */
    private StatusEnum status;
    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;
}
