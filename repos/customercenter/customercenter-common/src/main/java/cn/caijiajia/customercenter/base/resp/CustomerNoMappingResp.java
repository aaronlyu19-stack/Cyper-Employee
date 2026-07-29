package cn.caijiajia.customercenter.base.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * by uid查询客户号映射信息返回
 *
 * @author 黄昊
 * @date 2024/10/22 11:40 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerNoMappingResp {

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
