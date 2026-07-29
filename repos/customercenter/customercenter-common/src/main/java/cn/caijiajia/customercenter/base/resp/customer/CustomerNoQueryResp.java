package cn.caijiajia.customercenter.base.resp.customer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 客户号查询信息返回
 *
 * @author 黄昊
 * @date 2024/10/24 7:13 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerNoQueryResp {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * uid对应客户号
     */
    private String customerNo;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date updatedAt;

}
