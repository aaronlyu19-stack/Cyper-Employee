package cn.caijiajia.payment.common.configuration.entity.merchpay;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019/9/2
 */
@Data
public class FuQiBaoFooTempConfig {

    /**
     * 收款人开户行省名，如：上海市
     * <p>
     * 注：无可参考的枚举值，暂时设为用户主动输入
     */
    @NotBlank(message = "provinceName 不能为空")
    private String provinceName;

    /**
     * 收款人开户行市名，如：上海市
     * <p>
     * 注：无可参考的枚举值，暂时设为用户主动输入
     */
    @NotBlank(message = "cityName 不能为空")
    private String cityName;

    /**
     * 收款人开户行机构名，如：世纪大道支行
     * <p>
     * 注：无可参考的枚举值，暂时设为用户主动输入
     */
    @NotBlank(message = "branchBankName 不能为空")
    private String branchBankName;

    /**
     * 收款人银行名称
     * <p>
     * 传值参考：代付支持银行列表20190429.xlsx
     */
    @NotBlank(message = "bankName 不能为空")
    private String bankName;
}
