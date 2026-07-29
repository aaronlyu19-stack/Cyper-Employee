package cn.caijiajia.payment.client.wrapper.dataphin;

import cn.caijiajia.payment.common.enums.DataphinTaskOperatorTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubmitDPTaskRequest {

    /**
     * 系统连接超时时间
     */
    private Integer sysConnectTimeout;

    /**
     * 系统读超时时间
     */
    private Integer sysReadTimeout;

    /**
     * 项目id
     */
    private Long projectId;

    /**
     * 操作类型
     */
    private DataphinTaskOperatorTypeEnum dataphinTaskOperatorTypeEnum;

    /**
     * 执行内容
     */
    private String executeContent;

    /**
     * 执行参数
     */
    private JSONObject executeParamJson;
}
