package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * esign二次回签
 *
 * @Author wangjingyuan
 * @Date 2019-06-26 11:36
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EsignSecondTransBo implements IBankAware {

    /**
     * 资方名称
     */
    private String bank;

    /**
     * 订单号
     */
    private List<String> orderNos;

}
