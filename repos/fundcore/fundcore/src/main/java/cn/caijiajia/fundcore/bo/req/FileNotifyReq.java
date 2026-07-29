package cn.caijiajia.fundcore.bo.req;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 外部请求
 *
 * @Author wangjingyuan
 * @Date 2019-09-07 16:25
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "文件传输通知请求报文")
public class FileNotifyReq {

    /**
     * 资方
     */
    @ApiModelProperty(value = "资方名称")
    private String bank;

    /**
     * 传输类型
     */
    @ApiModelProperty(value = "传输类型")
    private String type;

    /**
     * 文件路径
     */
    @ApiModelProperty(value = "文件路径")
    private String filePath;

    /**
     * 扩展字段
     */
    @ApiModelProperty(value = "扩展字段")
    private Map<String, Object> exts;

    /**
     * 覆盖string
     *
     * @return
     */
    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}