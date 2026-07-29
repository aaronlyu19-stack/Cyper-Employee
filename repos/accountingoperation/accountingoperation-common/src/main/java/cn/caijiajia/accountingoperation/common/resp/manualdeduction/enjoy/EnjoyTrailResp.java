package cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy;

import cn.caijiajia.accountingoperation.common.resp.manualdeduction.BillTrailDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * @description: 还享花试算-返回对象
 * @author: xiajiyun
 * @createDate: 2021-12-06 5:27 下午
 */
@Getter
@Setter
public class EnjoyTrailResp implements Serializable {

    private static final long serialVersionUID = -366324627076211675L;

    @ApiModelProperty("账单,字段格式：yyyy-mm")
    private List<String> stmtNo;

    @ApiModelProperty("订单")
    private List<String> orderNo;

    @ApiModelProperty("扣款金额")
    private Integer deductAmount;

    /**
     * 最小扣款金额
     * 单位：分
     * 根据操作人所属部门配置动态获取，默认 1000 分（10 元）
     */
    @ApiModelProperty("最小扣款金额-单位分")
    private Integer minDeductAmount;

    @ApiModelProperty("卡列表")
    private List<Card> cardVoList;

    @ApiModelProperty("操作人员所属组,customer：客服，collection：催收，other:其他")
    private String operatorGroup;

    @ApiModelProperty("账单提交结果")
    private List<BillTrailDetail> billDetails;

    @ApiModelProperty("结果是否成功")
    private boolean result = true;

    @ApiModelProperty("错误信息")
    private String msg;

    /**
     * 卡信息
     */
    @Data
    public static class Card{

        @ApiModelProperty("卡号")
        private String cardNo;

        @ApiModelProperty("卡Id")
        private String cardId;

        @ApiModelProperty("是否默认卡")
        private Boolean defaultDebitCard;
    }
}
