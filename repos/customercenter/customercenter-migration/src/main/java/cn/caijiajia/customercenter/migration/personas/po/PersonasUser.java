package cn.caijiajia.customercenter.migration.personas.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 用户渠道信息表
 *
 * @author 付晓飞
 * @date 2024/7/6 下午5:38
 */
@Getter
@Setter
@Table(name = "user")
public class PersonasUser implements ISynData {
    /**
     * 主键id
     */
    @Id
    private Long id;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * 姓名
     */
    private String name;

    /**
     * 手机
     */
    private String mobile;

    /**
     * 身份证
     */
    private String identificationNo;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 状态, CLOSED表示销户了
     */
    private String status;

}