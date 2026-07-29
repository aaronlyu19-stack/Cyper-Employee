package cn.caijiajia.lendengine.common.bo.block;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author : wangtingting
 * @version V1.0
 * @Project: lendengine-parent
 * @Package cn.caijiajia.lendengine.common.bo
 * @Description: TODO
 * @date Date : 2018年07月17日 上午11:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BlockLend {
    /**异常借款订单号*/
    String orderNo;

    /**异常借款放款方*/
    String assetBank;

    /**异常借款申请时间*/
    Date applyTime;

    /**异常借款状态*/
    String blockStatus;

    /**异常借款描述*/
    String blockDesc;

    /**异常借款流水*/
    String assetBankBizSerial;

    /**异常借款处理类型*/
    String blockHandleType;

    /**异常借款处理说明*/
    String handleMsg;

    /**异常借款渠道来源*/
    String lendSource;

    /**放款产品编号*/
    String assetProductId;

    /**操作人*/
    String updateBy;

    /**更新时间*/
    Date updatedAt;

    /**是否可以手动处理*/
    boolean manualHandle = false;
}
