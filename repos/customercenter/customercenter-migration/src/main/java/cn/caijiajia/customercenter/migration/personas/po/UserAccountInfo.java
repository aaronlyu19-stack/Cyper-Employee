package cn.caijiajia.customercenter.migration.personas.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 用户账户表实体
 *
 * @author 陈敬轩
 * @date 2024/12/11 下午5:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserAccountInfo implements ISynData {
    /**
    * 主键id
    */
    private Long id;

    /**
    * 用户id
    */
    private String uid;

    /**
    * 账号
    */
    private String account;

    /**
    * 状态 VALID有效 INIT初始化
    */
    private String status;

    /**
    * 创建时间
    */
    private Date createdAt;

    /**
    * 更新时间
    */
    private Date updatedAt;

    /**
    * 账号类型 ALIPAY表示支付宝账号
    */
    private String channel;

    /**
    * 唯一标识
    */
    private String accountId;
}