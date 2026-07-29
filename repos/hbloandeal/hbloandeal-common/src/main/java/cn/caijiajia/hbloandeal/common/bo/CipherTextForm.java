package cn.caijiajia.hbloandeal.common.bo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * @ClassName CipherTextForm
 * @Author wangzhenbin
 * @Date 2019/7/9 1:58 PM
 * @Version 1.0
 **/
@Setter
@Getter
public class CipherTextForm {

    @NotEmpty
    private String c;

    @NotEmpty
    private String token;

    /**
     * 信息采集事件
     */
    private String event;

    /**
     * 信息采集correlationId
     */
    private String correlationId;

    /**
     * 信息采集behaviorId
     */
    private String behaviorId;


    /**
     * 信息采集traceid
     */
    @JSONField(name="traceid")
    private String traceId;

}
