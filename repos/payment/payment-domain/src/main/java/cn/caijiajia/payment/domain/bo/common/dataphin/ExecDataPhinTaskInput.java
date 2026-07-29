package cn.caijiajia.payment.domain.bo.common.dataphin;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExecDataPhinTaskInput {

    private String sql;

    /**
     * 执行参数
     */
    private JSONObject executeParamJson;

    private Long projectId;

}
