package cn.caijiajia.channelcore.difference.fql.entity.webvo;

import cn.caijiajia.channelcore.facade.Response;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;


/**
 * 360数科智公共响应参数
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlResponseWrapper implements Response, Serializable {

    private static final long serialVersionUID = -1405777362324869063L;
    /**
     * 调用状态
     * 0：调用成功
     * 其他：调用失败
     */
    private Integer result;

    /**
     * 调用说明
     */
    private String res_info;

    /**
     * 结果属性
     * 当调用状态为0时必填，否则不需返回
     */
    private JSONObject result_rows;

}
