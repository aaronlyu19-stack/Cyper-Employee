package cn.caijiajia.hbloandeal.bo;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class LendInfoBo {

    private String cardNoDesc;

    private String orderNo;

    private String cardBankName;

    private String bankImageUrl;

    private String cardTypeTitle;
}
