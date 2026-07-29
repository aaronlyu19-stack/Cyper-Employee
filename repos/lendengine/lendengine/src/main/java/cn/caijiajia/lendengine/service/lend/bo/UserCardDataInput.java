package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.bo.SplitResultBo;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 12:40
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCardDataInput {

    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    /**
     * 业务类型
     */
    private BizTypeCode bizType;

    /**
     * 放款方产品编号
     */
    private String assetProductId;
    /**
     * 放款方
     */
    private String assetBank;


    /**
     * 借款渠道来源
     */
    private String lendSource;

    private SplitResultBo splitResultBo;

    /**
     * 借款loanLifeToken
     */
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String bizSerial;

}
