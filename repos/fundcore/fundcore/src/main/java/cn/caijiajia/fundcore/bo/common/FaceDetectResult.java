package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FaceDetectResult implements IBaseResult {

    /**
     * 是否需要增加人脸验证
     * true：需要；false:不需要
     */
    private Boolean needFaceDetect;

    /**
     * 人脸验证查询成功与否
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
     *人脸验证查询申请号
     */
    private String applyNo;



    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

}
