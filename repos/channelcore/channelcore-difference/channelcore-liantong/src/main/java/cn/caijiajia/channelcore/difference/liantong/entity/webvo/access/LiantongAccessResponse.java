package cn.caijiajia.channelcore.difference.liantong.entity.webvo.access;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.json.JsonObject;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LiantongAccessResponse {

    private static final long serialVersionUID = 112121233313221100L;

    //合作方用户号
    private String hzfUserNo;

    /**
        预授信结果
        01 拒绝
        02 通过
        03 补充资料继续申请
        04 老客户--合作方不做渠道分离，用户授信至此合作方后，合作方返回此类型
           并需返还授信信息*/
    private String creditResult;

    //用户额度
    private JsonObject userLimitInfo;

    //刷脸
    private String faceDetect;

    //征信协议
    private String creditProtocol;

    //协议编号[xxxx ,aaaa]
    private List protocolId;

    //补充资料
    private String supplyUserInfo;

    //List	[1,2,3]
    private List userInfoTag;

    //List	[1,2,3]
    private String ocr;

    //授信时否需要银行卡
    private String bankcard;


}
