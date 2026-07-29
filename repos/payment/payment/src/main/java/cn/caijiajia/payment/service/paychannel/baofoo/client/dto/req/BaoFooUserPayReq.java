package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req;

import cn.caijiajia.payment.bo.ShareInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019/9/30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaoFooUserPayReq {

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    @NotNull(message = "amount 不能为空")
    private Long amount;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "bankCode 不能为空")
    private String bankCode;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @NotBlank(message = "name 不能为空")
    private String name;

    @NotBlank(message = "mobile 不能为空")
    private String mobile;

    @NotBlank(message = "idNo 不能为空")
    private String idNo;

    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotNull(message = "launchTime 不能为空")
    private Date launchTime;

    private List<ShareInfo.ShareInfoItem> shareInfos;
}
