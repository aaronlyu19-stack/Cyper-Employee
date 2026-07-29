package cn.caijiajia.fundcore.service.standard.bo;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
/**
 * 文件上传结果返回对象
 * @author zengxiaojie
 */
public class FileUploadResult implements IBaseResult {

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
