package cn.caijiajia.channelcore.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * <pre>
 * 小贷 特征查询 响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/23
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class XdFeatureResp {

    /**
     * 特征结果
     */
    private Map<String, Object> result;
}
