package cn.caijiajia.accountingoperation.bo.chargeup;

import cn.caijiajia.accountingoperation.constant.Constants;
import lombok.Getter;
import lombok.Setter;

/**
 * @description: 挂销账配置
 * @author: xiajiyun
 * @createDate: 2021-11-09 5:53 下午
 */
@Getter
@Setter
public class ChargeUpConfigBo {

    /**
     * 挂销账-点击修改按钮的开关配置：close-默认关闭，走老的逻辑，open-走新的逻辑
     */
    private String overFlowUpdateNewMethod = Constants.CLOSE;

    /**
     * 挂账信息补充开关
     */
    private boolean isChargeUpAppendSwitch = true;

    /**
     * 银行挂帐流水直接最大查询间隔天数
     */
    private Integer queryBankMaxIntervalDays = 80;



    /**
     * 是否开启了开关
     * @return
     */
    public boolean isOpen(){
        return Constants.OPEN.equals(overFlowUpdateNewMethod);
    }

}
