package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.tradecommon.tradebase.enums.BizTypeCode;
import lombok.Data;

import java.util.Date;

/**
 * 放款记录表，用于放重放
 * @Auther: houjun
 * @Date: 2018/5/31 13:57
 * @Description:
 */
@Data
public class LendRecordResp {

    private Integer id;
    private String uid;
    private BizTypeCode bizType;
    private String orderNo;
    private String bizSerial;
    private String assetBank;
    private String assetProductId;
    private String lendStatus;
    private String statusDesc;
    private String lendCardId;
    private String lendSnapshot;  //借款参数快照
    private String fundTag;
    private Date createdAt;
    private Date updatedAt;

}
