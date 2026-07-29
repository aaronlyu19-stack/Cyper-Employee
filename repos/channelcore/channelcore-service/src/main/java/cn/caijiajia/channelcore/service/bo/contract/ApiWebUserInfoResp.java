package cn.caijiajia.channelcore.service.bo.contract;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiWebUserInfoResp {

    private Long id;
    private String uid;
    private String channel;
    private String serial;
    private String infoStep;
    private String name;
    private String mobile;
    private String userEmail;
    private String certificateNo;
    private String address;
    private String companyName;
    private String repayBank;
    private String bankAccount;

}
