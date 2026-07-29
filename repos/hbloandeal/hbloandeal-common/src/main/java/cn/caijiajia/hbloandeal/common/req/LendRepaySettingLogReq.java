package cn.caijiajia.hbloandeal.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.req
 * @BelongsProject: hbloandeal-parent
 * @Description：还款提醒设置req
 * @date 2024-02-02 13:47
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRepaySettingLogReq {

    /**
     * 用户id
     */
    private String uid;

    /**
     * 设置类型
     */
    @NotBlank
    private String settingType;

    /**
     * 订单号
     */
    @NotBlank
    private String orderNo;

}
