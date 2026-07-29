package cn.caijiajia.fundcore.bo.common;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author GengZhuozhuo
 * @date 2019-10-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LprQueryParam{

    /**
     * 状态
     */
    private String bank;

    /**
     * token
     */
    private String token;

}
