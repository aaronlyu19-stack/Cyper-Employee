package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserInfoResponse extends DefaultResponseBody {
	private static final long serialVersionUID = -4596373765364836268L;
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
