package cn.sunline.cls.own.surface.api.trade.protocol;

//import cn.sunline.cls.infrastructure.shared.model.ClsContract;
import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;

/**
 * <p>
 * TODO 完善类描述：溢缴款查询数据返回体
 * </p>
 * 
 * @version 1.0 2017年3月13日 yangwq 修改内容:初版
 */

public class OverflowQueryResp implements Serializable {

    /** 
     * 
     */
    private static final long serialVersionUID = 1L;

    private ClsLoan clsLoan;

    private ClsOrder clsOrder;

//    private ClsContract clsContract;

//    public ClsContract getClsContract() {
//        return clsContract;
//    }
//
//    public void setClsContract(ClsContract clsContract) {
//        this.clsContract = clsContract;
//    }

    public ClsOrder getClsOrder() {
        return clsOrder;
    }

    public void setClsOrder(ClsOrder clsOrder) {
        this.clsOrder = clsOrder;
    }

    public ClsLoan getClsLoan() {
        return clsLoan;
    }

    public void setClsLoan(ClsLoan clsLoan) {
        this.clsLoan = clsLoan;
    }

}
