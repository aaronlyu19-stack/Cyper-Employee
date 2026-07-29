package cn.caijiajia.payment.common.req.account;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author GengZhuozhuo
 * @date 2021-01-06
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class GetCmbcTransInfoReq {

    /**
     * 账号
     */
    @NotBlank(message = "账号不能为空")
    private String accnbr;

    @NotBlank(message = "分行号不能为空")
    private String bbknbr;

    @NotNull(message = "起始日期不能为空")
    private Date bgndAt;

    @NotNull(message = "结束日期不能为空")
    private Date enddAt;

    /**
     * 断点信息，查询账号
     */
    private BreakPointInfoBo breakPointInfoReq;

    /**
     * 断点信息，查询账号下子账号信息
     */
    private List<BreakPointInfoBo> subBreakPointInfoReqList;

}
