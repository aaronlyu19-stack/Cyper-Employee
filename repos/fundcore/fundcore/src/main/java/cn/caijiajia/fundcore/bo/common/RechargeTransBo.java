package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 协议回灌Bo
 *
 * @Author wangjingyuan
 * @Date 2019-06-25 15:07
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RechargeTransBo implements IBankAware {

    /**
     * 资方名称
     */
    private String bank;

    /**
     * 待上传协议的订单列表
     */
    private List<String> orderNos;

}
