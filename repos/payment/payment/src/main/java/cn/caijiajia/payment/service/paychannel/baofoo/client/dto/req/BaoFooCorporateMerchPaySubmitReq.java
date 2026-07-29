package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req;

import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.base.BaoFooBaseMerchPaySubmitReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019/12/31
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BaoFooCorporateMerchPaySubmitReq extends BaoFooBaseMerchPaySubmitReq {

    /**
     * 收款人开户行省名，如：上海市
     * <p>
     * 注：无可参考的枚举值，暂时设为用户主动输入
     */
    @NotBlank(message = "收款人开户行省名不能为空")
    private String provinceName;

    /**
     * 收款人开户行市名，如：上海市
     * <p>
     * 注：无可参考的枚举值，暂时设为用户主动输入
     */
    @NotBlank(message = "收款人开户行市名不能为空")
    private String cityName;

    /**
     * 收款人开户行机构名，如：世纪大道支行
     * <p>
     * 注：无可参考的枚举值，暂时设为用户主动输入
     */
    @NotBlank(message = "收款人开户行机构名不能为空")
    private String branchBankName;
}
