package cn.caijiajia.fundcore.service.standard.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 推送检查结果对象
 * @author zengxiaojie
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotifyCheckResultBo {

    /**
     * 校验结果
     */
    private boolean result;

    /**
     * 传递给业务流上下文使用的参数
     */
    private Map<String, Object> params;

}
