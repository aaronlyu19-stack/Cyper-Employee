package cn.caijiajia.hbloandeal.common.req;

import cn.caijiajia.hbloandeal.common.resp.SettleOrderdResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.req
 * @BelongsProject: hbloandeal
 * @Description：凭证申请提交req
 * @date 6/27/23 2:59 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CertIssueSubmitReq {

    /**
     * 需要开具证明的订单信息
     */
    private List<SettleOrderdResp.OrderInfo> orderNoList;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 用户售价好
     */
    private String mobile;

    /**
     * 用户身份证号
     */
    private String identityNumber;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 邮箱是否有修改
     */
    private Boolean editEmail;

    /**
     * 结清证明开具类型
     */
    private String settleCertType;

    private String uid;

}
