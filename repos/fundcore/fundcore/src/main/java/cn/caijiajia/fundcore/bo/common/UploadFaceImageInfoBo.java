package cn.caijiajia.fundcore.bo.common;

import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class UploadFaceImageInfoBo {
    /**
     * 用户ID
     */
    private String uid;

    /**
     * 支持的资方类型
     */
    private String bank;

    /**
     * 申请号
     */
    private String applyNo;

    /**
     * 产品代码
     */
    private String prodCode;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 用户名
     */
    private String name;

    /**
     *上传影像资料
     */
    private List<JSONObject> uploadFaceImages;
    /**
     * 体系化取数结果
     */
    private JSONObject dataJson;
}
