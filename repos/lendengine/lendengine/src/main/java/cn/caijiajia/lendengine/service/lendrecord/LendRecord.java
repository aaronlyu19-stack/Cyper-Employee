package cn.caijiajia.lendengine.service.lendrecord;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import lombok.Data;

/**
 * 放款记录表，用于放重放
 *
 * @Auther: houjun
 * @Date: 2018/5/31 13:57
 * @Description:
 */
@Data
public class LendRecord {

    private Integer id;
    private String uid;
    private BizTypeCode bizType;
    private String orderNo;
    private String bizSerial;
    private String assetBank;
    private String assetProductId;
    private LendStatus lendStatus;
    private String statusDesc;
    private String lendCardId;
    private String lendSnapshot;  //借款参数快照
    private String fundTag;
    private Integer lendAmount;

}
