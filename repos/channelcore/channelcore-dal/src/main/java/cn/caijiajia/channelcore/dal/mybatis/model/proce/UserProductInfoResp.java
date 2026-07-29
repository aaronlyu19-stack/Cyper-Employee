package cn.caijiajia.channelcore.dal.mybatis.model.proce;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProductInfoResp {
    private Long id;

    private String uid;

    private String channel;

    private String mobile;

    private String auditStatus;

    private Date registerAt;

    private Date applyAt;

    private Date auditAt;

    private String defaultRepayCard;

    private String defaultRepayCardBankName;

    private String defaultLendCard;

    private String extInfo;

}