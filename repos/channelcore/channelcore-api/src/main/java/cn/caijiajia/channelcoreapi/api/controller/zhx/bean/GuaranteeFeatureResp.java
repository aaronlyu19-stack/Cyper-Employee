package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * <pre>
 * 融担 特征查询 响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/23
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeFeatureResp {

    /**
     * 特征结果
     */
    private Map<String, Object> result;
}
