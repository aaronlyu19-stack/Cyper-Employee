package cn.caijiajia.channelcore.resp;
import cn.caijiajia.channelcore.vo.CreditLimitVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author xun.wang
 * @description QueryCreditResponseBo
 * @date 2020/7/17 3:42 下午
 */
@Setter
@Getter
@ApiModel("授信额度查询响应对象")
public class QueryCreditResponse extends BaseResp {

    @ApiModelProperty("授信申请号")
    private String applyNo;

    @ApiModelProperty("授信状态：INIT(提交成功),PROCESSING(提交处理中),SUBMIT_SUCCESS(提交审核成功),AUDITING(审核中),ACCEPT(审核通过),FAIL(处理失败),FINISH(处理完成)")
    private String creditStatus;

    @ApiModelProperty("小贷uid")
    private String uid;

    /**
     * 授信额度
     */
    private List<CreditLimitVO> creditLimitList;

}
