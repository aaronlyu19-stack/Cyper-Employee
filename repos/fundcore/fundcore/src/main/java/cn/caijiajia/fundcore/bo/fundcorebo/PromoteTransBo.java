package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by huangshimin on 2020-05-14.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromoteTransBo implements IBankAware {

    /**
     * 资方字段
     */
    private String bank;


    /**
     * 客户uid
     */
    private String uid;

    /**
     * 客户姓名
     */
    private String userName;

    /**
     * 身份证号
     */
    private String idNo;

    /**
     * 手机号
     */
    private String userMobile;

    /**
     * 身份证地址
     */
    private String idAddress;

    /**
     * 当前额度
     */
    private Integer curCreditLimit;

    /**
     * 目标额度
     */
    private Integer tarCreditLimit;

    /**
     * 客户在还呗是否有30天+逾期 （有1，无0）
     */
    private Integer partnerOverdueFlag;
}
