package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.insure.common.constant.InsureTypeEnum;
import io.swagger.annotations.ApiModel;
import lombok.*;

/**
 * @author shehong
 * @date 2019/6/26
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("搭售信息")
public class TyingBo {
    private String tyingName;
    private String tyingCode;
    private String tyingToken;
    private Integer premium;
    private String premiumStr;
    private InsureTypeEnum type;
    private String desc;
    private String contractUrl;
}
