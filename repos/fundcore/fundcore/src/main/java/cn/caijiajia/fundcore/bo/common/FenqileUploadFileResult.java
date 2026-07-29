package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FenqileUploadFileResult implements IBaseResult {

    /**
     * 文件保存路径
     */
    private Map<String,String> srcPaths;
    /**
     * 成功与否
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

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

}
