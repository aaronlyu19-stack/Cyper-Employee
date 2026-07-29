package cn.caijiajia.fundcore.bo.obtaindata;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 授信请求体系取数请求报文
 *
 * @Author wangjingyuan
 * @Date 2019-05-12 10:26
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ObtainCreditApplyReq implements IBankAware {

    /**
     * 资方标识
     */
    private String bank;

    /**
     * 取数模板的请求参数
     */
    private Map<String, Object> params;

}
