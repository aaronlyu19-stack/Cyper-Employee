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
public class UploadFileResult implements IBaseResult {

    /**
     * 资方返回参数
     */
    private List<UploadFileInfoBo> fileInfos;

    /**
     * 绑卡申请成功与否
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
