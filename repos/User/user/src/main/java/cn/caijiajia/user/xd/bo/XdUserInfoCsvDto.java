package cn.caijiajia.user.xd.bo;

import com.opencsv.bean.CsvBindByPosition;
import com.opencsv.bean.CsvDate;
import lombok.Data;

import java.util.Date;

/**
 * 用户信息
 */
@Data
public class XdUserInfoCsvDto {
    /**
     * 用户ID
     */
    @CsvBindByPosition(position = 0)
    private String uid;
    /**
     * 注册时间
     */
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    @CsvBindByPosition(position = 1)
    private Date registeredAt;
    /**
     * 注销时间
     */
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    @CsvBindByPosition(position = 2)
    private Date closedAt;
    /**
     * 创建时间
     */
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    @CsvBindByPosition(position = 3)
    private Date createdAt;
    /**
     * 更新时间
     */
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    @CsvBindByPosition(position = 4)
    private Date updatedAt;
    /**
     * 状态
     */
    @CsvBindByPosition(position = 5)
    private String status;
    /**
     * 手机号
     */
    @CsvBindByPosition(position = 6)
    private String mobile;
}
