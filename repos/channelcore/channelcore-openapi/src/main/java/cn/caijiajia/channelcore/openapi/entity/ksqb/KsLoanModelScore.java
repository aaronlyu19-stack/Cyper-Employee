package cn.caijiajia.channelcore.openapi.entity.ksqb;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 快手模型分
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/4/21
 */
@Getter
@Setter
public class KsLoanModelScore {

    /**
     * 快手分key
     */
    @JSONField(name = "ksloan_model_score_key")
    private String ksLoanModelScoreKey;
    /**
     * 快手分value
     */
    @JSONField(name = "ksloan_model_score_value")
    private String ksLoanModelScoreValue;
    /**
     * 快手分版本
     */
    private String version;
}
