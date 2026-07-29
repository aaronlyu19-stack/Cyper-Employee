package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserIdentifyCheckResult implements IBaseResult {
    /**
     * 注册结果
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

    /**
     * 核身是否完成
     */
    private Boolean checkIdentity;

    /**
     * 核身需要验证的项目
     */
    List<JSONObject> verifyRes;

    /**
     * 结果
     */
    private Boolean state;

}
