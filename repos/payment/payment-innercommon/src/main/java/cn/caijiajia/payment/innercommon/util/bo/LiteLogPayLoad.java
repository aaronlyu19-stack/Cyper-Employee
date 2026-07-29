package cn.caijiajia.payment.innercommon.util.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-05-19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiteLogPayLoad {

    /**
     * 简短描述
     */
    private String msg;

    /**
     * 对象负载
     */
    private Object load;

    public static LiteLogPayLoad of(String msg, Object load) {
        LiteLogPayLoad self = new LiteLogPayLoad();
        self.load = load;
        self.msg = msg;
        return self;
    }
}
