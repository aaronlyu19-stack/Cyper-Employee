package cn.caijiajia.payment.common.bo.mgr.account;

import cn.caijiajia.payment.common.enums.Indicator;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Collections;
import java.util.Date;


/**
 * 修改账户明细
 *
 * @author: wuqingwu
 * @create: 2025/08/25 17:06
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountLogExtBo {

    @ApiModelProperty("BPM流程ID")
    private String processInstId;

    /**********启禁用账户****************/
    private Indicator enabledFlag;




    /**********修改账户****************/
    @ApiModelProperty("账户名称")
    private String accountName;

    // 对公账户名称
    @ApiModelProperty("对公账户名称")
    private String corporateAccountName;

    // 对公账户银行卡号
    @ApiModelProperty("对公账户银行卡号")
    private String corporateAccountCardNo;

    // 开户行名称
    @ApiModelProperty("开户行名称")
    private String bankName;

    // 开户行行号
    @ApiModelProperty("开户行行号")
    private String bankBranchCode;

    // 备注
    @ApiModelProperty("备注")
    private String remark;


    // 调用渠道修改流水号,保存，后续查询结果需要
    @ApiModelProperty("调用渠道修改流水号")
    private String outBizSerial;
    @ApiModelProperty("调用渠道修改时间")
    private Date updateDate;




    /**
     * 深拷贝
     *
     * @param accountLogExtBo    账户扩展类
     * @return  账户扩展类
     */
    public static AccountLogExtBo deepClone(AccountLogExtBo accountLogExtBo) {
        if (accountLogExtBo == null) {
            return AccountLogExtBo.builder().build();
        }
        return JSON.parseObject(JSON.toJSONString(accountLogExtBo), AccountLogExtBo.class);
    }
}


