package cn.caijiajia.fundcore.bo.setResult;

import com.alibaba.fastjson.JSON;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class SetResultResp {
    /**
     * 返回状态码
     */
    private int code;

    /**
     * 返回信息
     */
    private String message;

    /**
     * 在有数据的情况下返回数据
     * 放款列表、还款列表、还款计划列表
     */
    private JSON data;
}
